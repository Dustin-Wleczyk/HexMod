package at.petrak.hexcasting.api.advancements;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.predicates.MinMaxBounds;

import java.util.Optional;
import java.util.function.Function;

public record MinMaxLongs(
        Optional<Long> min,
        Optional<Long> max
) implements MinMaxBounds<Long> {
    public static final Codec<MinMaxLongs> CODEC =
            MinMaxBounds.Bounds.createCodec(Codec.LONG).xmap(bounds -> new MinMaxLongs(bounds.min(), bounds.max()), MinMaxLongs::bounds);

    @Override
    public MinMaxBounds.Bounds<Long> bounds() { return new MinMaxBounds.Bounds<>(min, max); }

    public static final MinMaxLongs ANY =
            new MinMaxLongs(Optional.empty(), Optional.empty());

    private static MinMaxLongs create(StringReader reader, Optional<Long> min, Optional<Long> max)
            throws CommandSyntaxException {
        if (min.isPresent() && max.isPresent() && min.get() > max.get()) {
            throw ERROR_SWAPPED.createWithContext(reader);
        } else {
            return new MinMaxLongs(min, max);
        }
    }

    private static Optional<Long> squareOpt(Optional<Long> value) {
        return value.map(v -> v * v);
    }

    public static MinMaxLongs exactly(long value) {
        return new MinMaxLongs(Optional.of(value), Optional.of(value));
    }

    public static MinMaxLongs between(long min, long max) {
        return new MinMaxLongs(Optional.of(min), Optional.of(max));
    }

    public static MinMaxLongs atLeast(long min) {
        return new MinMaxLongs(Optional.of(min), Optional.empty());
    }

    public static MinMaxLongs atMost(long max) {
        return new MinMaxLongs(Optional.empty(), Optional.of(max));
    }

    public boolean matches(long value) {
        return (this.min.isEmpty() || this.min.get() <= value)
                && (this.max.isEmpty() || this.max.get() >= value);
    }

    public static MinMaxLongs fromReader(StringReader reader) throws CommandSyntaxException {
        return fromReader(reader, l -> l);
    }

    public static MinMaxLongs fromReader(StringReader reader, Function<Long, Long> formatter)
            throws CommandSyntaxException {
        int start = reader.getCursor();
        var bounds = MinMaxBounds.Bounds.fromReader(reader, Long::parseLong,
                CommandSyntaxException.BUILT_IN_EXCEPTIONS::readerInvalidLong).map(formatter);
        if (bounds.areSwapped()) reader.setCursor(start);
        return create(reader, bounds.min(), bounds.max());
    }
}

