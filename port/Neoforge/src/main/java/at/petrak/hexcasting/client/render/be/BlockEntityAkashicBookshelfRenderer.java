package at.petrak.hexcasting.client.render.be;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.render.*;
import at.petrak.hexcasting.common.blocks.akashic.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Original bookshelf face transforms, lighting and pattern settings on native render states. */
public final class BlockEntityAkashicBookshelfRenderer implements BlockEntityRenderer<BlockEntityAkashicBookshelf,BlockEntityAkashicBookshelfRenderer.State> {
    private static final int[][] BLOCK_FACINGS={{0,-1,1},{0,-1,0},{-1,-1,0},{-1,-1,1}};
    private static final int[] WALL_ROTATIONS={180,270,0,90};
    private static final Vec3[] NORMALS={new Vec3(0,0,-1),new Vec3(1,0,0),new Vec3(0,0,1),new Vec3(-1,0,0)};
    public BlockEntityAkashicBookshelfRenderer(BlockEntityRendererProvider.Context context){}
    public static final class State extends BlockEntityRenderState {
        List<PatternMesh.Vertex> glyph=List.of();
        Vec3 normal=Vec3.ZERO;
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(BlockEntityAkashicBookshelf tile,State state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay breaking){
        BlockEntityRenderer.super.extractRenderState(tile,state,partial,camera,breaking);
        var mesh=new PatternMesh();
        if(tile.getPattern()!=null&&tile.getLevel()!=null){
            var facing=tile.getBlockState().getValue(BlockAkashicBookshelf.FACING);
            int i=facing.get2DDataValue();
            var pose=new PoseStack();pose.rotateDegrees(Axis.ZP,180);
            var offset=BLOCK_FACINGS[i];pose.translate(offset[0],offset[1],offset[2]);
            pose.rotateDegrees(Axis.YP,WALL_ROTATIONS[i]);pose.translate(0,0,-.02f);
            var normal=pose.last().normal().transform(new org.joml.Vector3f((float)NORMALS[i].x,(float)NORMALS[i].y,(float)NORMALS[i].z));
            state.normal=new Vec3(normal.x,normal.y,normal.z);
            pose.scale(1,1,-1);
            PatternRenderer.renderPattern(tile.getPattern(),pose,WorldlyPatternRenderHelpers.WORLDLY_SETTINGS,PatternColors.DEFAULT_PATTERN_COLOR,
                tile.getBlockPos().hashCode(),512,mesh,GuiPatternMesh.controlDown());
            state.lightCoords=net.minecraft.util.LightCoordsUtil.getLightCoords(tile.getLevel(),tile.getBlockPos().relative(facing));
        }
        state.glyph=mesh.snapshot();
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        var glyph=state.glyph;var normal=state.normal;int light=state.lightCoords;
        if(glyph.isEmpty())return;
        collector.submitCustomGeometry(pose,RenderTypes.entityTranslucent(HexAPI.modLoc("textures/entity/white.png")),(matrix,buffer)->{
            for(int i=0;i<glyph.size();i+=3)for(int j:new int[]{0,1,2,2}){
                var v=glyph.get(i+j);
                buffer.addVertex(matrix.pose(),v.x(),v.y(),v.z()).setColor(v.color()).setUv(0,0)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(matrix,(float)normal.x,(float)normal.y,(float)normal.z);
            }
        });
    }
}
