package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.forge.network.MsgGuideRecentEntriesS2C;
import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.bookstate.BookServices;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.client.gui.book.recentlyunlocked.BookRecentlyUnlockedScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = BookRecentlyUnlockedScreen.class, remap = false)
abstract class HexRecentlyUnlockedMixin {
    @Inject(method = "computeAllEntries", at = @At("HEAD"), cancellable = true)
    private void hexcasting$showSyncedUnlocks(CallbackInfoReturnable<List<BookAddress>> callback) {
        var book = ((BookRecentlyUnlockedScreen) (Object) this).getBook();
        if (!HexModonomicon.BOOK_ID.equals(book.getId())) return;
        var player = Minecraft.getInstance().player;
        if (player == null) {
            callback.setReturnValue(List.of());
            return;
        }
        var visibility = BookServices.visibility();
        callback.setReturnValue(MsgGuideRecentEntriesS2C.current().stream().map(book::getEntry)
            .filter(entry -> entry != null && visibility.isVisible(player, entry.getCategory())
                && visibility.isAccessible(player, entry))
            .map(BookAddress::defaultFor)
            .toList());
    }
}
