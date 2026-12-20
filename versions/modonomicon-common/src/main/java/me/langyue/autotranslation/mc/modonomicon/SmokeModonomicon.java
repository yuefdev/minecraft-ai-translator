package me.langyue.autotranslation.mc.modonomicon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/** Optional smoke probe for a real Modonomicon holder with the same nodes its Markdown renderer emits. */
public final class SmokeModonomicon {
    private SmokeModonomicon() {}

    public static BooleanSupplier probe(Function<String, MutableComponent> translatable, Style link)
            throws ReflectiveOperationException {
        Class<?> holder = Class.forName("com.klikli_dev.modonomicon.book.BookTextHolder");
        Class<?> rendered = Class.forName("com.klikli_dev.modonomicon.book.RenderedBookTextHolder");
        Class<?> screen = Class.forName("com.klikli_dev.modonomicon.client.gui.book.BookErrorScreen");
        Screen book = (Screen) screen.getConstructor(Class.forName("com.klikli_dev.modonomicon.book.Book"))
                .newInstance((Object) null);
        MutableComponent page = translatable.apply("Read the ")
                .append(translatable.apply("dragon guide").setStyle(link))
                .append(translatable.apply(" and collect the scales."));
        String key = "autotranslation.smoke.sample";
        Object original = holder.getConstructor(String.class).newInstance(key);
        Method source = holder.getMethod("getString");
        Object instance = rendered.getConstructor(holder, List.class).newInstance(original, List.of(page));
        Method get = rendered.getMethod("getRenderedText");
        return () -> {
            Minecraft client = Minecraft.getInstance();
            Screen previous = client.screen;
            try {
                // Only the getter needs the book context. Never initialize or draw a screen with a dummy book.
                client.screen = book;
                List<?> view = (List<?>) get.invoke(instance);
                Component result = (Component) view.get(0);
                return result.getString().equals("TR| Read the TR| dragon guide TR| and collect the scales.")
                        && result.getSiblings().get(0).getStyle().equals(link)
                        && get.invoke(instance) == view
                        && I18n.get(key).startsWith("TR| Open the chest")
                        && source.invoke(original).equals("Open the chest and collect the shiny gems.")
                        && !ModonomiconPage.isSourceKey(key)
                        && page.getString().equals("Read the dragon guide and collect the scales.");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            } finally {
                client.screen = previous;
            }
        };
    }
}
