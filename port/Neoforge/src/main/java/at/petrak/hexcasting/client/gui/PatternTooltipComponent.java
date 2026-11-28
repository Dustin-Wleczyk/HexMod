package at.petrak.hexcasting.client.gui;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.render.*;
import at.petrak.hexcasting.common.misc.PatternTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Original 128px scroll/slate preview adapted to native GUI extraction. */
public final class PatternTooltipComponent implements ClientTooltipComponent {
    public static final Identifier PRISTINE_BG=HexAPI.modLoc("textures/gui/scroll.png");
    public static final Identifier ANCIENT_BG=HexAPI.modLoc("textures/gui/scroll_ancient.png");
    public static final Identifier SLATE_BG=HexAPI.modLoc("textures/gui/slate.png");
    private final PatternTooltip tooltip;
    public PatternTooltipComponent(PatternTooltip tooltip){this.tooltip=tooltip;}
    @Override public int getWidth(Font font){return 128;}
    @Override public int getHeight(Font font){return 128;}
    @Override public void extractImage(Font font,int x,int y,int w,int h,GuiGraphicsExtractor graphics){
        graphics.pose().pushMatrix();
        graphics.pose().translate(x,y);
        graphics.blit(RenderPipelines.GUI_TEXTURED,tooltip.background(),0,0,0,0,128,128,48,48,48,48);
        graphics.pose().scale(128,128);
        var mesh=new PatternMesh();
        PatternRenderer.renderPattern(tooltip.pattern(),new PoseStack(),WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS,
            (PatternRenderer.shouldDoStrokeGradient()?PatternColors.DEFAULT_GRADIENT_COLOR:PatternColors.DEFAULT_PATTERN_COLOR).withDots(true,true),
            0,512,mesh,GuiPatternMesh.controlDown());
        GuiPatternMesh.submit(graphics,mesh);
        graphics.pose().popMatrix();
    }
}
