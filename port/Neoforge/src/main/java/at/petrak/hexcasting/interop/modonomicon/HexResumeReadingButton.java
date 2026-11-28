package at.petrak.hexcasting.interop.modonomicon;

import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.platform.ClientServices;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HexResumeReadingButton extends Button.Plain {
    private final Screen owner;

    public HexResumeReadingButton(Screen owner, BookAddress address, int x, int y) {
        super(x, y, 112, 20, Component.translatable("hexcasting.guidebook.resume_reading"),
            button -> BookGuiManager.get().openBook(address), Button.DEFAULT_NARRATION);
        this.owner = owner;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (ClientServices.GUI.getCurrentScreen() == owner) {
            super.extractContents(graphics, mouseX, mouseY, partialTick);
        }
    }
}
