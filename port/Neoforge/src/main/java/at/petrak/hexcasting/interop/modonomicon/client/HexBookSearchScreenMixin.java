package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import at.petrak.hexcasting.interop.modonomicon.HexSearchHistory;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.client.gui.book.BookPaginatedListScreen;
import com.klikli_dev.modonomicon.client.gui.book.button.EntryListButton;
import com.klikli_dev.modonomicon.client.gui.book.search.BookSearchScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BookSearchScreen.class, remap = false)
abstract class HexBookSearchScreenMixin extends BookPaginatedListScreen<BookEntry> {
    @Shadow private EditBox searchField;
    @Unique private String hexcasting$previousQuery;
    @Unique private int hexcasting$previousSpread;

    protected HexBookSearchScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "handleButtonEntry", at = @At("HEAD"), cancellable = true)
    private void hexcasting$openClickedResult(Button button, CallbackInfo callback) {
        hexcasting$openResult(((EntryListButton) button).getEntry(), callback);
    }

    @Inject(method = "openOnlyVisibleEntry", at = @At("HEAD"), cancellable = true)
    private void hexcasting$openKeyboardResult(CallbackInfo callback) {
        hexcasting$openResult(visibleEntries.getFirst(), callback);
    }

    @Unique
    private void hexcasting$openResult(BookEntry entry, CallbackInfo callback) {
        var search = (BookSearchScreen) (Object) this;
        if (HexModonomicon.BOOK_ID.equals(search.getBook().getId())) {
            HexSearchHistory.openResult(search, entry);
            callback.cancel();
        }
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void hexcasting$captureSearch(CallbackInfo callback) {
        var search = (BookSearchScreen) (Object) this;
        if (searchField != null && HexModonomicon.BOOK_ID.equals(search.getBook().getId())) {
            hexcasting$previousQuery = searchField.getValue();
            hexcasting$previousSpread = openPagesIndex;
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void hexcasting$restoreSearch(CallbackInfo callback) {
        if (hexcasting$previousQuery == null) return;
        searchField.setValue(hexcasting$previousQuery);
        openPagesIndex = hexcasting$previousSpread;
        createEntryList();
        hexcasting$previousQuery = null;
    }
}
