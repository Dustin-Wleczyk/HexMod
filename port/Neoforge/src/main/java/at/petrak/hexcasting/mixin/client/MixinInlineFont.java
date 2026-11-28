package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlinePatternGlyphs;
import at.petrak.hexcasting.client.compat.inline.InlineEntityGlyphs;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Supplies variable-width pattern glyphs to both Font layout and glyph preparation. */
@Mixin(Font.class)
public abstract class MixinInlineFont {
    @Inject(method = "getGlyph(ILnet/minecraft/network/chat/Style;)Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;",
        at = @At("HEAD"), cancellable = true)
    private void hexcasting$inlineGlyph(int codepoint, Style style, CallbackInfoReturnable<BakedGlyph> cir) {
        BakedGlyph glyph = InlinePatternGlyphs.glyph(codepoint);
        if (glyph == null) glyph = InlineEntityGlyphs.glyph(codepoint);
        if (glyph != null) cir.setReturnValue(glyph);
    }

    @Inject(method = "lambda$new$0(ILnet/minecraft/network/chat/Style;)F", at = @At("HEAD"), cancellable = true)
    private void hexcasting$inlineAdvance(int codepoint, Style style, CallbackInfoReturnable<Float> cir) {
        float advance = InlinePatternGlyphs.advance(codepoint);
        if (advance < 0) advance = InlineEntityGlyphs.advance(codepoint);
        if (advance >= 0) cir.setReturnValue(advance);
    }
}
