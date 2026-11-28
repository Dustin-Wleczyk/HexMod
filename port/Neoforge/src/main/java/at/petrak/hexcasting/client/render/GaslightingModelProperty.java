package at.petrak.hexcasting.client.render;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Selects the original four quenched texture frames for held and dropped item models. */
public final class GaslightingModelProperty implements RangeSelectItemModelProperty {
    public static final MapCodec<GaslightingModelProperty> CODEC=MapCodec.unit(new GaslightingModelProperty());
    @Override public float get(ItemStack stack,@Nullable ClientLevel level,@Nullable ItemOwner owner,int seed){return Math.abs(GaslightingTracker.getGaslightingAmount()%4);}
    @Override public MapCodec<GaslightingModelProperty> type(){return CODEC;}
}
