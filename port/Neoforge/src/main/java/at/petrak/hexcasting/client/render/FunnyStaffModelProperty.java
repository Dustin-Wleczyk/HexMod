package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

/** Preserves the original custom-name cherry-staff model predicate for supported staffs. */
public final class FunnyStaffModelProperty implements RangeSelectItemModelProperty {
    public static final MapCodec<FunnyStaffModelProperty> CODEC = MapCodec.unit(new FunnyStaffModelProperty());
    private static final Set<Supplier<ItemStaff>> LEGACY_STAFFS = Set.of(
        HexItems.STAFF_OAK, HexItems.STAFF_BIRCH, HexItems.STAFF_SPRUCE, HexItems.STAFF_JUNGLE,
        HexItems.STAFF_DARK_OAK, HexItems.STAFF_ACACIA, HexItems.STAFF_EDIFIED, HexItems.STAFF_MINDSPLICE);

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        Item item = stack.getItem();
        if (!(item instanceof ItemStaff) || LEGACY_STAFFS.stream().noneMatch(staff -> staff.get() == item)
            || !stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) return 0;

        var name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
        if (name.contains("old")) return 1;
        if (name.contains("cherry")) return 2;
        return 0;
    }

    @Override public MapCodec<FunnyStaffModelProperty> type() { return CODEC; }
}
