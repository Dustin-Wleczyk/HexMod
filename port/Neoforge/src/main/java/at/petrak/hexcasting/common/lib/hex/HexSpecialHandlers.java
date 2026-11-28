package at.petrak.hexcasting.common.lib.hex;

import at.petrak.hexcasting.api.casting.castables.SpecialHandler;

import at.petrak.hexcasting.common.casting.actions.math.SpecialHandlerNumberLiteral;
import at.petrak.hexcasting.common.casting.actions.stack.SpecialHandlerMask;
import at.petrak.hexcasting.common.lib.HexRegistries;




import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import static at.petrak.hexcasting.api.HexAPI.modLoc;

import at.petrak.hexcasting.common.casting.actions.eval.SpecialHandlerForEach;

public class HexSpecialHandlers {
    private static final net.neoforged.neoforge.registries.DeferredRegister<SpecialHandler.Factory<?>> REGISTER =
        net.neoforged.neoforge.registries.DeferredRegister.create(HexRegistries.SPECIAL_HANDLER, "hexcasting");
    public static final net.minecraft.core.Registry<SpecialHandler.Factory<?>> REGISTRY = REGISTER.makeRegistry(builder -> builder.sync(true));
    public static void register(net.neoforged.bus.api.IEventBus bus) { REGISTER.register(bus); }
    public static final Supplier<SpecialHandler.Factory<SpecialHandlerNumberLiteral>> NUMBER = REGISTER.register("number",
        SpecialHandlerNumberLiteral.Factory::new);
    public static final Supplier<SpecialHandler.Factory<SpecialHandlerMask>> MASK = REGISTER.register("mask",
        SpecialHandlerMask.Factory::new);
    public static final Supplier<SpecialHandler.Factory<SpecialHandlerForEach>> FOR_EACH = REGISTER.register("for_each", SpecialHandlerForEach.Factory::new);
}
