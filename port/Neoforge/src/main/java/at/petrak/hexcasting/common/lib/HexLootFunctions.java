package at.petrak.hexcasting.common.lib;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.loot.AddHexToAncientCypherFunc;
import at.petrak.hexcasting.common.loot.AddPerWorldPatternToScrollFunc;
import at.petrak.hexcasting.common.loot.AmethystReducerFunc;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** Custom loot functions retaining the original Hex Casting data-pack IDs. */
public final class HexLootFunctions {
    private static final DeferredRegister<MapCodec<? extends LootItemFunction>> REGISTER = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, HexAPI.MOD_ID);
    public static final Supplier<MapCodec<? extends LootItemFunction>> AMETHYST_SHARD_REDUCER =
        REGISTER.register("amethyst_shard_reducer", () -> AmethystReducerFunc.CODEC);
    public static final Supplier<MapCodec<? extends LootItemFunction>> HEX_CYPHER =
        REGISTER.register("hex_cypher", () -> AddHexToAncientCypherFunc.CODEC);
    public static final Supplier<MapCodec<? extends LootItemFunction>> PATTERN_SCROLL =
        REGISTER.register("pattern_scroll", () -> AddPerWorldPatternToScrollFunc.CODEC);

    private HexLootFunctions() {}
    public static void register(IEventBus bus) { REGISTER.register(bus); }
}
