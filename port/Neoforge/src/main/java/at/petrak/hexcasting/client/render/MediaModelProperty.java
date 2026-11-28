package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.item.MediaHolderItem;
import at.petrak.hexcasting.api.misc.MediaConstants;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Original phial predicates expressed as target range-select model properties. */
public record MediaModelProperty(boolean capacity) implements RangeSelectItemModelProperty {
    public static final MapCodec<MediaModelProperty> MEDIA=MapCodec.unit(new MediaModelProperty(false));
    public static final MapCodec<MediaModelProperty> MAX_MEDIA=MapCodec.unit(new MediaModelProperty(true));
    @Override public float get(ItemStack stack,@Nullable ClientLevel level,@Nullable ItemOwner owner,int seed) {
        if(!(stack.getItem() instanceof MediaHolderItem item))return 0;
        if(!capacity)return item.getMediaFullness(stack);
        long max=item.getMaxMedia(stack);
        return 1.049658f * (float)Math.log((float)max / MediaConstants.CRYSTAL_UNIT + 9.06152f) - 2.1436f;
    }
    @Override public MapCodec<MediaModelProperty> type() { return capacity?MAX_MEDIA:MEDIA; }
}
