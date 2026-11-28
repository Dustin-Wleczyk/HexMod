package at.petrak.hexcasting.common.blocks.entity;

import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.common.blocks.BlockQuenchedAllay;
import at.petrak.hexcasting.common.lib.HexBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** No mutable data; this holder exists to attach the original translucent animated BER. */
public class BlockEntityQuenchedAllay extends HexBlockEntity {
    public BlockEntityQuenchedAllay(BlockQuenchedAllay block,BlockPos pos,BlockState state){super(HexBlockEntities.typeForQuenchedAllay(block),pos,state);}
    @Override protected void saveModData(net.minecraft.world.level.storage.ValueOutput output){}
    @Override protected void loadModData(net.minecraft.world.level.storage.ValueInput input){}
}
