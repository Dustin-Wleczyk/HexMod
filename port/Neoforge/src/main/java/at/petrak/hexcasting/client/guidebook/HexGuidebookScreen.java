package at.petrak.hexcasting.client.guidebook;

import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.client.ClientTickCounter;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredient;
import at.petrak.hexcasting.client.render.GuiPatternMesh;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternMesh;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.commands.arguments.item.ItemInput;
import com.mojang.brigadier.StringReader;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.math.Axis;

/** Native two-page viewer using Hex Casting's original book frame and bounded text leaves. */
public final class HexGuidebookScreen extends net.minecraft.client.gui.screens.Screen {
    // Visual page renderers retain their original 192px virtual coordinate system.
    private static final int BOOK_WIDTH = 192;
    private static final int SPREAD_WIDTH = 272;
    private static final int SPREAD_HEIGHT = 180;
    private static final int PAGE_WIDTH = 116;
    // Leave a full line clear of the native frame's lower paper ornament.
    private static final int TEXT_HEIGHT = 150;
    private static final Identifier BOOK_TEXTURE = Identifier.fromNamespaceAndPath("hexcasting", "textures/gui/patchi_book.png");
    private record Leaf(int logicalPage, List<net.minecraft.util.FormattedCharSequence> lines,
                        int textOffset, HexGuidebookPages.PageVisual visual, Component heading) {}
    private HexGuidebookPages.BookContent content;
    private List<Component> activePages;
    private List<Leaf> leaves = List.of();
    private int[] firstLeaf = new int[0];
    private int spread;
    private int renderColumn;
    private int navigationSerial;
    private int[] imageIndices;
    private int[] recipeIndices;
    private int[] patternIndices;
    private final Map<Integer, List<ItemStack>> spotlightStacks = new HashMap<>();
    // ClientLevel does not allocate entity IDs. These previews never enter the world.
    private final Map<BrainsweepeeIngredient, java.util.Optional<Entity>> brainsweepPreviews = new HashMap<>();
    private final ArrayDeque<Integer> backHistory = new ArrayDeque<>();
    private final ArrayDeque<Integer> forwardHistory = new ArrayDeque<>();
    private Button historyBack, historyForward, previousSpread, nextSpread;
    private int advancementFingerprint;
    private int renderMouseX, renderMouseY;
    private String searchValue = "";
    private boolean showingSearchResults;
    private int searchReturnPage;
    private int searchReturnSpread;
    // Keep only a semantic location, never an old screen/entity preview or advancement view.
    private static java.lang.ref.WeakReference<net.minecraft.client.multiplayer.ClientLevel> readingLevel = new java.lang.ref.WeakReference<>(null);
    private static GuidebookLocation.ReadingPoint readingPoint;
    private final GuidebookLocation.ReadingPoint restorePoint;
    private boolean restorePending = true;
    private static final String BOOK_ID="hexcasting:thehexbook";
    private final GuidebookBookmarks bookmarks=new GuidebookBookmarks(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("hexcasting-guidebook-bookmarks.json"));
    private boolean bookmarkRefresh=true;
    private int bookmarkSpread=-1;
    private int currentPage;

