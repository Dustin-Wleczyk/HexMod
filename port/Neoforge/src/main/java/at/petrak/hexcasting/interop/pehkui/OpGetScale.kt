package at.petrak.hexcasting.interop.pehkui

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import virtuoel.pehkui.api.ScaleTypes

/** Original Pehkui integration action; registered only when a Pehkui-compatible mod is present. */
object OpGetScale : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val target = args.getEntity(env.world, 0, argc)
        env.assertEntityInRange(target)
        return ScaleTypes.BASE.getScaleData(target).scale.toDouble().asActionResult
    }
}
