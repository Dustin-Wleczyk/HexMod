package at.petrak.hexcasting.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.forge.cap.HexCapabilities
import net.minecraft.world.item.ItemStack

object OpErase : SpellAction {
    override val argc = 0

    override fun execute(
            args: List<Iota>,
            env: CastingEnvironment
    ): SpellAction.Result {
        val (handStack) = env.getHeldItemToOperateOn {
            val hexHolder = it.getCapability(HexCapabilities.Item.STORED_HEX)
            val datumHolder = it.getCapability(HexCapabilities.Item.IOTA)

            (hexHolder?.hasHex() == true) ||
                (datumHolder?.writeIota(null, true) == true)
        } ?: throw MishapBadOffhandItem.of(ItemStack.EMPTY.copy(), "eraseable") // TODO: hack

        val hexHolder = handStack.getCapability(HexCapabilities.Item.STORED_HEX)
        val datumHolder = handStack.getCapability(HexCapabilities.Item.IOTA)

        if ((hexHolder?.hasHex() != true) &&
            (datumHolder?.writeIota(null, true) != true)
        ) {
            throw MishapBadOffhandItem.of(handStack, "eraseable")
        }

        return SpellAction.Result(
            Spell(handStack),
            MediaConstants.DUST_UNIT * handStack.getCount(),
            listOf(),
        )
    }

    private data class Spell(val stack: ItemStack) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            val hexHolder = stack.getCapability(HexCapabilities.Item.STORED_HEX)
            val datumHolder = stack.getCapability(HexCapabilities.Item.IOTA)

            if (hexHolder?.hasHex() == true)
                hexHolder.clearHex()

            if (datumHolder != null && datumHolder.writeIota(null, true))
                datumHolder.writeIota(null, false)
        }
    }
}
