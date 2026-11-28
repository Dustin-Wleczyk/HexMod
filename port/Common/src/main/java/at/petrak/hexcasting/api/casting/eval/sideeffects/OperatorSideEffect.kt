package at.petrak.hexcasting.api.casting.eval.sideeffects

import at.petrak.hexcasting.api.HexAPI

import at.petrak.hexcasting.api.casting.CastingRegistries

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.pigment.FrozenPigment
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.Util
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack

/**
 * Things that happen after a spell is cast.
 */
sealed class OperatorSideEffect {
    /** Return whether to cancel all further [OperatorSideEffect] */
    abstract fun performEffect(harness: CastingVM)

    data class RequiredEnlightenment(val awardStat: Boolean) : OperatorSideEffect() {
        override fun performEffect(harness: CastingVM) {
            (harness.env.castingEntity as? ServerPlayer)?.sendSystemMessage(net.minecraft.network.chat.Component.translatable("hexcasting.message.cant_great_spell"))
        }
    }

    /** Try to cast a spell  */
    data class AttemptSpell(
        val spell: RenderedSpell,
        val hasCastingSound: Boolean = true,
        val awardStat: Boolean = true
    ) :
        OperatorSideEffect() {
        override fun performEffect(harness: CastingVM) {
            this.spell.cast(harness.env, harness.image)?.let { harness.image = it }
            val caster = harness.env.castingEntity as? ServerPlayer
            if (awardStat && caster != null) {
                val stat = BuiltInRegistries.CUSTOM_STAT.getValue(HexAPI.modLoc("spells_cast"))
                if (stat != null) caster.awardStat(stat)
            }
        }
    }

    data class ConsumeMedia(val amount: Long) : OperatorSideEffect() {
        override fun performEffect(harness: CastingVM) {
            harness.env.extractMedia(this.amount, false)
        }
    }

    data class Particles(val spray: ParticleSpray) : OperatorSideEffect() {
        override fun performEffect(harness: CastingVM) {
            harness.env.produceParticles(this.spray, harness.env.pigment)
//            this.spray.sprayParticles(harness.env.world, harness.env.colorizer)
        }
    }

    data class DoMishap(val mishap: Mishap, val errorCtx: Mishap.Context) : OperatorSideEffect() {
        override fun performEffect(harness: CastingVM) {
            val spray = mishap.particleSpray(harness.env)
            val color = mishap.accentColor(harness.env, errorCtx)
            spray.sprayParticles(harness.env.world, color)
            spray.sprayParticles(
                harness.env.world,
                FrozenPigment(
                    ItemStack(CastingRegistries.active().dyePigments().apply(DyeColor.RED)),
                    Util.NIL_UUID
                )
            )

            harness.image = harness.image.copy(stack = mishap.execute(harness.env, errorCtx, harness.image.stack))
        }
    }
}
