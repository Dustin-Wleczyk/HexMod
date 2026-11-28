package at.petrak.hexcasting.api.casting.eval.vm

import at.petrak.hexcasting.api.casting.CastingRegistries

import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.ExecutionClientView
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.casting.mishaps.MishapEvalTooMuch
import at.petrak.hexcasting.api.casting.mishaps.MishapInternalException
import at.petrak.hexcasting.api.casting.mishaps.MishapStackSize
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.utils.validateIota
import at.petrak.hexcasting.api.utils.validateIotaList
import net.minecraft.server.level.ServerLevel

/**
 * The virtual machine! This is the glue that determines the next iteration of a [CastingImage], using a
 * [CastingEnvironment] to affect the world.
 */
class CastingVM(var image: CastingImage, env: CastingEnvironment) {
    var env: CastingEnvironment = env
        private set

    init {
        this.env.triggerCreateEvent(image)
    }

    /**
     * Installs [next] as this VM's environment and delivers its create event once with the current image.
     * Replacing an environment does not create or reset the casting image.
     */
    fun replaceEnvironment(next: CastingEnvironment) {
        env = next
        next.triggerCreateEvent(image)
    }

    /**
     * Execute a single iota.
     */
    fun queueExecuteAndWrapIota(iota: Iota, world: ServerLevel): ExecutionClientView = queueExecuteAndWrapIotas(listOf(iota), world)

    /**
     * The main entrypoint to the VM. Given a list of iotas, execute them in sequence, and return whatever the client
     * needs to see.
     *
     * Mutates this
     */
    fun queueExecuteAndWrapIotas(iotas: List<Iota>, world: ServerLevel): ExecutionClientView {
        this.image = image.copy(
            stack = validateIotaList(this.image.stack, world)
        )
        // Initialize the continuation stack to a single top-level eval for all iotas.
        var continuation = SpellContinuation.Done.pushFrame(FrameEvaluate(TreeList.from(iotas), false))
        // Begin aggregating info
        val info = TempControllerInfo(earlyExit = false)
        var lastResolutionType = ResolvedPatternType.UNRESOLVED
        while (continuation is SpellContinuation.NotDone && !info.earlyExit) {
            // Take the top of the continuation stack...
            val next = continuation.frame
            // ...and execute it.
            // TODO there used to be error checking code here; I'm pretty sure any and all mishaps should already
            // get caught and folded into CastResult by evaluate.
            val image2 = next.evaluate(continuation.next, world, this).let { result ->
                // if stack is unable to be serialized, have the result be an error
                if (result.newData != null && IotaType.isTooLargeToSerialize(result.newData.stack)) {
                    result.copy(
                        newData = null,
                        sideEffects = listOf(OperatorSideEffect.DoMishap(MishapStackSize(), Mishap.Context(null, null))),
                        resolutionType = ResolvedPatternType.ERRORED,
                        sound = CastingRegistries.active().sound("mishap"),
                    )
                } else if (result.newData != null && result.newData.opsConsumed > env.maxOpCount()) {
                    result.copy(
                        newData = null,
                        sideEffects = listOf(OperatorSideEffect.DoMishap(MishapEvalTooMuch(), Mishap.Context(null, null))),
                        resolutionType = ResolvedPatternType.ERRORED,
                        sound = CastingRegistries.active().sound("mishap"),
                    )
                } else {
                    result
                }
            }

            // Then write all pertinent data back to the VM for the next iteration.
            if (image2.newData != null) {
                this.image = image2.newData
            }
            this.env.postExecution(image2)

            continuation = image2.continuation
            lastResolutionType = image2.resolutionType
            try {
                performSideEffects(image2.sideEffects)
            } catch (e: Exception) {
                e.printStackTrace()
                performSideEffects(listOf(OperatorSideEffect.DoMishap(MishapInternalException(e), Mishap.Context(null, null))))
            }
            info.earlyExit = info.earlyExit || !lastResolutionType.success
        }

        if (continuation is SpellContinuation.NotDone) {
            lastResolutionType =
                if (lastResolutionType.success) ResolvedPatternType.EVALUATED else ResolvedPatternType.ERRORED
        }

        this.image = this.image.removeTransientComponents()
        var ravenmind = this.image.getComponent(CastingRegistries.active().imageComponent<Iota>("ravenmind"))

        if (ravenmind != null) {
            ravenmind = validateIota(ravenmind, world)
        }

        val isStackClear = image.stack.isEmpty()
                        && image.parenCount == 0
                        && !image.escapeNext
                        && !image.simulateNext
                        && ravenmind == null

        this.env.postCast(image)
        return ExecutionClientView(isStackClear, lastResolutionType, image.stack, ravenmind)
    }

