package com.fibermc.essentialcommands.playerdata;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.commands.MotdCommand;
import com.fibermc.essentialcommands.events.PlayerConnectCallback;
import com.fibermc.essentialcommands.events.PlayerDataManagerTickCallback;
import com.fibermc.essentialcommands.events.PlayerDeathCallback;
import com.fibermc.essentialcommands.events.PlayerLeaveCallback;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.fibermc.essentialcommands.types.RespawnCondition;
import dev.jpcode.eccore.config.expression.ExpressionEvaluationContext;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.ServerEvents;
import com.fibermc.essentialcommands.event.ServerEvents.EndTick;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import com.fibermc.essentialcommands.event.ServerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.damagesource.DamageSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerDataManager {
   private final ConcurrentHashMap<UUID, PlayerData> dataMap;
   private final List<PlayerData> changedNicknames;
   private final List<String> changedTeams;
   private final List<ServerTask> nextTickTasks;
   private static PlayerDataManager instance;
   public static final Event<PlayerDataManagerTickCallback> TICK_EVENT = Event.createArrayBacked(
      PlayerDataManagerTickCallback.class, listeners -> (playerDataManager, server) -> {
            for (PlayerDataManagerTickCallback event : listeners) {
               event.onTick(playerDataManager, server);
               server.overworld().updateSleepingPlayerList();
            }
         }
   );

   public PlayerDataManager() {
      instance = this;
      this.changedNicknames = new ArrayList<>();
      this.changedTeams = new ArrayList<>();
      this.nextTickTasks = new ArrayList<>();
      this.dataMap = new ConcurrentHashMap<>();
   }

   public static void init() {
      PlayerConnectCallback.EVENT.register(PlayerDataManager::initializePlayerDataForConnect);
      PlayerLeaveCallback.EVENT.register(PlayerDataManager::handleUnloadPlayerDataForLeave);
      PlayerDeathCallback.EVENT.register(PlayerDataManager::handleSetPreviousLocationForDeath);
      ServerEvents.END_TICK.register((EndTick)server -> getInstance().tick(server));
      ServerEvents.PLAY_CONNECTION_JOIN.register(PlayerDataManager::handleSendMotdForGameJoin);
   }

   private static void handleSendMotdForGameJoin(ServerPlayer player) {
      if (EssentialCommands.CONFIG.ENABLE_MOTD) {
                  MotdCommand.exec(player);
      }
   }

   public static boolean exists() {
      return instance != null;
   }

   public static PlayerDataManager getInstance() {
      return instance != null ? instance : new PlayerDataManager();
   }

   public void markNicknameDirty(PlayerData playerData) {
      this.changedNicknames.add(playerData);
   }

   public void markNicknameDirty(String playerName) {
      this.changedTeams.add(playerName);
   }

   public void queueNicknameUpdatesForAllPlayers() {
      this.scheduleTask(
         "nickname-update",
         server -> server.getPlayerList()
               .broadcastAll(
                  new ClientboundPlayerInfoUpdatePacket(
                     EnumSet.of(Action.UPDATE_DISPLAY_NAME),
                     this.getAllPlayerData().stream().filter(pd -> pd.getNickname().isPresent()).map(PlayerData::getPlayer).toList()
                  )
               )
      );
   }

   public void tick(MinecraftServer server) {
      if (EssentialCommands.CONFIG.NICKNAMES_IN_PLAYER_LIST && server.getTickCount() % 100 == 0 && this.changedNicknames.size() + this.changedTeams.size() > 0) {
         PlayerList serverPlayerManager = server.getPlayerList();
         Set<ServerPlayer> allChangedNicknamePlayers = Stream.concat(
               this.changedNicknames.stream().map(PlayerData::getPlayer), this.changedTeams.stream().map(serverPlayerManager::getPlayerByName)
            )
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
         server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(Action.UPDATE_DISPLAY_NAME), allChangedNicknamePlayers));
         this.changedNicknames.forEach(PlayerData::save);
         this.changedNicknames.clear();
         this.changedTeams.clear();
      }

      if (!this.nextTickTasks.isEmpty()) {
         for (ServerTask nextTickTask : this.nextTickTasks) {
            nextTickTask.task().accept(server);
         }

         this.nextTickTasks.clear();
      }

      ((PlayerDataManagerTickCallback)TICK_EVENT.invoker()).onTick(this, server);
      this.getAllPlayerData().forEach(PlayerData::onTickEnd);
   }

   public void scheduleTask(Runnable task) {
      this.nextTickTasks.add(ServerTask.of(null, task));
   }

   public void scheduleTask(Consumer<MinecraftServer> task) {
      this.nextTickTasks.add(ServerTask.of(null, task));
   }

   public void scheduleTask(@NotNull String id, Consumer<MinecraftServer> task) {
      if (!this.nextTickTasks.stream().anyMatch(existingTask -> id.equals(existingTask.id()))) {
         this.nextTickTasks.add(ServerTask.of(id, task));
      }
   }

   private static void initializePlayerDataForConnect(Connection connection, ServerPlayer player) {
      ServerPlayerEntityAccess playerAccess = (ServerPlayerEntityAccess)player;
      PlayerData playerData = getInstance().loadPlayerData(player);
      playerAccess.ec$setPlayerData(playerData);
      playerAccess.ec$getProfile();
      playerAccess.ec$getEcText();
   }

   private static void handleUnloadPlayerDataForLeave(ServerPlayer player) {
      getInstance().unloadPlayerData(player);
   }

   public static void handlePlayerDataRespawnSync(ServerPlayer oldPlayerEntity, ServerPlayer newPlayerEntity) {
      ServerPlayerEntityAccess oldPlayerAccess = (ServerPlayerEntityAccess)oldPlayerEntity;
      ServerPlayerEntityAccess newPlayerAccess = (ServerPlayerEntityAccess)newPlayerEntity;
      PlayerData playerData = oldPlayerAccess.ec$getPlayerData();
      playerData.updatePlayerEntity(newPlayerEntity);
      newPlayerAccess.ec$setPlayerData(playerData);
      PlayerProfile profile = oldPlayerAccess.ec$getProfile();
      profile.updatePlayerEntity(newPlayerEntity);
      newPlayerAccess.ec$setProfile(profile);
   }

   public static void handleRespawnAtEcSpawn(ServerPlayer oldPlayerEntity, Consumer<MinecraftLocation> onOverwriteSpawn) {
      WorldDataManager worldMgr = ManagerLocator.getInstance().getWorldDataManager();
      Optional<MinecraftLocation> spawnLocOpt = worldMgr.getSpawn();
      if (!spawnLocOpt.isEmpty()) {
         final MinecraftLocation spawnLoc = spawnLocOpt.get();
         ExpressionEvaluationContext<RespawnCondition> ctx = new ExpressionEvaluationContext<RespawnCondition>() {
            private boolean isSameWorld() {
               return oldPlayerEntity.level().dimension() == spawnLoc.dim();
            }

            private boolean hasNoBed() {
               BlockPos vanillaPlayerSpawnPoint = oldPlayerEntity.getRespawnPosition();
               return vanillaPlayerSpawnPoint == null;
            }

            public boolean matches(RespawnCondition condition) {
               return switch (condition) {
                  case Never -> false;
                  case Always -> true;
                  case SameWorld -> this.isSameWorld();
                  case NoBed -> this.hasNoBed();
                  case FirstJoin -> oldPlayerEntity == null;
               };
            }
         };
         if (EssentialCommands.CONFIG.RESPAWN_AT_EC_SPAWN.matches(ctx)) {
            onOverwriteSpawn.accept(spawnLoc);
         }
      }
   }

   private static void handleSetPreviousLocationForDeath(ServerPlayer playerEntity, DamageSource damageSource) {
      PlayerData pData = ((ServerPlayerEntityAccess)playerEntity).ec$getPlayerData();
      if (EssentialCommands.CONFIG.ALLOW_BACK_ON_DEATH) {
         pData.setPreviousLocation(new MinecraftLocation(pData.getPlayer()));
      }
   }

   private PlayerData loadPlayerData(ServerPlayer player) {
      PlayerData playerData = ((ServerPlayerEntityAccess)player).ec$getPlayerData();
      this.dataMap.put(player.getUUID(), playerData);
      return playerData;
   }

   PlayerData getPlayerDataFromUUID(UUID playerID) {
      return this.dataMap.get(playerID);
   }

   private void unloadPlayerData(ServerPlayer player) {
      this.dataMap.remove(player.getUUID());
   }

   public Collection<PlayerData> getAllPlayerData() {
      return this.dataMap.values();
   }

   @Nullable
   public PlayerData getByUuid(UUID uuid) {
      return this.dataMap.get(uuid);
   }

   public List<PlayerData> getPlayerDataMatchingNickname(String nickname) {
      return this.dataMap
         .values()
         .stream()
         .filter(playerData -> playerData.getNickname().map(nick -> nick.getString().equalsIgnoreCase(nickname)).orElse(false))
         .collect(Collectors.toList());
   }
}
