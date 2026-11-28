package at.petrak.hexcasting.common.lib;

import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;

public class HexConfiguredFeatures {
    public static final ResourceKey<Feature> AMETHYST_EDIFIED_TREE = createKey("amethyst_edified_tree");
    public static final ResourceKey<Feature> AVENTURINE_EDIFIED_TREE = createKey("aventurine_edified_tree");
    public static final ResourceKey<Feature> CITRINE_EDIFIED_TREE = createKey("citrine_edified_tree");

    private static ResourceKey<Feature> createKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(HexAPI.MOD_ID, name));
    }
}
