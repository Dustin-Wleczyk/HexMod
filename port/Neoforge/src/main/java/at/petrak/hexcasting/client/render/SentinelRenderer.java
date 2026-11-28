package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.ClientTickCounter;
import at.petrak.hexcasting.forge.casting.CastingPlayerData;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;

/** Original HexAdditionalRenderers sentinel geometry/animation, extracted before submission. */
@EventBusSubscriber(modid=HexAPI.MOD_ID,value=Dist.CLIENT)
public final class SentinelRenderer {
    public static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
        .withLocation(HexAPI.modLoc("pipeline/sentinel"))
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS,false)).withCull(false).build();
    private static final RenderType TYPE=RenderType.create("hexcasting_sentinel",RenderSetup.builder(PIPELINE).createRenderSetup());
    private static final ContextKey<List<Vertex>> STATE=new ContextKey<>(HexAPI.modLoc("sentinel_geometry"));
    private record Vertex(float x,float y,float z,int color,float nx,float ny,float nz) {}
    private SentinelRenderer() {}

    @SubscribeEvent public static void extract(ExtractLevelRenderStateEvent event) {
        var player=Minecraft.getInstance().player;
        var sentinel=CastingPlayerData.getSentinel(player);
        if(player==null || sentinel==null || !event.getLevel().dimension().equals(sentinel.dimension())) {
            event.getRenderState().setRenderData(STATE,List.of());return;
        }
        var relative=sentinel.position().subtract(event.getCamera().position());
        float time=ClientTickCounter.getTotal()/2;
        float spin=time/30;
        var transform=new Matrix4f().translation((float)relative.x,(float)relative.y,(float)relative.z)
            .translate(0,Mth.sin(time/20)*0.1f,0).rotateY(spin);
        if(sentinel.extendsRange())transform.rotateX(spin/8);
        transform.scale(0.5f);
        var colors=CastingPlayerData.getPigment(player).getColorProvider();
        var vertices=new ArrayList<Vertex>(60);
        java.util.function.BiConsumer<float[],float[]> edge=(left,right) -> {
            int a=colors.getColor(time,new Vec3(left[0],left[1],left[2]));
            int b=colors.getColor(time,new Vec3(right[0],right[1],right[2]));
            var normal=new Vector3f(right[0]-left[0],right[1]-left[1],right[2]-left[2]);
            transform.transformDirection(normal).normalize();
            var l=transform.transformPosition(new Vector3f(left));
            var r=transform.transformPosition(new Vector3f(right));
            vertices.add(new Vertex(l.x,l.y,l.z,a,normal.x,normal.y,normal.z));
            vertices.add(new Vertex(r.x,r.y,r.z,b,-normal.x,-normal.y,-normal.z));
        };
        for(int side=0;side<=1;side++) {
            var ring=side==0?Icos.BOTTOM_RING:Icos.TOP_RING;
            var apex=side==0?Icos.BOTTOM:Icos.TOP;
            for(int i=0;i<5;i++)edge.accept(apex,ring[i]);
            for(int i=0;i<5;i++)edge.accept(ring[i],ring[(i+1)%5]);
        }
        for(int i=0;i<5;i++) {
            var bottom=Icos.BOTTOM_RING[i];
            edge.accept(Icos.TOP_RING[(i+2)%5],bottom);
            edge.accept(bottom,Icos.TOP_RING[(i+3)%5]);
        }
        event.getRenderState().setRenderData(STATE,List.copyOf(vertices));
    }
    @SubscribeEvent public static void submit(SubmitCustomGeometryEvent event) {
        var vertices=event.getLevelRenderState().getRenderData(STATE);
        if(vertices==null || vertices.isEmpty())return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(),TYPE,(pose,buffer) -> {
            for(var v:vertices)buffer.addVertex(pose.pose(),v.x,v.y,v.z).setColor(v.color)
                .setNormal(pose,v.nx,v.ny,v.nz).setLineWidth(5);
        });
    }
    private static class Icos {
        public static final float[] TOP={0,1,0},BOTTOM={0,-1,0};
        public static final float[][] TOP_RING=new float[5][],BOTTOM_RING=new float[5][];
        static {
            float theta=(float)Mth.atan2(0.5,1);
            for(int i=0;i<5;i++) {
                float phi=(float)i/5*Mth.TWO_PI;
                float x=Mth.cos(theta)*Mth.cos(phi),y=Mth.sin(theta),z=Mth.cos(theta)*Mth.sin(phi);
                TOP_RING[i]=new float[]{x,y,z};BOTTOM_RING[i]=new float[]{-x,-y,-z};
            }
        }
    }
}
