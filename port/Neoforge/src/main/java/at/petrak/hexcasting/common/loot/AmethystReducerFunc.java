package at.petrak.hexcasting.common.loot;

import at.petrak.hexcasting.common.lib.HexLootFunctions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import net.minecraft.core.Holder;
import java.util.Optional;

/** Applies the original proportional count adjustment to amethyst shards in loot. */
public final class AmethystReducerFunc extends LootItemConditionalFunction {
    public static final MapCodec<AmethystReducerFunc> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance)
        .and(Codec.DOUBLE.fieldOf("delta").forGetter(AmethystReducerFunc::getDelta))
        .apply(instance, AmethystReducerFunc::new));

    private final double delta;

    public AmethystReducerFunc(Optional<Holder<LootItemCondition>> conditions, double delta) {
        super(conditions);
        this.delta = delta;
    }

    public double getDelta() { return delta; }

    public static ItemStack doStatic(ItemStack stack, LootContext context, double amount) {
        if (stack.is(Items.AMETHYST_SHARD)) stack.setCount((int)(stack.getCount() * (1 + amount)));
        return stack;
    }

    @Override protected ItemStack run(ItemStack stack, LootContext context) { return doStatic(stack, context, delta); }
    @Override public MapCodec<? extends LootItemConditionalFunction> codec() { return CODEC; }
}
