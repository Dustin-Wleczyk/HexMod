package at.petrak.hexcasting.forge.lib;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.command.PatternResKeyArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the pattern-aware resource key argument for client command-tree decoding. */
public final class ForgeHexArgumentTypeRegistry {
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPES =
        DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, HexAPI.MOD_ID);

    public static final DeferredHolder<ArgumentTypeInfo<?, ?>, ?> PATTERN = register(
            PatternResKeyArgument.class,
            SingletonArgumentInfo.contextFree(PatternResKeyArgument::id));

    private ForgeHexArgumentTypeRegistry() {}

    public static void register(IEventBus modBus) {
        ARGUMENT_TYPES.register(modBus);
    }

    private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>>
    DeferredHolder<ArgumentTypeInfo<?, ?>, ?> register(Class<A> argumentClass, I info) {
        var holder = ARGUMENT_TYPES.register("pattern", () -> info);
        ArgumentTypeInfos.registerByClass(argumentClass, info);
        return holder;
    }
}
