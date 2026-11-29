package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class MotdCommand {
    private MotdCommand() {
    }

    public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        exec(player);
        return 0;
    }

    public static void exec(ServerPlayer player) {
        Component message = ECText.access(player).literal(EssentialCommands.CONFIG.MOTD);
        player.sendSystemMessage(message);
    }
}
