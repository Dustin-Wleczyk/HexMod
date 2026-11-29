package at.petrak.hexcasting.common.command;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.casting.PatternRegistryManifest;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.server.ScrungledPatternsSave;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

public class ListPerWorldPatternsCommand {
    private static final DynamicCommandExceptionType MISSING_DRAWINGS = new DynamicCommandExceptionType(
        ids -> Component.translatable("command.hexcasting.pats.all.missing", ids));

    public static void add(LiteralArgumentBuilder<CommandSourceStack> cmd) {
        cmd.then(Commands.literal("perWorldPatterns")
            .requires(dp -> Commands.LEVEL_GAMEMASTERS.check(dp.permissions()))
            .then(Commands.literal("list")
                .executes(ctx -> list(ctx.getSource())))
            .then(Commands.literal("give")
                .then(Commands.argument("patternName", PatternResKeyArgument.id())
                    .executes(ctx ->
                        giveOne(ctx.getSource(),
                            getDefaultTarget(ctx.getSource()),
                                PatternResKeyArgument.getPatternKey(ctx, "patternName"),
                                PatternResKeyArgument.getPattern(ctx, "patternName")))
                    .then(Commands.argument("targets", EntityArgument.players())
                        .executes(ctx ->
                            giveOne(ctx.getSource(),
                                EntityArgument.getPlayers(ctx, "targets"),
                                    PatternResKeyArgument.getPatternKey(ctx, "patternName"),
                                    PatternResKeyArgument.getPattern(ctx, "patternName"))))))
            .then(Commands.literal("giveAll")
                .executes(ctx ->
                    giveAll(ctx.getSource(),
                        getDefaultTarget(ctx.getSource())))
                .then(Commands.argument("targets", EntityArgument.players())
                    .executes(ctx ->
                        giveAll(ctx.getSource(),
                            EntityArgument.getPlayers(ctx, "targets")))))
        );
    }

    private static Collection<ServerPlayer> getDefaultTarget(CommandSourceStack source) {
        if (source.getEntity() instanceof ServerPlayer player) {
            return List.of(player);
        }
        return List.of();
    }

    private static int list(CommandSourceStack source) {

        var keys = HexActions.REGISTRY.registryKeySet();
        var listing = keys
            .stream()
            .sorted((a, b) -> compareResLoc(a.identifier(), b.identifier()))
            .toList();

        var ow = source.getLevel().getServer().overworld();
        source.sendSuccess(() -> Component.translatable("command.hexcasting.pats.listing"), false);
        for (var key : listing) {
            var pat = PatternRegistryManifest.getCanonicalStrokesPerWorld(key, ow);

            if (pat == null) continue;  // pattern doesn't appear to be a per-world pattern

            source.sendSuccess(() -> Component.literal(key.identifier().toString())
                .append(": ")
                .append(new PatternIota(pat).display()), false);
        }

        return keys.size();
    }

    private static int giveAll(CommandSourceStack source, Collection<ServerPlayer> targets)
        throws CommandSyntaxException {
        if (targets.isEmpty()) return 0;

        var save = ScrungledPatternsSave.open(source.getLevel().getServer().overworld());
        var keys = StreamSupport.stream(HexActions.REGISTRY.getTagOrEmpty(HexTags.Actions.PER_WORLD_PATTERN).spliterator(), false)
            .map(Holder::unwrapKey)
            .flatMap(Optional::stream)
            .sorted((a, b) -> compareResLoc(a.identifier(), b.identifier()))
            .toList();
        var scrolls = new ArrayList<ItemStack>(keys.size());
        var unresolved = new ArrayList<String>();
        for (var key : keys) {
            var drawing = save.lookupReverse(key);
            if (drawing == null) {
                unresolved.add(key.identifier().toString());
                continue;
            }
            var stack = new ItemStack(HexItems.SCROLL_LARGE.get());
            stack.set(HexDataComponents.ACTION.get(), key);
            stack.set(HexDataComponents.PATTERN.get(), new HexPattern(
                drawing.getSecond().canonicalStartDir(), drawing.getFirst()));
            scrolls.add(stack);
        }
        if (!unresolved.isEmpty()) {
            throw MISSING_DRAWINGS.create(String.join(", ", unresolved));
        }

        for (var player : targets) {
            for (var stack : scrolls) {
                dropScroll(player, stack);
            }
        }

        int count = scrolls.size() * targets.size();
        source.sendSuccess(() -> Component.translatable("command.hexcasting.pats.all",
            count, targets.size() == 1 ? targets.iterator().next().getDisplayName() : targets.size()), true);
        return count;
    }

    private static void dropScroll(ServerPlayer player, ItemStack stack) {
        var dropped = player.drop(stack.copy(), false, net.minecraft.util.Prediction.SERVER_ONLY);
        if (dropped != null) {
            dropped.setNoPickUpDelay();
            dropped.setThrower(player);
        }
    }

    private static int giveOne(CommandSourceStack source, Collection<ServerPlayer> targets,
                               ResourceKey<ActionRegistryEntry> actionKey, HexPattern pat) {
        if (!targets.isEmpty()) {
            var stack = new ItemStack(HexItems.SCROLL_LARGE.get());
            stack.set(HexDataComponents.ACTION.get(), actionKey);
            stack.set(HexDataComponents.PATTERN.get(), pat);

            source.sendSuccess(() ->
                Component.translatable(
                    "command.hexcasting.pats.specific.success",
                    stack.getDisplayName(),
                        actionKey.identifier().toString(),
                    targets.size() == 1 ? targets.iterator().next().getDisplayName() : targets.size()),
                true);

            for (var player : targets) {
                dropScroll(player, stack);
            }

            return targets.size();
        } else {
            return 0;
        }
    }

    private static int compareResLoc(Identifier a, Identifier b) {
        var ns = a.getNamespace().compareTo(b.getNamespace());
        if (ns != 0) {
            return ns;
        }
        return a.getPath().compareTo(b.getPath());
    }
}
