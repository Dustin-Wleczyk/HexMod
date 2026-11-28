package at.petrak.hexcasting.common.recipe;

import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.items.storage.ItemFocus;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class SealThingsRecipe extends CustomRecipe {
    public final Sealee sealee;

    public static final RecipeSerializer<SealThingsRecipe> FOCUS_SERIALIZER = serializer(Sealee.FOCUS);
    public static final RecipeSerializer<SealThingsRecipe> SPELLBOOK_SERIALIZER = serializer(Sealee.SPELLBOOK);
    private final CraftingBookCategory bookCategory;
    private static RecipeSerializer<SealThingsRecipe> serializer(Sealee sealee) {
        return new RecipeSerializer<>(CraftingBookCategory.CODEC.optionalFieldOf("category",CraftingBookCategory.MISC)
            .xmap(category -> new SealThingsRecipe(category,sealee),recipe -> recipe.bookCategory),
            CraftingBookCategory.STREAM_CODEC.<SealThingsRecipe>map(category -> new SealThingsRecipe(category,sealee),recipe -> recipe.bookCategory).cast());
    }
    @Override public CraftingBookCategory category(){return bookCategory;}

    public SealThingsRecipe(CraftingBookCategory category, Sealee sealee) {
        this.bookCategory = category;
        this.sealee = sealee;
    }


    @Override
    public boolean matches(CraftingInput container, Level level) {
        boolean foundComb = false;
        boolean foundSealee = false;

        for (int i = 0; i < container.size(); i++) {
            var stack = container.getItem(i);
            if (this.sealee.isCorrectSealee(stack)) {
                if (foundSealee) return false;
                foundSealee = true;
            } else if (stack.is(HexTags.Items.SEAL_MATERIALS)) {
                if (foundComb) return false;
                foundComb = true;
            }
        }

        return foundComb && foundSealee;
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput inv) {
        ItemStack sealee = ItemStack.EMPTY;

        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            if (this.sealee.isCorrectSealee(stack)) {
                sealee = stack.copy();
                break;
            }
        }

        if (!sealee.isEmpty()) {
            this.sealee.seal(sealee);
            sealee.setCount(1);
        }

        return sealee;
    }

    @Override
    public @NotNull RecipeSerializer<? extends SealThingsRecipe> getSerializer() {
        return switch (this.sealee) {
            case FOCUS -> FOCUS_SERIALIZER;
            case SPELLBOOK -> SPELLBOOK_SERIALIZER;
        };
    }

    public static SealThingsRecipe focus(CraftingBookCategory category) {
        return new SealThingsRecipe(category, Sealee.FOCUS);
    }

    public static SealThingsRecipe spellbook(CraftingBookCategory category) {
        return new SealThingsRecipe(category, Sealee.SPELLBOOK);
    }

    public enum Sealee implements StringRepresentable {
        FOCUS,
        SPELLBOOK;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        public boolean isCorrectSealee(ItemStack stack) {
            return switch (this) {
                case FOCUS -> stack.is(HexItems.FOCUS.get())
                    && stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get())
                    && !ItemFocus.isSealed(stack);
                case SPELLBOOK -> stack.is(HexItems.SPELLBOOK.get())
                    && HexItems.SPELLBOOK.get().readIota(stack) != null
                    && !ItemSpellbook.isSealed(stack);
            };
        }

        public void seal(ItemStack stack) {
            switch (this) {
                case FOCUS -> {
                    ItemFocus.seal(stack);
                }
                case SPELLBOOK -> {
                    ItemSpellbook.setSealed(stack, true);
                }
            }
        }
    }
}

