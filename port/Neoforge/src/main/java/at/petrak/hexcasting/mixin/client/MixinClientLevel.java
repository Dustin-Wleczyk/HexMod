package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.common.particles.ConjureParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

/** Restores the original client-side purple conjure motes around budding amethyst. */
@Mixin(ClientLevel.class)
public abstract class MixinClientLevel {
    @Inject(
        method = "doAnimateTick(IIIILnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos$MutableBlockPos;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;animateTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"),
        locals = LocalCapture.CAPTURE_FAILSOFT
    )
    private void hexcasting$spawnBuddingAmethystParticles(
        int originX,
        int originY,
        int originZ,
        int radius,
        RandomSource random,
        Block markerParticleTarget,
        BlockPos.MutableBlockPos pos,
        CallbackInfo ci,
        int x,
        int y,
        int z,
        BlockState state
    ) {
        if (!state.is(Blocks.BUDDING_AMETHYST)) return;

        var level = (ClientLevel) (Object) this;
        var options = new ConjureParticleOptions(0x8932b8);
        var center = Vec3.atCenterOf(pos);
        for (Direction direction : Direction.values()) {
            int dx = direction.getStepX();
            int dy = direction.getStepY();
            int dz = direction.getStepZ();
            int count = random.nextInt(10) / 5;
            for (int i = 0; i < count; i++) {
                double px = center.x + (dx == 0 ? Mth.nextDouble(random, -0.5D, 0.5D) : dx * 0.55D);
                double py = center.y + (dy == 0 ? Mth.nextDouble(random, -0.5D, 0.5D) : dy * 0.55D);
                double pz = center.z + (dz == 0 ? Mth.nextDouble(random, -0.5D, 0.5D) : dz * 0.55D);
                level.addParticle(options, px, py, pz, 0, 0, 0);
            }
        }
    }
}
