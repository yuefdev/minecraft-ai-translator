package me.langyue.autotranslation.mc.modonomicon;

import me.langyue.autotranslation.core.service.Types.Content;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Modonomicon parses Markdown once, putting even ordinary prose in translatable components.
 * Translate those unresolved text nodes together before line wrapping. Never serialize the page
 * or send styles, link destinations, hover events or command actions to the provider.
 */
public final class ModonomiconPage {
    public static final Content CONTENT = new Content("modonomicon", "book page", "modonomicon:page", "");

    // BookTextHolder resolves the full Markdown source through I18n before parsing it. Generic
    // translation here would send every unopened page, including link targets, for translation.
    private static final ThreadLocal<String> SOURCE_KEY = new ThreadLocal<>();

    public static String readSource(String key) {
        SOURCE_KEY.set(key);
        try {
            return I18n.get(key);
        } finally {
            SOURCE_KEY.remove();
        }
    }

    public static boolean isSourceKey(String key) {
        return key != null && key.equals(SOURCE_KEY.get());
    }

    private List<MutableComponent> source;
    private List<MutableComponent> display;
    private List<String> texts;
    private List<String> lastValues;
    private boolean appended;
    private Language language;
    private long generation;
    private final Map<String, Integer> indices = new LinkedHashMap<>();

    public static boolean readingBook() {
        Minecraft client = Minecraft.getInstance();
        return client != null && client.screen != null && client.getOverlay() == null
                && client.screen.getClass().getName().startsWith("com.klikli_dev.modonomicon.client.gui.book.");
    }

    /** One instance per rendered holder. Layout, drawing and mouse hit testing see the same tree. */
    public List<MutableComponent> render(List<MutableComponent> original, long currentGeneration,
                                         Function<Component, String> key, Function<String, MutableComponent> literal,
                                         Function<List<String>, List<String>> translate, boolean showOriginal) {
        Language current = Language.getInstance();
        if (source != original || language != current) {
            source = original;
            language = current;
            indices.clear();
            for (Component root : original) collect(root, key);
            texts = List.copyOf(indices.keySet());
            display = null;
            lastValues = null;
        }
        if (display != null && generation == currentGeneration && appended == showOriginal) return display;
        generation = currentGeneration;
        List<String> values = texts.isEmpty() ? null : translate.apply(texts);
        // An unrelated translation also advances the global generation. Reuse the existing layout in that case.
        if (display != null && appended == showOriginal && java.util.Objects.equals(lastValues, values)) return display;
        lastValues = values;
        appended = showOriginal;
        if (values == null || values.size() != indices.size()) {
            display = original;
            return display;
        }
        List<MutableComponent> updated = new ArrayList<>(original.size());
        for (MutableComponent root : original) {
            updated.add(copy(root, key, literal, values, showOriginal));
        }
        display = updated;
        return display;
    }

    private void collect(Component component, Function<Component, String> key) {
        String raw = key.apply(component);
        if (raw != null && !language.has(raw)) {
            String text = raw.strip();
            if (!text.isEmpty() && text.codePoints().anyMatch(Character::isLetter)) {
                indices.putIfAbsent(text, indices.size());
            }
        }
        for (Component child : component.getSiblings()) collect(child, key);
    }

    private MutableComponent copy(Component component, Function<Component, String> key,
                                  Function<String, MutableComponent> literal, List<String> values, boolean showOriginal) {
        String raw = key.apply(component);
        String text = raw == null ? null : raw.strip();
        Integer index = text == null || language.has(raw) ? null : indices.get(text);
        MutableComponent result;
        if (index != null && !text.equals(values.get(index))) {
            // Providers often trim spaces next to bold spans and links. They belong to the original node.
            int start = raw.indexOf(text);
            String translated = values.get(index).strip();
            if (showOriginal) translated += " (" + text + ")";
            result = literal.apply(raw.substring(0, start) + translated + raw.substring(start + text.length()));
        } else {
            result = component.plainCopy();
        }
        result.setStyle(component.getStyle());
        for (Component child : component.getSiblings()) result.append(copy(child, key, literal, values, showOriginal));
        return result;
    }
}
