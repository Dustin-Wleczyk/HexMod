package at.petrak.hexcasting.common.loot;

import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class HexLootHandler {
    public static final double DEFAULT_SHARD_MODIFICATION=-0.5;
    public static final double DEFAULT_LORE_CHANCE=0.4;
    public static final double DEFAULT_CYPHER_CHANCE=0.4;
    public static final ResourceKey<LootTable> TABLE_INJECT_AMETHYST_CLUSTER=ResourceKey.create(Registries.LOOT_TABLE,HexAPI.modLoc("inject/amethyst_cluster"));
    private HexLootHandler() {}
    public static int getScrollCount(int range,net.minecraft.util.RandomSource random){return Math.max(random.nextIntBetweenInclusive(-range,range),0);}
}
