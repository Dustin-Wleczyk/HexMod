package at.petrak.hexcasting.common.lib;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.blocks.*;
import at.petrak.hexcasting.common.blocks.akashic.*;
import at.petrak.hexcasting.common.blocks.decoration.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class HexBlocks {
    private static final DeferredRegister<Block> REGISTER=DeferredRegister.create(Registries.BLOCK,HexAPI.MOD_ID);
    public static final Supplier<BlockConjured> CONJURED_BLOCK=REGISTER.register("conjured_block",()->new BlockConjured(
        BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc("conjured_block")))
            .mapColor(MapColor.NONE).sound(SoundType.AMETHYST).lightLevel(state->2).noLootTable()
            .isValidSpawn((state,level,pos,type)->false).instabreak().noOcclusion()
            .isSuffocating((state,level,pos)->false).isViewBlocking((state,level,pos,nearPlane)->false)));
    public static final Supplier<BlockConjuredLight> CONJURED_LIGHT=REGISTER.register("conjured_light",()->new BlockConjuredLight(
        BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc("conjured_light")))
            .mapColor(MapColor.NONE).sound(SoundType.AMETHYST).lightLevel(state->15).noLootTable()
            .isValidSpawn((state,level,pos,type)->false).instabreak().pushReaction(PushReaction.POPPED).noCollision()
            .isSuffocating((state,level,pos)->false).isViewBlocking((state,level,pos,nearPlane)->false)));
    public static final Supplier<BlockAkashicLog> EDIFIED_LOG=REGISTER.register("edified_log",()->new BlockAkashicLog(edifiedWoody("edified_log")));
    public static final Supplier<BlockAkashicLog> EDIFIED_LOG_AMETHYST=REGISTER.register("edified_log_amethyst",()->new BlockAkashicLog(edifiedWoody("edified_log_amethyst")));
    public static final Supplier<BlockAkashicLog> EDIFIED_LOG_AVENTURINE=REGISTER.register("edified_log_aventurine",()->new BlockAkashicLog(edifiedWoody("edified_log_aventurine")));
    public static final Supplier<BlockAkashicLog> EDIFIED_LOG_CITRINE=REGISTER.register("edified_log_citrine",()->new BlockAkashicLog(edifiedWoody("edified_log_citrine")));
    public static final Supplier<BlockAkashicLog> EDIFIED_LOG_PURPLE=REGISTER.register("edified_log_purple",()->new BlockAkashicLog(edifiedWoody("edified_log_purple")));
    public static final Supplier<BlockAkashicLog> STRIPPED_EDIFIED_LOG=REGISTER.register("stripped_edified_log",()->new BlockAkashicLog(edifiedWoody("stripped_edified_log")));
    public static final Supplier<BlockAkashicLog> EDIFIED_WOOD=REGISTER.register("edified_wood",()->new BlockAkashicLog(edifiedWoody("edified_wood")));
    public static final Supplier<BlockAkashicLog> STRIPPED_EDIFIED_WOOD=REGISTER.register("stripped_edified_wood",()->new BlockAkashicLog(edifiedWoody("stripped_edified_wood")));
    public static final Supplier<BlockFlammable> EDIFIED_PLANKS=REGISTER.register("edified_planks",()->new BlockFlammable(edifiedWoody("edified_planks"),20,5));
    public static final Supplier<BlockFlammable> EDIFIED_PANEL=REGISTER.register("edified_panel",()->new BlockFlammable(edifiedWoody("edified_panel"),20,5));
    public static final Supplier<BlockFlammable> EDIFIED_TILE=REGISTER.register("edified_tile",()->new BlockFlammable(edifiedWoody("edified_tile"),20,5));
    public static final Supplier<BlockAkashicLeaves> AMETHYST_EDIFIED_LEAVES=REGISTER.register("amethyst_edified_leaves",()->new BlockAkashicLeaves(edifiedLeaves("amethyst_edified_leaves")));
    public static final Supplier<BlockAkashicLeaves> AVENTURINE_EDIFIED_LEAVES=REGISTER.register("aventurine_edified_leaves",()->new BlockAkashicLeaves(edifiedLeaves("aventurine_edified_leaves")));
    public static final Supplier<BlockAkashicLeaves> CITRINE_EDIFIED_LEAVES=REGISTER.register("citrine_edified_leaves",()->new BlockAkashicLeaves(edifiedLeaves("citrine_edified_leaves")));
    public static final Supplier<BlockHexDoor> EDIFIED_DOOR=REGISTER.register("edified_door",()->new BlockHexDoor(edifiedWoody("edified_door").noOcclusion()));
    public static final Supplier<BlockHexTrapdoor> EDIFIED_TRAPDOOR=REGISTER.register("edified_trapdoor",()->new BlockHexTrapdoor(edifiedWoody("edified_trapdoor").noOcclusion()));
    public static final Supplier<BlockHexStairs> EDIFIED_STAIRS=REGISTER.register("edified_stairs",()->new BlockHexStairs(EDIFIED_PLANKS.get().defaultBlockState(),edifiedWoody("edified_stairs").noOcclusion()));
    public static final Supplier<BlockHexFence> EDIFIED_FENCE=REGISTER.register("edified_fence",()->new BlockHexFence(edifiedWoody("edified_fence").noOcclusion()));
    public static final Supplier<BlockHexFenceGate> EDIFIED_FENCE_GATE=REGISTER.register("edified_fence_gate",()->new BlockHexFenceGate(edifiedWoody("edified_fence_gate").noOcclusion()));
    public static final Supplier<BlockHexSlab> EDIFIED_SLAB=REGISTER.register("edified_slab",()->new BlockHexSlab(edifiedWoody("edified_slab").noOcclusion()));
    public static final Supplier<BlockHexWoodButton> EDIFIED_BUTTON=REGISTER.register("edified_button",()->new BlockHexWoodButton(edifiedWoody("edified_button").noOcclusion().noCollision()));
    public static final Supplier<BlockHexPressurePlate> EDIFIED_PRESSURE_PLATE=REGISTER.register("edified_pressure_plate",()->new BlockHexPressurePlate(edifiedWoody("edified_pressure_plate").noOcclusion().noCollision()));
    public static final Supplier<BlockAkashicRecord> AKASHIC_RECORD=REGISTER.register("akashic_record",()->new BlockAkashicRecord(akashicWoodyHard("akashic_record").lightLevel(state->15)));
    public static final Supplier<BlockAkashicBookshelf> AKASHIC_BOOKSHELF=REGISTER.register("akashic_bookshelf",()->new BlockAkashicBookshelf(akashicWoodyHard("akashic_bookshelf").lightLevel(state->state.getValue(BlockAkashicBookshelf.HAS_BOOKS)?4:0)));
    public static final Supplier<BlockAkashicLigature> AKASHIC_LIGATURE=REGISTER.register("akashic_ligature",()->new BlockAkashicLigature(akashicWoodyHard("akashic_ligature").lightLevel(state->4)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.BlockSlate> SLATE=REGISTER.register("slate",()->new at.petrak.hexcasting.common.blocks.circles.BlockSlate(slateish("slate").pushReaction(PushReaction.POPPED)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.BlockEmptyImpetus> IMPETUS_EMPTY=REGISTER.register("impetus/empty",()->new at.petrak.hexcasting.common.blocks.circles.BlockEmptyImpetus(slateish("impetus/empty").pushReaction(PushReaction.IMMOVEABLE)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.impetuses.BlockRightClickImpetus> IMPETUS_RIGHTCLICK=REGISTER.register("impetus/rightclick",()->new at.petrak.hexcasting.common.blocks.circles.impetuses.BlockRightClickImpetus(slateish("impetus/rightclick").pushReaction(PushReaction.IMMOVEABLE).lightLevel(state -> state.getValue(at.petrak.hexcasting.api.block.circle.BlockCircleComponent.ENERGIZED) ? 15 : 0)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.impetuses.BlockLookingImpetus> IMPETUS_LOOK=REGISTER.register("impetus/look",()->new at.petrak.hexcasting.common.blocks.circles.impetuses.BlockLookingImpetus(slateish("impetus/look").pushReaction(PushReaction.IMMOVEABLE).lightLevel(state -> state.getValue(at.petrak.hexcasting.api.block.circle.BlockCircleComponent.ENERGIZED) ? 15 : 0)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.impetuses.BlockRedstoneImpetus> IMPETUS_REDSTONE=REGISTER.register("impetus/redstone",()->new at.petrak.hexcasting.common.blocks.circles.impetuses.BlockRedstoneImpetus(slateish("impetus/redstone").pushReaction(PushReaction.IMMOVEABLE).lightLevel(state -> state.getValue(at.petrak.hexcasting.api.block.circle.BlockCircleComponent.ENERGIZED) ? 15 : 0)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.directrix.BlockEmptyDirectrix> EMPTY_DIRECTRIX=REGISTER.register("directrix/empty",()->new at.petrak.hexcasting.common.blocks.circles.directrix.BlockEmptyDirectrix(slateish("directrix/empty").pushReaction(PushReaction.IMMOVEABLE)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.directrix.BlockRedstoneDirectrix> DIRECTRIX_REDSTONE=REGISTER.register("directrix/redstone",()->new at.petrak.hexcasting.common.blocks.circles.directrix.BlockRedstoneDirectrix(slateish("directrix/redstone").pushReaction(PushReaction.IMMOVEABLE)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.circles.directrix.BlockBooleanDirectrix> DIRECTRIX_BOOLEAN=REGISTER.register("directrix/boolean",()->new at.petrak.hexcasting.common.blocks.circles.directrix.BlockBooleanDirectrix(slateish("directrix/boolean").pushReaction(PushReaction.IMMOVEABLE)));
    public static final Supplier<Block> SLATE_BLOCK=REGISTER.register("slate_block",()->new Block(slateish("slate_block").strength(2f,4f)));
    public static final Supplier<Block> SLATE_TILES=REGISTER.register("slate_tiles",()->new Block(slateish("slate_tiles").strength(2f,4f)));
    public static final Supplier<Block> SLATE_BRICKS=REGISTER.register("slate_bricks",()->new Block(slateish("slate_bricks").strength(2f,4f)));
    public static final Supplier<Block> SLATE_BRICKS_SMALL=REGISTER.register("slate_bricks_small",()->new Block(slateish("slate_bricks_small").strength(2f,4f)));
    public static final Supplier<net.minecraft.world.level.block.RotatedPillarBlock> SLATE_PILLAR=REGISTER.register("slate_pillar",()->new net.minecraft.world.level.block.RotatedPillarBlock(slateish("slate_pillar").strength(2f,4f)));
    public static final Supplier<net.minecraft.world.level.block.AmethystBlock> AMETHYST_TILES=REGISTER.register("amethyst_tiles",()->new net.minecraft.world.level.block.AmethystBlock(amethyst("amethyst_tiles")));
    public static final Supplier<net.minecraft.world.level.block.AmethystBlock> AMETHYST_BRICKS=REGISTER.register("amethyst_bricks",()->new net.minecraft.world.level.block.AmethystBlock(amethyst("amethyst_bricks")));
    public static final Supplier<net.minecraft.world.level.block.AmethystBlock> AMETHYST_BRICKS_SMALL=REGISTER.register("amethyst_bricks_small",()->new net.minecraft.world.level.block.AmethystBlock(amethyst("amethyst_bricks_small")));
    public static final Supplier<at.petrak.hexcasting.common.blocks.decoration.BlockAmethystDirectional> AMETHYST_PILLAR=REGISTER.register("amethyst_pillar",()->new at.petrak.hexcasting.common.blocks.decoration.BlockAmethystDirectional(amethyst("amethyst_pillar")));
    public static final Supplier<Block> SLATE_AMETHYST_TILES=REGISTER.register("slate_amethyst_tiles",()->new Block(slateish("slate_amethyst_tiles").strength(2f,4f)));
    public static final Supplier<Block> SLATE_AMETHYST_BRICKS=REGISTER.register("slate_amethyst_bricks",()->new Block(slateish("slate_amethyst_bricks").strength(2f,4f)));
    public static final Supplier<Block> SLATE_AMETHYST_BRICKS_SMALL=REGISTER.register("slate_amethyst_bricks_small",()->new Block(slateish("slate_amethyst_bricks_small").strength(2f,4f)));
    public static final Supplier<net.minecraft.world.level.block.RotatedPillarBlock> SLATE_AMETHYST_PILLAR=REGISTER.register("slate_amethyst_pillar",()->new net.minecraft.world.level.block.RotatedPillarBlock(slateish("slate_amethyst_pillar").strength(2f,4f)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.BlockQuenchedAllay> QUENCHED_ALLAY=REGISTER.register("quenched_allay",()->new at.petrak.hexcasting.common.blocks.BlockQuenchedAllay(quenched("quenched_allay")));
    public static final Supplier<at.petrak.hexcasting.common.blocks.BlockQuenchedAllay> QUENCHED_ALLAY_TILES=REGISTER.register("quenched_allay_tiles",()->new at.petrak.hexcasting.common.blocks.BlockQuenchedAllay(quenched("quenched_allay_tiles")));
    public static final Supplier<at.petrak.hexcasting.common.blocks.BlockQuenchedAllay> QUENCHED_ALLAY_BRICKS=REGISTER.register("quenched_allay_bricks",()->new at.petrak.hexcasting.common.blocks.BlockQuenchedAllay(quenched("quenched_allay_bricks")));
    public static final Supplier<at.petrak.hexcasting.common.blocks.BlockQuenchedAllay> QUENCHED_ALLAY_BRICKS_SMALL=REGISTER.register("quenched_allay_bricks_small",()->new at.petrak.hexcasting.common.blocks.BlockQuenchedAllay(quenched("quenched_allay_bricks_small")));
    public static final Supplier<net.minecraft.world.level.block.ColoredFallingBlock> AMETHYST_DUST_BLOCK=REGISTER.register("amethyst_dust_block",()->new net.minecraft.world.level.block.ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xb38ef3ff),BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.SAND).setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc("amethyst_dust_block"))).mapColor(MapColor.COLOR_PURPLE).strength(0.5f).sound(SoundType.SAND)));
    public static final Supplier<at.petrak.hexcasting.common.blocks.decoration.BlockSconce> SCONCE=REGISTER.register("amethyst_sconce",()->new at.petrak.hexcasting.common.blocks.decoration.BlockSconce(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc("amethyst_sconce"))).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.AMETHYST).strength(1f).lightLevel(state->15)));
    public static final Supplier<BlockFlammable> SCROLL_PAPER=REGISTER.register("scroll_paper",()->new BlockFlammable(papery("scroll_paper",MapColor.TERRACOTTA_WHITE),100,60));
    public static final Supplier<BlockFlammable> ANCIENT_SCROLL_PAPER=REGISTER.register("ancient_scroll_paper",()->new BlockFlammable(papery("ancient_scroll_paper",MapColor.TERRACOTTA_ORANGE),100,60));
    public static final Supplier<BlockFlammable> SCROLL_PAPER_LANTERN=REGISTER.register("scroll_paper_lantern",()->new BlockFlammable(papery("scroll_paper_lantern",MapColor.TERRACOTTA_WHITE).lightLevel(state->15),100,60));
    public static final Supplier<BlockFlammable> ANCIENT_SCROLL_PAPER_LANTERN=REGISTER.register("ancient_scroll_paper_lantern",()->new BlockFlammable(papery("ancient_scroll_paper_lantern",MapColor.TERRACOTTA_ORANGE).lightLevel(state->12),100,60));
    private static BlockBehaviour.Properties papery(String id,MapColor color){
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id)))
            .mapColor(color).sound(SoundType.GRASS).instabreak().ignitedByLava().pushReaction(PushReaction.POPPED);
    }
    private static BlockBehaviour.Properties amethyst(String id){
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)
            .setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id)));
    }
    private static BlockBehaviour.Properties quenched(String id){
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)
            .setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id))).lightLevel(state->4).noOcclusion();
    }
    private static BlockBehaviour.Properties slateish(String id) {
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES).setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id))).strength(4f,4f);
    }
    private static BlockBehaviour.Properties akashicWoodyHard(String id){
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_LOG)
            .setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id))).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.WOOD).strength(3f,4f);
    }
    private static BlockBehaviour.Properties edifiedWoody(String id) {
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_LOG)
            .setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id))).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.WOOD).strength(2f);
    }
    private static BlockBehaviour.Properties edifiedLeaves(String id) {
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_LEAVES)
            .setId(ResourceKey.create(Registries.BLOCK,HexAPI.modLoc(id))).strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion()
            .isValidSpawn((state,level,pos,type)->type==net.minecraft.world.entity.EntityTypes.OCELOT||type==net.minecraft.world.entity.EntityTypes.PARROT)
            .isSuffocating((state,level,pos)->false).isViewBlocking((state,level,pos,nearPlane)->false);
    }
    public static void register(IEventBus bus) { REGISTER.register(bus); }
}
