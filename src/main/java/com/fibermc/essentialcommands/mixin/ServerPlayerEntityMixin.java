package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.config.EssentialCommandsConfig;
import com.fibermc.essentialcommands.events.PlayerDamageCallback;
import com.fibermc.essentialcommands.events.PlayerDeathCallback;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataFactory;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.playerdata.PlayerProfileFactory;
import com.fibermc.essentialcommands.teleportation.QueuedTeleport;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin({ServerPlayer.class})
public abstract class ServerPlayerEntityMixin extends PlayerEntityMixin implements ServerPlayerEntityAccess {
   @Unique
   public QueuedTeleport ecQueuedTeleport;
   @Unique
   public PlayerData ec$playerData;
   @Unique
   public PlayerProfile ec$profile;
   @Unique
   public ECText ec$ecText;

   @Shadow
   public abstract boolean isSpectator();

   @Inject(
      method = {"onDeath"},
      at = {@At("HEAD")}
   )
   public void onDeath(DamageSource damageSource, CallbackInfo callbackInfo) {
      ((PlayerDeathCallback)PlayerDeathCallback.EVENT.invoker()).onDeath((ServerPlayer)(Object)this, damageSource);
   }

   @Inject(
      method = {"damage"},
      at = {@At("RETURN")}
   )
   public void onDamage(DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         ((PlayerDamageCallback)PlayerDamageCallback.EVENT.invoker()).onPlayerDamaged((ServerPlayer)(Object)this, damageSource);
      }
   }

   @Inject(
      method = {"changeGameMode"},
      at = {@At("RETURN")}
   )
   public void onChangeGameMode(GameType gameMode, CallbackInfoReturnable<Boolean> cir) {
   }

   @Inject(
      method = {"teleport(Lnet/minecraft/server/world/ServerWorld;DDDFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/PlayerManager;sendPlayerStatus(Lnet/minecraft/server/network/ServerPlayerEntity;)V"
      )},
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   public void onTeleportBetweenWorlds(
      ServerLevel targetWorld, double x, double y, double z, float yaw, float pitch, CallbackInfo ci, ServerLevel serverWorld, LevelData worldProperties
   ) {
      PlayerData playerData = this.ec$getPlayerData();
      playerData.updatePlayerEntity((ServerPlayer)(Object)this);
   }

   @Inject(
      method = {"worldChanged"},
      at = {@At("RETURN")},
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   public void onWorldChanged(ServerLevel origin, CallbackInfo ci, ResourceKey<Level> registryKey, ResourceKey<Level> registryKey2) {
      PlayerData playerData = this.ec$getPlayerData();
      if (EssentialCommands.CONFIG.RECHECK_PLAYER_ABILITY_PERMISSIONS_ON_DIMENSION_CHANGE) {
         PlayerDataManager.getInstance().scheduleTask(playerData::clearAbilitiesWithoutPermisisons);
      }
   }

   @Override
   public QueuedTeleport ec$getQueuedTeleport() {
      return this.ecQueuedTeleport;
   }

   @Override
   public void ec$setQueuedTeleport(QueuedTeleport queuedTeleport) {
      this.ecQueuedTeleport = queuedTeleport;
   }

   @Override
   public QueuedTeleport ec$endQueuedTeleport() {
      QueuedTeleport prevQueuedTeleport = this.ecQueuedTeleport;
      this.ecQueuedTeleport = null;
      return prevQueuedTeleport;
   }

   @Inject(
      method = {"getPlayerListName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void getPlayerListName(CallbackInfoReturnable<Component> cir) {
      if (EssentialCommandsConfig.getValueSafe(EssentialCommands.BACKING_CONFIG.NICKNAMES_IN_PLAYER_LIST, true)) {
         cir.setReturnValue(((ServerPlayer)(Object)this).getDisplayName());
         cir.cancel();
      }
   }

   @Override
   public PlayerData ec$getPlayerData() {
      if (this.ec$playerData != null) {
         return this.ec$playerData;
      } else {
         ServerPlayer playerEntity = (ServerPlayer)(Object)this;
         EssentialCommands.LOGGER.info(String.format("[Essential Commands] Loading PlayerData for player with uuid '%s'.", playerEntity.getStringUUID()));
         PlayerData playerData = PlayerDataFactory.create(playerEntity);
         this.ec$setPlayerData(playerData);
         return playerData;
      }
   }

   @Override
   public void ec$setPlayerData(PlayerData playerData) {
      this.ec$playerData = playerData;
   }

   @Override
   public PlayerProfile ec$getProfile() {
      if (this.ec$profile != null) {
         return this.ec$profile;
      } else {
         ServerPlayer playerEntity = (ServerPlayer)(Object)this;
         EssentialCommands.LOGGER.info(String.format("[Essential Commands] Loading PlayerProfile for player with uuid '%s'.", playerEntity.getStringUUID()));
         PlayerProfile profile = PlayerProfileFactory.create(playerEntity);
         this.ec$setProfile(profile);
         return profile;
      }
   }

   @Override
   public void ec$setProfile(PlayerProfile profile) {
      this.ec$profile = profile;
   }

   @Override
   public ECText ec$getEcText() {
      return this.ec$ecText != null ? this.ec$ecText : (this.ec$ecText = ECText.forPlayer((ServerPlayer)(Object)this));
   }

   @Inject(
      method = {"teleport(Lnet/minecraft/server/world/ServerWorld;DDDFF)V"},
      at = {@At("HEAD")}
   )
   public void onTeleport(ServerLevel targetWorld, double x, double y, double z, float yaw, float pitch, CallbackInfo ci) {
      if (!this.isSpectator()) {
         this.ec$getPlayerData().setPreviousLocation(new MinecraftLocation((ServerPlayer)(Object)this));
      }
   }

   @Inject(
      method = {"enterCombat"},
      at = {@At("RETURN")}
   )
   public void onEnterCombat(CallbackInfo ci) {
      this.ec$playerData.setInCombat(true);
   }

   @Inject(
      method = {"endCombat"},
      at = {@At("RETURN")}
   )
   public void onExitCombat(CallbackInfo ci) {
      this.ec$playerData.setInCombat(false);
   }
}
