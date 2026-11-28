package at.petrak.hexcasting.interop.jei;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.casting.actions.spells.OpEdifySapling;
import at.petrak.hexcasting.common.lib.HexBlocks;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class EdifyRecipeCategory implements IRecipeCategory<OpEdifySapling> {
    private final IDrawableStatic background;private final IDrawable icon;
    public EdifyRecipeCategory(IGuiHelper helper){
        background=helper.drawableBuilder(HexAPI.modLoc("textures/gui/edify_recipe.png"),0,0,79,61).setTextureSize(128,128).build();
        icon=new PatternDrawable(HexActions.EDIFY.value().prototype(),16,16).strokeOrder(false);
    }
    @Override public Component getTitle(){return Component.translatable("hexcasting.action.hexcasting:edify");}
    @Override public int getWidth(){return background.getWidth();}
    @Override public int getHeight(){return background.getHeight();}
    @Override public IDrawable getIcon(){return icon;}
    @Override public void draw(OpEdifySapling recipe,IRecipeSlotsView slots,GuiGraphicsExtractor graphics,double mouseX,double mouseY){background.draw(graphics);}
    @Override public void setRecipe(IRecipeLayoutBuilder builder,OpEdifySapling recipe,IFocusGroup focuses){
        var saplingHolders=java.util.stream.StreamSupport.stream(
            net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.SAPLINGS).spliterator(),false).toList();
        var saplings=Ingredient.of(net.minecraft.core.HolderSet.direct(saplingHolders));
        builder.addSlot(RecipeIngredientRole.INPUT,12,22).add(saplings);
        builder.addSlot(RecipeIngredientRole.OUTPUT,51,10).add(HexBlocks.AMETHYST_EDIFIED_LEAVES.get())
            .add(HexBlocks.AVENTURINE_EDIFIED_LEAVES.get()).add(HexBlocks.CITRINE_EDIFIED_LEAVES.get());
        builder.addSlot(RecipeIngredientRole.OUTPUT,51,35).add(HexBlocks.EDIFIED_LOG.get())
            .add(HexBlocks.EDIFIED_LOG_AMETHYST.get()).add(HexBlocks.EDIFIED_LOG_AVENTURINE.get())
            .add(HexBlocks.EDIFIED_LOG_CITRINE.get());
    }
    @Override public IRecipeType<OpEdifySapling> getRecipeType(){return HexJEIPlugin.EDIFY;}
}
