package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ServerScoreboard.class})
public class ServerScoreboardMixin {
   @Inject(
      method = {"addPlayerToTeam"},
      at = {@At("RETURN")}
   )
   public void onAddPlayerToTeam(String playerName, PlayerTeam team, CallbackInfoReturnable<Boolean> cir) {
      try {
         PlayerDataManager.getInstance().markNicknameDirty(playerName);
      } catch (NullPointerException var5) {
      }
   }

   @Inject(
      method = {"removePlayerFromTeam"},
      at = {@At("RETURN")}
   )
   public void onRemovePlayerFromTeam(String playerName, PlayerTeam team, CallbackInfo ci) {
      try {
         PlayerDataManager.getInstance().markNicknameDirty(playerName);
      } catch (NullPointerException var5) {
      }
   }

   @Inject(
      method = {"updateScoreboardTeam"},
      at = {@At("RETURN")}
   )
   public void onUpdateScoreboardTeam(PlayerTeam team, CallbackInfo ci) {
      PlayerDataManager playerDataManager = PlayerDataManager.getInstance();
      if (playerDataManager != null) {
         team.getPlayers().forEach(playerDataManager::markNicknameDirty);
      }
   }

   @Inject(
      method = {"updateRemovedTeam"},
      at = {@At("RETURN")}
   )
   public void onUpdateRemovedTeam(PlayerTeam team, CallbackInfo ci) {
      PlayerDataManager playerDataManager = PlayerDataManager.getInstance();
      if (playerDataManager != null) {
         team.getPlayers().forEach(playerDataManager::markNicknameDirty);
      }
   }
}
