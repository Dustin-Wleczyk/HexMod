package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlineEntityGlyphs;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Submits profile heads and entity model previews at the measured glyph positions for each GUI text line. */
@Mixin(GuiGraphicsExtractor.class)
public abstract class MixinInlineGuiGraphicsExtractor {
    @ModifyArg(method="entity",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/state/gui/GuiRenderState;addPicturesInPictureState(Lnet/minecraft/client/renderer/state/gui/pip/PictureInPictureRenderState;)V"),index=0)
    private net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState hexcasting$tagInlineOpacity(net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState state) {
        return at.petrak.hexcasting.client.compat.inline.InlinePreviewOpacity.mark(state);
    }
    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
        at = @At("TAIL"))
    private void hexcasting$submitInlineEntityPreviews(Font font, FormattedCharSequence text, int x, int y,
                                                        int color, boolean shadow, CallbackInfo ci) {
        InlineEntityGlyphs.submitPreviews((GuiGraphicsExtractor) (Object) this, font, text, x, y, color);
    }
}
