package at.petrak.hexcasting.interop.modonomicon;

import at.petrak.hexcasting.api.HexAPI;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.page.BookCraftingRecipePage;
import com.klikli_dev.modonomicon.data.BookPageType;
import com.klikli_dev.modonomicon.registry.BookPageTypeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/** Uses the same named recipe pair while respecting the two mutually exclusive pan recipes. */
final class HexConditionalCraftingPage extends BookCraftingRecipePage {
    static final Identifier ID = HexAPI.modLoc("conditional_crafting");
    private static final ResourceKey<Recipe<?>> PAN =
        ResourceKey.create(Registries.RECIPE, HexAPI.modLoc("pride_colorizer_pansexual"));
    private static final ResourceKey<Recipe<?>> PAN_FALLBACK =
        ResourceKey.create(Registries.RECIPE, HexAPI.modLoc("pride_colorizer_pansexual_fallback"));
    private static BookPageType<HexConditionalCraftingPage> type;

    private HexConditionalCraftingPage(JsonDataHolder data) {
        super(data);
    }

    private HexConditionalCraftingPage(NetworkDataHolder data) {
        super(data);
    }

    static void register() {
        type = BookPageTypeRegistry.register(ID, codec(HexConditionalCraftingPage::new),
            streamCodec(HexConditionalCraftingPage::new));
    }

    @Override
    public void build(Level level, BookContentEntry parent, int pageNumber) {
        if (level instanceof ServerLevel serverLevel) {
            recipeKey1 = activePanRecipe(serverLevel, recipeKey1);
            recipeKey2 = activePanRecipe(serverLevel, recipeKey2);
        }
        super.build(level, parent, pageNumber);
    }

    private static ResourceKey<Recipe<?>> activePanRecipe(ServerLevel level, ResourceKey<Recipe<?>> key) {
        if (!PAN.equals(key) && !PAN_FALLBACK.equals(key)) return key;
        var recipes = level.getServer().getRecipeManager();
        return recipes.byKey(PAN).isPresent() ? PAN : PAN_FALLBACK;
    }

    @Override
    public BookPageType<?> type() {
        return type;
    }
}
