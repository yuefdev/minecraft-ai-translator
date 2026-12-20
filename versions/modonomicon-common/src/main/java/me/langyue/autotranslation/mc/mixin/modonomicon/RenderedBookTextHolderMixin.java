package me.langyue.autotranslation.mc.mixin.modonomicon;

import me.langyue.autotranslation.core.mask.MaskProfile;
import me.langyue.autotranslation.engine.Engine;
import me.langyue.autotranslation.mc.Texts;
import me.langyue.autotranslation.mc.modonomicon.ModonomiconPage;
import net.minecraft.network.chat.MutableComponent;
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
        Engine engine = Engine.get();
        if (engine == null || !engine.booksEnabled() || !ModonomiconPage.readingBook()) return;
        if (at$page == null) {
            engine.markHook("modonomicon.page");
            at$page = new ModonomiconPage();
        }
        cir.setReturnValue(at$page.render(cir.getReturnValue(), engine.generation(), Texts::bookKey, Texts::literal,
                lines -> engine.translateLines(lines, ModonomiconPage.CONTENT, MaskProfile.COMPONENT),
                engine.showOriginal()));
    }
}
