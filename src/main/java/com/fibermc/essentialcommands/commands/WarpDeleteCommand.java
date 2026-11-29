package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;

public class WarpDeleteCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
      PlayerData senderPlayerData = PlayerData.accessFromContextOrThrow(context);
      String warpName = StringArgumentType.getString(context, "warp_name");
      boolean wasSuccessful = worldDataManager.delWarp(warpName);
      MutableComponent warpNameText = ECText.access(senderPlayerData.getPlayer()).accent(warpName);
      if (!wasSuccessful) {
         senderPlayerData.sendCommandError("cmd.warp.delete.error", warpNameText);
         return 0;
      } else {
         senderPlayerData.sendCommandFeedback("cmd.warp.delete.feedback", warpNameText);
         return 1;
      }
   }
}
