package at.petrak.hexcasting.client.render.be;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.render.*;
import at.petrak.hexcasting.common.blocks.circles.*;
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

/** Original slate face transforms, lighting and pattern settings on native render states. */
public final class BlockEntitySlateRenderer implements BlockEntityRenderer<BlockEntitySlate,BlockEntitySlateRenderer.State> {
    private static final int[][] WALL_OFFSETS={{0,-1,0},{-1,-1,0},{-1,-1,1},{0,-1,1}};
    private static final int[][] FLOOR_OFFSETS={{0,0,0},{1,0,0},{1,0,1},{0,0,1}};
    private static final int[] WALL_ROTATIONS={180,270,0,90};
    private static final Vec3[] WALL_NORMALS={new Vec3(0,0,1),new Vec3(-1,0,0),new Vec3(0,0,-1),new Vec3(1,0,0)};
    public BlockEntitySlateRenderer(BlockEntityRendererProvider.Context context){}
    public static final class State extends BlockEntityRenderState {
        List<PatternMesh.Vertex> glyph=List.of();
        Vec3 normal=Vec3.ZERO;
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(BlockEntitySlate tile,State state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay breaking){
        BlockEntityRenderer.super.extractRenderState(tile,state,partial,camera,breaking);
        var mesh=new PatternMesh();
        if(tile.pattern!=null&&tile.getLevel()!=null){
            var bs=tile.getBlockState();
            int facing=bs.getValue(BlockSlate.FACING).get2DDataValue();
            boolean wall=bs.getValue(BlockSlate.ATTACH_FACE)==net.minecraft.world.level.block.state.properties.AttachFace.WALL;
            boolean ceiling=bs.getValue(BlockSlate.ATTACH_FACE)==net.minecraft.world.level.block.state.properties.AttachFace.CEILING;
            boolean wobbly=bs.getValue(BlockSlate.ENERGIZED)&&!at.petrak.hexcasting.api.mod.HexConfig.client().staticActiveSlates();
            var pose=new PoseStack();
            Vec3 normal=new Vec3(0,0,-1);
            if(wall){
                pose.rotateDegrees(Axis.ZP,180);
                var offset=WALL_OFFSETS[facing];pose.translate(offset[0],offset[1],offset[2]);
                pose.rotateDegrees(Axis.YP,WALL_ROTATIONS[facing]);normal=WALL_NORMALS[facing];
            }else{
                var offset=FLOOR_OFFSETS[facing];pose.translate(offset[0],offset[1],offset[2]);
                pose.rotateDegrees(Axis.YP,facing*-90);
                pose.rotateDegrees(Axis.XP,ceiling?-90:90);
                if(ceiling)pose.translate(0,-1,1);
            }
            var transformed=pose.last().normal().transform(new org.joml.Vector3f((float)normal.x,(float)normal.y,(float)normal.z));
            state.normal=new Vec3(transformed.x,transformed.y,transformed.z);
            pose.translate(0,0,(-1f/16f)-.01f);
            // Original VCDrawHelper.Worldly negates stroke/dot depth offsets. GUI meshes
            // use positive offsets; flip only local depth so inner strokes stay in front.
            pose.scale(1,1,-1);
            PatternRenderer.renderPattern(tile.pattern,pose,
                wobbly?WorldlyPatternRenderHelpers.WORLDLY_SETTINGS_WOBBLY:WorldlyPatternRenderHelpers.WORLDLY_SETTINGS,
                wobbly?PatternColors.SLATE_WOBBLY_PURPLE_COLOR:PatternColors.DEFAULT_PATTERN_COLOR,
                tile.getBlockPos().hashCode(),512,mesh,GuiPatternMesh.controlDown());
            // The original BlockEntityRenderer used its packed light argument, sampled at the
            // block-entity position. Preserve that exact light source in the extraction pipeline.
            state.lightCoords=net.minecraft.util.LightCoordsUtil.getLightCoords(tile.getLevel(),tile.getBlockPos());
        }
        state.glyph=mesh.snapshot();
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        var glyph=state.glyph;var normal=state.normal;int light=state.lightCoords;
        if(glyph.isEmpty())return;
        collector.submitCustomGeometry(pose,RenderTypes.entityTranslucent(HexAPI.modLoc("textures/entity/white.png")),(matrix,buffer)->{
            var point=new org.joml.Vector3f();
            var submittedNormal=matrix.transformNormal((float)normal.x,(float)normal.y,(float)normal.z,new org.joml.Vector3f());
            for(int i=0;i<glyph.size();i+=3)for(int j=0;j<4;j++){
                var v=glyph.get(i+Math.min(j,2));
                matrix.pose().transformPosition(v.x(),v.y(),v.z(),point);
                buffer.addVertex(point.x,point.y,point.z).setColor(v.color()).setUv(0,0)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(submittedNormal.x,submittedNormal.y,submittedNormal.z);
            }
        });
    }
}
