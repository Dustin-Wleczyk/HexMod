package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.item.IotaHolderItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Target-model adapter for the original iota-storage layer-one colorizer. */
public record IotaTintSource() implements ItemTintSource {
    public static final MapCodec<IotaTintSource> CODEC = MapCodec.unit(new IotaTintSource());
    @Override public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return stack.getItem() instanceof IotaHolderItem holder ? holder.getColor(stack) : 0xffffffff;
    }
    @Override public MapCodec<? extends ItemTintSource> type() { return CODEC; }
}
