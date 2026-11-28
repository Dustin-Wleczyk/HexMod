package at.petrak.hexcasting.api.client;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Client overlay API for data shown while the player looks through a Scrying Lens. */
public final class ScryingLensOverlayRegistry {
    private static final ConcurrentMap<Identifier, OverlayBuilder> BY_BLOCK = new ConcurrentHashMap<>();
    private static final List<Pair<OverlayPredicate, OverlayBuilder>> BY_PREDICATE = new Vector<>();
    private ScryingLensOverlayRegistry() {}

    public static void addDisplayer(Block block, OverlayBuilder builder) {
        addDisplayer(BuiltInRegistries.BLOCK.getKey(block), builder);
    }
    public static void addDisplayer(Identifier id, OverlayBuilder builder) {
        if (BY_BLOCK.putIfAbsent(id, builder) != null) throw new IllegalArgumentException("Already have a displayer for " + id);
    }
    public static void addPredicateDisplayer(OverlayPredicate predicate, OverlayBuilder builder) {
        BY_PREDICATE.add(Pair.of(predicate, builder));
    }
    public static List<Pair<ItemStack, Component>> getLines(BlockState state, BlockPos pos, Player observer, Level level, Direction face) {
        var lines = new java.util.ArrayList<Pair<ItemStack, Component>>();
        var direct = BY_BLOCK.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (direct != null) direct.addLines(lines, state, pos, observer, level, face);
        for (var entry : BY_PREDICATE) if (entry.getFirst().test(state, pos, observer, level, face))
            entry.getSecond().addLines(lines, state, pos, observer, level, face);
        return lines;
    }
    @FunctionalInterface public interface OverlayBuilder {
        void addLines(List<Pair<ItemStack, Component>> lines, BlockState state, BlockPos pos, Player observer, Level level, Direction face);
    }
    @FunctionalInterface public interface OverlayPredicate {
        boolean test(BlockState state, BlockPos pos, Player observer, Level level, Direction face);
    }
}
