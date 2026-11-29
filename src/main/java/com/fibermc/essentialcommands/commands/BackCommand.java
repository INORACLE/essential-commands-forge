package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.PlayerTeleporter;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class BackCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      PlayerData playerData = ((ServerPlayerEntityAccess)player).ec$getPlayerData();
      MinecraftLocation loc = playerData.getPreviousLocation();
      if (loc == null) {
         playerData.sendCommandError("cmd.back.error.no_prev_location");
         return 0;
      } else {
         MutableComponent prevLocationName = ECText.access(player).getText("cmd.back.location_name");
         PlayerTeleporter.requestTeleport(playerData, loc, prevLocationName);
         return 1;
      }
   }
}
