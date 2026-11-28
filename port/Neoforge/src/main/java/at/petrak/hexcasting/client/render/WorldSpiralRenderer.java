package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.client.ClientRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import java.util.List;

/** Original player-render-head spirals adapted to target world extraction; no legacy player mixin. */
@EventBusSubscriber(modid=HexAPI.MOD_ID,value=Dist.CLIENT)
public final class WorldSpiralRenderer {
    public static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
        .withLocation(HexAPI.modLoc("pipeline/casting_spirals"))
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES).build();
    private static final RenderType TYPE=RenderType.create("hexcasting_casting_spirals",RenderSetup.builder(PIPELINE).createRenderSetup());
    private static final ContextKey<List<PatternMesh.Vertex>> STATE=new ContextKey<>(HexAPI.modLoc("casting_spiral_geometry"));
    private WorldSpiralRenderer(){}
    @SubscribeEvent public static void extract(ExtractLevelRenderStateEvent event){
        var mc=Minecraft.getInstance();
        var camera=event.getCamera().position();
        float partial=event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var mesh=new PatternMesh();
        for(var player:event.getLevel().players()){
            if(player==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson())continue;
            if(!player.shouldRenderAtSqrDistance(player.distanceToSqr(camera))||!event.getFrustum().isVisible(player.getBoundingBox()))continue;
            var offset=player.getPosition(partial).subtract(camera);
            var pose=new PoseStack();pose.translate(offset.x,offset.y+(player.isCrouching()?-.125*player.getScale():0),offset.z);
            ClientRenderHelper.renderCastingStack(pose,player,partial,mesh);
        }
        event.getRenderState().setRenderData(STATE,mesh.snapshot());
    }
    @SubscribeEvent public static void submit(SubmitCustomGeometryEvent event){
        var vertices=event.getLevelRenderState().getRenderData(STATE);
        if(vertices==null||vertices.isEmpty())return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(),TYPE,(pose,buffer)->{
            for(var vertex:vertices)buffer.addVertex(pose.pose(),vertex.x(),vertex.y(),vertex.z()).setColor(vertex.color());
        });
    }
}
