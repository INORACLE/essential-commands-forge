package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.config.EssentialCommandsConfig;
import com.fibermc.essentialcommands.events.PlayerDamageCallback;
import com.fibermc.essentialcommands.events.PlayerDeathCallback;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.playerdata.PlayerProfileFactory;
import com.fibermc.essentialcommands.playerdata.PlayerDataFactory;
import com.fibermc.essentialcommands.teleportation.QueuedTeleport;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin extends PlayerEntityMixin implements ServerPlayerEntityAccess {

    @Unique
    public QueuedTeleport ecQueuedTeleport;

    @Unique
    public PlayerData ec$playerData;

    @Unique
    public PlayerProfile ec$profile;

    @Unique
    public ECText ec$ecText;

    @Inject(method = "die", at = @At("HEAD"))
    public void onDeath(DamageSource damageSource, CallbackInfo callbackInfo) {
        PlayerDeathCallback.EVENT.invoker().onDeath((ServerPlayer) (Object) this, damageSource);
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    public void onDamage(DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            PlayerDamageCallback.EVENT.invoker().onPlayerDamaged((ServerPlayer) (Object) this, damageSource);
        }
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V", at = @At("HEAD"))
    public void onTeleport(ServerLevel targetWorld, double x, double y, double z, float yaw, float pitch, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (!self.isSpectator()) {
            this.ec$getPlayerData().setPreviousLocation(new MinecraftLocation(self));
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
        QueuedTeleport prev = this.ecQueuedTeleport;
        this.ecQueuedTeleport = null;
        return prev;
    }

    @Override
    public PlayerData ec$getPlayerData() {
        if (this.ec$playerData != null) {
            return this.ec$playerData;
        }
        ServerPlayer playerEntity = (ServerPlayer) (Object) this;
        EssentialCommands.LOGGER.info(String.format(
            "[Essential Commands] Loading PlayerData for player with uuid '%s'.", playerEntity.getStringUUID()));
        PlayerData playerData = PlayerDataFactory.create(playerEntity);
        this.ec$setPlayerData(playerData);
        return playerData;
    }

    @Override
    public void ec$setPlayerData(PlayerData playerData) {
        this.ec$playerData = playerData;
    }

    @Override
    public PlayerProfile ec$getProfile() {
        if (this.ec$profile != null) {
            return this.ec$profile;
        }
        ServerPlayer playerEntity = (ServerPlayer) (Object) this;
        EssentialCommands.LOGGER.info(String.format(
            "[Essential Commands] Loading PlayerProfile for player with uuid '%s'.", playerEntity.getStringUUID()));
        PlayerProfile profile = PlayerProfileFactory.create(playerEntity);
        this.ec$setProfile(profile);
        return profile;
    }

    @Override
    public void ec$setProfile(PlayerProfile profile) {
        this.ec$profile = profile;
    }

    @Override
    public ECText ec$getEcText() {
        if (this.ec$ecText == null) {
            this.ec$ecText = ECText.forPlayer((ServerPlayer) (Object) this);
        }
        return this.ec$ecText;
    }
}
