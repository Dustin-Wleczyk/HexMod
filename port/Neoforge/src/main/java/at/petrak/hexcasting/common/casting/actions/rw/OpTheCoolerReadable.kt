package at.petrak.hexcasting.common.casting.actions.rw

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.forge.cap.HexCapabilities

object OpTheCoolerReadable : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val entity = args.getEntity(env.world, 0, argc)
        env.assertEntityInRange(entity)
        val holder = entity.getCapability(HexCapabilities.Entity.IOTA)
        return (holder?.let { it.readIota() ?: it.emptyIota() } != null).asActionResult
    }
}
