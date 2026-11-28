package at.petrak.hexcasting.api.casting.mishaps.circle

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.pigment.FrozenPigment
import net.minecraft.core.component.DataComponents
import at.petrak.hexcasting.api.utils.TreeList
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantments

class MishapNoSpellCircle : Mishap() {
    override fun accentColor(env: CastingEnvironment, errorCtx: Context): FrozenPigment =
        dyeColor(DyeColor.LIGHT_BLUE)

    // FIXME: make me work with any entity and not just players
    private inline fun dropAll(player: Player, stacks: MutableList<ItemStack>, filter: (ItemStack) -> Boolean = { true }) {
        for (index in stacks.indices) {
            val item = stacks[index]
            if (!item.isEmpty && filter(item)) {
                dropRandomly(player, item)
                stacks[index] = ItemStack.EMPTY
            }
        }
    }

    // Native drop() now takes Prediction and always throws forward. Preserve the original
    // random scatter, absent thrower and NeoForge item-toss cancellation explicitly.
    private fun dropRandomly(player: Player, stack: ItemStack) {
        val entity = player.createItemStackToDrop(stack, true, false) ?: return
        val event = net.neoforged.neoforge.event.entity.item.ItemTossEvent(entity, player)
        if (!net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event).isCanceled)
            player.level().addFreshEntity(event.entity)
    }

    override fun execute(env: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>): TreeList<Iota> {
        val caster = env.castingEntity as? ServerPlayer
        if (caster != null) {
            // FIXME: handle null caster case
            dropAll(caster, caster.inventory.nonEquipmentItems)
            // 26.3 stores armor/offhand on the player equipment container, outside Inventory.
            for (slot in listOf(net.minecraft.world.entity.EquipmentSlot.OFFHAND,
                net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.HEAD)) {
                val item = caster.getItemBySlot(slot)
                val boundArmor = slot != net.minecraft.world.entity.EquipmentSlot.OFFHAND &&
                    item.get(DataComponents.ENCHANTMENTS)?.keySet()?.any { it.`is`(Enchantments.BINDING_CURSE) } == true
                if (!item.isEmpty && !boundArmor) {
                    dropRandomly(caster, item)
                    caster.setItemSlot(slot, ItemStack.EMPTY)
                }
            }
        }
        return stack
    }

    override fun errorMessage(env: CastingEnvironment, errorCtx: Context) =
        error("no_spell_circle")
}
