package at.petrak.hexcasting.common.items;

import net.minecraft.world.item.Item;

/** Hex Casting's native guidebook item used when the optional Patchouli library is unavailable. */
public final class ItemHexGuidebook extends Item {
    public ItemHexGuidebook(Properties properties) {
        super(properties.stacksTo(1));
    }
}
