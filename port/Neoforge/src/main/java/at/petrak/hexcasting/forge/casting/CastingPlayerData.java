package at.petrak.hexcasting.forge.casting;

import at.petrak.hexcasting.api.casting.eval.ResolvedPattern;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.player.Sentinel;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** NeoForge implementation of the original player casting persistence methods. */
public final class CastingPlayerData {
    public static final String TAG_VM = "hexcasting:spell_harness";
    public static final String TAG_PATTERNS = "hexcasting:spell_patterns";
    public static final String TAG_PIGMENT = "hexcasting:pigment";
    private CastingPlayerData() {}
    public static at.petrak.hexcasting.api.casting.eval.vm.CastingVM getStaffcastVM(ServerPlayer player, net.minecraft.world.InteractionHand hand) {
        return new at.petrak.hexcasting.api.casting.eval.vm.CastingVM(getImage(player), new at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv(player, hand));
    }
    public static CastingImage getImage(ServerPlayer player) {
        var tag = player.getPersistentData().get(TAG_VM);
        return tag == null ? new CastingImage() : CastingImage.getCODEC().parse(
            RegistryOps.create(NbtOps.INSTANCE, player.registryAccess()), tag).getOrThrow();
    }
    public static void setStaffcastImage(ServerPlayer player, CastingImage image) {
        if (image == null) player.getPersistentData().remove(TAG_VM);
        else player.getPersistentData().put(TAG_VM, CastingImage.getCODEC().encodeStart(
            RegistryOps.create(NbtOps.INSTANCE, player.registryAccess()), image).getOrThrow());
    }
    public static List<ResolvedPattern> getPatternsSavedInUi(ServerPlayer player) {
        var tag = player.getPersistentData().get(TAG_PATTERNS);
        return tag == null ? List.of() : ResolvedPattern.CODEC.listOf().parse(
            RegistryOps.create(NbtOps.INSTANCE, player.registryAccess()), tag).getOrThrow();
    }
    public static void setPatterns(ServerPlayer player, List<ResolvedPattern> patterns) {
        player.getPersistentData().put(TAG_PATTERNS, ResolvedPattern.CODEC.listOf().encodeStart(
            RegistryOps.create(NbtOps.INSTANCE, player.registryAccess()), patterns).getOrThrow());
    }
    public static void clearCastingData(ServerPlayer player) {
        player.getPersistentData().remove(TAG_VM);
        player.getPersistentData().remove(TAG_PATTERNS);
    }
    public static FrozenPigment getPigment(Player player) {
        return FrozenPigment.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, player.registryAccess()),
            player.getPersistentData().getCompoundOrEmpty(TAG_PIGMENT)).getOrThrow();
    }
    public static FrozenPigment setPigment(Player player, FrozenPigment pigment) {
        var old = getPigment(player);
        if (pigment == null) player.getPersistentData().remove(TAG_PIGMENT);
        else player.getPersistentData().put(TAG_PIGMENT, FrozenPigment.CODEC.encodeStart(
            RegistryOps.create(NbtOps.INSTANCE, player.registryAccess()), pigment).getOrThrow());
        if(player instanceof ServerPlayer serverPlayer)
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(serverPlayer,
                new at.petrak.hexcasting.forge.network.MsgPigmentUpdateAck(getPigment(player)));
        return old;
    }
    public static Sentinel getSentinel(@org.jetbrains.annotations.Nullable Player player) {
        if(player==null)return null;
        var tag = player.getPersistentData();
        if (!tag.getBooleanOr("hexcasting:sentinel_exists", false)) return null;
        var pos = readPersistentVector(tag,"hexcasting:sentinel_position");
        return new Sentinel(tag.getBooleanOr("hexcasting:sentinel_extends_range", false), pos,
            ResourceKey.create(Registries.DIMENSION, Identifier.parse(tag.getStringOr("hexcasting:sentinel_dimension", "minecraft:overworld"))));
    }
    public static void setSentinel(@org.jetbrains.annotations.Nullable Player player,@org.jetbrains.annotations.Nullable Sentinel sentinel) {
        if(player==null)return;
        var tag=player.getPersistentData();
        tag.putBoolean("hexcasting:sentinel_exists",sentinel!=null);
        if(sentinel!=null) {
            tag.putBoolean("hexcasting:sentinel_extends_range",sentinel.extendsRange());
            writePersistentVector(tag,"hexcasting:sentinel_position",sentinel.position());
            tag.putString("hexcasting:sentinel_dimension",sentinel.dimension().identifier().toString());
        } else {
            tag.remove("hexcasting:sentinel_extends_range");tag.remove("hexcasting:sentinel_position");tag.remove("hexcasting:sentinel_dimension");
        }
        if(player instanceof ServerPlayer serverPlayer)
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(serverPlayer,
                new at.petrak.hexcasting.forge.network.MsgSentinelStatusUpdateAck(sentinel));
    }
    static void writePersistentVector(net.minecraft.nbt.CompoundTag tag,String key,Vec3 value) {
        var coordinates=new net.minecraft.nbt.CompoundTag();
        coordinates.putDouble("x",value.x);coordinates.putDouble("y",value.y);coordinates.putDouble("z",value.z);
        tag.put(key,coordinates);
    }
    static Vec3 readPersistentVector(net.minecraft.nbt.CompoundTag tag,String key) {
        var value=tag.get(key);
        if(value instanceof net.minecraft.nbt.CompoundTag coordinates) {
            if(!coordinates.contains("x") || !coordinates.contains("y") || !coordinates.contains("z"))return Vec3.ZERO;
            return new Vec3(coordinates.getDoubleOr("x",0),coordinates.getDoubleOr("y",0),coordinates.getDoubleOr("z",0));
        }
        // Compatibility with the interim 26.3 list writer; original worlds use compounds.
        if(value instanceof net.minecraft.nbt.ListTag coordinates)
            return new Vec3(coordinates.getDoubleOr(0,0),coordinates.getDoubleOr(1,0),coordinates.getDoubleOr(2,0));
        return Vec3.ZERO;
    }
    public static void setFlight(ServerPlayer player,at.petrak.hexcasting.api.player.FlightAbility flight) {
        var tag=player.getPersistentData();
        tag.putBoolean("hexcasting:flight_allowed",flight!=null);
        if(flight!=null) {
            tag.putInt("hexcasting:flight_time",flight.timeLeft());
            writePersistentVector(tag,"hexcasting:flight_origin",flight.origin());
            tag.putString("hexcasting:flight_dimension",flight.dimension().identifier().toString());
            tag.putDouble("hexcasting:flight_radius",flight.radius());
        } else {
            tag.remove("hexcasting:flight_time");tag.remove("hexcasting:flight_origin");
            tag.remove("hexcasting:flight_dimension");tag.remove("hexcasting:flight_radius");
        }
    }
    public static at.petrak.hexcasting.api.player.FlightAbility getFlight(ServerPlayer player) {
        var tag=player.getPersistentData();
        if(!tag.getBooleanOr("hexcasting:flight_allowed",false))return null;
        return new at.petrak.hexcasting.api.player.FlightAbility(tag.getIntOr("hexcasting:flight_time",0),
            ResourceKey.create(Registries.DIMENSION,Identifier.parse(tag.getStringOr("hexcasting:flight_dimension","minecraft:overworld"))),
            readPersistentVector(tag,"hexcasting:flight_origin"),tag.getDoubleOr("hexcasting:flight_radius",0));
    }
    public static at.petrak.hexcasting.api.player.AltioraAbility getAltiora(Player player) {
        var tag=player.getPersistentData();
        return tag.getBooleanOr("hexcasting:altiora_allowed",false)
            ? new at.petrak.hexcasting.api.player.AltioraAbility(tag.getIntOr("hexcasting:altiora_grace_period",0)):null;
    }
    public static void setAltiora(Player player,at.petrak.hexcasting.api.player.AltioraAbility ability) {
        var tag=player.getPersistentData();tag.putBoolean("hexcasting:altiora_allowed",ability!=null);
        if(ability!=null)tag.putInt("hexcasting:altiora_grace_period",ability.gracePeriod());
        else tag.remove("hexcasting:altiora_allowed");
        var attribute=player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.GLIDING_FLIGHT);
        var id=at.petrak.hexcasting.api.HexAPI.modLoc("altiora");
        if(attribute!=null) {
            if(ability!=null && !attribute.hasModifier(id))attribute.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id,1,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            else if(ability==null)attribute.removeModifier(id);
        }
        if(player instanceof ServerPlayer serverPlayer)
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(serverPlayer,
                new at.petrak.hexcasting.forge.network.MsgAltioraUpdateAck(ability));
    }
}