    /**
     * Evaluates a single instruction. The original evaluator translates evaluation exceptions to mishaps.
     * An installed interceptor runs outside that boundary and its own exceptions propagate to the caller.
     */
    @Throws()
    fun executeInner(iota: Iota, world: ServerLevel, continuation: SpellContinuation): CastResult {
        val interceptor = instructionInterceptor ?: return executeOriginal(iota, world, continuation)
        val invokingThread = Thread.currentThread()
        var active = true
        var invoked = false
        try {
            return interceptor.intercept(this, iota, world, continuation) {
                check(Thread.currentThread() === invokingThread && active) {
                    "The original instruction is only available on the invoking thread during interception"
                }
                check(!invoked) { "The original instruction can only be invoked once" }
                invoked = true
                executeOriginal(iota, world, continuation)
            }
        } finally {
            active = false
        }
    }

    private fun executeOriginal(iota: Iota, world: ServerLevel, continuation: SpellContinuation): CastResult {
        try {
            // TODO we can have a special intro/retro sound
            // ALSO TODO need to add reader macro-style things

            // Handle single-iota escaping (ie via Consideration)
            // This is here rather than in Iota since this behavior should not be overriden.
            if (this.image.escapeNext) {
                val newImage: CastingImage
                if (this.image.parenCount > 0) {
                    // if we're inside parentheses, add the iota to the list with escaped set to true
                    newImage = this.image.copy(
                        escapeNext = false
                    ).withNewParenthesized(iota, escaped = true)
                } else {
                    // if we're not in parentheses, just push the iota to the stack
                    val newStack = this.image.stack.appended(iota)
                    newImage = this.image.copy(
                        stack = newStack,
                        escapeNext = false,
                    )
                }
                return CastResult(iota, continuation, newImage, listOf(), ResolvedPatternType.ESCAPED, CastingRegistries.active().sound("operator"))
            }

            val result = if (this.image.parenCount > 0) {
                // Handle parens escaping
                iota.executeInParens(this, world, continuation)
            } else {
                // Handle normal execution behavior
                iota.execute(this, world, continuation)
            }

            // if simulating, push a bool for whether the cast would have succeeded; do not perform any side effects
            if (this.image.simulateNext) {
                val tooBig = result.newData != null && IotaType.isTooLargeToSerialize(result.newData.stack)
                val newStack = this.image.stack.appended(BooleanIota(result.resolutionType.success && !tooBig))
                val newImage = this.image.copy(
                    stack = newStack,
                    simulateNext = false
                )
                return CastResult(iota, continuation, newImage, listOf(), ResolvedPatternType.SIMULATED, CastingRegistries.active().sound("operator"))
            }

            // otherwise, return the original CastResult to perform all the side effects, stack manip, etc
            return result
        } catch (exception: Exception) {
            // This means something very bad has happened
            exception.printStackTrace()
            return CastResult(
                iota,
                continuation,
                null,
                listOf(
                    OperatorSideEffect.DoMishap(
                        MishapInternalException(exception),
                        Mishap.Context(
                            (iota as? PatternIota)?.pattern,
                            null
                        )
                    )
                ),
                ResolvedPatternType.ERRORED,
                CastingRegistries.active().sound("mishap")
            )
        }
    }

    /**
     * Execute the side effects of a pattern, updating our aggregated info.
     */
    fun performSideEffects(sideEffects: List<OperatorSideEffect>) {
        for (haskellProgrammersShakingandCryingRN in sideEffects) {
            haskellProgrammersShakingandCryingRN.performEffect(this)
        }
    }

    data class TempControllerInfo(
        var earlyExit: Boolean,
    )

    companion object {
        @Volatile
        private var instructionInterceptor: InstructionInterceptor? = null

        /**
         * Installs the single process-wide instruction interceptor. The provider owns any worker registry.
         * A second installation is an error, including a repeated installation of the same object.
         */
        @JvmStatic
        @Synchronized
        fun installInstructionInterceptor(interceptor: InstructionInterceptor) {
            check(instructionInterceptor == null) { "A casting instruction interceptor is already installed" }
            instructionInterceptor = interceptor
        }

        @JvmStatic
        fun empty(env: CastingEnvironment): CastingVM {
            return CastingVM(CastingImage(), env)
        }
    }
}
