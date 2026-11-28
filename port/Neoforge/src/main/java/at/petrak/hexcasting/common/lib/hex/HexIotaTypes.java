package at.petrak.hexcasting.common.lib.hex;

import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.common.lib.HexRegistries;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import static at.petrak.hexcasting.api.HexAPI.modLoc;

/** Original serialization registry; executable/entity types follow their systems. */
public class HexIotaTypes {
    private static final DeferredRegister<IotaType<?>> REGISTER = DeferredRegister.create(HexRegistries.IOTA_TYPE, "hexcasting");
    public static final Registry<IotaType<?>> REGISTRY = REGISTER.makeRegistry(builder -> builder.sync(true).defaultKey(modLoc("null")));
    public static final int MAX_SERIALIZATION_DEPTH = 256;
    public static final int MAX_SERIALIZATION_TOTAL = 1024;
    public static final java.util.function.Supplier<IotaType<at.petrak.hexcasting.api.casting.iota.ContinuationIota>> CONTINUATION = REGISTER.register("continuation", () -> at.petrak.hexcasting.api.casting.iota.ContinuationIota.TYPE);

    public static void register(IEventBus bus) { REGISTER.register(bus); }
    public static final Supplier<IotaType<NullIota>> NULL = REGISTER.register("null", () -> NullIota.TYPE);
    public static final Supplier<IotaType<DoubleIota>> DOUBLE = REGISTER.register("double", () -> DoubleIota.TYPE);
    public static final Supplier<IotaType<BooleanIota>> BOOLEAN = REGISTER.register("boolean", () -> BooleanIota.TYPE);
    public static final Supplier<IotaType<PatternIota>> PATTERN = REGISTER.register("pattern", () -> PatternIota.TYPE);
    public static final Supplier<IotaType<EntityIota>> ENTITY = REGISTER.register("entity", () -> EntityIota.TYPE);
    public static final Supplier<IotaType<ListIota>> LIST = REGISTER.register("list", () -> ListIota.TYPE);
    public static final Supplier<IotaType<GarbageIota>> GARBAGE = REGISTER.register("garbage", () -> GarbageIota.TYPE);
    public static final Supplier<IotaType<Vec3Iota>> VEC3 = REGISTER.register("vec3", () -> Vec3Iota.TYPE);
}
