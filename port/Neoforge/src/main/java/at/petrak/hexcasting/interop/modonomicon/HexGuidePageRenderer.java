package at.petrak.hexcasting.interop.modonomicon;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.client.guidebook.GuidebookRecipeCache;
import at.petrak.hexcasting.client.render.HexPatternLike;
import at.petrak.hexcasting.client.render.HexPatternPoints;
import at.petrak.hexcasting.client.render.RenderLib;
import at.petrak.hexcasting.client.render.VCDrawHelper;
import at.petrak.hexcasting.client.render.GuiPatternMesh;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternMesh;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.RenderedBookTextHolder;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.render.page.BookTextPageRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.phys.Vec2;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class HexGuidePageRenderer extends BookTextPageRenderer {
    private final HexGuidePage hexPage;
    private final Map<HexPattern, StrokePath> strokePaths = new HashMap<>();
    private long strokeStartedAt = -1;
    private BookTextHolder unstyledTitle;
    private BookTextHolder styledTitle;
    private BrainsweepRecipe previewRecipe;
    private List<Entity> previews = List.of();

    HexGuidePageRenderer(HexGuidePage page) {
        super(page);
        this.hexPage = page;
    }

    @Override
    public int getTextY() {
        return switch (hexPage.kind) {
            case FORMATTED_TEXT -> super.getTextY();
            case SPOTLIGHT_CYCLE -> 42;
            case BRAINSWEEP, CRAFTING_MULTI -> 76;
            case PATTERN, MANUAL_PATTERN, MANUAL_PATTERN_NOSIG -> 86;
        };
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (mc.level == null) return;
        var data = hexPage.data;
        long tick = mc.level.getGameTime();
        switch (hexPage.kind) {
            case PATTERN, MANUAL_PATTERN, MANUAL_PATTERN_NOSIG -> renderPatterns(graphics);
            case SPOTLIGHT_CYCLE -> {
                if (!data.items().isEmpty()) {
                    var stack = data.items().get(index(tick, data.items().size())).create();
                    parentScreen.renderItemStack(graphics, 54, 16, mouseX, mouseY, stack);
                }
            }
            case CRAFTING_MULTI -> {
                if (!data.alternatives().isEmpty()) {
                    var id = data.alternatives().get(index(tick / 2, data.alternatives().size()));
                    renderCrafting(graphics, mouseX, mouseY, id, tick);
                }
            }
            case BRAINSWEEP -> data.recipe().ifPresent(id -> renderBrainsweep(graphics, mouseX, mouseY, id, tick));
        }
    }

    private void renderPatterns(GuiGraphicsExtractor graphics) {
        var data = hexPage.data;
        var registry = HexActions.REGISTRY;
        var action = data.action().flatMap(registry::get);
        List<HexPattern> patterns = data.strokes().stream().map(HexGuidePage.Stroke::pattern).toList();
        boolean strokeOrder = data.strokeOrder();
        if (hexPage.kind == HexGuidePage.Kind.PATTERN) {
            if (action.isEmpty()) return;
            // Great spells retain the illustrative prototype without revealing this world's casting sequence.
            strokeOrder &= !action.get().is(HexTags.Actions.PER_WORLD_PATTERN);
            patterns = List.of(action.get().value().prototype());
        }
        if (patterns.isEmpty()) return;
        if (!hexPage.hasTitle() && data.action().isPresent()) {
            var id = data.action().get();
            var bookKey = "hexcasting.action.book." + id;
            var key = !net.minecraft.client.resources.language.I18n.get(bookKey).equals(bookKey) ? bookKey : "hexcasting.action." + id;
            super.renderTitle(graphics, new BookTextHolder(stylePatternTitle(Component.translatable(key))),
                false, BookEntryScreen.PAGE_WIDTH / 2, 0);
        }

        int columns = (int) Math.ceil(Math.sqrt(patterns.size()));
        int rows = (patterns.size() + columns - 1) / columns;
        float scale = (float) Math.min(62.0 / rows, Math.min(112.0 / columns, data.size() * 8));
        for (int i = 0; i < patterns.size(); i++) {
            int row = i / columns;
            int count = Math.min(columns, patterns.size() - row * columns);
            float x = (BookEntryScreen.PAGE_WIDTH - count * scale) / 2 + (i % columns) * scale;
            float y = 11 + row * scale;
            var mesh = new PatternMesh();
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(scale);
            var pattern = patterns.get(i);
            var pose = new PoseStack();
            PatternRenderer.renderPattern(pattern, pose,
                strokeOrder ? WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS : WorldlyPatternRenderHelpers.SCROLL_SETTINGS,
                strokeOrder ? PatternColors.READABLE_GRID_SCROLL_COLORS : PatternColors.DIMMED_COLOR.withDots(false, true),
                0, 512, mesh, strokeOrder && GuiPatternMesh.controlDown());
            if (strokeOrder) drawStrokeMarker(pattern, pose, mesh, scale);
            GuiPatternMesh.submit(graphics, mesh);
            graphics.pose().popMatrix();
        }
        if (!data.input().isEmpty() || !data.output().isEmpty()) {
            renderBookTextHolder(graphics, new BookTextHolder(Component.literal(data.input().getString())
                .append(" → ").append(data.output().getString())), 0, 73, BookEntryScreen.PAGE_WIDTH, 12);
        }
    }

    @Override
    public void renderTitle(GuiGraphicsExtractor graphics, BookTextHolder title, boolean separator, int x, int y) {
        switch (hexPage.kind) {
            case PATTERN, MANUAL_PATTERN, MANUAL_PATTERN_NOSIG -> {
                if (title instanceof RenderedBookTextHolder rendered) {
                    if (unstyledTitle != title) {
                        unstyledTitle = title;
                        styledTitle = new RenderedBookTextHolder(title,
                            rendered.getRenderedText().stream().map(this::stylePatternTitle).toList());
                    }
                    title = styledTitle;
                }
            }
            default -> { }
        }
        super.renderTitle(graphics, title, separator, x, y);
    }

    private net.minecraft.network.chat.MutableComponent stylePatternTitle(Component title) {
        return title.copy().withStyle(style -> style.withBold(true)
            .withColor(hexPage.getBook().theme().palette().defaultTitleColor()));
    }

    private void drawStrokeMarker(HexPattern pattern, PoseStack pose, PatternMesh mesh, float scale) {
        var path = strokePaths.computeIfAbsent(pattern, StrokePath::create);
        if (path.duration() == 0) return;
        long now = Util.getMillis();
        if (strokeStartedAt < 0) strokeStartedAt = now;
        long elapsed = (now - strokeStartedAt) % (path.duration() + 550);
        var point = path.at(Math.min(1f, (float) elapsed / path.duration()));
        var drawer = new VCDrawHelper.Basic(mesh, 0.002f, false, false);
        RenderLib.drawSpot(pose.last().pose(), point, 2.2f / scale, 0xFF382445, drawer);
        RenderLib.drawSpot(pose.last().pose(), point, 1.4f / scale, 0xFFF4BD44, drawer);
    }

    private record StrokePath(List<Vec2> points, float[] distances, int duration) {
        static StrokePath create(HexPattern pattern) {
            var geometry = HexPatternPoints.getStaticPoints(HexPatternLike.of(pattern),
                WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS, 0);
            var points = geometry.zappyPointsScaled;
            var distances = new float[points.size()];
            for (int i = 1; i < points.size(); i++) {
                var previous = points.get(i - 1);
                var point = points.get(i);
                distances[i] = distances[i - 1] + Mth.sqrt(Mth.square(point.x - previous.x)
                    + Mth.square(point.y - previous.y));
            }
            int duration = points.size() < 2 || distances[points.size() - 1] == 0
                ? 0 : Mth.clamp((geometry.dotsScaled.size() - 1) * 230, 800, 2800);
            return new StrokePath(points, distances, duration);
        }

        Vec2 at(float progress) {
            float distance = progress * distances[distances.length - 1];
            for (int i = 1; i < distances.length; i++) {
                if (distance < distances[i]) {
                    var from = points.get(i - 1);
                    var to = points.get(i);
                    float fraction = (distance - distances[i - 1]) / (distances[i] - distances[i - 1]);
                    return new Vec2(Mth.lerp(fraction, from.x, to.x), Mth.lerp(fraction, from.y, to.y));
                }
            }
            return points.getLast();
        }
    }

    private void renderCrafting(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Identifier id, long tick) {
        var recipe = GuidebookRecipeCache.get(id);
        if (recipe == null || recipe.display().isEmpty()) {
            missing(graphics, id);
            return;
        }
        var displays = recipe.display();
        var display = displays.get(index(tick / 2, displays.size()));
        List<SlotDisplay> slots;
        int width;
        if (display instanceof ShapedCraftingRecipeDisplay shaped) {
            slots = shaped.ingredients();
            width = shaped.width();
        } else if (display instanceof ShapelessCraftingRecipeDisplay shapeless) {
            slots = shapeless.ingredients();
            width = 3;
            graphics.text(font, Component.translatable("hexcasting.guidebook.shapeless"), 2, 63, 0xFF332542);
        } else {
            missing(graphics, id);
            return;
        }
        var context = SlotDisplayContext.fromLevel(mc.level);
        for (int i = 0; i < slots.size(); i++) {
            var stack = cycle(slots.get(i).resolveForStacks(context), tick);
            renderSlot(graphics, stack, 3 + 18 * (i % width), 10 + 18 * (i / width), mouseX, mouseY);
        }
        graphics.text(font, Component.literal("→"), 69, 31, 0xFF332542);
        renderSlot(graphics, cycle(display.result().resolveForStacks(context), tick), 91, 28, mouseX, mouseY);
    }

    private void renderBrainsweep(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Identifier id, long tick) {
        if (!(GuidebookRecipeCache.get(id) instanceof BrainsweepRecipe recipe)) {
            missing(graphics, id);
            previewRecipe = null;
            previews = List.of();
            return;
        }
        renderSlot(graphics, cycle(recipe.blockIn().getDisplayedStacks(), tick), 5, 25, mouseX, mouseY);
        renderSlot(graphics, new ItemStack(recipe.result().getBlock()), 97, 25, mouseX, mouseY);
        long media = recipe.mediaCost();
        var cost = media % MediaConstants.SHARD_UNIT == 0
            ? new ItemStack(Items.AMETHYST_SHARD, (int) (media / MediaConstants.SHARD_UNIT))
            : new ItemStack(HexItems.AMETHYST_DUST.get(), (int) (media / MediaConstants.DUST_UNIT));
        renderSlot(graphics, cost, 5, 48, mouseX, mouseY);

        if (previewRecipe != recipe) {
            previewRecipe = recipe;
            previews = List.copyOf(recipe.entityIn().exampleEntities(mc.level));
            previews.forEach(at.petrak.hexcasting.client.render.ClientPreviewEntityIds::assign);
        }
        if (previews.isEmpty()) return;
        var entity = previews.get(index(tick * 2 / 3, previews.size()));
        var state = mc.getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 0);
        state.lightCoords = 0xF000F0;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        float size = Math.max(1, Math.max(entity.getBbWidth(), entity.getBbHeight()));
        // Entity previews take screen-space bounds even when the book's page pose is translated.
        var pose = graphics.pose();
        var start = pose.transformPosition(36, 12, new Vector2f());
        var end = pose.transformPosition(84, 65, new Vector2f());
        float scale = (float) Math.hypot(pose.m00(), pose.m01());
        graphics.enableScissor(36, 12, 84, 65);
        graphics.entity(state, 35 * scale / size, new Vector3f(-0.1F, size * 0.5F, 0),
            Axis.ZP.rotationDegrees(180).mul(Axis.YP.rotationDegrees(tick * 3 % 360)),
            new Quaternionf(), Math.round(start.x), Math.round(start.y), Math.round(end.x), Math.round(end.y));
        graphics.disableScissor();
        if (mouseX >= 36 && mouseX < 84 && mouseY >= 12 && mouseY < 65) {
            graphics.setTooltipForNextFrame(font,
                recipe.entityIn().getTooltip(mc.options.advancedItemTooltips).stream().map(Component::getVisualOrderText).toList(),
                mouseX + parentScreen.getBookLeft() + left, mouseY + parentScreen.getBookTop() + top);
        }
    }

    private void renderSlot(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFFDDD8E2);
        if (!stack.isEmpty()) parentScreen.renderItemStack(graphics, x, y, mouseX, mouseY, stack);
    }

    private void missing(GuiGraphicsExtractor graphics, Identifier id) {
        graphics.text(font, Component.literal(id.toString()), 1, 30, 0xFF7A2935);
    }

    private static int index(long tick, int count) {
        return Math.floorMod(tick / 20, count);
    }

    private static ItemStack cycle(List<ItemStack> stacks, long tick) {
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get(index(tick, stacks.size()));
    }
}
