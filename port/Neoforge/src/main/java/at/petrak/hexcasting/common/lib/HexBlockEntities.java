package at.petrak.hexcasting.common.lib;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.blocks.entity.BlockEntityConjured;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class HexBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> REGISTER=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,HexAPI.MOD_ID);
    public static final Supplier<BlockEntityType<BlockEntityConjured>> CONJURED_TILE=REGISTER.register("conjured",()->
        new BlockEntityType<>(BlockEntityConjured::new,HexBlocks.CONJURED_BLOCK.get(),HexBlocks.CONJURED_LIGHT.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf>> AKASHIC_BOOKSHELF_TILE=REGISTER.register("akashic_bookshelf",()->
        new BlockEntityType<>(at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf::new,HexBlocks.AKASHIC_BOOKSHELF.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.circles.BlockEntitySlate>> SLATE_TILE=REGISTER.register("slate",()->new BlockEntityType<>(at.petrak.hexcasting.common.blocks.circles.BlockEntitySlate::new,HexBlocks.SLATE.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRightClickImpetus>> IMPETUS_RIGHTCLICK_TILE=REGISTER.register("impetus/rightclick",()->new BlockEntityType<>(at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRightClickImpetus::new,HexBlocks.IMPETUS_RIGHTCLICK.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityLookingImpetus>> IMPETUS_LOOK_TILE=REGISTER.register("impetus/look",()->new BlockEntityType<>(at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityLookingImpetus::new,HexBlocks.IMPETUS_LOOK.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRedstoneImpetus>> IMPETUS_REDSTONE_TILE=REGISTER.register("impetus/redstone",()->new BlockEntityType<>(at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRedstoneImpetus::new,HexBlocks.IMPETUS_REDSTONE.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay>> QUENCHED_ALLAY_TILE=REGISTER.register("quenched_allay",()->new BlockEntityType<>(posState(HexBlocks.QUENCHED_ALLAY),HexBlocks.QUENCHED_ALLAY.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay>> QUENCHED_ALLAY_TILES_TILE=REGISTER.register("quenched_allay_tiles",()->new BlockEntityType<>(posState(HexBlocks.QUENCHED_ALLAY_TILES),HexBlocks.QUENCHED_ALLAY_TILES.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay>> QUENCHED_ALLAY_BRICKS_TILE=REGISTER.register("quenched_allay_bricks",()->new BlockEntityType<>(posState(HexBlocks.QUENCHED_ALLAY_BRICKS),HexBlocks.QUENCHED_ALLAY_BRICKS.get()));
    public static final Supplier<BlockEntityType<at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay>> QUENCHED_ALLAY_BRICKS_SMALL_TILE=REGISTER.register("quenched_allay_bricks_small",()->new BlockEntityType<>(posState(HexBlocks.QUENCHED_ALLAY_BRICKS_SMALL),HexBlocks.QUENCHED_ALLAY_BRICKS_SMALL.get()));
    private static net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier<at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay> posState(Supplier<at.petrak.hexcasting.common.blocks.BlockQuenchedAllay> block){return (pos,state)->new at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay(block.get(),pos,state);}
    public static BlockEntityType<at.petrak.hexcasting.common.blocks.entity.BlockEntityQuenchedAllay> typeForQuenchedAllay(at.petrak.hexcasting.common.blocks.BlockQuenchedAllay block){
        if(block==HexBlocks.QUENCHED_ALLAY.get())return QUENCHED_ALLAY_TILE.get();
        if(block==HexBlocks.QUENCHED_ALLAY_TILES.get())return QUENCHED_ALLAY_TILES_TILE.get();
        if(block==HexBlocks.QUENCHED_ALLAY_BRICKS.get())return QUENCHED_ALLAY_BRICKS_TILE.get();
        if(block==HexBlocks.QUENCHED_ALLAY_BRICKS_SMALL.get())return QUENCHED_ALLAY_BRICKS_SMALL_TILE.get();
        throw new IllegalArgumentException("Unknown quenched allay block: "+block);
    }
    public static void register(IEventBus bus) { REGISTER.register(bus); }
}
