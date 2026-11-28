package at.petrak.hexcasting.interop.curios;

import at.petrak.hexcasting.client.render.CuriosLensRenderer;
import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Loaded only after the mandatory subscriber confirms Curios is installed.
 * Keep optional types and compiler-generated lambda signatures out of that subscriber. */
public final class CuriosLensClientInterop {
    private CuriosLensClientInterop() {}
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event){
        ICurioRenderer.register(HexItems.SCRYING_LENS.get(),()->new CuriosLensRenderer(
            Minecraft.getInstance().getEntityModels().bakeLayer(CuriosLensRenderer.LAYER)));
    }
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event){
        event.registerLayerDefinition(CuriosLensRenderer.LAYER,CuriosLensRenderer::createLayer);
    }
}
