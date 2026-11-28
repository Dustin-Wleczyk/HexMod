package at.petrak.hexcasting.client.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import static at.petrak.hexcasting.api.HexAPI.modLoc;

public final class HexModelLayers {
    public static final ModelLayerLocation ALTIORA=new ModelLayerLocation(modLoc("altiora"),"main");
    public static final ModelLayerLocation ROBES=new ModelLayerLocation(modLoc("robes"),"main");
    private HexModelLayers() {}
    // Robe geometry is restored with the wearable item family.
}
