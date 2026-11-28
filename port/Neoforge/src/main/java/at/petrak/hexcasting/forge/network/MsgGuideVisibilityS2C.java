package at.petrak.hexcasting.forge.network;

import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;
import java.util.Set;

public record MsgGuideVisibilityS2C(Set<String> advancements, Set<String> flags) implements CustomPacketPayload {
    public static final Type<MsgGuideVisibilityS2C> TYPE = new Type<>(HexAPI.modLoc("guide_visibility"));
    private static final StreamCodec<RegistryFriendlyByteBuf, Set<String>> STRINGS =
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(1024)).map(Set::copyOf, List::copyOf).cast();
    public static final StreamCodec<RegistryFriendlyByteBuf, MsgGuideVisibilityS2C> STREAM_CODEC =
        StreamCodec.composite(STRINGS, MsgGuideVisibilityS2C::advancements, STRINGS, MsgGuideVisibilityS2C::flags,
            MsgGuideVisibilityS2C::new);

    private static MsgGuideVisibilityS2C current;

    public static boolean isSynced() {
        return current != null;
    }

    public static boolean permits(String advancement, String flag) {
        return current != null && (advancement.isEmpty() || current.advancements.contains(advancement))
            && (flag.isEmpty() || current.flags.contains(flag));
    }

    public static void clear() {
        current = null;
    }

    public void handle() {
        boolean changed = current != null && !equals(current);
        current = this;
        if (changed && net.neoforged.fml.ModList.get().isLoaded("modonomicon")) {
            at.petrak.hexcasting.interop.modonomicon.HexGuideClient.visibilityChanged();
        }
    }

    @Override
    public Type<MsgGuideVisibilityS2C> type() {
        return TYPE;
    }
}
