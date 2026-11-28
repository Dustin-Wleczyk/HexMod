package at.petrak.hexcasting.client.render.be;

import at.petrak.hexcasting.client.render.GaslightingTracker;
import at.petrak.hexcasting.common.blocks.BlockQuenchedAllay;
import at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Native 26.3 render-state port of the original translucent, gaslighting quenched-allay BER. */
public final class BlockEntityQuenchedAllayRenderer implements BlockEntityRenderer<BlockEntityQuenchedAllay,BlockEntityQuenchedAllayRenderer.State> {
    private static final long[] VARIANT_SEEDS = findVariantSeeds();
    public BlockEntityQuenchedAllayRenderer(BlockEntityRendererProvider.Context context){}
    public static final class State extends BlockEntityRenderState { List<BlockStateModelPart> parts=List.of(); }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(BlockEntityQuenchedAllay tile,State state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay breaking){
        BlockEntityRenderer.super.extractRenderState(tile,state,partial,camera,breaking);
        var level=tile.getLevel();if(!(level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel))return;
        var pos=tile.getBlockPos();var blockState=tile.getBlockState();
        var model=Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(blockState);
        var parts=new ArrayList<BlockStateModelPart>();
        int variant=(int)Math.abs((long)GaslightingTracker.getGaslightingAmount()%BlockQuenchedAllay.VARIANTS);
        long seed=VARIANT_SEEDS[variant];
        model.collectParts(clientLevel,pos,blockState,RandomSource.create(seed),parts);
        state.parts=List.copyOf(parts);state.lightCoords=LightCoordsUtil.getLightCoords(level,pos);
    }

    private static long[] findVariantSeeds(){
        var seeds=new long[BlockQuenchedAllay.VARIANTS];
        var found=new boolean[seeds.length];
        int remaining=found.length;
        for(long candidate=0;remaining>0;candidate++){
            int selected=RandomSource.create(candidate).nextInt(seeds.length);
            if(!found[selected]){seeds[selected]=candidate;found[selected]=true;remaining--;}
        }
        return seeds;
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        if(state.parts.isEmpty())return;
        collector.submitBlockModel(pose,RenderTypes.translucentMovingBlock(),state.parts,new int[0],state.lightCoords,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,0);
    }
}
