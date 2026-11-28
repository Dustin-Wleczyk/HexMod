package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlineEntityGlyphs;
import at.petrak.hexcasting.client.compat.inline.InlinePatternGlyphs;
import at.petrak.hexcasting.client.compat.inline.InlineTextExpansion;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.function.BiConsumer;

/** Keep the line finder's indices and the source pieces it slices in the same transformed coordinate space. */
@Mixin(StringSplitter.class)
public abstract class MixinInlineStringSplitter {
    @Inject(method="stringWidth(Lnet/minecraft/network/chat/FormattedText;)F",at=@At("HEAD"),cancellable=true)
    private void hexcasting$measureWholeText(FormattedText input,CallbackInfoReturnable<Float> cir){
        if(InlineTextExpansion.expanded())return;
        var transformed=InlineTextExpansion.transform(input,Style.EMPTY,
            text->InlineEntityGlyphs.transform(InlinePatternGlyphs.transform(text)));
        if(transformed!=input)cir.setReturnValue(InlineTextExpansion.withExpanded(()->((StringSplitter)(Object)this).stringWidth(transformed)));
    }
    @Inject(method="splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;Ljava/util/function/BiConsumer;)V",at=@At("HEAD"),cancellable=true)
    private void hexcasting$transformBeforeSlicing(FormattedText input,int width,Style initialStyle,BiConsumer<FormattedText,Boolean> output,CallbackInfo ci) {
        if(InlineTextExpansion.expanded())return;
        var transformed=InlineTextExpansion.transform(input,initialStyle,
            text->InlineEntityGlyphs.transform(InlinePatternGlyphs.transform(text)));
        if(transformed==input)return;
        InlineTextExpansion.withExpanded(()->{
            ((StringSplitter)(Object)this).splitLines(transformed,width,initialStyle,
                (line,wrapped)->output.accept(InlineTextExpansion.piece(line),wrapped));
            return null;
        });
        ci.cancel();
    }
}
