package com.fibermc.essentialcommands.teleportation;

import com.fibermc.essentialcommands.ECPerms;
import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import dev.jpcode.eccore.util.TextUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerTeleporter {
   private PlayerTeleporter() {
   }

   public static void requestTeleport(PlayerData pData, MinecraftLocation dest, MutableComponent destName) {
      requestTeleport(new QueuedLocationTeleport(pData, dest, destName));
   }

   public static void requestTeleport(QueuedTeleport queuedTeleport) {
      ServerPlayer player = queuedTeleport.getPlayerData().getPlayer();
      if (!playerHasTpRulesBypass(player, "essentialcommands.bypass.teleport_delay") && EssentialCommands.CONFIG.TELEPORT_DELAY_TICKS > 0) {
         TeleportManager.getInstance().queueTeleport(queuedTeleport);
      } else {
         teleport(queuedTeleport.getPlayerData(), queuedTeleport.getDest(), queuedTeleport.getDestName());
      }
   }

   public static void requestTeleport(ServerPlayer playerEntity, MinecraftLocation dest, MutableComponent destName) {
      requestTeleport(((ServerPlayerEntityAccess)playerEntity).ec$getPlayerData(), dest, destName);
   }

   public static void teleport(QueuedTeleport queuedTeleport) {
      queuedTeleport.complete();
      teleport(queuedTeleport.getPlayerData(), queuedTeleport.getDest(), queuedTeleport.getDestName());
   }

   public static void teleport(PlayerData pData, MinecraftLocation dest, MutableComponent destName) {
      ServerPlayer player = pData.getPlayer();
      if (!EssentialCommands.CONFIG.ALLOW_TELEPORT_BETWEEN_DIMENSIONS
         && !playerHasTpRulesBypass(player, "essentialcommands.bypass.allow_teleport_between_dimensions")
         && dest.dim() != player.level().dimension()) {
         pData.sendError("teleport.error.interdimensional_teleport_disabled");
      } else {
         execTeleport(player, dest, destName);
      }
   }

   private static void execTeleport(ServerPlayer playerEntity, MinecraftLocation dest, MutableComponent destName) {
      playerEntity.teleportTo(
         playerEntity.getServer().getLevel(dest.dim()), dest.pos().x, dest.pos().y, dest.pos().z, dest.headYaw(), dest.pitch()
      );
      ServerPlayerEntityAccess playerAccess = (ServerPlayerEntityAccess)playerEntity;
      PlayerProfile playerProfile = playerAccess.ec$getProfile();
      playerAccess.ec$getPlayerData()
         .sendMessage(
            "teleport.done",
            playerProfile.shouldPrintTeleportCoordinates()
               ? TextUtil.join(new Component[]{destName, dest.toText(playerProfile)}, Component.literal(" "))
               : destName
         );
   }

   static boolean playerHasTpRulesBypass(ServerPlayer player, String permission) {
      return player.hasPermissions(4) && EssentialCommands.CONFIG.OPS_BYPASS_TELEPORT_RULES || ECPerms.check(player.createCommandSourceStack(), permission, 5);
   }
}
