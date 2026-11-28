package at.petrak.hexcasting.interop.jei;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.casting.actions.spells.OpMakeBattery;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.interop.utils.PhialRecipeStackBuilder;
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
import net.minecraft.world.item.crafting.Ingredient;

public final class PhialRecipeCategory implements IRecipeCategory<OpMakeBattery> {
    private final IDrawableStatic background;private final IDrawable icon;
    public PhialRecipeCategory(IGuiHelper helper){
        background=helper.drawableBuilder(HexAPI.modLoc("textures/gui/phial_recipe.png"),0,0,113,40).setTextureSize(128,128).build();
        icon=new PatternDrawable(HexActions.CRAFT$BATTERY.value().prototype(),12,12);
    }
    @Override public Component getTitle(){return Component.translatable("hexcasting.action.hexcasting:craft/battery");}
    @Override public int getWidth(){return background.getWidth();}
    @Override public int getHeight(){return background.getHeight();}
    @Override public IDrawable getIcon(){return icon;}
    @Override public void draw(OpMakeBattery recipe,IRecipeSlotsView slots,GuiGraphicsExtractor graphics,double mouseX,double mouseY){background.draw(graphics);}
    @Override public void setRecipe(IRecipeLayoutBuilder builder,OpMakeBattery recipe,IFocusGroup focuses){
        var stacks=PhialRecipeStackBuilder.createStacks();
        var input=builder.addSlot(RecipeIngredientRole.INPUT,12,12).addItemStacks(stacks.getFirst());
        var baseHolders=java.util.stream.StreamSupport.stream(
            net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(HexTags.Items.PHIAL_BASE).spliterator(),false).toList();
        var baseItems=Ingredient.of(net.minecraft.core.HolderSet.direct(baseHolders));
        builder.addSlot(RecipeIngredientRole.INPUT,47,12).add(baseItems);
        var output=builder.addSlot(RecipeIngredientRole.OUTPUT,85,12).addItemStacks(stacks.getSecond());
        builder.createFocusLink(input,output);
    }
    @Override public IRecipeType<OpMakeBattery> getRecipeType(){return HexJEIPlugin.PHIAL;}
}
