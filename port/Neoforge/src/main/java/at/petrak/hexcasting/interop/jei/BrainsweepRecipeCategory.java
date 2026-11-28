package at.petrak.hexcasting.interop.jei;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.ClientTickCounter;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Original brainsweep inputs/result, rotating example entity and entity-specific hover tooltip. */
public final class BrainsweepRecipeCategory implements IRecipeCategory<BrainsweepRecipe> {
    private final IDrawableStatic background;private final IDrawable icon;
    private net.minecraft.world.level.Level previewLevel;
    private final java.util.Map<at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredient,java.util.List<Entity>> previews=new java.util.HashMap<>();
    public BrainsweepRecipeCategory(IGuiHelper helper){
        background=helper.drawableBuilder(HexAPI.modLoc("textures/gui/brainsweep_recipe.png"),0,0,118,86).setTextureSize(128,128).build();
        icon=new PatternDrawable(HexActions.BRAINSWEEP.value().prototype(),16,16);
    }
    @Override public Component getTitle(){return Component.translatable("hexcasting.action.hexcasting:brainsweep");}
    @Override public int getWidth(){return background.getWidth();}
    @Override public int getHeight(){return background.getHeight();}
    @Override public IDrawable getIcon(){return icon;}
    @Override public void setRecipe(IRecipeLayoutBuilder builder,BrainsweepRecipe recipe,IFocusGroup focuses){
        builder.addSlot(RecipeIngredientRole.INPUT,12,35).addItemStacks(recipe.blockIn().getDisplayedStacks());
        builder.addSlot(RecipeIngredientRole.OUTPUT,87,35).add(recipe.result().getBlock());
    }
    @Override public void draw(BrainsweepRecipe recipe,IRecipeSlotsView slots,GuiGraphicsExtractor graphics,double mouseX,double mouseY){
        background.draw(graphics);
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(previewLevel!=level){previews.clear();previewLevel=level;}
        var examples=previews.computeIfAbsent(recipe.entityIn(),ingredient->ingredient.exampleEntities(level).stream()
            .filter(java.util.Objects::nonNull).map(at.petrak.hexcasting.client.render.ClientPreviewEntityIds::assign).toList());
        if(examples.isEmpty())return;
        long seconds=System.currentTimeMillis()/1000L;
        Entity example=examples.get((int)(seconds%examples.size()));
        var dispatcher=Minecraft.getInstance().getEntityRenderDispatcher();
        var renderState=dispatcher.getRenderer(example).createRenderState(example,ClientTickCounter.partialTicks);
        renderState.lightCoords=0xF000F0;renderState.shadowPieces.clear();renderState.outlineColor=0;
        float size=Math.max(1,Math.max(example.getBbWidth(),example.getBbHeight()));
        var rotation=com.mojang.math.Axis.ZP.rotationDegrees(180).mul(com.mojang.math.Axis.YP.rotationDegrees(ClientTickCounter.getTotal()));
        graphics.enableScissor(3,2,115,84);
        var start=graphics.pose().transformPosition(-50,-56,new org.joml.Vector2f());
        var end=graphics.pose().transformPosition(150,144,new org.joml.Vector2f());
        float poseScale=(float)Math.hypot(graphics.pose().m00(),graphics.pose().m01());
        graphics.entity(renderState,50.0f/size*.8f*poseScale,new Vector3f(-.1f,Math.max(example.getBbHeight(),size)*.5f,0),rotation,new Quaternionf(),Math.round(start.x),Math.round(start.y),Math.round(end.x),Math.round(end.y));
        graphics.disableScissor();
    }
    @Override public void getTooltip(ITooltipBuilder tooltip,BrainsweepRecipe recipe,IRecipeSlotsView slots,double mouseX,double mouseY){
        if(mouseX>=37&&mouseX<=63&&mouseY>=19&&mouseY<=67){
            var mc=Minecraft.getInstance();
            tooltip.addAll(recipe.entityIn().getTooltip(mc.options.advancedItemTooltips));
        }
    }
    @Override public IRecipeType<BrainsweepRecipe> getRecipeType(){return HexJEIPlugin.BRAINSWEEPING;}
}
