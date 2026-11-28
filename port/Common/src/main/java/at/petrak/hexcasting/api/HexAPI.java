package at.petrak.hexcasting.api;

import com.google.common.base.Suppliers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.ChatFormatting;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.castables.SpecialHandler;
import at.petrak.hexcasting.api.casting.eval.ResolvedPattern;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.addldata.ADHexHolder;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.pigment.ColorProvider;
import at.petrak.hexcasting.api.player.Sentinel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import java.util.function.Supplier;
import java.util.UUID;
import java.util.List;
import at.petrak.hexcasting.api.casting.CastingRegistries;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Original API identity helpers. Casting/player methods are restored with their
 * implementations, rather than exposing nonfunctional compatibility stubs.
 */
public interface HexAPI {
    String MOD_ID = "hexcasting";
    Logger LOGGER = LogManager.getLogger(MOD_ID);

    Supplier<HexAPI> INSTANCE = Suppliers.memoize(HexAPI::loadImplementation);
    static HexAPI instance() { return INSTANCE.get(); }

    private static HexAPI loadImplementation() {
        try {
            return java.util.ServiceLoader.load(HexAPI.class, HexAPI.class.getClassLoader())
                .findFirst().orElseGet(() -> new HexAPI() { });
        } catch (java.util.ServiceConfigurationError exception) {
            LOGGER.warn("Unable to load the platform HexAPI provider; using the public API defaults", exception);
            return new HexAPI() { };
        }
    }

    default CastingRegistries castingRegistries() {
        throw new IllegalStateException("No Hex Casting registry provider is installed");
    }

    default void sendParticleSpray(ServerLevel level, ParticleSpray spray, FrozenPigment pigment) { }

    default ItemStack patternHoverScroll(HexPattern pattern) { return ItemStack.EMPTY; }

    default void applyMishapDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity.level() instanceof ServerLevel level) entity.hurtServer(level, source, amount);
    }

    default void failedGreatSpell(ServerPlayer player) { }

    default String getActionI18nKey(ResourceKey<ActionRegistryEntry> action) {
        return "hexcasting.action.%s".formatted(action.identifier().toString());
    }

    default String getSpecialHandlerI18nKey(ResourceKey<SpecialHandler.Factory<?>> action) {
        return "hexcasting.special.%s".formatted(action.identifier().toString());
    }

    default Component getActionI18n(ResourceKey<ActionRegistryEntry> key, boolean isGreat) {
        return Component.translatable(getActionI18nKey(key))
            .withStyle(isGreat ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE);
    }

    default Component getSpecialHandlerI18n(ResourceKey<SpecialHandler.Factory<?>> key) {
        return Component.translatable(getSpecialHandlerI18nKey(key))
            .withStyle(ChatFormatting.LIGHT_PURPLE);
    }


    default net.minecraft.world.phys.Vec3 getEntityLookDirSpecial(Entity entity) { return entity.getLookAngle(); }
    default <T extends Entity> void registerSpecialVelocityGetter(EntityType<T> key, EntityVelocityGetter<T> getter) { }
    default net.minecraft.world.phys.Vec3 getEntityVelocitySpecial(Entity entity) { return entity.getDeltaMovement(); }
    interface EntityVelocityGetter<T extends net.minecraft.world.entity.Entity> { net.minecraft.world.phys.Vec3 getVelocity(T entity); }

    /**
     * Register an entity type to have a custom behavior when getting brainswept.
     * <p>
     * This knocks out the normal behavior; if you want that behavior you should call
     */
    default <T extends Mob> void registerCustomBrainsweepingBehavior(EntityType<T> key, Consumer<T> hook) { }

    /**
     * The default behavior when an entity gets brainswept.
     * <p>
     * Something registered with {@link HexAPI#registerCustomBrainsweepingBehavior} doesn't call this automatically;
     * you can use this to add things on top of the default behavior
     */
    default Consumer<Mob> defaultBrainsweepingBehavior() { return mob -> { }; }

    /**
     * If something special's been returned with {@link HexAPI#registerCustomBrainsweepingBehavior}, return that,
     * otherwise return the default behavior
     */
    default <T extends Mob> Consumer<T> getBrainsweepBehavior(EntityType<T> mobType) { return mob -> { }; }

    /**
     * Brainsweep (flay the mind of) the given mob.
     * <p>
     * This ignores the unbrainsweepable tag.
     */
    default void brainsweep(Mob mob) { }

    default boolean isBrainswept(Mob mob) { return false; }

    /** Returns the player's currently registered sentinel, if any. */
    default @Nullable Sentinel getSentinel(ServerPlayer player) { return null; }

    /** Returns the Hex media capability attached to an item stack, if present. */
    default @Nullable ADMediaHolder findMediaHolder(ItemStack stack) { return null; }

    /** Returns the Iota holder attached to an item stack, if present. */
    default @Nullable ADIotaHolder findIotaHolder(ItemStack stack) { return null; }

    /** Returns the stored Hex holder attached to an item stack, if present. */
    default @Nullable ADHexHolder findHexHolder(ItemStack stack) { return null; }

    /** Resolves an item's owner-specific pigment provider, if present. */
    default @Nullable ColorProvider findPigment(ItemStack stack, UUID owner) { return null; }

    /** Current player pigment. The historical API name is retained for addon source compatibility. */
    default FrozenPigment getColorizer(Player player) { return FrozenPigment.DEFAULT.get(); }

    /** Updates and synchronizes a player's current pigment. */
    default FrozenPigment setPigment(ServerPlayer player, FrozenPigment pigment) { return pigment; }

    /** Creates the persistent VM used by a staff cast for this player and hand. */
    default CastingVM getStaffcastVM(ServerPlayer player, InteractionHand hand) {
        throw new UnsupportedOperationException("Staff casting state requires the NeoForge implementation");
    }

    /** Persists or clears the player's staff-casting VM image. */
    default void setStaffcastImage(ServerPlayer player, @Nullable CastingImage image) {
        // No-op when no platform implementation is installed, matching other optional API setters.
    }

    /** Persists the patterns currently shown in the player's staff UI. */
    default void setPatterns(ServerPlayer player, List<ResolvedPattern> patterns) {
        // No-op when no platform implementation is installed, matching other optional API setters.
    }

    /** Sends a custom payload to one player through the active platform transport. */
    default void sendPacketToPlayer(ServerPlayer player, CustomPacketPayload payload) { }

    /** Sends a custom payload to players tracking an entity through the active platform transport. */
    default void sendPacketTracking(Entity entity, CustomPacketPayload payload) { }

    /** Sends a custom payload to nearby players through the active platform transport. */
    default void sendPacketNear(ServerLevel level, Vec3 position, double radius, CustomPacketPayload payload) { }

    /** Preferred name for {@link #getColorizer(Player)}. */
    default FrozenPigment getPigment(Player player) { return getColorizer(player); }

    static Identifier modLoc(String s) {
        return Identifier.fromNamespaceAndPath(MOD_ID, s);
    }
}
