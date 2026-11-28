package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.HexAPI;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Native GUI submission for the original pattern triangles, preserving pose, clipping and stroke layers. */
public final class GuiPatternMesh {
    public static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
        .withLocation(HexAPI.modLoc("pipeline/pattern_gui"))
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES).withCull(false).build();
    private GuiPatternMesh(){}
    public static boolean controlDown(){return new KeyEvent(0,0,org.lwjgl.sdl.SDLKeyboard.SDL_GetModState()).hasControlDownWithQuirk();}
    public static void submit(GuiGraphicsExtractor graphics,PatternMesh mesh){
        var vertices=mesh.snapshot();if(vertices.isEmpty())return;
        var order=new ArrayList<Integer>(vertices.size()/3);
        for(int i=0;i<vertices.size();i+=3)order.add(i);
        // Native GUI batching is two-dimensional; original explicit z levels become stable paint layers.
        order.sort(Comparator.comparingDouble(i->vertices.get(i).z()));
        var sorted=new ArrayList<PatternMesh.Vertex>(vertices.size());
        for(int i:order){sorted.add(vertices.get(i));sorted.add(vertices.get(i+1));sorted.add(vertices.get(i+2));}
        var pose=new Matrix3x2f(graphics.pose());
        float minX=Float.POSITIVE_INFINITY,minY=minX,maxX=Float.NEGATIVE_INFINITY,maxY=maxX;
        for(var vertex:vertices){var point=pose.transformPosition(vertex.x(),vertex.y(),new Vector2f());minX=Math.min(minX,point.x);minY=Math.min(minY,point.y);maxX=Math.max(maxX,point.x);maxY=Math.max(maxY,point.y);}
        var scissor=graphics.peekScissorStack();
        var bounds=new ScreenRectangle((int)Math.floor(minX),(int)Math.floor(minY),Math.max(1,(int)Math.ceil(maxX)-(int)Math.floor(minX)),Math.max(1,(int)Math.ceil(maxY)-(int)Math.floor(minY)));
        if(scissor!=null)bounds=bounds.intersection(scissor);
        if(bounds!=null)graphics.submitGuiElementRenderState(new Element(List.copyOf(sorted),pose,scissor,bounds));
    }
    private record Element(List<PatternMesh.Vertex> vertices,Matrix3x2fc pose,ScreenRectangle scissorArea,ScreenRectangle bounds) implements GuiElementRenderState {
        @Override public RenderPipeline pipeline(){return PIPELINE;}
        @Override public TextureSetup textureSetup(){return TextureSetup.noTexture();}
        @Override public void buildVertices(VertexConsumer consumer){
            for(var vertex:vertices)consumer.addVertexWith2DPose(pose,vertex.x(),vertex.y()).setColor(vertex.color());
        }
    }
}
