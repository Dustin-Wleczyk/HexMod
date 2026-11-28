package at.petrak.hexcasting.common.impl;
import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import java.util.function.Consumer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.Vec3;
import at.petrak.hexcasting.forge.casting.BrainsweepData;
import at.petrak.hexcasting.forge.casting.CastingPlayerData;
import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.addldata.ADHexHolder;
import at.petrak.hexcasting.api.pigment.ColorProvider;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.player.Sentinel;
import at.petrak.hexcasting.api.casting.eval.ResolvedPattern;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.forge.cap.HexCapabilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.UUID;
import java.util.List;
import net.minecraft.world.phys.Vec3;
/** Original API implementations restored with each dependency group. */
public class HexAPIImpl implements HexAPI {
    private static final at.petrak.hexcasting.api.casting.CastingRegistries CASTING_REGISTRIES =
        new at.petrak.hexcasting.api.casting.CastingRegistries(
            () -> at.petrak.hexcasting.common.lib.hex.HexActions.REGISTRY,
            () -> at.petrak.hexcasting.common.lib.hex.HexIotaTypes.REGISTRY,
            () -> at.petrak.hexcasting.common.lib.hex.HexEvalSounds.REGISTRY,
            () -> at.petrak.hexcasting.common.lib.hex.HexImageComponents.REGISTRY,
            () -> at.petrak.hexcasting.common.lib.hex.HexContinuationTypes.REGISTRY,
            at.petrak.hexcasting.common.casting.PatternRegistryManifest::matchPattern,
            color -> at.petrak.hexcasting.common.lib.HexItems.DYE_PIGMENTS.get(color).get(),
            () -> at.petrak.hexcasting.common.lib.HexItems.DEFAULT_PIGMENT.get(),
            () -> at.petrak.hexcasting.common.lib.HexItems.ANCIENT_PIGMENT.get());

    @Override
    public at.petrak.hexcasting.api.casting.CastingRegistries castingRegistries() {
        return CASTING_REGISTRIES;
    }

    @Override
    public void sendParticleSpray(ServerLevel level, at.petrak.hexcasting.api.casting.ParticleSpray spray, FrozenPigment pigment) {
        sendPacketNear(level, spray.getPos(), 128.0, new at.petrak.hexcasting.common.msgs.MsgCastParticleS2C(spray, pigment));
    }

    @Override
    public ItemStack patternHoverScroll(at.petrak.hexcasting.api.casting.math.HexPattern pattern) {
        var item = at.petrak.hexcasting.common.lib.HexItems.SCROLL_MEDIUM.get();
        var stack = new ItemStack(item);
        item.writeDatum(stack, new at.petrak.hexcasting.api.casting.iota.PatternIota(pattern));
        return stack;
    }

    @Override
    public void applyMishapDamage(net.minecraft.world.entity.LivingEntity entity,
                                  net.minecraft.world.damagesource.DamageSource source, float amount) {
        at.petrak.hexcasting.forge.casting.MishapDamage.hurt(entity, source, amount);
    }

    @Override
    public void failedGreatSpell(ServerPlayer player) {
        at.petrak.hexcasting.api.advancements.HexAdvancementTriggers.FAIL_GREAT_SPELL_TRIGGER.get().trigger(player);
    }

    private static final ConcurrentMap<EntityType<?>, Consumer<?>> SPECIAL_BRAINSWEEPS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<EntityType<?>, EntityVelocityGetter<?>> SPECIAL_VELOCITIES = new ConcurrentHashMap<>();

    @Override public @Nullable Sentinel getSentinel(ServerPlayer player) {
        return CastingPlayerData.getSentinel(player);
    }

    @Override public @Nullable ADMediaHolder findMediaHolder(ItemStack stack) {
        return stack.getCapability(HexCapabilities.Item.MEDIA);
    }

    @Override public @Nullable ADIotaHolder findIotaHolder(ItemStack stack) {
        return stack.getCapability(HexCapabilities.Item.IOTA);
    }

    @Override public @Nullable ADHexHolder findHexHolder(ItemStack stack) {
        return stack.getCapability(HexCapabilities.Item.STORED_HEX);
    }

    @Override public @Nullable ColorProvider findPigment(ItemStack stack, UUID owner) {
        var pigment = stack.getCapability(HexCapabilities.Item.COLOR);
        return pigment == null ? null : pigment.provideColor(owner);
    }

