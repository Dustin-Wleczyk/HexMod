package at.petrak.hexcasting.forge.lib;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.forge.loot.ForgeHexAmethystLootMod;
import at.petrak.hexcasting.forge.loot.ForgeHexCypherLootMod;
import at.petrak.hexcasting.forge.loot.ForgeHexLoreLootMod;
import at.petrak.hexcasting.forge.loot.ForgeHexScrollLootMod;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ForgeHexLootMods {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> REGISTER=
        DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,HexAPI.MOD_ID);
    public static final Supplier<MapCodec<ForgeHexAmethystLootMod>> AMETHYST=REGISTER.register("amethyst_cluster",()->ForgeHexAmethystLootMod.CODEC);
    public static final Supplier<MapCodec<ForgeHexCypherLootMod>> INJECT_CYPHERS=REGISTER.register("inject_cyphers",()->ForgeHexCypherLootMod.CODEC);
    public static final Supplier<MapCodec<ForgeHexLoreLootMod>> INJECT_LORE=REGISTER.register("inject_lore",()->ForgeHexLoreLootMod.CODEC);
    public static final Supplier<MapCodec<ForgeHexScrollLootMod>> INJECT_SCROLLS=REGISTER.register("inject_scrolls",()->ForgeHexScrollLootMod.CODEC);
    private ForgeHexLootMods() {}
    public static void register(IEventBus bus){REGISTER.register(bus);}
}
