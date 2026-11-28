package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlinePatternGlyphs;
import at.petrak.hexcasting.client.compat.inline.InlineEntityGlyphs;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces inline markup before vanilla text measurement, wrapping, and glyph preparation. */
@Mixin(StringDecomposer.class)
public abstract class MixinInlineStringDecomposer {
    @ModifyVariable(method="iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",at=@At("HEAD"),argsOnly=true)
    private static FormattedCharSink hexcasting$keepExpandedHover(FormattedCharSink sink) {
        return InlinePatternGlyphs.withInteraction(InlineEntityGlyphs.withHover(sink));
    }
    @Inject(method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",
        at = @At("HEAD"), cancellable = true)
    private static void hexcasting$expandInlinePatterns(String text, int startIndex, Style style, Style resetStyle,
        FormattedCharSink sink, CallbackInfoReturnable<Boolean> cir) {
        if(at.petrak.hexcasting.client.compat.inline.InlineTextExpansion.expanded())return;
        String transformed = InlineEntityGlyphs.transform(InlinePatternGlyphs.transform(text));
        if (transformed.equals(text)) return;
        cir.setReturnValue(at.petrak.hexcasting.client.compat.inline.InlineTextExpansion.withExpanded(()->
            StringDecomposer.iterateFormatted(transformed, startIndex, style, resetStyle, InlinePatternGlyphs.withInteraction(InlineEntityGlyphs.withHover(sink)))));
    }
}
