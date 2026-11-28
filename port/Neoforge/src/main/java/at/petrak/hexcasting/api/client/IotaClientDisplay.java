package at.petrak.hexcasting.api.client;

import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Client-only Iota text layout helpers for addon screens. */
public final class IotaClientDisplay {
    private IotaClientDisplay() {}

    /**
     * Formats an Iota display within a width, appending an ellipsis when it wraps.
     * Call only from client code; {@link Iota} itself remains safe to load on a dedicated server.
     */
    public static FormattedCharSequence displayWithMaxWidth(Iota iota, int maxWidth, Font font) {
        var splitted = font.split(iota.display(), maxWidth - font.width("..."));
        if (splitted.isEmpty()) return FormattedCharSequence.EMPTY;
        if (splitted.size() == 1) return splitted.getFirst();
        return FormattedCharSequence.fromPair(splitted.getFirst(),
            Component.literal("...").withStyle(ChatFormatting.GRAY).getVisualOrderText());
    }
}
