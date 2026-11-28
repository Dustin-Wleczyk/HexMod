package at.petrak.hexcasting.api.casting.eval.vm;

import at.petrak.hexcasting.api.casting.CastingRegistries;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.math.HexDir;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

public final class LegacyContinuationNbt {
    private static final String OLD_TYPE = "hexcasting:type";
    private static final String OLD_DATA = "hexcasting:data";

    private LegacyContinuationNbt() {}

    static Codec<SpellContinuation> withOldFrames(Codec<SpellContinuation> nativeCodec) {
        return withLegacy(nativeCodec, data -> nativeCodec.parse(NbtOps.INSTANCE, frames(data)));
    }

    public static Codec<Iota> withOldContinuationIota(Codec<Iota> nativeCodec) {
        return withLegacy(nativeCodec, old -> {
            if (!type(old).equals("hexcasting:continuation")) {
                return DataResult.error(() -> "Expected an original continuation iota");
            }
            var nativeTag = new CompoundTag();
            nativeTag.putString("type", "hexcasting:continuation");
            nativeTag.put("value", frames(compound(old, OLD_DATA)));
            return nativeCodec.parse(NbtOps.INSTANCE, nativeTag);
        });
    }

    private static <T> Codec<T> withLegacy(Codec<T> modern, Function<CompoundTag, DataResult<T>> upgrade) {
        var legacy = CompoundTag.CODEC.comapFlatMap(data -> {
            try {
                return upgrade.apply(data);
            } catch (IllegalArgumentException failure) {
                return DataResult.error(failure::getMessage);
            }
        }, value -> {
            throw new IllegalStateException("Legacy continuations are read-only");
        });
        return Codec.withAlternative(modern, legacy);
    }

    private static ListTag frames(CompoundTag document) {
        var output = new ListTag();
        var registry = CastingRegistries.active().continuations().get();
        for (Tag raw : requireList(document.get("frame"), "continuation frame list")) {
            if (!(raw instanceof CompoundTag frame)) throw invalid("continuation frame");
            String name = type(frame);
            var id = Identifier.tryParse(name);
            if (id == null) throw invalid("frame type " + name);
            var payload = compound(frame, OLD_DATA);
            CompoundTag converted;
            if (!registry.containsKey(id)) {
                converted = new CompoundTag();
                converted.putString("type", "hexcasting:legacy_opaque");
                converted.put("original", frame.copy());
            } else if (registry.getValue(id) instanceof LegacyContinuationPayload reader) {
                converted = reader.upgradeLegacyPayload(payload);
                converted.putString("type", name);
            } else {
                throw invalid("unsupported known frame type " + name);
            }
            output.add(converted);
        }
        return output;
    }

    public static ListTag iotas(Tag data) {
        return iotas(data, 0, new int[]{0});
    }

    private static ListTag iotas(Tag data, int depth, int[] total) {
        if (depth >= IotaType.MAX_SERIALIZATION_DEPTH) throw invalid("nested iota depth");
        var converted = new ListTag();
        for (Tag raw : requireList(data, "iota list")) {
            if (++total[0] >= IotaType.MAX_SERIALIZATION_TOTAL || !(raw instanceof CompoundTag datum)) {
                throw invalid("nested iota payload");
            }
            var name = type(datum);
            var payload = datum.get(OLD_DATA);
            var iota = new CompoundTag();
            iota.putString("type", name);
            switch (name) {
                case "hexcasting:double" -> {
                    if (!(payload instanceof DoubleTag number)) throw invalid("double payload");
                    iota.put("value", number);
                }
                case "hexcasting:list" -> iota.put("list", iotas(payload, depth + 1, total));
                case "hexcasting:pattern" -> {
                    if (!(payload instanceof CompoundTag pattern)) throw invalid("pattern payload");
                    iota.put("value", pattern(pattern));
                }
                default -> throw invalid("unsupported iota type " + name);
            }
            converted.add(iota);
        }
        return converted;
    }

    public static ListTag requireList(Tag data, String name) {
        if (data instanceof ListTag list && list.size() < IotaType.MAX_SERIALIZATION_TOTAL) return list;
        throw invalid(name);
    }

    private static CompoundTag pattern(CompoundTag legacy) {
        if (!(legacy.get("start_dir") instanceof ByteTag direction)) throw invalid("pattern direction");
        int ordinal = direction.byteValue();
        var directions = HexDir.values();
        byte[] angles = legacy.getByteArray("angles").orElseThrow(() -> invalid("pattern angles"));
        if (ordinal < 0 || ordinal >= directions.length) throw invalid("pattern direction");
        var signature = new StringBuilder(angles.length);
        for (byte angle : angles) {
            if (angle < 0 || angle > 5) throw invalid("pattern angle");
            signature.append("wedsaq".charAt(angle));
        }
        var result = new CompoundTag();
        result.putString("orientation", directions[ordinal].name());
        result.putString("signature", signature.toString());
        return result;
    }

    private static CompoundTag compound(CompoundTag tag, String key) {
        return tag.getCompound(key).orElseThrow(() -> invalid(key));
    }

    private static String type(CompoundTag tag) {
        return tag.getString(OLD_TYPE).orElseThrow(() -> invalid(OLD_TYPE));
    }

    private static IllegalArgumentException invalid(String field) {
        return new IllegalArgumentException("Invalid original continuation: " + field);
    }
}
