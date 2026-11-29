package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class WarpSetCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      PlayerData senderPlayerData = PlayerData.access(senderPlayer);
      String warpName = StringArgumentType.getString(context, "warp_name");

      boolean requiresPermission;
      try {
         requiresPermission = BoolArgumentType.getBool(context, "requires_permission");
      } catch (IllegalArgumentException var10) {
         requiresPermission = false;
      }

      MutableComponent warpNameText = ECText.access(senderPlayer).accent(warpName);

      try {
         worldDataManager.setWarp(warpName, new MinecraftLocation(senderPlayer), requiresPermission);
         senderPlayerData.sendCommandFeedback("cmd.warp.set.feedback", warpNameText);
      } catch (CommandSyntaxException var9) {
         senderPlayerData.sendCommandError("cmd.warp.set.error.exists", warpNameText);
      }

      return 1;
   }
}
