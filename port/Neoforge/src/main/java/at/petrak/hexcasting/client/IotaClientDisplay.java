package at.petrak.hexcasting.client;

import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;

/** Original width-limited iota rendering, isolated from dedicated-server types. */
public final class IotaClientDisplay {
    public static FormattedCharSequence displayWithMaxWidth(Iota iota, int maxWidth, Font font) {
        return at.petrak.hexcasting.api.client.IotaClientDisplay.displayWithMaxWidth(iota, maxWidth, font);
    }

}
