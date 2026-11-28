package at.petrak.hexcasting.common.items;

import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Iron-pickaxe mining tool that refuses to break full-cube blocks, as in the original mod. */
public final class ItemJewelerHammer extends Item {
    public ItemJewelerHammer(Properties properties) { super(properties); }

    public static boolean shouldFailToBreak(Player player, BlockState state, BlockPos pos) {
        ItemStack held = player.getMainHandItem();
        return held.is(HexItems.JEWELER_HAMMER.get())
            && Block.isShapeFullBlock(state.getShape(player.level(), pos));
    }
}
