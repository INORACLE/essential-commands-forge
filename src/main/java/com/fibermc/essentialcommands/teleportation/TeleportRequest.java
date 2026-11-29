package com.fibermc.essentialcommands.teleportation;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import net.minecraft.server.level.ServerPlayer;

public class TeleportRequest {
   public final TeleportRequest.Type type;
   private final PlayerData senderPlayer;
   private final PlayerData targetPlayer;
   private boolean isEnded = false;
   private int ageTicks = 0;

   public ServerPlayer getSenderPlayer() {
      return this.senderPlayer.getPlayer();
   }

   public ServerPlayer getTargetPlayer() {
      return this.targetPlayer.getPlayer();
   }

   public PlayerData getSenderPlayerData() {
      return this.senderPlayer;
   }

   public PlayerData getTargetPlayerData() {
      return this.targetPlayer;
   }

   public TeleportRequest(ServerPlayer senderPlayer, ServerPlayer targetPlayer, TeleportRequest.Type requestType) {
      this.type = requestType;
      this.senderPlayer = ((ServerPlayerEntityAccess)senderPlayer).ec$getPlayerData();
      this.targetPlayer = ((ServerPlayerEntityAccess)targetPlayer).ec$getPlayerData();
   }

   public void queue() {
      ServerPlayer teleportee;
      ServerPlayer tpDestination;
      if (this.type == TeleportRequest.Type.TPA_HERE) {
         tpDestination = this.senderPlayer.getPlayer();
         teleportee = this.targetPlayer.getPlayer();
      } else {
         if (this.type != TeleportRequest.Type.TPA_TO) {
            EssentialCommands.LOGGER.warn(String.format("Invalid teleport request type %s", this.type.toString()));
            return;
         }

         tpDestination = this.targetPlayer.getPlayer();
         teleportee = this.senderPlayer.getPlayer();
      }

      PlayerTeleporter.requestTeleport(new QueuedPlayerTeleport(teleportee, tpDestination));
   }

   public void incrementAgeTicks() {
      this.ageTicks++;
   }

   public int getAgeTicks() {
      return this.ageTicks;
   }

   public void end() {
      PlayerData targetPlayerData = this.getTargetPlayerData();
      if (targetPlayerData != null) {
         targetPlayerData.removeIncomingTeleportRequest(this.getSenderPlayer().getUUID());
         this.getSenderPlayerData().removeSentTeleportRequest(this);
      }

      this.isEnded = true;
   }

   public boolean isEnded() {
      return this.isEnded;
   }

   public static enum Type {
      TPA_TO,
      TPA_HERE;
   }
}
