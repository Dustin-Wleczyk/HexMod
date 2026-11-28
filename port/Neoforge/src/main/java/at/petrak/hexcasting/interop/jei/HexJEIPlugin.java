package at.petrak.hexcasting.interop.jei;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.casting.actions.spells.OpEdifySapling;
import at.petrak.hexcasting.common.casting.actions.spells.OpMakeBattery;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import at.petrak.hexcasting.interop.utils.PhialRecipeStackBuilder;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Optional original recipe displays, loaded only when JEI discovers this plugin. */
@JeiPlugin
public final class HexJEIPlugin implements IModPlugin {
    private IJeiRuntime runtime;
    private List<BrainsweepRecipe> previousBrainsweepRecipes=List.of();
    private static final Identifier UID=HexAPI.modLoc(HexAPI.MOD_ID);
    public static final IRecipeType<BrainsweepRecipe> BRAINSWEEPING=IRecipeType.create(HexAPI.MOD_ID,"brainsweeping",BrainsweepRecipe.class);
    public static final IRecipeType<OpMakeBattery> PHIAL=IRecipeType.create(HexAPI.MOD_ID,"craft_phial",OpMakeBattery.class);
    public static final IRecipeType<OpEdifySapling> EDIFY=IRecipeType.create(HexAPI.MOD_ID,"edify_tree",OpEdifySapling.class);
    @Override public Identifier getPluginUid(){return UID;}
    @Override public void registerItemSubtypes(ISubtypeRegistration registration){
        // Capacities distinguish creative-list phials; recipe lookup still accepts any charge/capacity.
        registration.registerSubtypeInterpreter(HexItems.BATTERY.get(), (stack, context) ->
            context == UidContext.Ingredient ? HexItems.BATTERY.get().getMaxMedia(stack) : null);
    }
    @Override public void registerCategories(IRecipeCategoryRegistration registration){
        var helper=registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new BrainsweepRecipeCategory(helper),new PhialRecipeCategory(helper),new EdifyRecipeCategory(helper));
    }
    @Override public void registerRecipes(IRecipeRegistration registration){
        if(PhialRecipeStackBuilder.shouldAddRecipe())registration.addRecipes(PHIAL,List.of(OpMakeBattery.INSTANCE));
        registration.addRecipes(EDIFY,List.of(OpEdifySapling.INSTANCE));
    }
    @Override public void onRuntimeAvailable(IJeiRuntime runtime){
        this.runtime=runtime;
        at.petrak.hexcasting.client.ClientBrainsweepRecipes.listen(this::updateBrainsweepRecipes);
    }
    @Override public void onRuntimeUnavailable(){at.petrak.hexcasting.client.ClientBrainsweepRecipes.listen(null);this.runtime=null;this.previousBrainsweepRecipes=List.of();}
    private void updateBrainsweepRecipes(List<BrainsweepRecipe> recipes){
        if(runtime==null)return;
        if(!previousBrainsweepRecipes.isEmpty())runtime.getRecipeManager().hideRecipes(BRAINSWEEPING,previousBrainsweepRecipes);
        runtime.getRecipeManager().addRecipes(BRAINSWEEPING,recipes);
        runtime.getRecipeManager().unhideRecipes(BRAINSWEEPING,recipes);
        previousBrainsweepRecipes=recipes;
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration){
        ItemStaff[] staffs=List.of(HexItems.STAFF_OAK.get(),HexItems.STAFF_SPRUCE.get(),HexItems.STAFF_BIRCH.get(),
            HexItems.STAFF_JUNGLE.get(),HexItems.STAFF_ACACIA.get(),HexItems.STAFF_DARK_OAK.get(),HexItems.STAFF_CRIMSON.get(),
            HexItems.STAFF_WARPED.get(),HexItems.STAFF_MANGROVE.get(),HexItems.STAFF_CHERRY.get(),HexItems.STAFF_BAMBOO.get(),
            HexItems.STAFF_EDIFIED.get()).toArray(ItemStaff[]::new);
        for(ItemStaff staff:staffs){
            registration.addCraftingStation(BRAINSWEEPING,staff);
            registration.addCraftingStation(PHIAL,staff);
            registration.addCraftingStation(EDIFY,staff);
        }
    }
}
