package at.petrak.hexcasting.interop.jei;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.*;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws an original Hex pattern into JEI's deferred 26.3 GUI pipeline. */
public final class PatternDrawable implements IDrawable {
    private final int width,height;
    private final HexPattern pattern;
    private PatternSettings settings;
    private final PatternSettings.PositionSettings position;
    private final PatternSettings.StrokeSettings stroke;

    public PatternDrawable(HexPattern pattern,int width,int height){
        this.pattern=pattern;this.width=width;this.height=height;
        this.position=new PatternSettings.PositionSettings(width,height,0,0,
                PatternSettings.AxisAlignment.CENTER_FIT,PatternSettings.AxisAlignment.CENTER_FIT,
                Math.max(width,height),0,0);
        this.stroke=PatternSettings.StrokeSettings.fromStroke(.075*Math.min(width,height));
        this.settings=settings(true);
    }
    public PatternDrawable strokeOrder(boolean enabled){this.settings=settings(enabled);return this;}
    private PatternSettings settings(boolean enabled){return new PatternSettings("jei_pattern_"+width+"_"+height+(enabled?"":"_static"),
        position,stroke,enabled?PatternSettings.ZappySettings.READABLE:PatternSettings.ZappySettings.STATIC);}
    @Override public int getWidth(){return width;}
    @Override public int getHeight(){return height;}
    @Override public void draw(GuiGraphicsExtractor graphics,int x,int y){
        var pose=new PoseStack();pose.translate(x,y+1,0);
        var mesh=new PatternMesh();
        PatternRenderer.renderPattern(pattern,pose,settings,
            new PatternColors(0xc80c0a0c,0xff333030).withDotColors(0x80666363,0),0,10,mesh,false);
        GuiPatternMesh.submit(graphics,mesh);
    }
}
