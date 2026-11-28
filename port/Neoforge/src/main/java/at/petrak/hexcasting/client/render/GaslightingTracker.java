package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.resources.Identifier;

/** Original slow four-frame variant cycle shared by quenched blocks, shards, and the quenched staff. */
public final class GaslightingTracker {
    public static final Identifier GASLIGHTING_PRED=HexAPI.modLoc("variant");
    private static int amount,cooldown=40;
    private GaslightingTracker(){}
    public static int getGaslightingAmount(){cooldown=40;return amount;}
    public static void postFrameCheckRendered(){if(cooldown>0)cooldown--;else amount++;}
}
