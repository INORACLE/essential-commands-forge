package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Keeps AFK players from counting toward the sleeping percentage, so one idle player
 * cannot hold up the night skip for everyone else.
 *
 * <p>Vanilla rebuilds the counters from scratch at the start of {@code update}. Rather
 * than adjusting a private counter afterwards, the spectator probe is answered "yes"
 * for AFK players, which skips them in exactly the same place vanilla skips spectators.
 */
@Mixin(SleepStatus.class)
public class SleepManagerMixin {

    @Redirect(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"
        )
    )
    private boolean ec$treatAfkAsSpectator(ServerPlayer player) {
        if (player.isSpectator()) {
            return true;
        }
        if (!EssentialCommands.CONFIG.ENABLE_AFK || !EssentialCommands.CONFIG.AUTO_AFK_ENABLED) {
            return false;
        }
        PlayerData playerData = ((ServerPlayerEntityAccess) player).ec$getPlayerData();
        return playerData.ticksSinceLastActionOrMove() > EssentialCommands.CONFIG.AUTO_AFK_TICKS;
    }
}
