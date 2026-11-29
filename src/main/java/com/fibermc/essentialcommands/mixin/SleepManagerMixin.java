package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(SleepStatus.class)
public class SleepManagerMixin {
    @Shadow
    private int activePlayers;

    @Inject(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"
        ),
        locals = LocalCapture.CAPTURE_FAILSOFT
    )
    public void orIsAfk(List<ServerPlayer> players, CallbackInfoReturnable<Boolean> cir,
                        int i, int j, Iterator<ServerPlayer> iterator, ServerPlayer serverPlayer) {
        if (EssentialCommands.CONFIG.ENABLE_AFK && EssentialCommands.CONFIG.AUTO_AFK_ENABLED) {
            PlayerData playerData = ((ServerPlayerEntityAccess) serverPlayer).ec$getPlayerData();
            if (!serverPlayer.isSpectator()
                && !serverPlayer.isSleeping()
                && playerData.ticksSinceLastActionOrMove() > EssentialCommands.CONFIG.AUTO_AFK_TICKS) {
                this.activePlayers--;
            }
        }
    }
}
