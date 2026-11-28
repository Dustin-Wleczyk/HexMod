package at.petrak.hexcasting.client;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import at.petrak.hexcasting.common.recipe.HexRecipeStuffRegistry;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import java.util.List;
import java.util.function.Consumer;

/** Retains native recipe sync even when an optional recipe viewer initializes later. No JEI linkage. */
@EventBusSubscriber(modid=HexAPI.MOD_ID,value=Dist.CLIENT)
public final class ClientBrainsweepRecipes {
    private static List<BrainsweepRecipe> recipes=List.of();
    private static Consumer<List<BrainsweepRecipe>> listener;
    private static long revision;
    private ClientBrainsweepRecipes() {}
    public static long revision(){return revision;}
    public static void listen(Consumer<List<BrainsweepRecipe>> updated){
        listener=updated;
        if(updated!=null)updated.accept(recipes);
    }
    @SubscribeEvent public static void received(RecipesReceivedEvent event){
        var type=HexRecipeStuffRegistry.BRAINSWEEP_TYPE.get();
        if(!event.getRecipeTypes().contains(type))return;
        replace(event.getRecipeMap().byType(type).stream().map(RecipeHolder::value).toList());
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){replace(List.of());}
    private static void replace(List<BrainsweepRecipe> next){
        recipes=List.copyOf(next);revision++;
        if(listener!=null)listener.accept(recipes);
    }
}
