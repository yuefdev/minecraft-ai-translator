package me.langyue.autotranslation.mc;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

/** The few text component operations whose API differs between Minecraft versions. */
public final class Texts {
    private Texts() {
    }

    public static MutableComponent literal(String text) {
        return new TextComponent(text);
    }

    /** Modonomicon stores Markdown text nodes as argument-free translation keys. */
    public static String bookKey(Component component) {
        if (component instanceof TranslatableComponent text && text.getArgs().length == 0) return text.getKey();
        return null;
    }

    /** A plain text or a translatable component (no children, no nested arguments to preserve). */
    public static boolean isSimple(Component component) {
        return component instanceof TextComponent || component instanceof TranslatableComponent;
    }
}
