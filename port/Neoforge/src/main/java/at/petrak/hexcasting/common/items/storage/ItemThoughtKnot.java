package at.petrak.hexcasting.common.items.storage;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/** Original one-write iota storage item, backed by the native 26.3 data component. */
public class ItemThoughtKnot extends Item implements IotaHolderItem {
    public ItemThoughtKnot(Properties properties) { super(properties); }

    @Override public boolean writeable(ItemStack stack) {
        return !stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get());
    }

    @Override public boolean canWrite(ItemStack stack, @Nullable Iota iota) {
        return iota != null && writeable(stack);
    }

    @Override public void writeDatum(ItemStack stack, @Nullable Iota iota) {
        if (iota != null) stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        var lines = new java.util.ArrayList<Component>();
        IotaHolderItem.appendHoverText(this, stack, lines, flag);
        lines.forEach(tooltip);
    }
}
