package at.petrak.hexcasting.common.entities;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.HexSounds;
import at.petrak.hexcasting.common.msgs.MsgNewWallScrollS2C;
import at.petrak.hexcasting.common.msgs.MsgRecalcWallScrollDisplayS2C;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EntityWallScroll extends HangingEntity {
    private static final EntityDataAccessor<Boolean> SHOWS_STROKE_ORDER = SynchedEntityData.defineId(
        EntityWallScroll.class,
        EntityDataSerializers.BOOLEAN);

    public ItemStack scroll = ItemStack.EMPTY;
    @Nullable
    public HexPattern pattern;
    public boolean isAncient;
    public int blockSize = 1;

    public EntityWallScroll(EntityType<? extends EntityWallScroll> type, Level world) {
        super(type, world);
        this.pos = BlockPos.ZERO;
    }

    public EntityWallScroll(Level world, BlockPos pos, Direction dir, ItemStack scroll, boolean showStrokeOrder,
        int blockSize) {
        super(HexEntities.WALL_SCROLL.get(), world, pos);
        this.setDirection(dir);
        this.blockSize = blockSize;

        this.entityData.set(SHOWS_STROKE_ORDER, showStrokeOrder);
        this.scroll = scroll;
        this.recalculateDisplay();
        this.recalculateBoundingBox();
    }

    public void recalculateDisplay() {
        this.pattern = scroll.get(HexDataComponents.PATTERN.get());
        this.isAncient = scroll.has(HexDataComponents.ACTION.get());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHOWS_STROKE_ORDER, false);
    }

    public boolean getShowsStrokeOrder() {
        return this.entityData.get(SHOWS_STROKE_ORDER);
    }

    public void setShowsStrokeOrder(boolean b) {
        this.entityData.set(SHOWS_STROKE_ORDER, b);
    }

    @Override
    protected AABB calculateBoundingBox(BlockPos pos, Direction p_direction) {
        float f = 0.46875F;
        Vec3 vec3 = Vec3.atCenterOf(pos).relative(p_direction, -0.46875);
        double d0 = blockSize % 2 == 0 ? 0.5 : 0.0;
        Direction direction = p_direction.getCounterClockWise();
        Vec3 vec31 = vec3.relative(direction, d0).relative(Direction.UP, d0);
        Direction.Axis direction$axis = p_direction.getAxis();
        double d2 = direction$axis == Direction.Axis.X ? 0.0625 : blockSize;
        double d3 = blockSize;
        double d4 = direction$axis == Direction.Axis.Z ? 0.0625 : blockSize;
        return AABB.ofSize(vec31, d2, d3, d4);
    }

    @Override
    public void dropItem(ServerLevel level, @Nullable Entity pBrokenEntity) {
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) {
            this.playSound(SoundEvents.PAINTING_BREAK, 1.0F, 1.0F);
            if (pBrokenEntity instanceof Player player) {
                if (player.getAbilities().instabuild) {
                    return;
                }
            }

            this.spawnAtLocation(level, this.scroll);
        }
    }

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand, Vec3 pVec) {
        var handStack = pPlayer.getItemInHand(pHand);
        if (handStack.is(HexItems.AMETHYST_DUST.get()) && !this.getShowsStrokeOrder()) {
            if (!pPlayer.getAbilities().instabuild) {
                handStack.shrink(1);
            }
            this.setShowsStrokeOrder(true);

            pPlayer.level().playSound(pPlayer, this, HexSounds.SCROLL_DUST.value(), SoundSource.PLAYERS, 1f, 1f);

            if (pPlayer.level() instanceof ServerLevel slevel) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(slevel,null,getX(),getY(),getZ(),32.0,
                        new MsgRecalcWallScrollDisplayS2C(this.getId(), true));
            } else {
                // Beat the packet roundtrip to the punch to get a quicker visual
                this.recalculateDisplay();
            }
            return InteractionResult.SUCCESS;
        }
        return super.interact(pPlayer, pHand, pVec);
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.PAINTING_PLACE, 1.0F, 1.0F);
    }

    @Override
    @SuppressWarnings("unchecked") // Common client payload listener is also implemented by the game listener.
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return (Packet<ClientGamePacketListener>) (Packet<?>) new net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket(
            new MsgNewWallScrollS2C(new ClientboundAddEntityPacket(this, this.getDirection().get3DDataValue(), this.getPos()),
                pos, getDirection(), scroll, getShowsStrokeOrder(), blockSize));
    }

    public void readSpawnData(BlockPos pos, Direction dir, ItemStack scrollItem,
        boolean showsStrokeOrder, int blockSize) {
        this.pos = pos;
        this.scroll = scrollItem;
        this.blockSize = blockSize;

        this.setDirection(dir);
        this.setShowsStrokeOrder(showsStrokeOrder);

        this.recalculateDisplay();
        this.recalculateBoundingBox();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putByte("direction", (byte) getDirection().ordinal());
        output.store("scroll", ItemStack.CODEC, scroll);
        output.putBoolean("showsStrokeOrder", getShowsStrokeOrder());
        output.putInt("blockSize", blockSize);
        super.addAdditionalSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        scroll = input.read("scroll", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        blockSize = input.getIntOr("blockSize", 1);
        int ordinal = input.getByteOr("direction", (byte) Direction.SOUTH.ordinal());
        var direction = ordinal >= 0 && ordinal < Direction.values().length ? Direction.values()[ordinal] : Direction.SOUTH;
        if (direction.getAxis().isVertical()) direction = Direction.SOUTH;
        setDirection(direction);
        setShowsStrokeOrder(input.getBooleanOr("showsStrokeOrder", false));
        recalculateDisplay();
        recalculateBoundingBox();
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return this.scroll.copy();
    }
}
