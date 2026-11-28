package at.petrak.hexcasting.api.casting.mishaps

import at.petrak.hexcasting.api.HexAPI

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.utils.TreeList
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.DyeColor

class MishapUnenlightened : Mishap() {
    override fun accentColor(env: CastingEnvironment, errorCtx: Context): FrozenPigment =
        dyeColor(DyeColor.RED)

    override fun resolutionType(env: CastingEnvironment) = ResolvedPatternType.INVALID

    override fun execute(env: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>): TreeList<Iota> {
        env.mishapEnvironment.dropHeldItems()
        (env.castingEntity as? ServerPlayer)?.sendSystemMessage(Component.translatable("hexcasting.message.cant_great_spell"))

        // add some non-zero level of juice I guess
        val pos = env.mishapSprayPos()
        env.world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.5f, 0.7f)

        val castingPlayer = env.castingEntity as? ServerPlayer
        if (castingPlayer != null) {
            HexAPI.instance().failedGreatSpell(castingPlayer)
        }
        return stack
    }

    override fun errorMessage(env: CastingEnvironment, errorCtx: Context) = null
}
