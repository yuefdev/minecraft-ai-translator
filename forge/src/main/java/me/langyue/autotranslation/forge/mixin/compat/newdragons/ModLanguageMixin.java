package me.langyue.autotranslation.forge.mixin.compat.newdragons;

import me.langyue.autotranslation.AutoTranslation;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Map;

/**
 * New Dragons puts its private dictionary in front of ClientLanguage. Prefer the underlying
 * Minecraft lookup for this mod's keys, including bundled English and resource-pack translations.
 * Leave its own fallback, network language and configuration alone.
 */
@Pseudo
@Mixin(targets = "com.sannan.dragons.client.ModLanguage$Wrapped", remap = false)
public abstract class ModLanguageMixin {
    @Shadow @Final Language base;

    // The override has its SRG name in the distributed Forge jar and Mojmap name in development.
    @Redirect(method = {"getOrDefault(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
            "m_118919_(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"},
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0)
    private Object at$preferGameLanguage(Map<?, ?> dictionary, Object key) {
        Object override = dictionary.get(key);
        if (override == null || !(key instanceof String name) || AutoTranslation.CONFIG == null) return override;
        var settings = AutoTranslation.CONFIG.turkish;
        // A miss makes the wrapper delegate to base, retaining the caller's original fallback.
        return settings.enabled && settings.translateGeneric && base.has(name) ? null : override;
    }
}
