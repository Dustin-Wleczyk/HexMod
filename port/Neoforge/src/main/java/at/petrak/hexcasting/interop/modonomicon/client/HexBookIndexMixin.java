package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.bookstate.BookServices;
import com.klikli_dev.modonomicon.client.gui.book.index.BookCategoryIndexScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;

@Mixin(value = BookCategoryIndexScreen.class, remap = false)
abstract class HexBookIndexMixin {
    @Shadow @Final protected BookCategory category;

    @Inject(method = "computeAllEntries", at = @At("HEAD"), cancellable = true)
    private void hexcasting$includeLockedRows(CallbackInfoReturnable<List<BookEntry>> callback) {
        if (!category.getBook().getId().equals(HexModonomicon.BOOK_ID)) return;
        var player = Minecraft.getInstance().player;
        if (player == null || !BookServices.visibility().isVisible(player, category)) {
            callback.setReturnValue(List.of());
            return;
        }
        var entries = category.getEntries().values().stream()
            .filter(entry -> entry.getEntryDisplayState(player).isVisible())
            .sorted(Comparator.comparingInt(BookEntry::getSortNumber)
                .thenComparing(entry -> I18n.get(entry.getName())))
            .toList();
        callback.setReturnValue(entries);
    }
}
