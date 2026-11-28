package at.petrak.hexcasting.forge.loot;

import at.petrak.hexcasting.common.lib.HexItems;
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

public final class ForgeHexLoreLootMod extends LootModifier {
    public static final MapCodec<ForgeHexLoreLootMod> CODEC=RecordCodecBuilder.mapCodec(inst->codecStart(inst).and(Codec.DOUBLE.fieldOf("chance").forGetter(it->it.chance)).apply(inst,ForgeHexLoreLootMod::new));
    private final double chance;
    public ForgeHexLoreLootMod(Optional<Holder<LootItemCondition>> condition,int priority,double chance){super(condition,priority);this.chance=chance;}
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot,LootContext context){if(context.getRandom().nextDouble()<chance)loot.add(new ItemStack(HexItems.LORE_FRAGMENT.get()));return loot;}
    @Override public MapCodec<? extends IGlobalLootModifier> codec(){return ForgeHexLootMods.INJECT_LORE.get();}
}
