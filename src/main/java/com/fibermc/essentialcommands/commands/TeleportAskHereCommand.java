package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.TeleportManager;
import com.fibermc.essentialcommands.teleportation.TeleportRequest;
import com.fibermc.essentialcommands.text.ChatConfirmationPrompt;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class TeleportAskHereCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      TeleportManager tpMgr = ManagerLocator.getInstance().getTpManager();
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      ServerPlayer targetPlayer = EntityArgument.getPlayer(context, "target_player");
      PlayerData senderPlayerData = PlayerData.access(senderPlayer);
      PlayerData targetPlayerData = PlayerData.access(targetPlayer);
      Optional<TeleportRequest> existingTeleportRequest = senderPlayerData.getSentTeleportRequests().getRequestToPlayer(targetPlayerData);
      if (existingTeleportRequest.isPresent()) {
         PlayerData.access(senderPlayer).sendCommandError("cmd.tpask.error.exists", existingTeleportRequest.get().getTargetPlayer().getDisplayName());
         return 0;
      } else {
         ECText targetPlayerEcText = ECText.access(targetPlayer);
         targetPlayerData.sendMessage("cmd.tpaskhere.receive", targetPlayerEcText.accent(senderPlayer.getScoreboardName()));
         String senderName = senderPlayer.getGameProfile().getName();
         new ChatConfirmationPrompt(
               targetPlayer,
               "/tpaccept " + senderName,
               "/tpdeny " + senderName,
               targetPlayerEcText.accent("[" + ECText.getInstance().getString("generic.accept") + "]"),
               targetPlayerEcText.error("[" + ECText.getInstance().getString("generic.deny") + "]")
            )
            .send();
         tpMgr.startTpRequest(senderPlayer, targetPlayer, TeleportRequest.Type.TPA_HERE);
         MutableComponent targetPlayerText = ECText.access(senderPlayer).accent(targetPlayer.getScoreboardName());
         senderPlayerData.sendCommandFeedback("cmd.tpask.send", targetPlayerText);
         return 1;
      }
   }
}
