package at.petrak.hexcasting.forge.loot;

import at.petrak.hexcasting.common.loot.AmethystReducerFunc;
import at.petrak.hexcasting.common.loot.HexLootHandler;
import at.petrak.hexcasting.forge.lib.ForgeHexLootMods;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

public final class ForgeHexAmethystLootMod extends LootModifier {
    public static final MapCodec<ForgeHexAmethystLootMod> CODEC=RecordCodecBuilder.mapCodec(inst->codecStart(inst).and(Codec.DOUBLE.fieldOf("shardDelta").forGetter(it->it.shardDelta)).apply(inst,ForgeHexAmethystLootMod::new));
    private final double shardDelta;
    public ForgeHexAmethystLootMod(Optional<Holder<LootItemCondition>> condition,int priority,double shardDelta){super(condition,priority);this.shardDelta=shardDelta;}
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot,LootContext context){
        var table=context.getResolver().lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(HexLootHandler.TABLE_INJECT_AMETHYST_CLUSTER).value();
        table.getRandomItemsRaw(context,loot::add);
        for(var stack:loot)AmethystReducerFunc.doStatic(stack,context,shardDelta);
        return loot;
    }
    @Override public MapCodec<? extends IGlobalLootModifier> codec(){return ForgeHexLootMods.AMETHYST.get();}
}
