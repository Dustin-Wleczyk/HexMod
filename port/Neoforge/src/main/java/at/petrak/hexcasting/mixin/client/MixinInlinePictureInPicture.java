package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlinePreviewOpacity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tint the final offscreen composite for tagged Inline entities only; retain native depth/lighting/clipping. */
@Mixin(PictureInPictureRenderer.class)
public abstract class MixinInlinePictureInPicture {
    @Shadow private GpuTextureView textureView;
    @Inject(method="blitTexture",at=@At("HEAD"),cancellable=true)
    private void hexcasting$compositeOpacity(PictureInPictureRenderState state,GuiRenderState gui,CallbackInfo ci) {
        var alpha=InlinePreviewOpacity.alpha(state);
        if(alpha==null||alpha==255)return;
        gui.addBlitToCurrentLayer(new BlitRenderState(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
            TextureSetup.singleTexture(textureView,RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
            state.pose(),state.x0(),state.y0(),state.x1(),state.y1(),0,1,1,0,
            InlinePreviewOpacity.compositeColor(alpha),state.scissorArea(),null));
        ci.cancel();
    }
}
