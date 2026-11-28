package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookLink;
import com.klikli_dev.modonomicon.data.BookDataManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BookLink.class, remap = false)
abstract class HexBookLinkMixin {
    @Invoker("<init>")
    static BookLink hexcasting$newLink() {
        throw new AssertionError();
    }

    @Inject(method = "fromEntry", at = @At("HEAD"), cancellable = true)
    private static void hexcasting$resolveEntryId(Book source, String url, CallbackInfoReturnable<BookLink> callback) {
        String path = url.substring(BookLink.PROTOCOL_ENTRY.length());
        String bookPrefix = HexModonomicon.BOOK_ID + "/";
        if (path.startsWith(bookPrefix)) {
            path = path.substring(bookPrefix.length());
        } else {
            if (source == null || !source.getId().equals(HexModonomicon.BOOK_ID)) return;
            String ownNamespace = HexModonomicon.BOOK_ID.getNamespace() + ":";
            if (path.startsWith(ownNamespace)) path = path.substring(ownNamespace.length());
        }

        String anchor = null;
        int anchorStart = path.lastIndexOf('@');
        if (anchorStart >= 0) {
            anchor = path.substring(anchorStart + 1);
            path = path.substring(0, anchorStart);
        }
        Integer pageNumber = null;
        int pageStart = path.lastIndexOf('#');
        if (pageStart >= 0) {
            try {
                pageNumber = Integer.parseInt(path.substring(pageStart + 1));
            } catch (NumberFormatException malformedPage) {
                return;
            }
            path = path.substring(0, pageStart);
        }
        path = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;

        var book = BookDataManager.get().getBook(HexModonomicon.BOOK_ID);
        var id = Identifier.tryBuild(HexModonomicon.BOOK_ID.getNamespace(), path);
        if (book == null || id == null) return;
        var entry = book.getEntry(id);
        if (entry == null || entry.getCategory() == null || !path.startsWith(entry.getCategoryId().getPath() + "/")) return;
        if (anchor != null && entry.getPageNumberForId(anchor) < 0) return;
        if (pageNumber != null && (pageNumber < 0 || pageNumber >= entry.getPages().size())) return;

        var link = hexcasting$newLink();
        link.bookId = book.getId();
        link.categoryId = entry.getCategoryId();
        link.entryId = entry.getId();
        link.pageAnchor = anchor;
        link.pageNumber = pageNumber;
        callback.setReturnValue(link);
    }
}
