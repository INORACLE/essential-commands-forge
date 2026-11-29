package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records the pre-teleport location so {@code /back} can return there.
 *
 * <p>1.20.1 routes every {@code /teleport} through {@code performTeleport}; the
 * Fabric-era {@code teleport} helper no longer exists.
 */
@Mixin(TeleportCommand.class)
public class TeleportCommandMixin {

    @Inject(
        method = "performTeleport",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z"
        )
    )
    private static void execute(
        CommandSourceStack source,
        Entity target,
        ServerLevel world,
        double x, double y, double z,
        Set<RelativeMovement> movementFlags,
        float yaw, float pitch,
        @Coerce Object facingLocation,
        CallbackInfo ci
    ) throws CommandSyntaxException {
        if (target instanceof ServerPlayer targetPlayer
            && !targetPlayer.isSpectator()
            && target instanceof ServerPlayerEntityAccess access) {
            PlayerData targetPlayerData = access.ec$getPlayerData();
            targetPlayerData.setPreviousLocation(new MinecraftLocation(targetPlayer));
        }
    }
}
