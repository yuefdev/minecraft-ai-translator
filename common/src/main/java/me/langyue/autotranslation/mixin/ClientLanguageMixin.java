package me.langyue.autotranslation.mixin;

import me.langyue.autotranslation.AutoTranslation;
import me.langyue.autotranslation.TranslatorHelper;
import me.langyue.autotranslation.config.Config;
import me.langyue.autotranslation.core.glossary.GameLanguageIndex;
import me.langyue.autotranslation.resource.ResourceManager;
import me.langyue.autotranslation.tr.TranslationRuntime;
import me.langyue.autotranslation.mc.modonomicon.ModonomiconPage;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Mixin(ClientLanguage.class)
public class ClientLanguageMixin {
    @Final
    @Shadow
    private static Logger LOGGER;

    @Invoker("appendFrom")
    private static void appendFrom(String string, List<Resource> list, Map<String, String> map) {
        throw new AssertionError();
    }

    @Unique
    private static boolean autoTranslation$ready = false;

    /** English and current-language entries seen while loading, used to learn the game's own Turkish names. */
    @Unique
    private static final Map<String, String> autoTranslation$englishCapture = new HashMap<>();
    @Unique
    private static final Map<String, String> autoTranslation$targetCapture = new HashMap<>();
    /** Constant-time membership test for keys without a translation (the multimap's containsValue is linear). */
    @Unique
    private static volatile java.util.Set<String> autoTranslation$unknownKeys = java.util.Set.of();
    @Unique
    private static final java.util.Set<String> autoTranslation$seenUnknown = new java.util.HashSet<>();

    @Unique
    private static void autoTranslation$capture(String lang, Map<String, String> entries) {
        Map<String, String> sink;
        if (lang.equals(Language.DEFAULT)) sink = autoTranslation$englishCapture;
        else if (lang.equals(AutoTranslation.getLanguage())) sink = autoTranslation$targetCapture;
        else return;
        entries.forEach((k, v) -> {
            if (GameLanguageIndex.isNameKey(k)) sink.put(k, v);
        });
    }

    @Inject(method = "loadFrom", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;", ordinal = 0), locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void loadFromRMixin(net.minecraft.server.packs.resources.ResourceManager resourceManager,
                                       List<String> list, boolean bl, CallbackInfoReturnable<ClientLanguage> cir,
                                       Map<String, String> map) {
        if (AutoTranslation.getLanguage().equals(Language.DEFAULT)) return;
        if (!list.contains(AutoTranslation.getLanguage())) {
            return;
        }
        ResourceManager.UNKNOWN_KEYS.clear();
        autoTranslation$seenUnknown.clear();
        autoTranslation$englishCapture.clear();
        autoTranslation$targetCapture.clear();
        autoTranslation$unknownKeys = java.util.Set.of();
        autoTranslation$ready = false;
        // 自定义循环
        for (String lang : list) {
            String file = String.format(Locale.ROOT, "lang/%s.json", lang);
            for (String namespace : resourceManager.getNamespaces()) {
                try {
                    ResourceLocation resourceLocation = new ResourceLocation(namespace, file);
                    autoTranslation$appendFrom(lang, namespace, resourceManager.getResourceStack(resourceLocation), map);
                } catch (Exception exception) {
                    LOGGER.warn("Skipped language file: {}:{} ({})", namespace, file, exception.toString());
                }
            }
        }
        // 不走原循环
        list.clear();
    }

