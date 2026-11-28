package at.petrak.hexcasting.common.blocks;

import at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay;
import at.petrak.hexcasting.common.particles.ConjureParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Original invisible backing block for the client-rendered, flickering quenched-allay model. */
public class BlockQuenchedAllay extends Block implements EntityBlock {
    public static final int VARIANTS=4;
    public BlockQuenchedAllay(Properties properties){super(properties);}
    @Override public @Nullable BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new BlockEntityQuenchedAllay(this,pos,state);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource rand){
        var options=new ConjureParticleOptions(0x8932b8);var center=Vec3.atCenterOf(pos);
        for(Direction direction:Direction.values()){
            int dx=direction.getStepX(),dy=direction.getStepY(),dz=direction.getStepZ();
            int count=rand.nextInt(10)/4;
            for(int i=0;i<count;i++){
                double x=center.x+(dx==0?Mth.nextDouble(rand,-.5,.5):dx*.55);
                double y=center.y+(dy==0?Mth.nextDouble(rand,-.5,.5):dy*.55);
                double z=center.z+(dz==0?Mth.nextDouble(rand,-.5,.5):dz*.55);
                double speed=Mth.nextDouble(rand,0,.01);
                level.addParticle(options,x,y,z,speed*dx,speed*dy,speed*dz);
            }
        }
    }
}
