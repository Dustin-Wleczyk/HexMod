package at.petrak.hexcasting.client.guidebook;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Map;

/** Server-synchronized recipe data used by the native guidebook pages. */
public final class GuidebookRecipeCache {
    private static volatile Map<Identifier, Recipe<?>> recipes = Map.of();

    private GuidebookRecipeCache() {}

    public static void replace(Map<Identifier, Recipe<?>> updated) {
        recipes = Map.copyOf(updated);
    }

    public static Recipe<?> get(Identifier id) {
        return recipes.get(id);
    }
}
