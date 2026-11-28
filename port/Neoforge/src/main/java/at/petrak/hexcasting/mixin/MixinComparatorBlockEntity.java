package at.petrak.hexcasting.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The lens reads comparator output on the client; vanilla only saves this field to disk. */
@Mixin(ComparatorBlockEntity.class)
public abstract class MixinComparatorBlockEntity extends BlockEntity {
    @Shadow private int output;
    @Unique private int hexcasting$previousOutput;
    protected MixinComparatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }

    @Inject(method="setOutputSignal",at=@At("HEAD"))
    private void hexcasting$rememberOutput(int value,CallbackInfo ci) { hexcasting$previousOutput=output; }
    @Inject(method="setOutputSignal",at=@At("TAIL"))
    private void hexcasting$syncChangedOutput(int value,CallbackInfo ci) {
        if(output!=hexcasting$previousOutput&&level instanceof ServerLevel)
            level.sendBlockUpdated(getBlockPos(),getBlockState(),getBlockState(),2);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag=new CompoundTag();tag.putInt("OutputSignal",output);return tag;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
