package at.petrak.hexcasting.forge.loot;

import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.loot.AddHexToAncientCypherFunc;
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

public final class ForgeHexCypherLootMod extends LootModifier {
    public static final MapCodec<ForgeHexCypherLootMod> CODEC=RecordCodecBuilder.mapCodec(inst->codecStart(inst).and(Codec.DOUBLE.fieldOf("chance").forGetter(it->it.chance)).apply(inst,ForgeHexCypherLootMod::new));
    private final double chance;
    public ForgeHexCypherLootMod(Optional<Holder<LootItemCondition>> condition,int priority,double chance){super(condition,priority);this.chance=chance;}
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot,LootContext context){
        if(context.getRandom().nextDouble()<chance){var stack=new ItemStack(HexItems.ANCIENT_CYPHER.get());AddHexToAncientCypherFunc.doStatic(stack,context.getRandom());loot.add(stack);}return loot;
    }
    @Override public MapCodec<? extends IGlobalLootModifier> codec(){return ForgeHexLootMods.INJECT_CYPHERS.get();}
}
