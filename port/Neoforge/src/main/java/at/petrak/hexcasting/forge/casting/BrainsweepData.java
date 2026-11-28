package at.petrak.hexcasting.forge.casting;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.forge.network.MsgBrainsweepAck;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Original persistent marker, tracking synchronization, interaction and conversion behavior. */
@EventBusSubscriber(modid=HexAPI.MOD_ID)
public final class BrainsweepData {
    public static final String TAG_BRAINSWEPT="hexcasting:brainswept";
    public static boolean isBrainswept(Mob mob){return mob.getPersistentData().getBooleanOr(TAG_BRAINSWEPT,false);}
    public static void setBrainswept(Mob mob){
        mob.getPersistentData().putBoolean(TAG_BRAINSWEPT,true);
        if(!mob.level().isClientSide())PacketDistributor.sendToPlayersTrackingEntity(mob,MsgBrainsweepAck.of(mob));
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player&&event.getTarget() instanceof Mob mob&&isBrainswept(mob))
            PacketDistributor.sendToPlayer(player,MsgBrainsweepAck.of(mob));
    }
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){
        if(event.getTarget() instanceof Mob mob&&isBrainswept(mob)){event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);}
    }
    @SubscribeEvent public static void conversion(LivingConversionEvent.Post event){
        if(event.getEntity() instanceof Mob original&&event.getOutcome() instanceof Mob outcome&&isBrainswept(original))setBrainswept(outcome);
    }
}
