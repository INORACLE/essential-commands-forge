package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class NicknameClearCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      PlayerData senderPlayerData = PlayerData.accessFromContextOrThrow(context);
      ServerPlayer targetPlayer = CommandUtil.getCommandTargetPlayer(context);
      PlayerData targetPlayerData = PlayerData.access(targetPlayer);
      targetPlayerData.setNickname(null);
      senderPlayerData.sendCommandFeedback("cmd.nickname.set.feedback", Component.literal(targetPlayer.getGameProfile().getName()));
      return 1;
   }
}
