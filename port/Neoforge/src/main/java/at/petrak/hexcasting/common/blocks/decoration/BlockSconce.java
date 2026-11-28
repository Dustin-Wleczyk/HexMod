package at.petrak.hexcasting.common.blocks.decoration;

import at.petrak.hexcasting.common.particles.ConjureParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Original six-way, waterloggable amethyst light with its chime and conjure particle animation. */
public class BlockSconce extends AmethystBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING=BlockStateProperties.FACING;
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    private static final VoxelShape UP=Block.box(4,0,4,12,1,12),DOWN=Block.box(4,15,4,12,16,12),
        NORTH=Block.box(4,4,15,12,12,16),SOUTH=Block.box(4,4,0,12,12,1),WEST=Block.box(15,4,4,16,12,12),EAST=Block.box(0,4,4,1,12,12);
    public BlockSconce(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(WATERLOGGED,false).setValue(FACING,Direction.UP));}
    @Override public FluidState getFluidState(BlockState state){return state.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(state);}
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return switch(state.getValue(FACING)){case UP->UP;case DOWN->DOWN;case NORTH->NORTH;case SOUTH->SOUTH;case EAST->EAST;case WEST->WEST;};}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){super.createBlockStateDefinition(builder);builder.add(FACING,WATERLOGGED);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        FluidState fluid=context.getLevel().getFluidState(context.getClickedPos());
        return defaultBlockState().setValue(FACING,context.getClickedFace()).setValue(WATERLOGGED,fluid.is(FluidTags.WATER)&&fluid.getAmount()==8);
    }
    @Override protected BlockState updateShape(BlockState state,net.minecraft.world.level.LevelReader level,net.minecraft.world.level.ScheduledTickAccess ticks,BlockPos pos,Direction direction,BlockPos adjacentPos,BlockState adjacent,RandomSource random){
        if(state.getValue(WATERLOGGED))ticks.scheduleTick(pos,Fluids.WATER,Fluids.WATER.getTickDelay(level));
        return super.updateShape(state,level,ticks,pos,direction,adjacentPos,adjacent,random);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource rand){
        if(rand.nextFloat()>=.8f)return;
        double x=pos.getX()+.5,y=pos.getY()+.5,z=pos.getZ()+.5;
        double dx=switch(state.getValue(FACING)){case EAST->rand.triangle(.01,.05);case WEST->rand.triangle(-.01,-.05);default->rand.triangle(-.01,.01);};
        double dy=switch(state.getValue(FACING)){case UP->rand.triangle(.01,.05);case DOWN->rand.triangle(-.01,-.05);default->rand.triangle(-.01,.01);};
        double dz=switch(state.getValue(FACING)){case SOUTH->rand.triangle(.01,.05);case NORTH->rand.triangle(-.01,-.05);default->rand.triangle(-.01,.01);};
        int[] colors={0xff6f4fab,0xffb38ef3,0xffcfa0f3,0xffcfa0f3,0xfffffdd5};
        level.addParticle(new ConjureParticleOptions(colors[rand.nextInt(colors.length)]),x,y,z,dx,dy,dz);
        if(rand.nextFloat()<.08f)level.playLocalSound(x,y,z,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1f,.5f+rand.nextFloat()*1.2f,false);
    }
}
