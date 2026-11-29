package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.teleportation.PlayerTeleporter;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.WarpLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class WarpTpCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayer();
      this.exec(context, senderPlayer);
      return 1;
   }

   private void exec(CommandContext<CommandSourceStack> context, ServerPlayer targetPlayer) throws CommandSyntaxException {
      WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      ECText ecText = ECText.access(senderPlayer);
      String warpName = StringArgumentType.getString(context, "warp_name");
      MutableComponent warpNameText = ecText.accent(warpName);
      WarpLocation loc = worldDataManager.getWarp(warpName);
      if (loc == null) {
         throw CommandUtil.createSimpleException(ecText.getText("cmd.warp.tp.error.not_found", TextFormatType.Error, warpNameText));
      } else if (!loc.hasPermission(senderPlayer)) {
         throw CommandUtil.createSimpleException(ecText.getText("cmd.warp.tp.error.permission", TextFormatType.Error, warpNameText));
      } else {
         PlayerTeleporter.requestTeleport(targetPlayer, loc, ecText.getText("cmd.warp.location_name", warpNameText));
      }
   }

   public int runOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      this.exec(context, EntityArgument.getPlayer(context, "target_player"));
      return 0;
   }
}
