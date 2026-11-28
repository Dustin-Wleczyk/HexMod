package at.petrak.hexcasting.forge.casting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Original upward-facing fluid capability behavior using NeoForge transactions. */
public final class SpellFluidHandlers {
    private SpellFluidHandlers() {}
    public static boolean tryPlaceFluid(Level level, BlockPos pos, Fluid fluid) {
        var handler=level.getCapability(Capabilities.Fluid.BLOCK,pos,Direction.UP);
        if(handler==null)return false;
        return fillBucket(handler,fluid);
    }
    public static boolean fillBucket(ResourceHandler<FluidResource> handler,Fluid fluid) {
        try(var transaction=Transaction.openRoot()) {
            int inserted=handler.insert(FluidResource.of(fluid),FluidType.BUCKET_VOLUME,transaction);
            transaction.commit();
            return inserted>0;
        }
    }
    public static boolean drainAllFluid(Level level,BlockPos pos) {
        var handler=level.getCapability(Capabilities.Fluid.BLOCK,pos,Direction.UP);
        return handler!=null && drainAll(handler);
    }
    public static boolean drainAll(ResourceHandler<FluidResource> handler) {
        try(var transaction=Transaction.openRoot()) {
            boolean any=false;
            for(int index=0;index<handler.size();index++) {
                // Original drain(stack) searches the whole handler for each tank's resource.
                var resource=handler.getResource(index);
                int amount=handler.getAmountAsInt(index);
                if(amount>0 && handler.extract(resource,amount,transaction)>0)any=true;
            }
            transaction.commit();
            return any;
        }
    }
}
