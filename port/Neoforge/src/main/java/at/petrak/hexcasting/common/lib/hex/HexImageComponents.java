package at.petrak.hexcasting.common.lib.hex;

import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Registry;

import java.util.function.Supplier;

/**
 * Stores the registry for casting image components, and all the component types Hexcasting itself defines.
 */
public class HexImageComponents {
    private static final DeferredRegister<ImageComponentType<?>> REGISTER = DeferredRegister.create(HexRegistries.IMAGE_COMPONENT, "hexcasting");
    // The old platform declared an unregistered default "null" entry.
    // Leave unknown components unresolved rather than fabricate a component.
    public static final Registry<ImageComponentType<?>> REGISTRY = REGISTER.makeRegistry(builder -> builder.sync(true));

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }

    public static final Supplier<ImageComponentType<Iota>> RAVENMIND = REGISTER.register("ravenmind", () ->
            new ImageComponentType<>(IotaType.TYPED_CODEC, IotaType.TYPED_STREAM_CODEC, false));
}
