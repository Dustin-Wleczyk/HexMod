package at.petrak.hexcasting.api.casting.eval.vm;

import net.minecraft.nbt.CompoundTag;

/** Opt-in conversion of a pre-component continuation frame payload. */
public interface LegacyContinuationPayload {
    CompoundTag upgradeLegacyPayload(CompoundTag data);
}