    private HexGuidebookScreen(HexGuidebookPages.BookContent content) {
        super(Component.translatable("item.hexcasting.book"));
        this.content = content;
        restorePoint = readingLevel.get() == Minecraft.getInstance().level ? readingPoint : null;
        this.activePages = content.pages();
        resetVisualSelections();
        advancementFingerprint = currentAdvancementFingerprint();
    }
    private void resetVisualSelections() {
        imageIndices = new int[content.pages().size()];
        recipeIndices = new int[content.pages().size()];
        patternIndices = new int[content.pages().size()];
    }
    public static void open() {
        var mc = Minecraft.getInstance();
        mc.gui.setScreen(new HexGuidebookScreen(HexGuidebookPages.load(mc.getResourceManager(), mc.player.connection.getAdvancements())));
    }
    private int bookLeft() { return (width - SPREAD_WIDTH) / 2; }
    private int bookTop() { return Math.max(4, (height - SPREAD_HEIGHT) / 2); }
    private int pageX(int column) { return bookLeft() + (column == 0 ? 15 : 141); }
    private int visualLeft() { return pageX(renderColumn) - 36; }
    private int visualTop() { return bookTop() + 18; }
    private HexGuidebookPages.PageVisual visual(int page) {
        return page >= 0 && page < content.visuals().size() ? content.visuals().get(page) : HexGuidebookPages.PageVisual.NONE;
    }
    private Component heading(int page, HexGuidebookPages.PageVisual visual) {
        if (visual.hasRecipes() || visual.hasPatterns() || visual.hasSpotlight() || visual.hasImage()) return Component.empty();
        if (showingSearchResults && page == activePages.size() - 1) return Component.translatable("hexcasting.guidebook.search_results", searchValue);
        return content.headings().getOrDefault(page, Component.empty());
    }
    private int bodyOffset(HexGuidebookPages.PageVisual visual, Component heading) {
        if (visual.hasImage()) return 122;
        if (visual.hasRecipes()) {
            var primary = primaryRecipeId(visual); var secondary = secondaryRecipeId(visual);
            if (secondary == null) return recipeHeight(GuidebookRecipeCache.get(primary)) + 10;
            return secondRecipeOffset(visual, primary, secondary) + recipeHeight(GuidebookRecipeCache.get(secondary)) + 10;
        }
        if (visual.hasPatterns()) return 88;
        if (visual.hasSpotlight()) return 44;
        return heading.getString().isBlank() ? 0 : font.split(heading, PAGE_WIDTH).size() * 9 + 13;
    }
    private void rebuildLayout() {
        var result = new ArrayList<Leaf>(); firstLeaf = new int[activePages.size()];
        var textStyle = net.minecraft.network.chat.Style.EMPTY.withoutShadow().withColor(0xFF332542);
        for (int page = 0; page < activePages.size(); page++) {
            boolean section = content.sectionStarts().contains(page) || showingSearchResults && page == activePages.size() - 1;
            if (section && result.size() % 2 == 1) result.add(new Leaf(-1, List.of(), 0, HexGuidebookPages.PageVisual.NONE, Component.empty()));
            firstLeaf[page] = result.size();
            var visual = visual(page); var heading = heading(page, visual);
            var lines = font.split(net.minecraft.network.chat.ComponentUtils.mergeStyles(activePages.get(page), textStyle), PAGE_WIDTH);
            int offset;
            int savedPage = currentPage;
            try { currentPage = page; offset = bodyOffset(visual, heading); }
            finally { currentPage = savedPage; }
            int available = visual.linkUrl().isBlank() ? TEXT_HEIGHT : 128;
            var ranges = GuidebookPageLayout.paginate(lines.size(), Math.max(0, (available - offset) / 9), TEXT_HEIGHT / 9);
            for (int i = 0; i < ranges.size(); i++) {
                var range = ranges.get(i);
                result.add(new Leaf(page, List.copyOf(lines.subList(range.from(), range.to())), i == 0 ? offset : 0,
                    i == 0 ? visual : HexGuidebookPages.PageVisual.NONE, i == 0 ? heading : Component.empty()));
            }
        }
        leaves = List.copyOf(result);
        if (firstLeaf.length > 0) spread = firstLeaf[Math.min(currentPage, firstLeaf.length - 1)] & ~1;
        updateHistoryButtons();
    }
    @Override protected void init() {
        var point=restorePending?restorePoint:visibleReadingPoint();
        rebuildLayout();
        int left = bookLeft(), top = bookTop();
        previousSpread = addRenderableWidget(new BookControl(left - 4, top + 174, 18, 10, 272, 10, Component.translatable("hexcasting.guidebook.previous_spread"), b -> pageBack()));
        nextSpread = addRenderableWidget(new BookControl(left + 258, top + 174, 18, 10, 272, 0, Component.translatable("hexcasting.guidebook.next_spread"), b -> pageForward()));
        historyBack = addRenderableWidget(new BookControl(left + 54, top + 197, 18, 10, 308, 0, Component.translatable("hexcasting.guidebook.back"), b -> goBack()));
        historyForward = addRenderableWidget(new BookControl(left + 196, top + 197, 18, 10, 272, 0, Component.translatable("hexcasting.guidebook.forward"), b -> goForward()));
        addRenderableWidget(new BookControl(left + 242, top + 196, 16, 12, -1, 0, Component.translatable("hexcasting.guidebook.close"), b -> onClose()));
        var search = new EditBox(font, left + 88, top + 198, 94, 12, Component.translatable("hexcasting.guidebook.search"));
        search.setBordered(false); search.setTextColor(0xFF332542);
        search.setHint(Component.translatable("hexcasting.guidebook.search_hint"));
        search.setMaxLength(64); search.setValue(searchValue); search.setResponder(this::updateSearch); addRenderableWidget(search);
        restorePending=false;
        if (point!=null&&!showingSearchResults) restoreReadingPoint(point);
        updateHistoryButtons();
        refreshBookmarks();
    }
    private GuidebookLocation.ReadingPoint visibleReadingPoint() {
        int page=showingSearchResults?searchReturnPage:currentPage;
        int visible=showingSearchResults?searchReturnSpread:spread;
        return GuidebookLocation.capture(page,firstLeaf.length>page?visible-firstLeaf[page]:0,content.locations());
    }
    private void restoreReadingPoint(GuidebookLocation.ReadingPoint point) {
        int page=GuidebookLocation.resolve(point,content.locations(),activePages.size());
        int end=page+1<firstLeaf.length?firstLeaf[page+1]:leaves.size();
        int offset=content.locations().containsKey(point.key())
            ? Math.min(point.leafOffset(),Math.max(0,end-firstLeaf[page]-1)):0;
        displaySpread(firstLeaf[page]+offset);
    }
    @Override public void removed() {
        readingPoint=visibleReadingPoint();
        readingLevel=new java.lang.ref.WeakReference<>(Minecraft.getInstance().level);
        super.removed();
    }
    private static final class BookControl extends Button {
        private final int u, v;
        BookControl(int x, int y, int w, int h, int u, int v, Component label, OnPress onPress) {
            super(x, y, w, h, label, onPress, DEFAULT_NARRATION); this.u = u; this.v = v;
        }
        @Override protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            if (u < 0) centeredTextNoShadow(graphics, Minecraft.getInstance().font, Component.literal("×"), getX() + width / 2, getY(), isHoveredOrFocused() ? 0xFF8D6ACC : 0xFF332542);
            else graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, getX(), getY(), u + (isHoveredOrFocused() ? width : 0), v,
                width, height, width, height, 512, 256);
            if (isHovered()) graphics.setTooltipForNextFrame(Minecraft.getInstance().font, getMessage(), mouseX, mouseY);
        }
    }
    private GuidebookBookmarks.Bookmark currentBookmark() {
        if(showingSearchResults||firstLeaf.length==0)return null;
        var entry=content.locations().entrySet().stream().filter(e->e.getValue()<=currentPage).max(Comparator.<Map.Entry<String,Integer>>comparingInt(Map.Entry::getValue).thenComparing(e->e.getKey().startsWith("entry/"))).orElse(null);
        if(entry==null||!entry.getKey().startsWith("entry/")||!content.unlockedEntries().contains(entry.getKey()))return null;
        return new GuidebookBookmarks.Bookmark(entry.getKey(),Math.max(0,(spread-(firstLeaf[entry.getValue()]&~1))/2));
    }
    private void refreshBookmarks() {
        for(var child:List.copyOf(children()))if(child instanceof BookmarkControl control)removeWidget(control);
        int y=bookTop()+12;
        for(var mark:bookmarks.list(BOOK_ID))if(GuidebookBookmarks.available(mark,content.locations(),content.unlockedEntries())){
            addRenderableWidget(new BookmarkControl(bookLeft()+SPREAD_WIDTH,y,mark));y+=12;
        }
        var current=currentBookmark();
        if(current!=null&&bookmarks.list(BOOK_ID).size()<GuidebookBookmarks.LIMIT&&!bookmarks.list(BOOK_ID).contains(current))addRenderableWidget(new BookmarkControl(bookLeft()+SPREAD_WIDTH,y,null));
        bookmarkRefresh=false;bookmarkSpread=spread;
    }
    private final class BookmarkControl extends Button {
        private final GuidebookBookmarks.Bookmark mark;
        BookmarkControl(int x,int y,GuidebookBookmarks.Bookmark mark){
            super(x,y,13,10,mark==null?Component.translatable("hexcasting.guidebook.add_bookmark"):content.headings().getOrDefault(content.locations().get(mark.entry()),Component.empty()).copy().append(Component.translatable("hexcasting.guidebook.remove_bookmark")),b->{},DEFAULT_NARRATION);this.mark=mark;
        }
        @Override public void onPress(net.minecraft.client.input.InputWithModifiers input){
            if(mark==null){var current=currentBookmark();if(current!=null)bookmarks.add(BOOK_ID,current);}
            else if(input.hasShiftDown())bookmarks.remove(BOOK_ID,mark);
            else {
                if(showingSearchResults)updateSearch("");
                int target=GuidebookBookmarks.target(mark,content.locations(),content.unlockedEntries(),firstLeaf,leaves.size());
                if(target>=0){backHistory.push(spread);forwardHistory.clear();displaySpread(target);}
            }
            bookmarkRefresh=true;
        }
        @Override protected void extractContents(GuiGraphicsExtractor graphics,int mouseX,int mouseY,float partial){
            graphics.blit(RenderPipelines.GUI_TEXTURED,BOOK_TEXTURE,getX(),getY(),272+(isHoveredOrFocused()?13:0),mark==null?170:160,13,10,13,10,512,256);
            if(mark!=null){
                var icon=parseItemStacks(content.entryIcons().getOrDefault(mark.entry(),"minecraft:book")).stream().findFirst().orElse(new ItemStack(Items.BOOK));
                graphics.pose().pushMatrix();graphics.pose().scale(.5f,.5f);int x=getX()*2+(isHoveredOrFocused()?6:2),y=getY()*2+2;graphics.item(icon,x,y);graphics.text(font,Integer.toString(mark.spread()+1),x+12,y+10,0xFFFFFFFF);graphics.pose().popMatrix();
            }
            if(isHovered())graphics.setTooltipForNextFrame(font,getMessage(),mouseX,mouseY);
        }
    }
    private void updateHistoryButtons() {
        bookmarkRefresh=true;
        if (historyBack != null) historyBack.active = !backHistory.isEmpty();
        if (historyForward != null) historyForward.active = !forwardHistory.isEmpty();
        if (previousSpread != null) previousSpread.visible = spread > 0;
        if (nextSpread != null) nextSpread.visible = spread + 2 < leaves.size();
    }
    private void navigateToPage(int page) {
        if (firstLeaf.length == 0) return;
        int target = Math.max(0, Math.min(page, firstLeaf.length - 1));
        if (spread == (firstLeaf[target] & ~1)) return;
        backHistory.push(spread); forwardHistory.clear(); setPage(target);
    }
    private void displaySpread(int target) {
        spread = Math.max(0, Math.min(target & ~1, Math.max(0, leaves.size() - 1) & ~1));
        currentPage = leaves.isEmpty() ? 0 : Math.max(0, leaves.get(spread).logicalPage());
        navigationSerial++; updateHistoryButtons();
    }
    private void goBack() { if (!backHistory.isEmpty()) { forwardHistory.push(spread); displaySpread(backHistory.pop()); } }
    private void goForward() { if (!forwardHistory.isEmpty()) { backHistory.push(spread); displaySpread(forwardHistory.pop()); } }
    public boolean setPage(int page) {
        if (firstLeaf.length == 0) return false;
        int target = Math.max(0, Math.min(page, firstLeaf.length - 1));
        boolean changed = spread != (firstLeaf[target] & ~1);
        currentPage = target; spread = firstLeaf[target] & ~1; navigationSerial++; updateHistoryButtons(); return changed;
    }
    protected void pageBack() { displaySpread(spread - 2); }
    protected void pageForward() { displaySpread(spread + 2); }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (super.keyPressed(event)) return true;
        if (event.shortcutKey() == 1073741899) { pageBack(); return true; }
        if (event.shortcutKey() == 1073741902) { pageForward(); return true; }
        return false;
    }
    @Override public void tick() {
        super.tick(); if(bookmarkRefresh||bookmarkSpread!=spread)refreshBookmarks(); int fingerprint = currentAdvancementFingerprint();
        if (fingerprint == advancementFingerprint) return;
        advancementFingerprint = fingerprint;
        int restore = showingSearchResults ? searchReturnPage : currentPage;
        var previous = content;
        content = HexGuidebookPages.load(minecraft.getResourceManager(), minecraft.player.connection.getAdvancements());
        restore = GuidebookLocation.remap(restore, previous.locations(), content.locations(), content.pages().size());
        activePages = content.pages(); resetVisualSelections(); spotlightStacks.clear(); brainsweepPreviews.clear(); backHistory.clear(); forwardHistory.clear();
        showingSearchResults = false; currentPage = Math.min(restore, activePages.size() - 1); rebuildLayout(); bookmarkRefresh=true;
        if (!searchValue.isBlank()) updateSearch(searchValue);
    }
    private static int currentAdvancementFingerprint() {
        var player = Minecraft.getInstance().player;
        return player == null ? 0 : player.connection.getAdvancements().progress().hashCode();
    }
    protected boolean handleClickEvent(ClickEvent event) {
        if (event == null) return false;
        if (event instanceof ClickEvent.ChangePage change) navigateToPage(change.page() - 1);
        else defaultHandleGameClickEvent(event, minecraft, this);
        return true;
    }
    private void updateSearch(String query) {
        searchValue = query;
        if (query.isBlank()) {
            if (showingSearchResults) { activePages = content.pages(); showingSearchResults = false; currentPage = searchReturnPage; backHistory.clear(); forwardHistory.clear(); rebuildLayout(); displaySpread(searchReturnSpread); }
            return;
        }
        if (!showingSearchResults) { searchReturnPage = currentPage; searchReturnSpread = spread; }
        var results = Component.empty();
        var matches = content.searchEntries().stream().filter(e -> e.matches(query.toLowerCase(Locale.ROOT))).toList();
        for (var match : matches) results.append(Component.literal("• ")).append(match.title().copy().withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.UNDERLINE)
            .withStyle(style -> style.withClickEvent(new ClickEvent.ChangePage(match.page()))
                .withHoverEvent(new net.minecraft.network.chat.HoverEvent.ShowText(Component.translatable("hexcasting.guidebook.open_entry"))))).append(Component.literal("\n"));
        if (matches.isEmpty()) results.append(Component.translatable("hexcasting.guidebook.no_search_results"));
        var pages = new ArrayList<>(content.pages()); pages.add(results); activePages = List.copyOf(pages);
        showingSearchResults = true; currentPage = activePages.size() - 1; rebuildLayout(); setPage(currentPage);
    }
    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, bookLeft(), bookTop(), 0, 0, SPREAD_WIDTH, SPREAD_HEIGHT, SPREAD_WIDTH, SPREAD_HEIGHT, 512, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, bookLeft() + 80, bookTop() + 195, 140, 183, 110, 14, 99, 14, 512, 256);
    }
    private void visitText(net.minecraft.client.gui.ActiveTextCollector collector, Leaf leaf, int column) {
        for (int i = 0; i < leaf.lines().size(); i++) collector.accept(pageX(column), bookTop() + 18 + leaf.textOffset() + i * 9, leaf.lines().get(i));
    }
    private void renderLeaf(GuiGraphicsExtractor graphics, int index, int column) {
        if (index >= leaves.size()) return;
        var leaf = leaves.get(index); if (leaf.logicalPage() < 0) return;
        int saved = currentPage; currentPage = leaf.logicalPage(); renderColumn = column;
        graphics.enableScissor(pageX(column) - 7, bookTop() + 16, pageX(column) + PAGE_WIDTH + 7, bookTop() + 174);
        try {
            if (!leaf.heading().getString().isBlank()) {
                var lines = font.split(leaf.heading().copy().withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), PAGE_WIDTH);
                for (int i = 0; i < lines.size(); i++) centeredTextNoShadow(graphics, font, lines.get(i), pageX(column) + PAGE_WIDTH / 2, bookTop() + 18 + i * 9, 0xFF332542);
                graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, pageX(column) + 3, bookTop() + 18 + lines.size() * 9 + 3, 140, 180, 110, 3, 110, 3, 512, 256);
            }
            var visual = leaf.visual();
            if (visual.hasImage()) renderImage(graphics, visual);
            if (visual.hasRecipes()) renderRecipes(graphics, visual);
            if (visual.hasPatterns()) renderPattern(graphics, visual);
            if (visual.hasSpotlight()) renderSpotlight(graphics, visual);
            if (!visual.linkUrl().isBlank()) renderLinkButton(graphics, visual);
            if (visual.filler()) renderPageFiller(graphics);
            visitText(graphics.textRenderer(GuiGraphicsExtractor.HoveredTextEffects.TOOLTIP_AND_CURSOR), leaf, column);
        } finally { graphics.disableScissor(); currentPage = saved; renderColumn = 0; }
        centeredTextNoShadow(graphics, font, Component.literal(Integer.toString(index + 1)), pageX(column) + PAGE_WIDTH / 2, bookTop() + 174, 0xFF7A6B58);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        renderMouseX = mouseX; renderMouseY = mouseY;
        renderLeaf(graphics, spread, 0); renderLeaf(graphics, spread + 1, 1);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return false;
        for (int column = 0; column < 2; column++) {
            int index = spread + column; if (index >= leaves.size()) continue;
            var leaf = leaves.get(index);
            if (leaf.logicalPage() < 0 || event.x() < pageX(column) - 6 || event.x() > pageX(column) + PAGE_WIDTH + 6 || event.y() < bookTop() + 16 || event.y() > bookTop() + 174) continue;
            var finder = new net.minecraft.client.gui.ActiveTextCollector.ClickableStyleFinder(font, (int)event.x(), (int)event.y());
            visitText(finder, leaf, column);
            var style = finder.result();
            if (style != null && handleClickEvent(style.getClickEvent())) return true;
            int saved = currentPage, serial = navigationSerial; currentPage = leaf.logicalPage(); renderColumn = column;
            try { if (clickVisual(event, leaf.visual())) return true; }
            finally { if (serial == navigationSerial) currentPage = saved; renderColumn = 0; }
        }
        return false;
    }

    private boolean clickVisual(MouseButtonEvent event, HexGuidebookPages.PageVisual visual) {
            int left = visualLeft();
            int top = visualTop();
            if (!visual.linkUrl().isBlank() && event.x() >= left + 44 && event.x() <= left + 144
                && event.y() >= top + 132 && event.y() <= top + 148) {
                try {
                    return handleClickEvent(new ClickEvent.OpenUrl(java.net.URI.create(visual.linkUrl())));
                } catch (IllegalArgumentException ignored) {
                    return true;
                }
            }
            if (visual.hasSpotlight() && event.x() >= left + 87 && event.x() <= left + 105
                && event.y() >= top + 14 && event.y() <= top + 33 && visual.linkRecipe()) {
                var stacks = spotlightStacks(currentPage, visual.spotlightItems());
                if (visual.linkRecipe() && !stacks.isEmpty()) {
                    var stack = stacks.get((int) (Minecraft.getInstance().level.getGameTime() / 20) % stacks.size());
                    int recipePage = findRecipePage(stack);
                    if (recipePage >= 0) {
                        navigateToPage(recipePage);
                        return true;
                    }
                }
            }
            if (visual.hasRecipes() && event.x() >= left + 122 && event.x() <= left + 142) {
                var primaryId = primaryRecipeId(visual);
                var secondaryId = secondaryRecipeId(visual);
                int firstOutputY = visualTop() + 6 + 34;
                int secondOutputY = visualTop() + 6 + secondRecipeOffset(visual, primaryId, secondaryId) + 34;
                boolean second = secondaryId != null && Math.abs(event.y() - secondOutputY) <= 10;
                boolean first = primaryId != null && Math.abs(event.y() - firstOutputY) <= 10;
                var recipeId = second ? visual.linkRecipe2() ? secondaryId : null
                    : first && primaryRecipeLinksToSpotlight(visual) ? primaryId : null;
                var output = recipeId == null ? ItemStack.EMPTY : recipeOutput(recipeId);
                int spotlightPage = output.isEmpty() ? -1 : findSpotlightPage(output);
                if (spotlightPage >= 0) {
                    navigateToPage(spotlightPage);
                    return true;
                }
            }
            if (visual.images().size() > 1 && event.y() >= top + 103 && event.y() <= top + 116
                && ((event.x() >= left + 82 && event.x() <= left + 92)
                    || (event.x() >= left + 100 && event.x() <= left + 111))) {
                int direction = event.x() < left + 96 ? -1 : 1;
                int next = imageIndices[currentPage] + direction;
                if (next >= 0 && next < visual.images().size()) imageIndices[currentPage] = next;
                return true;
            }
            if (visual.cycleRecipes() && event.y() >= top + 74 && event.y() <= top + 91
                && event.x() >= left + 34 && event.x() <= left + 154) {
                recipeIndices[currentPage] = Math.floorMod(recipeIndices[currentPage] + (event.x() < left + 94 ? -1 : 1), visual.recipes().size());
                return true;
            }
            if (visual.patterns().size() > 1 && event.y() >= top + 72 && event.y() <= top + 92
                && event.x() >= left + 34 && event.x() <= left + 154) {
                patternIndices[currentPage] = Math.floorMod(patternIndices[currentPage] + (event.x() < left + 94 ? -1 : 1), visual.patterns().size());
                return true;
            }
        return false;
    }

    private void renderImage(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual) {
        int left = visualLeft();
        int top = visualTop();
        int index = Math.floorMod(imageIndices[currentPage], visual.images().size());
        var texture = visual.images().get(index);
        // Patchouli draws the 200px source square at half scale, so preserve the
        // full source region instead of sampling only its upper-left 100px.
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + 46, top + 16, 0, 0, 100, 100, 200, 200, 256, 256);
        if (visual.imageBorder()) {
            var bookTexture = Identifier.fromNamespaceAndPath("hexcasting", "textures/gui/patchi_book.png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, bookTexture, left + 43, top + 13,
                405, 149, 106, 106, 106, 106, 512, 256);
        }
        if (!visual.imageTitle().isBlank()) {
            visualTitle(graphics, Component.translatable(visual.imageTitle()), left + BOOK_WIDTH / 2, top + 1);
        }
        if (visual.images().size() > 1) {
            graphics.fill(left + 82, top + 104, left + 110, top + 117, 0x99000000);
            centeredTextNoShadow(graphics, this.font, Component.literal("‹"), left + 86, top + 105,
                index > 0 ? 0xFFFFFFFF : 0xFF888888);
            centeredTextNoShadow(graphics, this.font, Component.literal((index + 1) + "/" + visual.images().size()),
                left + 96, top + 105, 0xFFFFFFFF);
            centeredTextNoShadow(graphics, this.font, Component.literal("›"), left + 106, top + 105,
                index < visual.images().size() - 1 ? 0xFFFFFFFF : 0xFF888888);
            if (renderMouseY >= top + 103 && renderMouseY <= top + 116) {
                if (renderMouseX >= left + 82 && renderMouseX <= left + 92) {
                    graphics.setTooltipForNextFrame(this.font, Component.translatable("hexcasting.guidebook.previous_image"), renderMouseX, renderMouseY);
                } else if (renderMouseX >= left + 100 && renderMouseX <= left + 111) {
                    graphics.setTooltipForNextFrame(this.font, Component.translatable("hexcasting.guidebook.next_image"), renderMouseX, renderMouseY);
                }
            }
        }
    }

    private void renderRecipes(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null) return;
        int left = visualLeft();
        int top = visualTop() + 6;
        int recipeIndex = selectedRecipeIndex(visual);
        var primaryId = primaryRecipeId(visual);
        var secondaryId = secondaryRecipeId(visual);
        if (primaryId != null) {
            var recipeId = primaryId;
            renderRecipeTitle(graphics, visual, recipeId, left + BOOK_WIDTH / 2, top);
            renderRecipe(graphics, recipeId, left + 36, top, 1.0F);
            if (visual.cycleRecipes()) {
                centeredTextNoShadow(graphics, this.font, Component.literal("‹  " + (recipeIndex + 1) + "/" + visual.recipes().size() + "  ›"),
                    left + BOOK_WIDTH / 2, top + 70, 0xFF332542);
            }
        }
        if (secondaryId != null) {
            int secondOffset = secondRecipeOffset(visual, primaryId, secondaryId);
            var recipeId = secondaryId;
            if (visual.recipeTitle().isBlank()) {
                var firstTitle = recipeOutput(primaryId).getHoverName();
                var secondTitle = recipeOutput(recipeId).getHoverName();
                if (!firstTitle.equals(secondTitle)) renderRecipeTitle(graphics, visual, recipeId, left + BOOK_WIDTH / 2, top + secondOffset);
            }
            renderRecipe(graphics, recipeId, left + 36, top + secondOffset, 1.0F);
        }
    }

    private Identifier primaryRecipeId(HexGuidebookPages.PageVisual visual) {
        if (visual.recipes().isEmpty()) return visual.secondRecipes().stream().findFirst().orElse(null);
        var first = visual.recipes().get(visual.cycleRecipes() ? selectedRecipeIndex(visual) : 0);
        return GuidebookRecipeCache.get(first) == null
            ? visual.secondRecipes().stream().findFirst().orElse(first) : first;
    }

    private Identifier secondaryRecipeId(HexGuidebookPages.PageVisual visual) {
        if (visual.secondRecipes().isEmpty()) return null;
        if (visual.recipes().isEmpty()) return null;
        var first = visual.recipes().get(visual.cycleRecipes() ? selectedRecipeIndex(visual) : 0);
        return GuidebookRecipeCache.get(first) == null ? null : visual.secondRecipes().getFirst();
    }

    private boolean primaryRecipeLinksToSpotlight(HexGuidebookPages.PageVisual visual) {
        if (visual.recipes().isEmpty()) return visual.linkRecipe2();
        var first = visual.recipes().get(visual.cycleRecipes() ? selectedRecipeIndex(visual) : 0);
        return GuidebookRecipeCache.get(first) == null ? visual.linkRecipe2() : visual.linkRecipe();
    }

    private int secondRecipeOffset(HexGuidebookPages.PageVisual visual, Identifier primary, Identifier secondary) {
        if (primary == null || secondary == null) return 0;
        boolean secondTitleIsEmpty = !visual.recipeTitle().isBlank()
            || recipeOutput(primary).getHoverName().equals(recipeOutput(secondary).getHoverName());
        return recipeHeight(GuidebookRecipeCache.get(primary)) - (secondTitleIsEmpty ? 10 : 0);
    }

    private int selectedRecipeIndex(HexGuidebookPages.PageVisual visual) {
        if (!visual.cycleRecipes() || visual.recipes().isEmpty()) return 0;
        long tick = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        return Math.floorMod(recipeIndices[currentPage] + (int)(tick / 20), visual.recipes().size());
    }

    private static void centeredTextNoShadow(GuiGraphicsExtractor graphics, net.minecraft.client.gui.Font font,
                                             Component text, int x, int y, int color) {
        centeredTextNoShadow(graphics, font, text.getVisualOrderText(), x, y, color);
    }
    private static void centeredTextNoShadow(GuiGraphicsExtractor graphics, net.minecraft.client.gui.Font font,
                                             net.minecraft.util.FormattedCharSequence text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, false);
    }
    private static void centeredTextNoShadow(GuiGraphicsExtractor graphics, net.minecraft.client.gui.Font font,
                                             String text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, false);
    }

    private void visualTitle(GuiGraphicsExtractor graphics, Component title, int centerX, int y) {
        float scale = Math.min(1.0F, PAGE_WIDTH / (float)Math.max(1, font.width(title)));
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, y);
        graphics.pose().scale(scale, scale);
        centeredTextNoShadow(graphics, font, title, 0, 0, 0xFF332542);
        graphics.pose().popMatrix();
    }

    private void renderRecipeTitle(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual,
                                   Identifier recipeId, int centerX, int recipeY) {
        Component title = visual.recipeTitle().isBlank() ? recipeOutput(recipeId).getHoverName()
            : Component.translatable(visual.recipeTitle());
        visualTitle(graphics, title, centerX, recipeY - 7);
    }

    private static int recipeHeight(net.minecraft.world.item.crafting.Recipe<?> recipe) {
        if (recipe == null) return 78;
        if (recipe instanceof BrainsweepRecipe) return 76;
        if (!recipe.display().isEmpty() && (recipe.display().getFirst() instanceof FurnaceRecipeDisplay
            || recipe.display().getFirst() instanceof StonecutterRecipeDisplay)) return 45;
        return 78;
    }

    private void renderPattern(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual) {
        int left = visualLeft();
        if (visual.manualPattern()) {
            renderManualPatterns(graphics, visual, left);
            return;
        }
        int top = visualTop() + 12;
        if (!visual.patternTitle().isBlank()) {
            visualTitle(graphics, Component.translatable(visual.patternTitle()), left + BOOK_WIDTH / 2, visualTop() - 1);
            graphics.fill(left + 31, visualTop() + 13, left + 161, visualTop() + 14, 0x66332842);
        }
        int index = Math.floorMod(patternIndices[currentPage], visual.patterns().size());
        var mesh = new PatternMesh();
        graphics.pose().pushMatrix();
        graphics.pose().translate(left + 62, top + 4);
        graphics.pose().scale(64, 64);
        PatternRenderer.renderPattern(visual.patterns().get(index), new PoseStack(),
            WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS,
            (PatternRenderer.shouldDoStrokeGradient() ? PatternColors.DEFAULT_GRADIENT_COLOR : PatternColors.DEFAULT_PATTERN_COLOR)
                .withDots(true, true),
            0, 512, mesh, GuiPatternMesh.controlDown());
        GuiPatternMesh.submit(graphics, mesh);
        graphics.pose().popMatrix();
        if (visual.patterns().size() > 1) {
            centeredTextNoShadow(graphics, this.font, Component.literal("‹  " + (index + 1) + "/" + visual.patterns().size() + "  ›"),
                left + BOOK_WIDTH / 2, top + 69, 0xFF332542);
        }
    }

    private void renderManualPatterns(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual, int left) {
        int count = visual.patterns().size();
        if (count == 0) return;
        if (!visual.patternTitle().isBlank()) {
            visualTitle(graphics, Component.translatable(visual.patternTitle()), left + BOOK_WIDTH / 2, visualTop() - 1);
            graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_TEXTURE, left + 39, visualTop() + 12, 140, 180, 110, 3, 110, 3, 512, 256);
        }
        int columns = (int)Math.ceil(Math.sqrt(count));
        int rows = (int)Math.ceil(count / (double)columns);
        double cellWidth = 116.0 / columns;
        double cellHeight = 64.0 / rows;
        int columnsInLastRow = (count - 1) % columns + 1;
        double lastRowOffset = (columns - columnsInLastRow) * cellWidth / 2.0;
        var settings = new at.petrak.hexcasting.client.render.PatternSettings("book" + count + (visual.patternStrokeOrder() ? "" : "r"),
            new at.petrak.hexcasting.client.render.PatternSettings.PositionSettings(cellWidth, cellHeight, 2, 2,
                at.petrak.hexcasting.client.render.PatternSettings.AxisAlignment.CENTER_FIT,
                at.petrak.hexcasting.client.render.PatternSettings.AxisAlignment.CENTER_FIT, 16, 0, 0),
            at.petrak.hexcasting.client.render.PatternSettings.StrokeSettings.fromStroke(4),
            visual.patternStrokeOrder()
                ? at.petrak.hexcasting.client.render.PatternSettings.ZappySettings.READABLE
                : at.petrak.hexcasting.client.render.PatternSettings.ZappySettings.STATIC);
        var colors = visual.patternStrokeOrder()
            ? (PatternRenderer.shouldDoStrokeGradient()
                ? PatternColors.DEFAULT_GRADIENT_COLOR.withDots(true, true)
                : PatternColors.READABLE_GRID_SCROLL_COLORS)
            : PatternColors.DIMMED_COLOR.withDots(false, true);

        for (int i = 0; i < count; i++) {
            int row = i / columns;
            int column = i % columns;
            double offset = row < rows - 1 ? 0 : lastRowOffset;
            graphics.pose().pushMatrix();
            graphics.pose().translate((float)(left + 36 + offset + cellWidth * column),
                (float)(visualTop() + cellHeight * row + 16));
            var mesh = new PatternMesh();
            PatternRenderer.renderPattern(visual.patterns().get(i), new PoseStack(), settings, colors,
                0, 4, mesh, GuiPatternMesh.controlDown());
            GuiPatternMesh.submit(graphics, mesh);
            graphics.pose().popMatrix();
        }
    }

    private void renderSpotlight(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual) {
        var stacks = spotlightStacks(currentPage, visual.spotlightItems());
        if (stacks.isEmpty()) return;
        int left = visualLeft();
        int top = visualTop();
        int index = (int) (Minecraft.getInstance().level.getGameTime() / 20) % stacks.size();
        var stack = stacks.get(index);
        var title = visual.spotlightTitle().isBlank() ? stack.getHoverName() : Component.translatable(visual.spotlightTitle());
        visualTitle(graphics, title, left + BOOK_WIDTH / 2, top + 1);
        graphics.fill(left + 63, top + 10, left + 129, top + 36, 0xFF7A7080);
        graphics.fill(left + 64, top + 11, left + 128, top + 35, 0xFFE7E1EB);
        renderHoverItem(graphics, stack, left + 88, top + 15, 16, 16);
    }

    private void renderLinkButton(GuiGraphicsExtractor graphics, HexGuidebookPages.PageVisual visual) {
        int left = visualLeft() + 44;
        int top = visualTop() + 132;
        graphics.fill(left, top, left + 100, top + 16, 0xFF574663);
        graphics.fill(left + 1, top + 1, left + 99, top + 15, 0xFFE6DFEA);
        centeredTextNoShadow(graphics, this.font, Component.translatable(visual.linkLabel()), left + 50, top + 6, 0xFF3D2A53);
    }

    private void renderPageFiller(GuiGraphicsExtractor graphics) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("hexcasting", "textures/gui/patchi_filler.png"),
            pageX(renderColumn) - 6, visualTop() + 4, 0, 0, 128, 128, 128, 128, 128, 128);
    }

    private List<ItemStack> spotlightStacks(int page, String rawItems) {
        return spotlightStacks.computeIfAbsent(page, ignored -> parseItemStacks(rawItems));
    }

    private List<ItemStack> parseItemStacks(String input) {
        var level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        var reader = new StringReader(input);
        var parser = new ItemParser(level.registryAccess());
        var stacks = new ArrayList<ItemStack>();
        try {
            while (reader.canRead()) {
                reader.skipWhitespace();
                if (!reader.canRead()) break;
                ItemInput parsed = parser.parse(reader);
                stacks.add(parsed.createItemStack(1));
                reader.skipWhitespace();
                if (reader.canRead()) {
                    if (reader.read() != ',') break;
                }
            }
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException | IllegalArgumentException ignored) {
            return List.of();
        }
        return List.copyOf(stacks);
    }

    private int findRecipePage(ItemStack stack) {
        var level = Minecraft.getInstance().level;
        if (level == null) return -1;
        var context = net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level);
        for (int page = 0; page < content.visuals().size(); page++) {
            var visual = content.visuals().get(page);
            for (var id : linkedRecipes(visual)) {
                var recipe = GuidebookRecipeCache.get(id);
                if (recipe == null) continue;
                for (var display : recipe.display()) {
                    for (var result : display.result().resolveForStacks(context)) {
                        if (result.is(stack.getItem())) return page;
                    }
                }
            }
        }
        return -1;
    }

    private int findSpotlightPage(ItemStack result) {
        for (int page = 0; page < content.visuals().size(); page++) {
            var visual = content.visuals().get(page);
            if (!visual.hasSpotlight() || !visual.linkRecipe()) continue;
            for (var stack : spotlightStacks(page, visual.spotlightItems())) {
                if (ItemStack.isSameItem(stack, result)) return page;
            }
        }
        return -1;
    }

    private ItemStack recipeOutput(Identifier recipeId) {
        var level = Minecraft.getInstance().level;
        var recipe = GuidebookRecipeCache.get(recipeId);
        if (level == null || recipe == null) return ItemStack.EMPTY;
        if (recipe instanceof BrainsweepRecipe brainsweep) return new ItemStack(brainsweep.result().getBlock());
        var context = net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level);
        for (var display : recipe.display()) {
            var output = display.result().resolveForFirstStack(context);
            if (!output.isEmpty()) return output;
        }
        return ItemStack.EMPTY;
    }

    private static List<Identifier> allRecipes(HexGuidebookPages.PageVisual visual) {
        var ids = new ArrayList<Identifier>(visual.recipes());
        ids.addAll(visual.secondRecipes());
        return ids;
    }

    private static List<Identifier> linkedRecipes(HexGuidebookPages.PageVisual visual) {
        var ids = new ArrayList<Identifier>();
        if (visual.linkRecipe()) ids.addAll(visual.recipes());
        if (visual.linkRecipe2()) ids.addAll(visual.secondRecipes());
        return ids;
    }

    private void renderRecipe(GuiGraphicsExtractor graphics, Identifier recipeId, int x, int y, float scale) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null) return;
        var recipe = GuidebookRecipeCache.get(recipeId);
        if (recipe == null) {
            centeredTextNoShadow(graphics, this.font, Component.literal(recipeId.toString()), x + 57, y + 28, 0xFF7A2935);
            return;
        }
        if (recipe instanceof BrainsweepRecipe brainsweep) {
            renderBrainsweepRecipe(graphics, brainsweep, x, y);
            return;
        }
        var displays = recipe.display();
        if (displays.isEmpty()) {
            centeredTextNoShadow(graphics, this.font, recipe.getType().toString(), x + 57, y + 28, 0xFF554966);
            return;
        }
        renderRecipeDisplay(graphics, displays.get(0), net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level), x, y, scale);
    }

    private void renderRecipeDisplay(GuiGraphicsExtractor graphics, RecipeDisplay display, ContextMap context,
                                     int x, int y, float scale) {
        int slot = Math.max(12, Math.round(18 * scale));
        int pitch = Math.max(14, Math.round(19 * scale));
        int gridX = x + 2;
        int gridY = y + 3;
        List<SlotDisplay> ingredients = List.of();
        int gridWidth = 3;
        int gridHeight = 3;
        SlotDisplay result = display.result();
        SlotDisplay station = display.craftingStation();
        if (display instanceof ShapedCraftingRecipeDisplay shaped) {
            ingredients = shaped.ingredients();
            gridWidth = shaped.width();
            gridHeight = shaped.height();
        } else if (display instanceof ShapelessCraftingRecipeDisplay shapeless) {
            ingredients = shapeless.ingredients();
            gridWidth = 3;
            gridHeight = 3;
        } else if (display instanceof FurnaceRecipeDisplay furnace) {
            ingredients = List.of(furnace.ingredient());
            gridWidth = gridHeight = 1;
        } else if (display instanceof StonecutterRecipeDisplay stonecutter) {
            ingredients = List.of(stonecutter.input());
            gridWidth = gridHeight = 1;
        }

        if (display instanceof ShapelessCraftingRecipeDisplay) {
            int markerX = gridX + 68;
            int markerY = gridY + 1;
            graphics.fill(markerX, markerY, markerX + 11, markerY + 11, 0xFF6D6274);
            graphics.fill(markerX + 1, markerY + 1, markerX + 10, markerY + 10, 0xFFE7E1EB);
            graphics.fill(markerX + 3, markerY + 3, markerX + 8, markerY + 5, 0xFF665079);
            graphics.fill(markerX + 4, markerY + 6, markerX + 9, markerY + 8, 0xFF665079);
            if (renderMouseX >= markerX && renderMouseX < markerX + 11
                && renderMouseY >= markerY && renderMouseY < markerY + 11) {
                graphics.setTooltipForNextFrame(this.font,
                    Component.translatable("hexcasting.guidebook.shapeless"), renderMouseX, renderMouseY);
            }
        }

        if (display instanceof FurnaceRecipeDisplay || display instanceof StonecutterRecipeDisplay) {
            var input = ingredients.isEmpty() ? ItemStack.EMPTY : ingredients.getFirst().resolveForFirstStack(context);
            var stationStack = station == null ? ItemStack.EMPTY : station.resolveForFirstStack(context);
            renderSlot(graphics, input, gridX + 2, gridY + 19, slot);
            renderSlot(graphics, stationStack, gridX + 40, gridY + 19, slot);
            renderSlot(graphics, result.resolveForFirstStack(context), gridX + 78, gridY + 19, slot);
        } else if (gridWidth == 1 && gridHeight == 1) {
            renderSlot(graphics, ingredients.isEmpty() ? ItemStack.EMPTY : ingredients.get(0).resolveForFirstStack(context), gridX + 28, gridY + 19, slot);
        } else {
            int startX = gridX + Math.max(0, (3 - gridWidth) * pitch / 2);
            int startY = gridY + Math.max(0, (3 - gridHeight) * pitch / 2);
            for (int i = 0; i < ingredients.size(); i++) {
                int row = i / gridWidth;
                int col = i % gridWidth;
                if (row >= gridHeight) break;
                var stack = ingredients.get(i).resolveForFirstStack(context);
                renderSlot(graphics, stack, startX + col * pitch, startY + row * pitch, slot);
            }
        }
        int outputX = x + 88;
        int outputY = y + 27;
        centeredTextNoShadow(graphics, this.font, Component.literal("→"), x + 73, outputY + 3, 0xFF332542);
        renderSlot(graphics, result.resolveForFirstStack(context), outputX, outputY, slot);
        if (scale >= 0.9F && station != null) {
            var stationStack = station.resolveForFirstStack(context);
            if (!stationStack.isEmpty()) renderHoverItem(graphics, stationStack, outputX, y + 51, 16, 16);
        }
    }

    private void renderBrainsweepRecipe(GuiGraphicsExtractor graphics, BrainsweepRecipe recipe, int x, int y) {
        var frame = Identifier.fromNamespaceAndPath("hexcasting", "textures/gui/brainsweep_recipe_nobg.png");
        graphics.blit(RenderPipelines.GUI_TEXTURED, frame, x, y, 0, 0, 128, 128, 128, 128);
        var stacks = recipe.blockIn().getDisplayedStacks();
        var input = cycle(stacks, Minecraft.getInstance().level.getGameTime());
        renderHoverItem(graphics, input, x + 12, y + 35, 16, 16);
        var cost = cycle(mediaCostStacks(recipe.mediaCost()), Minecraft.getInstance().level.getGameTime());
        renderHoverItem(graphics, cost, x + 12, y + 55, 16, 16);
        renderHoverItem(graphics, new ItemStack(recipe.result().getBlock()), x + 87, y + 35, 16, 16);
        renderBrainsweepEntity(graphics, recipe.entityIn(), x, y);
    }

    private List<ItemStack> mediaCostStacks(long media) {
        var costs = new ArrayList<ItemStack>();
        if (media % MediaConstants.DUST_UNIT == 0) costs.add(new ItemStack(HexItems.AMETHYST_DUST.get(), (int)(media / MediaConstants.DUST_UNIT)));
        if (media % MediaConstants.SHARD_UNIT == 0) costs.add(new ItemStack(Items.AMETHYST_SHARD, (int)(media / MediaConstants.SHARD_UNIT)));
        if (media % MediaConstants.CRYSTAL_UNIT == 0) costs.add(new ItemStack(HexItems.CHARGED_AMETHYST.get(), (int)(media / MediaConstants.CRYSTAL_UNIT)));
        if (costs.isEmpty()) costs.add(new ItemStack(HexItems.AMETHYST_DUST.get(), (int)(media / MediaConstants.DUST_UNIT)));
        return costs;
    }

    private static ItemStack cycle(List<ItemStack> stacks, long tick) {
        if (stacks == null || stacks.isEmpty()) return ItemStack.EMPTY;
        return stacks.get((int)Math.floorMod(tick / 20, stacks.size()));
    }

    private void renderBrainsweepEntity(GuiGraphicsExtractor graphics, BrainsweepeeIngredient ingredient, int x, int y) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var preview = brainsweepPreviews.computeIfAbsent(ingredient, key -> key.exampleEntities(level).stream().findFirst().map(entity -> {
            at.petrak.hexcasting.client.render.ClientPreviewEntityIds.assign(entity);
            return entity;
        }));
        if (preview.isEmpty()) return;
        Entity entity = preview.get();
        var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        var renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
        state.lightCoords = 0xF000F0;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        float size = Math.max(1, Math.max(entity.getBbWidth(), entity.getBbHeight()));
        float scale = 50.0F / size * 0.8F;
        float offset = Math.max(entity.getBbHeight(), size) * 0.5F;
        // Original brainsweep template: entity center (50,44), size50;
        // independent requirement tooltip at (36,18), size26x49.
        boolean hovering = renderMouseX >= x + 36 && renderMouseX < x + 62 && renderMouseY >= y + 18 && renderMouseY < y + 67;
        graphics.enableScissor(x + 3, y + 2, x + 113, y + 76);
        graphics.entity(state, scale, new Vector3f(-0.1F, offset, 0),
            Axis.ZP.rotationDegrees(180).mul(Axis.YP.rotationDegrees(ClientTickCounter.getTotal())),
            new Quaternionf(), x + 50 - 100, y + 44 - 100, x + 50 + 100, y + 44 + 100);
        graphics.disableScissor();
        if (hovering) graphics.setTooltipForNextFrame(this.font,
            ingredient.getTooltip(Minecraft.getInstance().options.advancedItemTooltips).stream().map(Component::getVisualOrderText).toList(),
            renderMouseX, renderMouseY);
    }

    private void renderSlot(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int size) {
        graphics.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFF6D6274);
        graphics.fill(x, y, x + size, y + size, 0xFFDDD8E2);
        if (!stack.isEmpty()) {
            int itemX = x + (size - 16) / 2;
            int itemY = y + (size - 16) / 2;
            renderHoverItem(graphics, stack, itemX, itemY, Math.max(size, 16), Math.max(size, 16));
        }
    }

    private void renderHoverItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int width, int height) {
        if (stack.isEmpty()) return;
        graphics.item(stack, x, y);
        graphics.itemDecorations(this.font, stack, x, y);
        if (renderMouseX >= x && renderMouseX < x + width && renderMouseY >= y && renderMouseY < y + height) {
            graphics.setTooltipForNextFrame(this.font, stack, renderMouseX, renderMouseY);
        }
    }

}
