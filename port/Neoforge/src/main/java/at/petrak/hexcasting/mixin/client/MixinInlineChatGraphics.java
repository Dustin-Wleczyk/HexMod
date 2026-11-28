package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlineEntityGlyphs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.3 chat submits text through ActiveTextCollector rather than GuiGraphicsExtractor.text. */
@Mixin(remap=false,targets={"net.minecraft.client.gui.components.ChatComponent$DrawingBackgroundGraphicsAccess", "net.minecraft.client.gui.components.ChatComponent$DrawingFocusedGraphicsAccess"})
public abstract class MixinInlineChatGraphics {
    @Shadow(remap=false) @Final private GuiGraphicsExtractor graphics;
    @Inject(method="handleMessage",at=@At("TAIL"))
    private void hexcasting$submitChatPreviews(int textTop,float opacity,FormattedCharSequence message,CallbackInfoReturnable<Boolean> cir){
        if(opacity>0)InlineEntityGlyphs.submitPreviews(graphics,Minecraft.getInstance().font,message,0,textTop,(Math.min(255,Math.max(0,(int)(opacity*255)))<<24)|0xFFFFFF);
    }
}
