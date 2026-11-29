package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.AbilityCompat;
import com.fibermc.essentialcommands.events.PlayerConnectCallback;
import com.fibermc.essentialcommands.events.PlayerLeaveCallback;
import com.fibermc.essentialcommands.events.PlayerRespawnCallback;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(PlayerList.class)
public abstract class PlayerManagerMixin {

    @Inject(
        method = "placeNewPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"
        )
    )
    public void onPlayerConnect(Connection connection, ServerPlayer player, CallbackInfo callbackInfo) {
        PlayerConnectCallback.EVENT.invoker().onPlayerConnect(connection, player);
        AbilityCompat.revokeInvulnerable(player);
    }

    @ModifyExpressionValue(
        method = "placeNewPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;getLevel(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/server/level/ServerLevel;"
        )
    )
    public ServerLevel onPlayerConnect_firstConnect_spawnPositionOverride(
        ServerLevel original,
        @Local(ordinal = 0, argsOnly = true) ServerPlayer player,
        @Local(ordinal = 0) CompoundTag playerNbt
    ) {
        if (playerNbt != null) {
            return original;
        }

        MinecraftLocation[] location = new MinecraftLocation[1];
        PlayerDataManager.handleRespawnAtEcSpawn(null, spawnPos -> location[0] = spawnPos);

        if (location[0] == null) {
            return original;
        }

        player.setPos(location[0].pos().x, location[0].pos().y, location[0].pos().z);
        return player.server.getLevel(location[0].dim());
    }

    @Inject(method = "remove", at = @At("HEAD"))
    public void onPlayerLeave(ServerPlayer player, CallbackInfo callbackInfo) {
        PlayerLeaveCallback.EVENT.invoker().onPlayerLeave(player);
    }

    @Inject(
        method = "respawn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;restoreFrom(Lnet/minecraft/server/level/ServerPlayer;Z)V"
        ),
        locals = LocalCapture.CAPTURE_FAILHARD
    )
    public void onRespawnPlayer(
        ServerPlayer oldServerPlayerEntity, boolean alive, CallbackInfoReturnable<ServerPlayer> cir,
        BlockPos blockPos, float f, boolean bl, ServerLevel serverWorld,
        Optional<Object> optional, ServerLevel serverWorld2, ServerPlayer serverPlayerEntity
    ) {
        PlayerDataManager.handlePlayerDataRespawnSync(oldServerPlayerEntity, serverPlayerEntity);
    }

    @Inject(
        method = "respawn",
        at = @At(value = "RETURN")
    )
    public void onRespawnPlayer_finish(
        ServerPlayer oldServerPlayerEntity, boolean alive, CallbackInfoReturnable<ServerPlayer> cir
    ) {
        ServerPlayer newPlayer = cir.getReturnValue();
        if (newPlayer != null) {
            PlayerDataManager.handleRespawnAtEcSpawn(oldServerPlayerEntity, spawnLoc -> {
                newPlayer.teleportTo(
                    newPlayer.server.getLevel(spawnLoc.dim()),
                    spawnLoc.pos().x, spawnLoc.pos().y, spawnLoc.pos().z,
                    newPlayer.getYRot(), newPlayer.getXRot()
                );
            });
            PlayerRespawnCallback.EVENT.invoker().onPlayerRespawn(oldServerPlayerEntity, newPlayer);
        }
    }
}
