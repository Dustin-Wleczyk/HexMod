package at.petrak.hexcasting.client.entity;

import at.petrak.hexcasting.common.entities.EntityWallScroll;
import at.petrak.hexcasting.client.render.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import java.util.List;
import static at.petrak.hexcasting.api.HexAPI.modLoc;

/** Original six-face scroll geometry and glyphs, extracted before native submission. */
public final class WallScrollRenderer extends EntityRenderer<EntityWallScroll,WallScrollRenderer.State> {
    private static final Identifier PRISTINE_BG_LARGE = modLoc("textures/entity/scroll_large.png");
    private static final Identifier PRISTINE_BG_MEDIUM = modLoc("textures/entity/scroll_medium.png");
    private static final Identifier PRISTINE_BG_SMOL = modLoc("textures/block/scroll_paper.png");
    private static final Identifier ANCIENT_BG_LARGE = modLoc("textures/entity/scroll_ancient_large.png");
    private static final Identifier ANCIENT_BG_MEDIUM = modLoc("textures/entity/scroll_ancient_medium.png");
    private static final Identifier ANCIENT_BG_SMOL = modLoc("textures/block/ancient_scroll_paper.png");


    public WallScrollRenderer(EntityRendererProvider.Context context){super(context);}
    public static final class State extends EntityRenderState {
        public int blockSize;
        public boolean isAncient;
        public float yaw;
        public List<PatternMesh.Vertex> glyph=List.of();
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(EntityWallScroll entity,State state,float partial){
        super.extractRenderState(entity,state,partial);
        state.blockSize=entity.blockSize;
        state.isAncient=entity.isAncient;
        state.yaw=entity.getDirection().get2DDataValue()*90;
        state.lightCoords=net.minecraft.util.LightCoordsUtil.getLightCoords(entity.level(),entity.getPos());
        var mesh=new PatternMesh();
        if(entity.pattern!=null){
            var pose=new PoseStack();
            pose.translate(-state.blockSize/2f,-state.blockSize/2f,1f/32f-1f/16f-.01f);
            pose.scale(state.blockSize,state.blockSize,-1);
            PatternRenderer.renderPattern(entity.pattern,pose,
                entity.getShowsStrokeOrder()?WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS:WorldlyPatternRenderHelpers.SCROLL_SETTINGS,
                entity.getShowsStrokeOrder()?PatternColors.READABLE_SCROLL_COLORS:PatternColors.DEFAULT_PATTERN_COLOR,
                entity.getPos().hashCode(),state.blockSize*512,mesh,GuiPatternMesh.controlDown());
        }
        state.glyph=mesh.snapshot();
    }
    @Override public void submit(State state,PoseStack ps,SubmitNodeCollector collector,CameraRenderState camera){
        ps.pushPose();
        ps.rotateDegrees(Axis.YP,180f-state.yaw);
        ps.rotateDegrees(Axis.ZP,180f);
        ps.pushPose();
        ps.translate(-state.blockSize/2f,-state.blockSize/2f,1f/32f);
        final int size=state.blockSize,light=state.lightCoords;
        collector.submitCustomGeometry(ps,RenderTypes.entityCutout(getTextureLocation(state)),(last,verts)->{
            var mat=last.pose();
            float dx=size,dy=size,dz=-1f/16f,margin=1f/48f;
            // Front face
            vertex(mat, last, light, verts, 0, 0, dz, 0, 0, 0, 0, -1);
            vertex(mat, last, light, verts, 0, dy, dz, 0, 1, 0, 0, -1);
            vertex(mat, last, light, verts, dx, dy, dz, 1, 1, 0, 0, -1);
            vertex(mat, last, light, verts, dx, 0, dz, 1, 0, 0, 0, -1);
            // Back face
            vertex(mat, last, light, verts, 0, 0, 0, 0, 0, 0, 0, 1);
            vertex(mat, last, light, verts, dx, 0, 0, 1, 0, 0, 0, 1);
            vertex(mat, last, light, verts, dx, dy, 0, 1, 1, 0, 0, 1);
            vertex(mat, last, light, verts, 0, dy, 0, 0, 1, 0, 0, 1);
            // Top face
            vertex(mat, last, light, verts, 0, 0, 0, 0, 0, 0, -1, 0);
            vertex(mat, last, light, verts, 0, 0, dz, 0, margin, 0, -1, 0);
            vertex(mat, last, light, verts, dx, 0, dz, 1, margin, 0, -1, 0);
            vertex(mat, last, light, verts, dx, 0, 0, 1, 0, 0, -1, 0);
            // Left face
            vertex(mat, last, light, verts, 0, 0, 0, 0, 0, -1, 0, 0);
            vertex(mat, last, light, verts, 0, dy, 0, 0, 1, -1, 0, 0);
            vertex(mat, last, light, verts, 0, dy, dz, margin, 1, -1, 0, 0);
            vertex(mat, last, light, verts, 0, 0, dz, margin, 0, -1, 0, 0);
            // Right face
            vertex(mat, last, light, verts, dx, 0, dz, 1 - margin, 0, 1, 0, 0);
            vertex(mat, last, light, verts, dx, dy, dz, 1 - margin, 1, 1, 0, 0);
            vertex(mat, last, light, verts, dx, dy, 0, 1, 1, 1, 0, 0);
            vertex(mat, last, light, verts, dx, 0, 0, 1, 0, 1, 0, 0);
            // Bottom face
            vertex(mat, last, light, verts, 0, dy, dz, 0, 1 - margin, 0, 1, 0);
            vertex(mat, last, light, verts, 0, dy, 0, 0, 1, 0, 1, 0);
            vertex(mat, last, light, verts, dx, dy, 0, 1, 1, 0, 1, 0);
            vertex(mat, last, light, verts, dx, dy, dz, 1, 1 - margin, 0, 1, 0);


        });
        ps.popPose();
        var glyph=state.glyph;
        collector.submitCustomGeometry(ps,RenderTypes.entityTranslucent(modLoc("textures/entity/white.png")),(pose,buffer)->{
            // Native entity buffers use quads. A repeated final vertex preserves each original triangle.
            for(int i=0;i<glyph.size();i+=3){
                for(int j:new int[]{0,1,2,2}){
                    var v=glyph.get(i+j);
                    buffer.addVertex(pose.pose(),v.x(),v.y(),v.z()).setColor(v.color()).setUv(0,0)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,0,-1);
                }
            }
        });
        ps.popPose();
        super.submit(state,ps,collector,camera);
    }
    public Identifier getTextureLocation(State wallScroll) {
        if (wallScroll.isAncient) {
            if (wallScroll.blockSize <= 1) {
                return ANCIENT_BG_SMOL;
            } else if (wallScroll.blockSize == 2) {
                return ANCIENT_BG_MEDIUM;
            } else {
                return ANCIENT_BG_LARGE;
            }
        } else {
            if (wallScroll.blockSize <= 1) {
                return PRISTINE_BG_SMOL;
            } else if (wallScroll.blockSize == 2) {
                return PRISTINE_BG_MEDIUM;
            } else {
                return PRISTINE_BG_LARGE;
            }
        }
    }

    private static void vertex(Matrix4f mat, PoseStack.Pose last, int light, VertexConsumer verts, float x, float y,
                               float z, float u,
                               float v, float nx, float ny, float nz) {
        verts.addVertex(mat, x, y, z)
                .setColor(0xffffffff)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(last, nx, ny, nz);
    }
}
