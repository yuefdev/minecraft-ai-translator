package me.langyue.autotranslation.mixin.compat.modonomicon;

import me.langyue.autotranslation.mc.modonomicon.ModonomiconPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Leave the source intact for Markdown parsing. Component-backed titles keep their normal lookup. */
@Pseudo
@Mixin(targets = "com.klikli_dev.modonomicon.book.BookTextHolder", remap = false)
public abstract class BookTextHolderMixin {
    @Shadow private String string;

    @Inject(method = "getString()Ljava/lang/String;", at = @At("HEAD"), cancellable = true, require = 0)
    private void at$readMarkdown(CallbackInfoReturnable<String> cir) {
        if (string != null) cir.setReturnValue(ModonomiconPage.readSource(string));
    }
}
