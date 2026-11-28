package at.petrak.hexcasting.common.recipe;
import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
/** Original serializer IDs restored with their reviewed recipe implementations. */
public class HexRecipeStuffRegistry {
    private static final DeferredRegister<RecipeSerializer<?>> REGISTER_SERIALIZER=DeferredRegister.create(Registries.RECIPE_SERIALIZER,HexAPI.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeType<?>> REGISTER_TYPE=DeferredRegister.create(Registries.RECIPE_TYPE,HexAPI.MOD_ID);
    public static final Supplier<net.minecraft.world.item.crafting.RecipeType<BrainsweepRecipe>> BRAINSWEEP_TYPE=REGISTER_TYPE.register("brainsweep",()->new net.minecraft.world.item.crafting.RecipeType<BrainsweepRecipe>(){});
    public static final Supplier<RecipeSerializer<BrainsweepRecipe>> BRAINSWEEP=REGISTER_SERIALIZER.register("brainsweep",()->BrainsweepRecipe.Serializer.INSTANCE);
    public static void register(IEventBus bus){REGISTER_SERIALIZER.register(bus);REGISTER_TYPE.register(bus);}
    public static final Supplier<RecipeSerializer<SealThingsRecipe>> SEAL_FOCUS=REGISTER_SERIALIZER.register("seal_focus",() -> SealThingsRecipe.FOCUS_SERIALIZER);
    public static final Supplier<RecipeSerializer<SealThingsRecipe>> SEAL_SPELLBOOK=REGISTER_SERIALIZER.register("seal_spellbook",() -> SealThingsRecipe.SPELLBOOK_SERIALIZER);
}
