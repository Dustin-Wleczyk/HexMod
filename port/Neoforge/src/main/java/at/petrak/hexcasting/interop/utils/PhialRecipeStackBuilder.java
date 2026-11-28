package at.petrak.hexcasting.interop.utils;

import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.mod.HexConfig;
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder;
import at.petrak.hexcasting.common.lib.HexBlocks;
import at.petrak.hexcasting.common.lib.HexItems;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.ArrayList;
import java.util.List;

/** Original JEI phial inputs/outputs, including config-disabled media sources. */
public final class PhialRecipeStackBuilder {
    private PhialRecipeStackBuilder(){}
    private static ItemStack battery(long unit,int size){
        return ItemMediaHolder.withMedia(new ItemStack(HexItems.BATTERY.get()),unit*size,unit*size);
    }
    public static Pair<List<ItemStack>,List<ItemStack>> createStacks(){
        var inputs=new ArrayList<ItemStack>();var outputs=new ArrayList<ItemStack>();
        var config=HexConfig.common();
        add(inputs,outputs,new ItemStack(HexItems.AMETHYST_DUST.get()),config.dustMediaAmount());
        add(inputs,outputs,new ItemStack(Items.AMETHYST_SHARD),config.shardMediaAmount());
        add(inputs,outputs,new ItemStack(HexItems.CHARGED_AMETHYST.get()),config.chargedCrystalMediaAmount());
        add(inputs,outputs,new ItemStack(HexItems.QUENCHED_SHARD.get()),MediaConstants.QUENCHED_SHARD_UNIT);
        add(inputs,outputs,new ItemStack(HexBlocks.QUENCHED_ALLAY.get()),MediaConstants.QUENCHED_BLOCK_UNIT);
        return Pair.of(inputs,outputs);
    }
    private static void add(List<ItemStack> inputs,List<ItemStack> outputs,ItemStack item,long media){
        if(media<=0)return;
        inputs.add(item.copy());outputs.add(battery(media,1));
        var stack=item.copy();stack.setCount(64);inputs.add(stack);outputs.add(battery(media,64));
    }
    public static boolean shouldAddRecipe(){
        var config=HexConfig.common();
        return config.dustMediaAmount()>0||config.shardMediaAmount()>0||config.chargedCrystalMediaAmount()>0;
    }
}
