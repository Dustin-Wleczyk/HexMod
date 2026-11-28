package at.petrak.hexcasting.mixin.accessor;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
/** Reviewed 26.3 replacement for the original removed inGround field. */
@Mixin(AbstractArrow.class)
public interface AccessorAbstractArrow {
    @Invoker("isInGround") boolean hex$isInGround();
}
