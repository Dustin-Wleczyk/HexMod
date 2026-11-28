package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.interop.modonomicon.HexGuideClient;
import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import at.petrak.hexcasting.interop.modonomicon.HexResumeReadingButton;
import at.petrak.hexcasting.interop.modonomicon.HexSearchHistory;
import com.klikli_dev.modonomicon.api.ModonomiconConstants.I18n.Gui;
import com.klikli_dev.modonomicon.bookstate.BookServices;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookPaginatedScreen;
import com.klikli_dev.modonomicon.client.gui.book.bookmarks.BookBookmarksScreen;
import com.klikli_dev.modonomicon.client.gui.book.button.BookSideButtonRenderer;
import com.klikli_dev.modonomicon.client.gui.book.button.ResearchProgressButton;
import com.klikli_dev.modonomicon.client.gui.book.button.SearchButton;
import com.klikli_dev.modonomicon.client.gui.book.button.ShowBookmarksButton;
import com.klikli_dev.modonomicon.client.gui.book.button.ShowRecentlyUnlockedButton;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.gui.book.index.BookCategoryIndexScreen;
import com.klikli_dev.modonomicon.client.gui.book.index.BookParentIndexScreen;
import com.klikli_dev.modonomicon.client.gui.book.recentlyunlocked.BookRecentlyUnlockedScreen;
import com.klikli_dev.modonomicon.client.gui.book.search.BookSearchScreen;
import com.klikli_dev.modonomicon.platform.ClientServices;
import com.klikli_dev.modonomicon.research.ResearchServices;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Mixin(value = BookPaginatedScreen.class, remap = false)
abstract class HexBookNavigationMixin extends Screen {
    @Shadow protected int bookLeft;
    @Shadow protected int bookTop;
    @Unique private final List<Button> hexcasting$navigationButtons = new ArrayList<>();

    @Inject(method = "isClickOutsideEntry", at = @At("HEAD"), cancellable = true)
    private void hexcasting$acceptNavigationButtonClick(double mouseX, double mouseY,
                                                          CallbackInfoReturnable<Boolean> callback) {
        if (hexcasting$navigationButtons.stream().anyMatch(button -> button.isMouseOver(mouseX, mouseY))) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "back", at = @At("HEAD"), cancellable = true)
    private void hexcasting$returnToSearch(CallbackInfo callback) {
        var screen = (BookPaginatedScreen) (Object) this;
        if (HexModonomicon.BOOK_ID.equals(screen.getBook().getId())
            && (screen instanceof BookEntryScreen || screen instanceof BookCategoryIndexScreen)
            && HexSearchHistory.returnToSearch()) {
            callback.cancel();
        }
    }

    protected HexBookNavigationMixin(Component title) {
        super(title);
    }

    @Inject(method = "initNavigationButtons", at = @At("TAIL"))
    private void hexcasting$addNavigationControls(CallbackInfo callback) {
        hexcasting$navigationButtons.clear();
        var screen = (BookPaginatedScreen) (Object) this;
        if (!HexModonomicon.BOOK_ID.equals(screen.getBook().getId())) return;
        if (screen instanceof BookParentIndexScreen) {
            var address = HexGuideClient.savedReadingAddress(screen.getBook());
            if (address != null) {
                hexcasting$addNavigationButton(new HexResumeReadingButton(screen, address, bookLeft,
                    Math.max(0, bookTop - 22)));
            }
        }
        boolean overlay = screen instanceof BookSearchScreen || screen instanceof BookBookmarksScreen
            || screen instanceof BookRecentlyUnlockedScreen;
        if (overlay || screen instanceof BookCategoryIndexScreen || screen instanceof BookEntryScreen) {
            hexcasting$addNavigationButton(Button.builder(Component.translatable("gui.back"), button -> {
                if (overlay) screen.onClose();
                else screen.back();
            }).bounds(bookLeft, Math.max(0, bookTop - 22), 58, 20).build());
        }
        if (!overlay) return;

        var parent = BookGuiManager.get().openBookParentScreen;
        if (parent == null || parent.getBook() != screen.getBook()) return;
        var sprite = screen.getBook().theme().content().searchButton().normal();
        int scissor = bookLeft + BookPaginatedScreen.FULL_WIDTH;
        int x = BookSideButtonRenderer.anchoredButtonX(scissor);
        int y = bookTop + BookPaginatedScreen.FULL_HEIGHT - 30;
        hexcasting$addNavigationButton(new SearchButton(parent, x, y, scissor, sprite.width(), sprite.height(),
            button -> hexcasting$switchPanel(screen, BookSearchScreen.class, () -> new BookSearchScreen(parent)),
            Tooltip.create(Component.translatable(Gui.OPEN_SEARCH))));
        y -= sprite.height() + 2;
        hexcasting$addNavigationButton(new ShowBookmarksButton(parent, x, y, scissor, sprite.width(), sprite.height(),
            button -> hexcasting$switchPanel(screen, BookBookmarksScreen.class, () -> new BookBookmarksScreen(parent)),
            Tooltip.create(Component.translatable(Gui.OPEN_BOOKMARKS))));
        if (screen.getBook().showRecentlyUnlocked()) {
            y -= sprite.height() + 2;
            hexcasting$addNavigationButton(new ShowRecentlyUnlockedButton(parent, x, y, scissor, sprite.width(), sprite.height(),
                button -> hexcasting$switchPanel(screen, BookRecentlyUnlockedScreen.class, () -> new BookRecentlyUnlockedScreen(parent)),
                Tooltip.create(Component.translatable(Gui.OPEN_RECENTLY_UNLOCKED))));
        }
        hexcasting$addNavigationButton(new ResearchProgressButton(parent, x, bookTop + 15, scissor,
            () -> hexcasting$hasReadingProgress(screen, true), () -> hexcasting$hasReadingProgress(screen, false),
            () -> {}, () -> {}));
    }

    @Unique
    private void hexcasting$addNavigationButton(Button button) {
        hexcasting$navigationButtons.add(button);
        addRenderableWidget(button);
    }

    @Unique
    private boolean hexcasting$hasReadingProgress(BookPaginatedScreen screen, boolean visibleOnly) {
        var player = minecraft.player;
        return player != null && screen.getBook().getEntries().values().stream().anyMatch(entry ->
            (!visibleOnly || BookServices.visibility().isVisible(player, entry.getCategory())
                && BookServices.visibility().isVisible(player, entry))
                && ResearchServices.hooks().canProgressEntryViewedOnce(player, entry.getId()));
    }

    @Unique
    private static void hexcasting$switchPanel(BookPaginatedScreen current, Class<? extends Screen> target,
                                               Supplier<? extends Screen> create) {
        if (!target.isInstance(current) && ClientServices.GUI.getCurrentScreen() == current) {
            current.onClose();
            ClientServices.GUI.pushGuiLayer(create.get());
        }
    }
}
