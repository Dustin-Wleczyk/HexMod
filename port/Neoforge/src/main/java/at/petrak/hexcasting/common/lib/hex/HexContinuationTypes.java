package at.petrak.hexcasting.common.lib.hex;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import at.petrak.hexcasting.api.casting.eval.vm.FrameEvaluate;
import at.petrak.hexcasting.api.casting.eval.vm.FrameFinishEval;
import at.petrak.hexcasting.api.casting.eval.vm.FrameForEach;
import at.petrak.hexcasting.api.casting.eval.vm.FrameLegacyOpaque;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.minecraft.core.Registry;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import static at.petrak.hexcasting.api.HexAPI.modLoc;

/**
 * Stores the registry for continuation frame types, some utility methods, and all the types Hexcasting itself defines.
 */
public class HexContinuationTypes {
    private static final net.neoforged.neoforge.registries.DeferredRegister<ContinuationFrame.Type<?>> REGISTER =
        net.neoforged.neoforge.registries.DeferredRegister.create(HexRegistries.CONTINUATION_TYPE, "hexcasting");
    public static final Registry<ContinuationFrame.Type<?>> REGISTRY = REGISTER.makeRegistry(builder -> builder.sync(true).defaultKey(modLoc("end")));
    public static void register(net.neoforged.bus.api.IEventBus bus) { REGISTER.register(bus); }

    public static final String
            KEY_TYPE = HexAPI.MOD_ID + ":type",
            KEY_DATA = HexAPI.MOD_ID + ":data";

    public static final Supplier<ContinuationFrame.Type<FrameEvaluate>> EVALUATE = REGISTER.register("evaluate", () -> FrameEvaluate.TYPE);
    public static final Supplier<ContinuationFrame.Type<FrameForEach>> FOREACH = REGISTER.register("foreach", () -> FrameForEach.TYPE);
    public static final Supplier<ContinuationFrame.Type<FrameLegacyOpaque>> LEGACY_OPAQUE =
        REGISTER.register("legacy_opaque", () -> FrameLegacyOpaque.TYPE);
    public static final Supplier<ContinuationFrame.Type<FrameFinishEval>> END = REGISTER.register("end", () -> FrameFinishEval.TYPE);
}
