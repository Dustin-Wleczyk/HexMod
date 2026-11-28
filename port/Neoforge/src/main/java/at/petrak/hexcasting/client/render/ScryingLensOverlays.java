package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.block.circle.BlockAbstractImpetus;
import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.api.client.ScryingLensOverlayRegistry;
import at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf;
import at.petrak.hexcasting.common.lib.HexBlocks;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.MapColor;

import java.util.function.UnaryOperator;

/** Original information providers used by the Scrying Lens HUD. */
public final class ScryingLensOverlays {
    private ScryingLensOverlays() {}
    public static void register() {
        ScryingLensOverlayRegistry.addPredicateDisplayer((state,pos,player,level,face)->state.getBlock() instanceof BlockAbstractImpetus,
            (lines,state,pos,player,level,face)->{ if(level.getBlockEntity(pos) instanceof BlockEntityAbstractImpetus impetus) impetus.applyScryingLensOverlay(lines,state,pos,player,level,face); });
        ScryingLensOverlayRegistry.addDisplayer(Blocks.NOTE_BLOCK,(lines,state,pos,player,level,face)->{
            int note=state.getValue(NoteBlock.NOTE); var instrument=state.getValue(NoteBlock.INSTRUMENT);
            float r=Math.max(0,Mth.sin((note/24f)*Mth.TWO_PI)*.65f+.35f),g=Math.max(0,Mth.sin((note/24f+1f/3)*Mth.TWO_PI)*.65f+.35f),b=Math.max(0,Mth.sin((note/24f+2f/3)*Mth.TWO_PI)*.65f+.35f);
            int noteColor=net.minecraft.util.ARGB.color(255,(int)(r*255),(int)(g*255),(int)(b*255));
            lines.add(Pair.of(new ItemStack(Items.MUSIC_DISC_CHIRP),Component.literal(Integer.toString(instrument.ordinal())).withStyle(color(instrumentColor(instrument)))));
            lines.add(Pair.of(new ItemStack(Items.NOTE_BLOCK),Component.literal(Integer.toString(note)).withStyle(color(noteColor))));
        });
        ScryingLensOverlayRegistry.addDisplayer(HexBlocks.AKASHIC_BOOKSHELF.get(),(lines,state,pos,player,level,face)->{
            if(level.getBlockEntity(pos) instanceof BlockEntityAkashicBookshelf shelf && shelf.getIota()!=null) lines.add(Pair.of(new ItemStack(Items.BOOK),shelf.getIota().display()));
        });
        ScryingLensOverlayRegistry.addDisplayer(Blocks.COMPARATOR,(lines,state,pos,player,level,face)->{
            // The looked-at face is unrelated to a comparator's output direction;
            // read the value its block entity actually computed.
            int signal=level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ComparatorBlockEntity comparator
                ? comparator.getOutputSignal() : -1;
            lines.add(Pair.of(new ItemStack(Items.REDSTONE),Component.literal(signal<0?"":Integer.toString(signal)).withStyle(redstoneColor(signal))));
            boolean compare=state.getValue(ComparatorBlock.MODE)==ComparatorMode.COMPARE;
            lines.add(Pair.of(new ItemStack(Items.REDSTONE_TORCH),Component.literal(compare?">=":"-").withStyle(redstoneColor(compare?0:15))));
        });
        ScryingLensOverlayRegistry.addDisplayer(Blocks.POWERED_RAIL,(lines,state,pos,player,level,face)->{
            int power=poweredRailStrength(level,pos,state);
            lines.add(Pair.of(new ItemStack(Items.POWERED_RAIL),Component.literal(Integer.toString(power)).withStyle(redstoneColor(power,9))));
        });
        ScryingLensOverlayRegistry.addDisplayer(Blocks.REPEATER,(lines,state,pos,player,level,face)->lines.add(Pair.of(new ItemStack(Items.CLOCK),Component.literal(Integer.toString(state.getValue(RepeaterBlock.DELAY))).withStyle(ChatFormatting.YELLOW))));
        ScryingLensOverlayRegistry.addPredicateDisplayer((state,pos,player,level,face)->state.isSignalSource()&&!state.is(Blocks.COMPARATOR),(lines,state,pos,player,level,face)->{
            int power=0;
            if(state.getBlock() instanceof RedstoneWireBlock) power=state.getValue(RedstoneWireBlock.POWER);
            else for(Direction direction:Direction.values()) power=Math.max(power,state.getSignal(level,pos,direction));
            lines.add(0,Pair.of(new ItemStack(Items.REDSTONE),Component.literal(Integer.toString(power)).withStyle(redstoneColor(power))));
        });
    }