    @Override public FrozenPigment getColorizer(Player player) {
        return CastingPlayerData.getPigment(player);
    }

    @Override public FrozenPigment setPigment(ServerPlayer player, FrozenPigment pigment) {
        return CastingPlayerData.setPigment(player, pigment);
    }

    @Override public CastingVM getStaffcastVM(ServerPlayer player, InteractionHand hand) {
        return CastingPlayerData.getStaffcastVM(player, hand);
    }

    @Override public void setStaffcastImage(ServerPlayer player, CastingImage image) {
        CastingPlayerData.setStaffcastImage(player, image);
    }

    @Override public void setPatterns(ServerPlayer player, List<ResolvedPattern> patterns) {
        CastingPlayerData.setPatterns(player, patterns);
    }

    @Override public void sendPacketToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override public void sendPacketTracking(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    @Override public void sendPacketNear(ServerLevel level, Vec3 position, double radius, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersNear(level, null, position.x, position.y, position.z, radius, payload);
    }
    @Override public Vec3 getEntityLookDirSpecial(Entity entity) {
        var lookDir = entity.getLookAngle();
        if (entity instanceof AbstractHurtingProjectile || entity instanceof ShulkerBullet) {
            // couldn't find a report but these are bugged differently than other projectiles
            lookDir = new Vec3(-1 * lookDir.x, lookDir.y, -1 * lookDir.z);
        } else if (entity instanceof Projectile) {
            // https://bugs.mojang.com/browse/MC/issues/MC-112474
            lookDir = new Vec3(-1 * lookDir.x, -1 * lookDir.y, lookDir.z);
        } else if (entity instanceof Phantom) {
            // https://bugs.mojang.com/browse/MC/issues/MC-134707
            lookDir = new Vec3(lookDir.x, -1 * lookDir.y, lookDir.z);
        }
        return lookDir;
    }

    @Override public <T extends Entity> void registerSpecialVelocityGetter(EntityType<T> key,
        EntityVelocityGetter<T> getter) {
        if (SPECIAL_VELOCITIES.containsKey(key)) {
            HexAPI.LOGGER.warn("A special velocity getter was already registered to {}, clobbering it!",
                key.toString());
        }
        SPECIAL_VELOCITIES.put(key, getter);
    }

    @Override
    public Vec3 getEntityVelocitySpecial(Entity entity) {
        EntityType<?> type = entity.getType();
        if (SPECIAL_VELOCITIES.containsKey(type)) {
            var velGetter = SPECIAL_VELOCITIES.get(type);
            var erasedGetter = (EntityVelocityGetter) velGetter;
            return erasedGetter.getVelocity(entity);
        }
        return entity.getDeltaMovement();
    }

    //region brainsweeping

    @Override
    public <T extends Mob> void registerCustomBrainsweepingBehavior(EntityType<T> key, Consumer<T> hook) {
        if (SPECIAL_BRAINSWEEPS.containsKey(key)) {
            HexAPI.LOGGER.warn("A special brainsweep hook was already registered to {}, clobbering it!",
                key.toString());
        }
        SPECIAL_BRAINSWEEPS.put(key, hook);
    }

    @Override
    public <T extends Mob> Consumer<T> getBrainsweepBehavior(EntityType<T> mobType) {
        var behavior = SPECIAL_BRAINSWEEPS.getOrDefault(mobType, this.defaultBrainsweepingBehavior());
        return (Consumer<T>) behavior;
    }

    @Override
    public Consumer<Mob> defaultBrainsweepingBehavior() {
        return mob -> {
            mob.removeFreeWill();

            // TODO: do we add this?
//            if (mob instanceof InventoryCarrier inv) {
//                inv.getInventory().removeAllItems().forEach(mob::spawnAtLocation);
//            }
        };
    }

    @Override
    public void brainsweep(Mob mob) {
        var behavior = this.getBrainsweepBehavior((EntityType<? extends Mob>) mob.getType());
        ((Consumer<Mob>) behavior).accept(mob);
        BrainsweepData.setBrainswept(mob);
    }

    @Override
    public boolean isBrainswept(Mob mob) {
        return BrainsweepData.isBrainswept(mob);
    }

}
