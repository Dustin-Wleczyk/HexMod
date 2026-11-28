package at.petrak.hexcasting.api.casting;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.sideeffects.EvalSound;
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import net.minecraft.core.Registry;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** Read-side binding for the registries used by the casting VM and its codecs. */
public record CastingRegistries(
        Supplier<Registry<ActionRegistryEntry>> actions,
        Supplier<Registry<IotaType<?>>> iotas,
        Supplier<Registry<EvalSound>> sounds,
        Supplier<Registry<ImageComponentType<?>>> imageComponents,
        Supplier<Registry<ContinuationFrame.Type<?>>> continuations,
        BiFunction<HexPattern, @Nullable CastingEnvironment, PatternShapeMatch> matcher,
        Function<DyeColor, Item> dyePigments,
        Supplier<Item> defaultPigment,
        Supplier<Item> ancientPigment) {

    public static CastingRegistries active() {
        return HexAPI.instance().castingRegistries();
    }

    public IotaType<?> iota(String name) {
        return iotas.get().getOptional(HexAPI.modLoc(name)).orElseThrow();
    }

    public EvalSound sound(String name) {
        return sounds.get().getOptional(HexAPI.modLoc(name)).orElseThrow();
    }

    @SuppressWarnings("unchecked")
    public <T> ImageComponentType<T> imageComponent(String name) {
        return (ImageComponentType<T>) imageComponents.get().getOptional(HexAPI.modLoc(name)).orElseThrow();
    }

    public PatternShapeMatch match(HexPattern pattern, @Nullable CastingEnvironment environment) {
        return matcher.apply(pattern, environment);
    }
}
