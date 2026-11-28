package at.petrak.hexcasting.client.model;

import at.petrak.hexcasting.api.HexAPI;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.Items;

/** Original wing model, offset, texture and foil, adapted to extracted avatar state. */
public final class AltioraLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    public static final ContextKey<Boolean> ACTIVE=new ContextKey<>(HexAPI.modLoc("altiora_render"));
    private static final Identifier TEXTURE=HexAPI.modLoc("textures/misc/altiora.png");
    private final ElytraModel wings;
    public AltioraLayer(RenderLayerParent<AvatarRenderState,PlayerModel> parent,EntityModelSet models) {
        super(parent);wings=new ElytraModel(models.bakeLayer(HexModelLayers.ALTIORA));
    }
    @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch) {
        if(!Boolean.TRUE.equals(state.getRenderData(ACTIVE)) || state.chestEquipment.is(Items.ELYTRA))return;
        wings.setupAnim(state);
        pose.pushPose();pose.translate(0,0,0.125);
        collector.submitModel(wings,state,pose,RenderTypes.armorCutoutNoCullGlint(TEXTURE),light,OverlayTexture.NO_OVERLAY,-1,null,state.outlineColor);
        pose.popPose();
    }
}
