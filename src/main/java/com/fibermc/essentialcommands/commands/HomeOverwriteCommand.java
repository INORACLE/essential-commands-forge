package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class HomeOverwriteCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      String homeName = StringArgumentType.getString(context, "home_name");
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer senderPlayer = source.getPlayerOrException();
      PlayerData playerData = ((ServerPlayerEntityAccess)senderPlayer).ec$getPlayerData();
      MutableComponent homeNameText = ECText.access(senderPlayer).accent(homeName);
      playerData.removeHome(homeName);
      playerData.addHome(homeName, new MinecraftLocation(senderPlayer));
      playerData.save();
      playerData.sendCommandFeedback("cmd.overwritehome.feedback", homeNameText);
      return 0;
   }
}
