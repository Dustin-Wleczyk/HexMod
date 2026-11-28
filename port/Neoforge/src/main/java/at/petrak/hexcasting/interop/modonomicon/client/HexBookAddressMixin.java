package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.entries.CategoryLinkBookEntry;
import com.klikli_dev.modonomicon.bookstate.BookServices;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.klikli_dev.modonomicon.platform.ClientServices;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BookGuiManager.class, remap = false)
abstract class HexBookAddressMixin {
    @Inject(method = "openEntry(Lnet/minecraft/resources/Identifier;Lnet/minecraft/resources/Identifier;I)V",
        at = @At("HEAD"), cancellable = true)
    private void hexcasting$checkEntryBeforeLookup(Identifier book, Identifier entry, int page, CallbackInfo callback) {
        if (hexcasting$deniesAddress(book, null, entry)) callback.cancel();
    }

    @Inject(method = "openEntry(Lnet/minecraft/resources/Identifier;Lnet/minecraft/resources/Identifier;Lnet/minecraft/resources/Identifier;II)V",
        at = @At("HEAD"), cancellable = true)
    private void hexcasting$checkEntryBeforeClosingBook(Identifier book, Identifier category, Identifier entry,
                                                      int page, int displayPage, CallbackInfo callback) {
        if (hexcasting$deniesAddress(book, category, entry)
            || hexcasting$navigateWithinBook(BookAddress.ignoreSaved(book, category, entry, page, displayPage))) {
            callback.cancel();
        }
    }

    @Inject(method = "openBook", at = @At("HEAD"), cancellable = true)
    private void hexcasting$checkExplicitAddress(BookAddress address, CallbackInfo callback) {
        if (hexcasting$deniesAddress(address.bookId(), address.categoryId(), address.entryId())
            || hexcasting$navigateWithinBook(address)) {
            callback.cancel();
        }
    }

    @Inject(method = "openCategoryLinkEntry", at = @At("HEAD"), cancellable = true)
    private void hexcasting$openCategoryLinkInPlace(CategoryLinkBookEntry link, CallbackInfo callback) {
        if (!HexModonomicon.BOOK_ID.equals(link.getBook().getId())) return;
        var category = link.getCategoryToOpen();
        if (category == null || hexcasting$deniesAddress(link.getBook().getId(), category.getId(), null)
            || hexcasting$navigateWithinBook(BookAddress.ignoreSaved(link.getBook().getId(), category.getId(), null, -1))) {
            callback.cancel();
        }
    }

    @ModifyVariable(method = "openCategory", at = @At("HEAD"), argsOnly = true)
    private BookAddress hexcasting$showExplicitCategoryIndex(BookAddress address) {
        if (HexModonomicon.BOOK_ID.equals(address.bookId()) && address.categoryId() != null && address.entryId() == null) {
            return BookAddress.ignoreSaved(address.bookId(), address.categoryId(), null, -1);
        }
        return address;
    }

    @Unique
    private static boolean hexcasting$navigateWithinBook(BookAddress address) {
        if (!HexModonomicon.BOOK_ID.equals(address.bookId())
            || address.categoryId() == null && address.entryId() == null) return false;
        var manager = BookGuiManager.get();
        var book = BookDataManager.get().getBook(address.bookId());
        var parent = manager.openBookParentScreen;
        var current = ClientServices.GUI.getCurrentScreen();
        if (book == null || parent == null || parent.getBook() != book || current == null
            || current != parent && current != manager.openBookCategoryScreen && current != manager.openBookEntryScreen) {
            return false;
        }
        var entry = address.entryId() == null ? null : book.getEntry(address.entryId());
        BookCategory category = address.categoryId() == null ? entry.getCategory() : book.getCategory(address.categoryId());
        if (manager.openBookEntryScreen != null) manager.closeEntryScreen(manager.openBookEntryScreen, true);
        if (manager.openBookCategoryScreen == null || manager.openBookCategoryScreen.getCategory() != category) {
            manager.openCategory(category, address);
        } else if (entry != null) {
            manager.openEntry(entry, address);
        }
        return true;
    }

    @Inject(method = "openEntry(Lcom/klikli_dev/modonomicon/book/entries/BookEntry;Lcom/klikli_dev/modonomicon/client/gui/book/BookAddress;)V",
        at = @At("HEAD"), cancellable = true)
    private void hexcasting$checkRestoredEntry(BookEntry entry, BookAddress address, CallbackInfo callback) {
        if (entry.getBook().getId().equals(HexModonomicon.BOOK_ID) && !hexcasting$canRead(entry)) callback.cancel();
    }

    @Unique
    private static boolean hexcasting$deniesAddress(Identifier bookId, Identifier categoryId, Identifier entryId) {
        if (!HexModonomicon.BOOK_ID.equals(bookId) || categoryId == null && entryId == null) return false;
        var book = BookDataManager.get().getBook(bookId);
        var player = Minecraft.getInstance().player;
        if (book == null || player == null) return true;
        if (entryId != null) {
            var entry = book.getEntry(entryId);
            return entry == null || categoryId != null && !categoryId.equals(entry.getCategoryId())
                || !hexcasting$canRead(entry);
        }
        var category = book.getCategory(categoryId);
        return category == null || !BookServices.visibility().isVisible(player, category);
    }

    @Unique
    private static boolean hexcasting$canRead(BookEntry entry) {
        var player = Minecraft.getInstance().player;
        var visibility = BookServices.visibility();
        return player != null && entry.getCategory().getBook() != null
            && visibility.isVisible(player, entry.getCategory()) && visibility.isAccessible(player, entry);
    }
}
