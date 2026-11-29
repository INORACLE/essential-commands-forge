package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Player.class})
public abstract class PlayerEntityMixin {
   @Inject(
      method = {"getDisplayName"},
      at = {@At("RETURN")}
   )
   public void onGetDisplayName(CallbackInfoReturnable<Component> cir) {
   }

   @ModifyVariable(
      method = {"getDisplayName"},
      at = @At("STORE"),
      ordinal = 0
   )
   public MutableComponent injected(MutableComponent teamDecoratedName) {
      if (!ServerPlayer.class.isAssignableFrom(this.getClass())) {
         return teamDecoratedName;
      } else {
         PlayerData playerData = ((ServerPlayerEntityAccess)this).ec$getPlayerData();
         MutableComponent name = getNicknameStyledName(teamDecoratedName, playerData);
         return playerData.isAfk() ? Component.empty().append(EssentialCommands.CONFIG.AFK_PREFIX).append(name) : name;
      }
   }

   private static MutableComponent getNicknameStyledName(MutableComponent teamDecoratedName, PlayerData playerData) {
      try {
         if (playerData.getNickname().isPresent()) {
            MutableComponent nickname = playerData.getFullNickname();
            Style nicknameStyle = nickname.getStyle();
            if (nicknameStyle.getClickEvent() == null) {
               nickname.setStyle(nicknameStyle.withClickEvent(teamDecoratedName.getStyle().getClickEvent()));
            }

            ServerPlayer serverPlayerEntity = playerData.getPlayer();
            return PlayerTeam.formatNameForTeam(serverPlayerEntity.getScoreboard().getPlayersTeam(serverPlayerEntity.getScoreboardName()), nickname);
         }
      } catch (NullPointerException var5) {
         var5.printStackTrace();
      }

      return teamDecoratedName;
   }
}
