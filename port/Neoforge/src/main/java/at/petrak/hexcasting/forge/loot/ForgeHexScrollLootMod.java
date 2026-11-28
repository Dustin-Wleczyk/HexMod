package at.petrak.hexcasting.forge.loot;

import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.loot.AddPerWorldPatternToScrollFunc;
import at.petrak.hexcasting.common.loot.HexLootHandler;
import at.petrak.hexcasting.forge.lib.ForgeHexLootMods;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

public final class ForgeHexScrollLootMod extends LootModifier {
    public static final MapCodec<ForgeHexScrollLootMod> CODEC=RecordCodecBuilder.mapCodec(inst->codecStart(inst).and(Codec.INT.fieldOf("countRange").forGetter(it->it.countRange)).apply(inst,ForgeHexScrollLootMod::new));
    private final int countRange;
    public ForgeHexScrollLootMod(Optional<Holder<LootItemCondition>> condition,int priority,int countRange){super(condition,priority);this.countRange=countRange;}
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot,LootContext context){
        int count=countRange<0?1:HexLootHandler.getScrollCount(countRange,context.getRandom());
        for(int i=0;i<count;i++){var stack=new ItemStack(HexItems.SCROLL_LARGE.get());AddPerWorldPatternToScrollFunc.doStatic(stack,context.getRandom(),context.getLevel().getServer().overworld());loot.add(stack);}return loot;
    }
    @Override public MapCodec<? extends IGlobalLootModifier> codec(){return ForgeHexLootMods.INJECT_SCROLLS.get();}
}
