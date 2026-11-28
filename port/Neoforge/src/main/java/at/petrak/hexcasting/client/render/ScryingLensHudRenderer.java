package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.client.ScryingLensOverlayRegistry;
import at.petrak.hexcasting.common.lib.HexAttributes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.List;

/** Queues the original item-and-text lens readout in the current GUI extraction pipeline. */
@EventBusSubscriber(modid = HexAPI.MOD_ID, value = Dist.CLIENT)
public final class ScryingLensHudRenderer {
    private static volatile int lastSubmittedRows;
    private ScryingLensHudRenderer() {}

    @SubscribeEvent public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || player.getAttributeValue(HexAttributes.SCRY_SIGHT) <= 0
            || player.getAttributeValue(HexAttributes.FEEBLE_MIND) > 0) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        var lines = ScryingLensOverlayRegistry.getLines(level.getBlockState(hit.getBlockPos()), hit.getBlockPos(), player, level, hit.getDirection());
        if (lines.isEmpty()) return;
        lastSubmittedRows = lines.size();
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int maxWidth = (int)(graphics.guiWidth() * .4f);
        var wrapped = new java.util.ArrayList<RenderedLine>(lines.size());
        int height = 8;
        for (var pair : lines) {
            List<FormattedCharSequence> text = mc.font.split(pair.getSecond(), maxWidth);
            wrapped.add(new RenderedLine(pair.getFirst(), text));
            height += mc.font.lineHeight + 6 + Math.max(0, text.size() - 1) * mc.font.lineHeight;
        }
        int x = graphics.guiWidth() / 2 + 8;
        int y = graphics.guiHeight() / 2 - height;
        for (var line : wrapped) {
            if (!line.icon.isEmpty()) graphics.item(line.icon, x, y);
            int tx = line.icon.isEmpty() ? x : x + 18;
            int ty = y + 5;
            for (var text : line.text) {
                graphics.text(mc.font, text, tx, ty, 0xffffffff);
                ty += mc.font.lineHeight;
            }
            y += Math.max(mc.font.lineHeight, line.text.size() * mc.font.lineHeight) + 6;
        }
    }

    private record RenderedLine(ItemStack icon, List<FormattedCharSequence> text) {}
    public static int lastSubmittedRows() { return lastSubmittedRows; }
}
