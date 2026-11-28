package at.petrak.hexcasting.interop.modonomicon.client;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.client.gui.book.BookContentRenderer;
import com.klikli_dev.modonomicon.client.gui.book.BookPaginatedScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BookContentRenderer.class, remap = false)
abstract class HexBookCoverMixin {
    @Unique private static final Identifier HEX_BOOK_TEXTURE = HexAPI.modLoc("textures/gui/patchi_book.png");

    @Inject(method = "renderBookBackground", at = @At("HEAD"), cancellable = true)
    private static void hexcasting$drawOriginalCover(GuiGraphicsExtractor graphics, Book book, CallbackInfo callback) {
        if (!HexModonomicon.BOOK_ID.equals(book.getId())) return;
        int width = BookPaginatedScreen.FULL_WIDTH;
        int height = BookPaginatedScreen.FULL_HEIGHT;
        // The original Hex cover fills the upper-left spread of its 512x256 texture.
        graphics.blit(RenderPipelines.GUI_TEXTURED, HEX_BOOK_TEXTURE, 0, 0, 0, 0,
            width, height, width, height, 512, 256);
        callback.cancel();
    }
}
