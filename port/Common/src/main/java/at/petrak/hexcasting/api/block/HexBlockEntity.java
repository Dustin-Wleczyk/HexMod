package at.petrak.hexcasting.api.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;

/** Original lifecycle/sync contract adapted to 26.3 codec-backed value IO. */
public abstract class HexBlockEntity extends BlockEntity {
    protected HexBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    protected abstract void saveModData(ValueOutput output);
    protected abstract void loadModData(ValueInput input);
    @Override protected void saveAdditional(ValueOutput output) { super.saveAdditional(output);saveModData(output); }
    @Override public void loadAdditional(ValueInput input) { super.loadAdditional(input);loadModData(input); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var output=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,registries);
        saveModData(output);return output.buildResult();
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    public void sync() {
        setChanged();
        if(level!=null) level.sendBlockUpdated(getBlockPos(),getBlockState(),getBlockState(),3);
    }
}
