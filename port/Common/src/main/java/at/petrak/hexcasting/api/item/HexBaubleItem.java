package at.petrak.hexcasting.api.item;

import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

/**
 * Optional addon contract for items that contribute attributes while equipped in a Curios slot.
 * Hex Casting's Curios adapter consumes this contract when Curios is present.
 */
public interface HexBaubleItem {
    Multimap<Holder<Attribute>, AttributeModifier> getHexBaubleAttrs(ItemStack stack);
}
