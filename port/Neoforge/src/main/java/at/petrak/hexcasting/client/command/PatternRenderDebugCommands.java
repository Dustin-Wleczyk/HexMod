package at.petrak.hexcasting.client.command;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.render.PatternRenderer;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

/** Client-local replacements for the original pattern texture cache diagnostics. */
public final class PatternRenderDebugCommands {
    private PatternRenderDebugCommands() {}

    public static void register(RegisterClientCommandsEvent event) {
        var root = LiteralArgumentBuilder.<CommandSourceStack>literal("hexcasting");
        root.then(Commands.literal("textureToggle")
            .requires(source -> Commands.LEVEL_ADMINS.check(source.permissions()))
            .executes(context -> {
                boolean enabled = PatternRenderer.toggleStaticMeshCache();
                String state = enabled ? "Enabled" : "Disabled";
                context.getSource().sendSuccess(() -> Component.literal(state
                    + " static pattern mesh caching. This is meant for debugging."), true);
                return 1;
            }));
        root.then(Commands.literal("textureRepaint")
            .requires(source -> Commands.LEVEL_ADMINS.check(source.permissions()))
            .executes(context -> {
                PatternRenderer.clearStaticMeshCache();
                context.getSource().sendSuccess(() -> Component.literal(
                    "Cleared cached pattern meshes; they will be rebuilt as needed."), true);
                return 1;
            }));
        event.getDispatcher().register(root);
    }
}
