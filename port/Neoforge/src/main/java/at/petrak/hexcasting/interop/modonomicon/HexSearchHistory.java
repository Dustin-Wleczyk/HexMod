package at.petrak.hexcasting.interop.modonomicon;

import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.client.gui.book.search.BookSearchScreen;
import com.klikli_dev.modonomicon.platform.ClientServices;

import java.util.ArrayDeque;
import java.util.Deque;

public final class HexSearchHistory {
    // Used only as a marker in the provider's in-memory history. It is never sent as an address.
    private static final BookAddress SEARCH_PANEL =
        BookAddress.ignoreSaved(HexModonomicon.BOOK_ID, null, null, -1, -2);
    private static final Deque<SearchOrigin> SEARCH_ORIGINS = new ArrayDeque<>();

    private record SearchOrigin(BookSearchScreen screen, int historyDepth) {}

    private HexSearchHistory() {}

    public static void startReadingSession() {
        var manager = BookGuiManager.get();
        while (manager.popHistory(HexModonomicon.BOOK_ID) != null) {
            // Other books have independent history.
        }
        SEARCH_ORIGINS.clear();
    }

    public static void openResult(BookSearchScreen search, BookEntry entry) {
        var manager = BookGuiManager.get();
        int previousDepth = manager.getHistorySize(HexModonomicon.BOOK_ID);
        search.onClose();
        manager.openEntry(entry.getBook().getId(), entry.getId(), 0);
        var current = ClientServices.GUI.getCurrentScreen();
        if (manager.openBookParentScreen == search.getParentScreen() && current != null
            && (current == manager.openBookEntryScreen || current == manager.openBookCategoryScreen)) {
            SEARCH_ORIGINS.push(new SearchOrigin(search, previousDepth));
            manager.pushHistory(SEARCH_PANEL);
        }
    }

    public static boolean returnToSearch() {
        var manager = BookGuiManager.get();
        if (manager.peekHistory(HexModonomicon.BOOK_ID) != SEARCH_PANEL) return false;
        manager.popHistory(HexModonomicon.BOOK_ID);
        var origin = SEARCH_ORIGINS.poll();
        if (origin == null || manager.openBookParentScreen != origin.screen().getParentScreen()) return false;
        while (manager.getHistorySize(HexModonomicon.BOOK_ID) > origin.historyDepth()) {
            // A category-link result can add an intermediate category address.
            manager.popHistory(HexModonomicon.BOOK_ID);
        }
        if (manager.openBookEntryScreen != null) manager.closeEntryScreen(manager.openBookEntryScreen, true);
        if (manager.openBookCategoryScreen != null) manager.closeCategoryScreen(manager.openBookCategoryScreen);
        ClientServices.GUI.pushGuiLayer(origin.screen());
        return true;
    }
}
