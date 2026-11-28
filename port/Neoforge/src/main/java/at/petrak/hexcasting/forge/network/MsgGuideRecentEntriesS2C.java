package at.petrak.hexcasting.forge.network;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.interop.modonomicon.HexGuideClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;

import java.util.List;

public record MsgGuideRecentEntriesS2C(List<Identifier> entries) implements CustomPacketPayload {
    public static final int MAX_ENTRIES = 256;
    public static final Type<MsgGuideRecentEntriesS2C> TYPE = new Type<>(HexAPI.modLoc("guide_recent_entries"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MsgGuideRecentEntriesS2C> STREAM_CODEC =
        StreamCodec.composite(Identifier.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ENTRIES)).cast(),
            MsgGuideRecentEntriesS2C::entries, MsgGuideRecentEntriesS2C::new);

    private static List<Identifier> current = List.of();

    public static List<Identifier> current() {
        return current;
    }

    public static void clear() {
        current = List.of();
    }

    public void handle() {
        if (current.equals(entries)) return;
        current = List.copyOf(entries);
        if (ModList.get().isLoaded("modonomicon")) HexGuideClient.recentEntriesChanged();
    }

    @Override
    public Type<MsgGuideRecentEntriesS2C> type() {
        return TYPE;
    }
}
