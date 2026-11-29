package com.fibermc.essentialcommands.teleportation;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.events.PlayerDamageCallback;
import com.fibermc.essentialcommands.events.PlayerDataManagerTickCallback;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import dev.jpcode.eccore.util.TimeUtil;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public final class TeleportManager {
   private final List<TeleportRequest> activeTeleportRequests;
   private final List<PlayerData> playersOnTeleportCooldown;
   private final Map<UUID, QueuedTeleport> queuedTeleportMap;
   private static TeleportManager instance;

   private TeleportManager() {
      instance = this;
      this.activeTeleportRequests = new LinkedList<>();
      this.playersOnTeleportCooldown = new LinkedList<>();
      this.queuedTeleportMap = new ConcurrentHashMap<>();
   }

   public static TeleportManager getInstance() {
      if (instance == null) {
         instance = new TeleportManager();
      }

      return instance;
   }

   public static void init() {
      getInstance();
      PlayerDamageCallback.EVENT.register((PlayerDamageCallback)(playerEntity, source) -> instance.onPlayerDamaged(playerEntity, source));
      PlayerDataManager.TICK_EVENT.register((PlayerDataManagerTickCallback)(playerDataManager, server) -> instance.tick(server));
   }

   public void tick(MinecraftServer server) {
      this.activeTeleportRequests.removeIf(TeleportRequest::isEnded);

      for (TeleportRequest teleportRequest : this.activeTeleportRequests) {
         teleportRequest.incrementAgeTicks();
         if (teleportRequest.getAgeTicks() > EssentialCommands.CONFIG.TELEPORT_REQUEST_DURATION_TICKS) {
            teleportRequest.end();
            teleportRequest.getSenderPlayerData().sendMessage("teleport.request.expired.sender", teleportRequest.getTargetPlayer().getDisplayName());
            teleportRequest.getTargetPlayerData().sendMessage("teleport.request.expired.receiver", teleportRequest.getSenderPlayer().getDisplayName());
         }
      }

      ListIterator<PlayerData> tpCooldownIterator = this.playersOnTeleportCooldown.listIterator();

      while (tpCooldownIterator.hasNext()) {
         PlayerData playerData = tpCooldownIterator.next();
         playerData.tickTpCooldown();
         if (playerData.getTpCooldown() < 0) {
            tpCooldownIterator.remove();
         }
      }

      boolean shouldInterruptTeleportOnMove = EssentialCommands.CONFIG.TELEPORT_INTERRUPT_ON_MOVE;
      double maxMoveBeforeInterrupt = EssentialCommands.CONFIG.TELEPORT_INTERRUPT_ON_MOVE_AMOUNT;
      Iterator<Entry<UUID, QueuedTeleport>> tpQueueIter = this.queuedTeleportMap.entrySet().iterator();

      while (tpQueueIter.hasNext()) {
         Entry<UUID, QueuedTeleport> entry = tpQueueIter.next();
         QueuedTeleport queuedTeleport = entry.getValue();
         queuedTeleport.tick(server);
         PlayerData playerData = queuedTeleport.getPlayerData();
         if (shouldInterruptTeleportOnMove
            && playerData.hasMovedThisTick()
            && playerData.getPlayer().position().distanceTo(queuedTeleport.initialPosition) > maxMoveBeforeInterrupt
            && !PlayerTeleporter.playerHasTpRulesBypass(playerData.getPlayer(), "essentialcommands.bypass.teleport_interrupt_on_move")) {
            playerData.sendError("teleport.interruped.moved");
            tpQueueIter.remove();
         } else if (queuedTeleport.getTicksRemaining() < 0) {
            tpQueueIter.remove();
            PlayerTeleporter.teleport(queuedTeleport);
         }
      }
   }

   public void onPlayerDamaged(ServerPlayer playerEntity, DamageSource damageSource) {
      if (EssentialCommands.CONFIG.TELEPORT_INTERRUPT_ON_DAMAGED) {
         ServerPlayerEntityAccess playerAccess = (ServerPlayerEntityAccess)playerEntity;
         if (playerAccess.ec$getQueuedTeleport() != null
            && !PlayerTeleporter.playerHasTpRulesBypass(playerEntity, "essentialcommands.bypass.teleport_interrupt_on_damaged")) {
            playerAccess.ec$endQueuedTeleport();
            this.queuedTeleportMap.remove(playerEntity.getUUID());
            playerAccess.ec$getPlayerData().sendError("teleport.interrupted.damage");
         }
      }
   }

   public void startTpRequest(ServerPlayer requestSender, ServerPlayer targetPlayer, TeleportRequest.Type requestType) {
      PlayerData senderPlayerData = PlayerData.access(requestSender);
      PlayerData targetPlayerData = PlayerData.access(targetPlayer);
      TeleportRequest teleportRequest = new TeleportRequest(requestSender, targetPlayer, requestType);
      senderPlayerData.addSentTeleportRequest(teleportRequest);
      targetPlayerData.addIncomingTeleportRequest(teleportRequest);
      this.activeTeleportRequests.add(teleportRequest);
   }

   public void startTpCooldown(ServerPlayer player) {
      int teleportCooldownTicks = (int)(EssentialCommands.CONFIG.TELEPORT_COOLDOWN * 20.0);
      PlayerData playerData = PlayerData.access(player);
      playerData.setTpCooldown(teleportCooldownTicks);
      this.playersOnTeleportCooldown.add(playerData);
   }

   void queueTeleport(ServerPlayer player, MinecraftLocation dest, MutableComponent destName) {
      this.queueTeleport(new QueuedLocationTeleport(PlayerData.access(player), dest, destName));
   }

   void queueTeleport(QueuedTeleport queuedTeleport) {
      PlayerData playerData = queuedTeleport.getPlayerData();
      ServerPlayerEntityAccess playerAccess = (ServerPlayerEntityAccess)playerData.getPlayer();
      QueuedTeleport prevValue = this.queuedTeleportMap.put(queuedTeleport.getPlayerData().getPlayer().getUUID(), queuedTeleport);
      if (prevValue != null) {
         PlayerProfile profile = playerAccess.ec$getProfile();
         UnaryOperator<Style> styleUpdater = profile.nonOverwritingColorUpdater(TextFormatType.Accent);
         prevValue.getPlayerData()
            .sendMessage(
               "teleport.request.canceled_by_new", prevValue.getDestName().withStyle(styleUpdater), queuedTeleport.getDestName().withStyle(styleUpdater)
            );
      }

      playerAccess.ec$setQueuedTeleport(queuedTeleport);
      playerData.sendMessage(
         "teleport.queued",
         queuedTeleport.getDestName().setStyle(playerAccess.ec$getProfile().getStyle(TextFormatType.Accent)),
         playerAccess.ec$getEcText().accent(String.format("%.1f", TimeUtil.ticksToSeconds(EssentialCommands.CONFIG.TELEPORT_DELAY_TICKS)))
      );
   }
}
