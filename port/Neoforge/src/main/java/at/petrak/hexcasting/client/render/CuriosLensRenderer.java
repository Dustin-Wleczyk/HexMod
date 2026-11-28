package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.HexAPI;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Native 26.3 adaptation of the original forehead-mounted Curios lens renderer. */
public final class CuriosLensRenderer implements ICurioRenderer {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(HexAPI.modLoc("lens"), "lens");

    private final HumanoidModel<HumanoidRenderState> model;

    public CuriosLensRenderer(ModelPart part) {
        this.model = new HumanoidModel<>(part);
    }

    public static LayerDefinition createLayer() {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 1, 1);
    }

    @Override
    public <S extends LivingEntityRenderState, M extends net.minecraft.client.model.EntityModel<? super S>> void render(
        ItemStack stack, SlotContext slotContext, PoseStack pose, SubmitNodeCollector collector, int light,
        S renderState, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context,
        float limbSwing, float limbSwingAmount) {
        if (!(renderState instanceof HumanoidRenderState humanoid)) return;

        ICurioRenderer.setupHumanoidAnimations(model, renderState);
        pose.pushPose();
        pose.translate(model.head.x / 16.0, model.head.y / 16.0, model.head.z / 16.0);
        pose.rotate(Axis.YP, model.head.yRot);
        pose.rotate(Axis.XP, model.head.xRot);
        pose.translate(0, -0.25, 0);
        pose.rotateDegrees(Axis.ZP, 180.0f);
        pose.scale(0.625f, 0.625f, 0.625f);

        var itemState = new ItemStackRenderState();
        var minecraft = Minecraft.getInstance();
        minecraft.getItemModelResolver().updateForLiving(itemState, stack, ItemDisplayContext.HEAD, slotContext.entity());
        itemState.submit(pose, collector, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
