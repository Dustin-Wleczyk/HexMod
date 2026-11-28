package at.petrak.hexcasting.common.items;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.lib.HexAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Native 26.3 head-equippable scrying lens with the original grid and overlay attributes. */
public final class ItemLens extends Item {
    public static final AttributeModifier GRID_ZOOM = new AttributeModifier(
        HexAPI.modLoc("scrying_lens_zoom"), 0.33, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    public static final AttributeModifier SCRY_SIGHT = new AttributeModifier(
        HexAPI.modLoc("scrying_lens_sight"), 1.0, AttributeModifier.Operation.ADD_VALUE);
    public static final ItemAttributeModifiers MODIFIERS = ItemAttributeModifiers.builder()
        .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.HAND)
        .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.HEAD)
        .add(HexAttributes.SCRY_SIGHT, SCRY_SIGHT, EquipmentSlotGroup.HAND)
        .add(HexAttributes.SCRY_SIGHT, SCRY_SIGHT, EquipmentSlotGroup.HEAD)
        .build();

    public ItemLens(Properties properties) {
        super(properties.stacksTo(1).equippable(EquipmentSlot.HEAD).attributes(MODIFIERS));
    }
}
