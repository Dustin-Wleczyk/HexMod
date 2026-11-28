package at.petrak.hexcasting.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Nuke the brain at the source
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @Inject(method = "getBrain", at = @At("RETURN"))
    private void removeBrain(CallbackInfoReturnable<Brain<?>> cir) {
        var self = (LivingEntity) (Object) this;
        if (self instanceof Mob mob && at.petrak.hexcasting.forge.casting.BrainsweepData.isBrainswept(mob)) {
            var brain = cir.getReturnValue();
            brain.removeAllBehaviors();
            // The returned Brain is mutated in place; no cancellation/return replacement is needed.
        }
    }
}
