package at.petrak.hexcasting.forge.cap;

import at.petrak.hexcasting.forge.network.MsgPigmentUpdateAck;
import at.petrak.hexcasting.forge.network.MsgSentinelStatusUpdateAck;
import at.petrak.hexcasting.forge.casting.CastingPlayerData;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class CapSyncers {
    @SubscribeEvent
    public static void copyDataOnDeath(PlayerEvent.Clone evt) {
        var eitherSidePlayer = evt.getEntity();
        // this apparently defines it in outside scope. the more you know.
        if (!(eitherSidePlayer instanceof ServerPlayer player)) {
            return;
        }

        var eitherSideProto = evt.getOriginal();
        if (!(eitherSideProto instanceof ServerPlayer proto)) {
            return;
        }

        // Copy data from this to new player
        CastingPlayerData.setFlight(player,CastingPlayerData.getFlight(proto));
        CastingPlayerData.setAltiora(player,CastingPlayerData.getAltiora(proto));
        CastingPlayerData.setSentinel(player, CastingPlayerData.getSentinel(proto));
        CastingPlayerData.setPigment(player, CastingPlayerData.getPigment(proto));
        CastingPlayerData.setStaffcastImage(player, CastingPlayerData.getStaffcastVM(proto, InteractionHand.MAIN_HAND).getImage());
        CastingPlayerData.setPatterns(player, CastingPlayerData.getPatternsSavedInUi(proto));
    }

    @SubscribeEvent
    public static void syncDataOnLogin(PlayerEvent.PlayerLoggedInEvent evt) {
        if (!(evt.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        syncSentinel(player);
        syncPigment(player);
        syncAltiora(player);
    }

    @SubscribeEvent
    public static void syncDataOnRejoin(PlayerEvent.PlayerRespawnEvent evt) {
        if (!(evt.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        syncSentinel(player);
        syncPigment(player);
        syncAltiora(player);
    }

    // A dimension transition creates a fresh LocalPlayer with empty client persistent data.
    @SubscribeEvent
    public static void syncDataOnDimensionChange(PlayerEvent.PlayerChangedDimensionEvent evt) {
        if (!(evt.getEntity() instanceof ServerPlayer player)) return;
        syncSentinel(player);
        syncPigment(player);
        syncAltiora(player);
    }

    public static void syncSentinel(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
            new MsgSentinelStatusUpdateAck(CastingPlayerData.getSentinel(player)));
    }

    public static void syncPigment(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
            new MsgPigmentUpdateAck(CastingPlayerData.getPigment(player)));
    }

    public static void syncAltiora(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,new at.petrak.hexcasting.forge.network.MsgAltioraUpdateAck(CastingPlayerData.getAltiora(player)));
    }
}
