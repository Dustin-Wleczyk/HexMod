package at.petrak.hexcasting.api.casting.eval.vm

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.utils.TreeList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel

/** Preserves an unavailable legacy frame. The original reader executed an empty evaluation in its place. */
class FrameLegacyOpaque(original: CompoundTag) : ContinuationFrame {
    private val originalTag = original.copy()

    fun original() = originalTag.copy()

    override fun equals(other: Any?) = other is FrameLegacyOpaque && originalTag == other.originalTag

    override fun hashCode() = originalTag.hashCode()

    override val type = TYPE
    override fun size() = 1
    override fun breakDownwards(stack: TreeList<Iota>) = false to stack

    override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM) =
        FrameEvaluate(TreeList.empty(), false).evaluate(continuation, level, harness)

    companion object {
        @JvmField
        val TYPE: ContinuationFrame.Type<FrameLegacyOpaque> = object : ContinuationFrame.Type<FrameLegacyOpaque> {
            private val payload = CompoundTag.CODEC.fieldOf("original")
                .xmap(::FrameLegacyOpaque, FrameLegacyOpaque::original)

            override fun codec() = payload

            override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, FrameLegacyOpaque> =
                ByteBufCodecs.fromCodecWithRegistries(payload.codec())
        }
    }
}
