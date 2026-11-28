package at.petrak.hexcasting.common.blocks.decoration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Original amethyst pillar: the axis follows the clicked face and projectiles ring it. */
public class BlockAmethystDirectional extends DirectionalBlock {
    public BlockAmethystDirectional(Properties properties){super(properties);this.registerDefaultState(this.stateDefinition.any().setValue(FACING,Direction.NORTH));}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){return this.defaultBlockState().setValue(FACING,context.getClickedFace());}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder){builder.add(FACING);}
    @Override protected void onProjectileHit(Level level,BlockState state,BlockHitResult hit,Projectile projectile){
        if(!level.isClientSide()){
            BlockPos pos=hit.getBlockPos();
            level.playSound(null,pos,SoundEvents.AMETHYST_BLOCK_HIT,SoundSource.BLOCKS,1.0f,0.5f+level.getRandom().nextFloat()*1.2f);
            level.playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,1.0f,0.5f+level.getRandom().nextFloat()*1.2f);
        }
    }
}
