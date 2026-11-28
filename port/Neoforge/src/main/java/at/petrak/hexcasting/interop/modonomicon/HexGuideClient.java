package at.petrak.hexcasting.interop.modonomicon;

import at.petrak.hexcasting.forge.network.MsgGuideVisibilityS2C;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.client.gui.book.BookCategoryScreen;
import com.klikli_dev.modonomicon.client.gui.book.BookParentScreen;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.gui.book.recentlyunlocked.BookRecentlyUnlockedScreen;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.bookstate.BookServices;
import com.klikli_dev.modonomicon.bookstate.BookVisualStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;

import java.util.List;
import com.klikli_dev.modonomicon.client.render.page.PageRendererRegistry;
import com.klikli_dev.modonomicon.data.BookDataManager;

public final class HexGuideClient {
    private static Book localeBook;
    private static Language bookLanguage;

    private HexGuideClient() {}

    public static void register() {
        PageRendererRegistry.registerPageRenderer(HexConditionalCraftingPage.ID,
            page -> new com.klikli_dev.modonomicon.client.render.page.BookCraftingRecipePageRenderer((HexConditionalCraftingPage) page));
        for (var kind : HexGuidePage.Kind.values()) {
            PageRendererRegistry.registerPageRenderer(kind.id, page -> new HexGuidePageRenderer((HexGuidePage) page));
        }
    }

    public static void visibilityChanged() {
        var minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        var current = minecraft.gui.screen();
        if (current instanceof BookEntryScreen entry && entry.getBook().getId().equals(HexModonomicon.BOOK_ID)
            && (!BookServices.visibility().isVisible(minecraft.player, entry.getEntry().getCategory())
                || !BookServices.visibility().isAccessible(minecraft.player, entry.getEntry()))) {
            BookGuiManager.get().closeEntryScreen(entry);
            current = minecraft.gui.screen();
        }
        if (current instanceof BookCategoryScreen category
            && category.getCategory().getBook().getId().equals(HexModonomicon.BOOK_ID)
            || current instanceof BookRecentlyUnlockedScreen recent && recent.getBook().getId().equals(HexModonomicon.BOOK_ID)) {
            current.resize(current.width, current.height);
        }
    }

    public static void recentEntriesChanged() {
        var current = Minecraft.getInstance().gui.screen();
        if (current instanceof BookRecentlyUnlockedScreen recent && recent.getBook().getId().equals(HexModonomicon.BOOK_ID)) {
            recent.resize(recent.width, recent.height);
        }
    }

    public static void closeOnBookReplacement() {
        var minecraft = Minecraft.getInstance();
        var displayed = switch (minecraft.gui.screen()) {
            case BookEntryScreen screen -> screen.getBook();
            case BookCategoryScreen screen -> screen.getCategory().getBook();
            case BookParentScreen screen -> screen.getBook();
            case null, default -> null;
        };
        if (displayed != null && displayed.getId().equals(HexModonomicon.BOOK_ID)
            && displayed != BookDataManager.get().getBook(HexModonomicon.BOOK_ID)) {
            minecraft.setScreenAndShow(null);
        }
    }

    public static void refreshTranslatedBook() {
        var minecraft = Minecraft.getInstance();
        var data = BookDataManager.get();
        var book = minecraft.level == null || !data.areBooksBuilt() ? null : data.getBook(HexModonomicon.BOOK_ID);
        var language = Language.getInstance();
        if (book == localeBook && language != bookLanguage && book != null && !book.hasBuildFailed()) {
            data.prerenderMarkdown(List.of(book), minecraft.level.registryAccess());
            if (minecraft.gui.screen() instanceof com.klikli_dev.modonomicon.client.gui.book.BookPaginatedScreen screen
                && screen.getBook() == book) screen.resize(screen.width, screen.height);
        }
        localeBook = book;
        bookLanguage = language;
    }

    public static BookAddress savedReadingAddress(Book book) {
        var player = Minecraft.getInstance().player;
        if (player == null) return null;
        var states = BookVisualStateManager.get();
        var layout = states.getBookStateFor(player, book);
        if (layout == null || layout.openCategory == null) return null;
        var category = book.getCategory(layout.openCategory);
        var visibility = BookServices.visibility();
        if (category == null || !visibility.isVisible(player, category)) return null;
        var state = states.getCategoryStateFor(player, category);
        if (state != null && state.openEntry != null) {
            var entry = category.getEntry(state.openEntry);
            if (entry != null && visibility.isAccessible(player, entry)) return BookAddress.defaultFor(entry);
        }
        return BookAddress.defaultFor(category);
    }

    public static boolean openBook() {
        var book = BookDataManager.get().getBook(HexModonomicon.BOOK_ID);
        if (book == null || !MsgGuideVisibilityS2C.isSynced()) return false;
        HexSearchHistory.startReadingSession();
        BookGuiManager.get().openBook(BookAddress.ignoreSaved(book.getId(), null, null, -1));
        return true;
    }
}
