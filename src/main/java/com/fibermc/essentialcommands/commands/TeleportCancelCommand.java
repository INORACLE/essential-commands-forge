package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.OutgoingTeleportRequests;
import com.fibermc.essentialcommands.teleportation.TeleportRequest;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.util.TextUtil;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class TeleportCancelCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      PlayerData senderPlayerData = PlayerData.access(senderPlayer);
      OutgoingTeleportRequests existingTeleportRequests = senderPlayerData.getSentTeleportRequests();
      if (existingTeleportRequests.size() == 0) {
         senderPlayerData.sendCommandError("cmd.tpcancel.error.no_exists");
         return 0;
      } else {
         List<PlayerData> targetPlayers = existingTeleportRequests.stream().map(TeleportRequest::getTargetPlayerData).toList();
         existingTeleportRequests.clear();
         senderPlayerData.sendCommandFeedback(
            "cmd.tpcancel.feedback",
            TextUtil.join(targetPlayers.stream().map(PlayerData::getPlayer).map(Player::getDisplayName).toList(), Component.literal(", "))
         );
         return 1;
      }
   }
}