    private static int poweredRailStrength(Level level,BlockPos pos,BlockState state){
        if(level.hasNeighborSignal(pos))return 9;
        return Math.max(findRail(level,pos,state,true,0),findRail(level,pos,state,false,0));
    }
    private static int findRail(Level level,BlockPos pos,BlockState state,boolean positive,int depth){
        if(depth>=8)return 0;
        int x=pos.getX(),y=pos.getY(),z=pos.getZ(); var shape=state.getValue(PoweredRailBlock.SHAPE); boolean descend=true;
        switch(shape){
            case NORTH_SOUTH -> z+=positive?1:-1;
            case EAST_WEST -> x+=positive?-1:1;
            case ASCENDING_EAST -> { if(positive)x--;else{x++;y++;descend=false;} shape=RailShape.EAST_WEST; }
            case ASCENDING_WEST -> { if(positive){x--;y++;descend=false;}else x++; shape=RailShape.EAST_WEST; }
            case ASCENDING_NORTH -> { if(positive)z++;else{z--;y++;descend=false;} shape=RailShape.NORTH_SOUTH; }
            case ASCENDING_SOUTH -> { if(positive){z++;y++;descend=false;}else z--; shape=RailShape.NORTH_SOUTH; }
        }
        int power=railPower(level,new BlockPos(x,y,z),positive,depth,shape);
        return power>0?power:descend?railPower(level,new BlockPos(x,y-1,z),positive,depth,shape):0;
    }
    private static int railPower(Level level,BlockPos pos,boolean positive,int depth,RailShape shape){
        var other=level.getBlockState(pos); if(!other.is(Blocks.POWERED_RAIL))return 0;
        var otherShape=other.getValue(PoweredRailBlock.SHAPE);
        if(shape==RailShape.EAST_WEST&&(otherShape==RailShape.NORTH_SOUTH||otherShape==RailShape.ASCENDING_NORTH||otherShape==RailShape.ASCENDING_SOUTH))return 0;
        if(shape==RailShape.NORTH_SOUTH&&(otherShape==RailShape.EAST_WEST||otherShape==RailShape.ASCENDING_EAST||otherShape==RailShape.ASCENDING_WEST))return 0;
        if(!other.getValue(PoweredRailBlock.POWERED))return 0;
        return level.hasNeighborSignal(pos)?8-depth:findRail(level,pos,other,positive,depth+1);
    }

    private static UnaryOperator<Style> color(int rgb){return style->style.withColor(TextColor.fromRgb(rgb));}
    private static UnaryOperator<Style> redstoneColor(int power){return redstoneColor(power,15);}
    private static UnaryOperator<Style> redstoneColor(int power,int max){return color(RedstoneWireBlock.getColorForPower(Mth.clamp(power*max/15,0,15)));}
    private static int instrumentColor(NoteBlockInstrument instrument){return switch(instrument){
        case BASEDRUM->MapColor.STONE.col;
        case SNARE,XYLOPHONE,PLING->MapColor.SAND.col;
        case HAT->MapColor.QUARTZ.col;
        case BASS->MapColor.WOOD.col;
        case FLUTE->MapColor.CLAY.col;
        case BELL->MapColor.GOLD.col;
        case GUITAR->MapColor.WOOL.col;
        case CHIME->MapColor.ICE.col;
        case IRON_XYLOPHONE->MapColor.METAL.col;
        case COW_BELL->MapColor.COLOR_BROWN.col;
        case DIDGERIDOO->MapColor.COLOR_ORANGE.col;
        case BIT->MapColor.EMERALD.col;
        case BANJO->MapColor.COLOR_YELLOW.col;
        default->-1;
    };}
}
