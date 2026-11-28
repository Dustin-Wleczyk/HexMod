package at.petrak.hexcasting.forge.network;

import at.petrak.hexcasting.common.msgs.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Original protocol/channels, restored with each payload implementation. */
public class ForgePacketHandler {
    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent event) -> {
            var registrar = event.registrar("1");
            registrar.playToClient(MsgBrainsweepAck.TYPE,MsgBrainsweepAck.STREAM_CODEC,(message,context)->message.handle());
            registrar.optional().playToClient(MsgGuideVisibilityS2C.TYPE, MsgGuideVisibilityS2C.STREAM_CODEC,
                (message, context) -> message.handle());
            registrar.optional().playToClient(MsgGuideRecentEntriesS2C.TYPE, MsgGuideRecentEntriesS2C.STREAM_CODEC,
                (message, context) -> message.handle());
            registrar.playToClient(MsgGuidebookRecipesS2C.TYPE, MsgGuidebookRecipesS2C.STREAM_CODEC, (message, context) -> message.handle());
            registrar.playToClient(MsgNewWallScrollS2C.TYPE,MsgNewWallScrollS2C.STREAM_CODEC,(message,context)->message.handle());
            registrar.playToClient(MsgRecalcWallScrollDisplayS2C.TYPE,MsgRecalcWallScrollDisplayS2C.STREAM_CODEC,(message,context)->message.handle());
            registrar.playToServer(MsgShiftScrollC2S.TYPE,MsgShiftScrollC2S.STREAM_CODEC,
                (message,context) -> message.handle(context.player().level().getServer(),(net.minecraft.server.level.ServerPlayer)context.player()));
            registrar.playToClient(MsgAltioraUpdateAck.TYPE,MsgAltioraUpdateAck.STREAM_CODEC,(message,context) -> message.handle());
            registrar.playToClient(MsgSentinelStatusUpdateAck.TYPE,MsgSentinelStatusUpdateAck.STREAM_CODEC,(message,context) -> message.handle());
            registrar.playToClient(MsgPigmentUpdateAck.TYPE,MsgPigmentUpdateAck.STREAM_CODEC,(message,context) -> message.handle());
            registrar.playToClient(MsgBeepS2C.TYPE, MsgBeepS2C.STREAM_CODEC, (message, context) -> message.handle());
            registrar.playToServer(MsgNewSpellPatternC2S.TYPE, MsgNewSpellPatternC2S.STREAM_CODEC,
                (message, context) -> message.handle(context.player().level().getServer(), (net.minecraft.server.level.ServerPlayer) context.player()));
            registrar.playToClient(MsgOpenSpellGuiS2C.TYPE, MsgOpenSpellGuiS2C.STREAM_CODEC, (message, context) -> message.handle());
            registrar.playToClient(MsgNewSpellPatternS2C.TYPE, MsgNewSpellPatternS2C.STREAM_CODEC, (message, context) -> message.handle());
            registrar.playToClient(MsgNewSpiralPatternsS2C.TYPE, MsgNewSpiralPatternsS2C.STREAM_CODEC, (message, context) -> message.handle());
            registrar.playToClient(MsgClearSpiralPatternsS2C.TYPE, MsgClearSpiralPatternsS2C.STREAM_CODEC, (message, context) -> message.handle());

            registrar.playToClient(MsgCastParticleS2C.TYPE, MsgCastParticleS2C.STREAM_CODEC,
                    (message, context) -> message.handle());
        });
    }
}
