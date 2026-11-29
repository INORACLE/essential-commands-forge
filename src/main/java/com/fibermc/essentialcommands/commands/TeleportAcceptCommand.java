package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.TeleportRequest;
import com.mojang.brigadier.context.CommandContext;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class TeleportAcceptCommand extends TeleportResponseCommand {
   @Override
   protected int exec(CommandContext<CommandSourceStack> context, ServerPlayer respondingPlayer, ServerPlayer requesterPlayer) {
      PlayerData senderPlayerData = PlayerData.access(respondingPlayer);
      PlayerData targetPlayerData = ((ServerPlayerEntityAccess)requesterPlayer).ec$getPlayerData();
      Optional<TeleportRequest> teleportRequest = targetPlayerData.getSentTeleportRequests().getRequestToPlayer(senderPlayerData);
      if (teleportRequest.isPresent() && teleportRequest.get().getTargetPlayer().equals(respondingPlayer)) {
         targetPlayerData.sendMessage("cmd.tpaccept.feedback");
         teleportRequest.get().queue();
         senderPlayerData.sendMessage("cmd.tpaccept.feedback");
         teleportRequest.get().end();
         return 1;
      } else {
         senderPlayerData.sendError("cmd.tpa_reply.error.no_request_from_target");
         return -1;
      }
   }
}
