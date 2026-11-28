package at.petrak.hexcasting.common.lib;

import at.petrak.hexcasting.common.command.BrainsweepCommand;
import at.petrak.hexcasting.common.command.ListPerWorldPatternsCommand;
import at.petrak.hexcasting.common.command.RecalcPatternsCommand;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** Original administrative commands, registered under /hexcasting. */
public final class HexCommands {
    private HexCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root=Commands.literal("hexcasting");
        BrainsweepCommand.add(root);
        ListPerWorldPatternsCommand.add(root);
        RecalcPatternsCommand.add(root);
        dispatcher.register(root);
    }
}
