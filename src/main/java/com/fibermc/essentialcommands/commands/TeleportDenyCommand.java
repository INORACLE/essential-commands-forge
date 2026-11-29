package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.TeleportRequest;
import com.mojang.brigadier.context.CommandContext;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class TeleportDenyCommand extends TeleportResponseCommand {
   @Override
   protected int exec(CommandContext<CommandSourceStack> context, ServerPlayer respondingPlayer, ServerPlayer requesterPlayer) {
      PlayerData targetPlayerData = PlayerData.access(requesterPlayer);
      PlayerData senderPlayerData = PlayerData.access(respondingPlayer);
      Optional<TeleportRequest> teleportRequest = targetPlayerData.getSentTeleportRequests().getRequestToPlayer(senderPlayerData);
      if (teleportRequest.isEmpty()) {
         senderPlayerData.sendCommandError("cmd.tpa_reply.error.no_request_from_target");
         return -1;
      } else {
         targetPlayerData.sendMessage("cmd.tpdeny.feedback");
         senderPlayerData.sendCommandFeedback("cmd.tpdeny.feedback");
         teleportRequest.get().end();
         return 1;
      }
   }
}
