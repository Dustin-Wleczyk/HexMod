package at.petrak.hexcasting.api.casting.eval.vm

import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.server.level.ServerLevel

/**
 * The optional around-instruction hook installed by a casting extension provider.
 *
 * Return the result to use for this instruction. [Original.execute] evaluates the same instruction
 * against the VM's current image and environment. The callback is synchronous and can be used
 * at most once during this invocation. Nested calls to the VM receive independent callbacks.
 */
fun interface InstructionInterceptor {
    fun intercept(
        vm: CastingVM,
        iota: Iota,
        world: ServerLevel,
        continuation: SpellContinuation,
        original: Original,
    ): CastResult

    fun interface Original {
        fun execute(): CastResult
    }
}
