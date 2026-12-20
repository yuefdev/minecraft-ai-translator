package me.langyue.autotranslation.mixin.compat.modonomicon;

import me.langyue.autotranslation.core.mask.MaskProfile;
import me.langyue.autotranslation.mc.modonomicon.ModonomiconPage;
import me.langyue.autotranslation.tr.TranslationBridge;
import me.langyue.autotranslation.tr.TranslationRuntime;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "com.klikli_dev.modonomicon.book.RenderedBookTextHolder", remap = false)
public abstract class RenderedBookTextHolderMixin {
    @Unique private ModonomiconPage at$page;

    @Inject(method = "getRenderedText()Ljava/util/List;", at = @At("RETURN"), cancellable = true, require = 0)
    private void at$translatePage(CallbackInfoReturnable<List<MutableComponent>> cir) {
        if (!TranslationRuntime.booksEnabled() || !ModonomiconPage.readingBook()) return;
        if (at$page == null) {
            TranslationRuntime.markHook("modonomicon.page");
            at$page = new ModonomiconPage();
        }
        cir.setReturnValue(at$page.render(cir.getReturnValue(), TranslationRuntime.generation(),
                node -> node.getContents() instanceof TranslatableContents text && text.getArgs().length == 0
                        ? text.getKey() : null, Component::literal,
                lines -> TranslationBridge.translateLines(lines, ModonomiconPage.CONTENT, MaskProfile.COMPONENT),
                TranslationRuntime.showOriginal()));
    }
}
