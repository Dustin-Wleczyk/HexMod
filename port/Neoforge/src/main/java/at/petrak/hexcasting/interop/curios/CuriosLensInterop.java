package at.petrak.hexcasting.interop.curios;

import at.petrak.hexcasting.common.items.ItemLens;
import at.petrak.hexcasting.common.items.magic.ItemCreativeUnlocker;
import at.petrak.hexcasting.common.lib.HexAttributes;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.api.misc.DiscoveryHandlers;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.ArrayList;
import java.util.List;

/** Optional Curios adapter kept out of Hex Casting's mandatory class-loading path. */
public final class CuriosLensInterop {
    private CuriosLensInterop() {}

    public static void register() {
        // Curios slots participate in the same media search order and debug-unlocker
        // discovery as ordinary armor/offhand equipment, as in the original adapter.
        DiscoveryHandlers.addExtraEquipmentDiscoverer(player -> CuriosApi.getCuriosInventory(player)
            .map(handler -> {
                List<ItemStack> result = new ArrayList<>();
                for (var slotHandler : handler.getCurios().values()) {
                    var stacks = slotHandler.getStacks();
                    for (int slot = 0; slot < stacks.getSlots(); slot++) {
                        var stack = stacks.getStackInSlot(slot);
                        if (!stack.isEmpty()) result.add(stack);
                    }
                }
                return result;
            }).orElseGet(List::of));
        DiscoveryHandlers.addDebugItemDiscoverer((player, type) -> CuriosApi.getCuriosInventory(player)
            .map(handler -> {
                for (var slotHandler : handler.getCurios().values()) {
                    var stacks = slotHandler.getStacks();
                    for (int slot = 0; slot < stacks.getSlots(); slot++) {
                        var stack = stacks.getStackInSlot(slot);
                        if (ItemCreativeUnlocker.isDebug(stack, type)) return stack;
                    }
                }
                return ItemStack.EMPTY;
            }).orElse(ItemStack.EMPTY));

        CuriosApi.registerCurio(HexItems.SCRYING_LENS.get(), new ICurioItem() {
            @Override public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
                return CurioAttributeModifiers.builder()
                    .addModifier(HexAttributes.GRID_ZOOM, ItemLens.GRID_ZOOM, "head")
                    .addModifier(HexAttributes.SCRY_SIGHT, ItemLens.SCRY_SIGHT, "head")
                    .build();
            }
        });

        // Preserve the original addon extension point. Curios 17 moved attribute
        // modifiers from the ICurio instance to the item's default modifier component;
        // adapt each registered HexBaubleItem's stack-dependent multimap at that boundary.
        net.minecraft.core.registries.BuiltInRegistries.ITEM.forEach(item -> {
            if (!(item instanceof at.petrak.hexcasting.api.item.HexBaubleItem bauble)) return;
            CuriosApi.registerCurio(item, new ICurioItem() {
                @Override public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
                    var builder = CurioAttributeModifiers.builder();
                    bauble.getHexBaubleAttrs(stack).forEach((attribute, modifier) ->
                        builder.addModifier(attribute, modifier));
                    return builder.build();
                }
            });
        });
    }
}
