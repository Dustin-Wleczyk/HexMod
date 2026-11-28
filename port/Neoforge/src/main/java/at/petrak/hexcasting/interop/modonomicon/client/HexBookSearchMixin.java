package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

@Mixin(value = BookEntry.class, remap = false)
abstract class HexBookSearchMixin {
    @Inject(method = "matchesQuery", at = @At("RETURN"), cancellable = true)
    private void hexcasting$matchTranslatedEntryName(String query, Level level, CallbackInfoReturnable<Boolean> callback) {
        if (callback.getReturnValueZ()) return;
        var entry = (BookEntry) (Object) this;
        if (HexModonomicon.BOOK_ID.equals(entry.getBook().getId())
            && I18n.get(entry.getName()).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
            callback.setReturnValue(true);
        }
    }
}
