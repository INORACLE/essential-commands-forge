package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerDataStorage.class})
public class WorldSaveHandlerMixin {
   @Inject(
      method = {"savePlayerData"},
      at = {@At("RETURN")}
   )
   public void onSavePlayerData(Player player, CallbackInfo ci) {
      ((ServerPlayerEntityAccess)player).ec$getPlayerData().save();
   }
}