    @Unique
    private static void autoTranslation$appendFrom(String lang, String namespace, List<Resource> list, Map<String, String> map) {
        if (AutoTranslation.CONFIG.excludedNamespace.stream().anyMatch(s -> Pattern.matches(s, namespace))) {
            Map<String, String> excluded = new HashMap<>();
            appendFrom(lang, list, excluded);
            map.putAll(excluded);
            autoTranslation$capture(lang, excluded);
            return;
        }
        Map<String, String> temp = new HashMap<>();
        appendFrom(lang, list, temp);
        autoTranslation$capture(lang, temp);
        if (lang.equals(Language.DEFAULT)) {
            // 默认语言
            temp.forEach((k, v) -> {
                map.put(k, v);
                if (!autoTranslation$seenUnknown.contains(k) && TranslatorHelper.shouldTranslate(k, v)) {
                    autoTranslation$seenUnknown.add(k);
                    ResourceManager.UNKNOWN_KEYS.put(namespace, k);
                }
            });
        } else if (AutoTranslation.getLanguage().equals(lang)) {
            // 当前语言
            temp.forEach((k, v) -> {
                if (AutoTranslation.CONFIG.mode == Config.FilterMode.CORRECTION && v.equals(map.get(k))) {
                    if (!TranslatorHelper.shouldTranslate(k, v)) {
                        ResourceManager.UNKNOWN_KEYS.remove(namespace, k);
                        autoTranslation$seenUnknown.remove(k);
                    }
                } else {
                    ResourceManager.UNKNOWN_KEYS.remove(namespace, k);
                    autoTranslation$seenUnknown.remove(k);
                }
                map.put(k, v);
            });
        }
        temp.clear();
    }

    @Inject(method = "loadFrom", at = @At("RETURN"))
    private static void loadFromReturnMixin(net.minecraft.server.packs.resources.ResourceManager resourceManager,
                                            List<String> list, boolean bl, CallbackInfoReturnable<ClientLanguage> cir) {
        if (AutoTranslation.getLanguage().equals(Language.DEFAULT)) return;
        ResourceManager.setLanguage(cir.getReturnValue());
        TranslationRuntime.onLanguageLoaded(new HashMap<>(autoTranslation$englishCapture), new HashMap<>(autoTranslation$targetCapture));
        autoTranslation$englishCapture.clear();
        autoTranslation$targetCapture.clear();
        autoTranslation$unknownKeys = new java.util.HashSet<>(ResourceManager.UNKNOWN_KEYS.values());
        if (ResourceManager.UNKNOWN_KEYS.isEmpty()) {
            autoTranslation$ready = true;
            return;
        }
        AutoTranslation.LOGGER.info("{} keys obtained", ResourceManager.UNKNOWN_KEYS.size());
        if (AutoTranslation.CONFIG.debug) {
            ResourceManager.UNKNOWN_KEYS.keySet().forEach(namespace -> {
                AutoTranslation.debug("{} :", namespace);
                ResourceManager.UNKNOWN_KEYS.get(namespace).forEach(key -> AutoTranslation.debug("\t{}", key));
            });
        }
        ResourceManager.initResource();
        autoTranslation$unknownKeys = new java.util.HashSet<>(ResourceManager.UNKNOWN_KEYS.values());
        autoTranslation$seenUnknown.clear();
        autoTranslation$ready = true;
    }

    @Unique
    private static final Pattern autoTranslation$idPattern = Pattern.compile("([^\\s.]+\\.)+[^\\s.]+");

    @Inject(method = "getOrDefault", at = @At(value = "RETURN"), cancellable = true)
    private void getOrDefaultMixin(String string, String string2, CallbackInfoReturnable<String> cir) {
        if (!autoTranslation$ready) return;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc == null || mc.getOverlay() != null) return;
        if (!autoTranslation$unknownKeys.contains(string) && !TranslatorHelper.hasCache(string)) return;
        if (ModonomiconPage.isSourceKey(string)) return;
        String returnValue = cir.getReturnValue();
        if (string.equals(returnValue) && autoTranslation$idPattern.matcher(string).matches()) {
            // TODO 记录这种英文语言文件里都没有的 key
            return;
        }
        String translate = TranslatorHelper.translate(string, returnValue, null);
        if (translate == null) {
            return;
        }
        cir.setReturnValue(translate);
    }
}
