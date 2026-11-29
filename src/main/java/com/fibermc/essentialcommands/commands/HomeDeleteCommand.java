package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class HomeDeleteCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer senderPlayer = source.getPlayerOrException();
      PlayerData senderPlayerData = ((ServerPlayerEntityAccess)senderPlayer).ec$getPlayerData();
      String homeName = StringArgumentType.getString(context, "home_name");
      boolean wasSuccessful = senderPlayerData.removeHome(homeName);
      MutableComponent homeNameText = ECText.access(senderPlayer).accent(homeName);
      if (wasSuccessful) {
         senderPlayerData.sendCommandFeedback("cmd.home.delete.feedback", homeNameText);
         return 1;
      } else {
         senderPlayerData.sendCommandError("cmd.home.delete.error", homeNameText);
         return 0;
      }
   }
}
