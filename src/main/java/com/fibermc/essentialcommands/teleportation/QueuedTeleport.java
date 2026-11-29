package com.fibermc.essentialcommands.teleportation;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;

public abstract class QueuedTeleport {
   private int ticksRemaining;
   private final PlayerData playerData;
   private final Component destName;
   public final Vec3 initialPosition;

   public QueuedTeleport(PlayerData playerData, Component destName) {
      this.playerData = playerData;
      this.destName = destName;
      this.ticksRemaining = EssentialCommands.CONFIG.TELEPORT_DELAY_TICKS;
      this.initialPosition = playerData.getPlayer().position();
   }

   public QueuedTeleport(PlayerData playerData, Component destName, int delay) {
      this.playerData = playerData;
      this.destName = destName;
      this.ticksRemaining = delay;
      this.initialPosition = playerData.getPlayer().position();
   }

   public int getTicksRemaining() {
      return this.ticksRemaining;
   }

   public void tick(MinecraftServer server) {
      this.ticksRemaining--;
   }

   public abstract MinecraftLocation getDest();

   public MutableComponent getDestName() {
      return (MutableComponent)this.destName;
   }

   public PlayerData getPlayerData() {
      return this.playerData;
   }

   public void complete() {
      ((ServerPlayerEntityAccess)this.playerData.getPlayer()).ec$endQueuedTeleport();
   }
}
