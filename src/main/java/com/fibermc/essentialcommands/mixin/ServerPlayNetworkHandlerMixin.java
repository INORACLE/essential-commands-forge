package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.events.PlayerActCallback;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ServerGamePacketListenerImpl.class})
public class ServerPlayNetworkHandlerMixin {
   private PlayerData getPlayerData() {
      ServerPlayer player = ((ServerGamePacketListenerImpl)(Object)this).player;
      return ((ServerPlayerEntityAccess)player).ec$getPlayerData();
   }

   private void invokeActEvent(Packet<ServerGamePacketListener> packet) {
      ((PlayerActCallback)this.getPlayerData().playerActEvent.invoker()).onPlayerAct(packet);
   }

   @Inject(
      method = {"onPlayerAction"},
      at = {@At("RETURN")}
   )
   public void onPlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
      this.invokeActEvent(packet);
   }

   @Inject(
      method = {"onPlayerInteractBlock"},
      at = {@At("RETURN")}
   )
   public void onPlayerInteractBlock(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
      this.invokeActEvent(packet);
   }

   @Inject(
      method = {"onPlayerInteractItem"},
      at = {@At("RETURN")}
   )
   public void onPlayerInteractItem(ServerboundUseItemPacket packet, CallbackInfo ci) {
      this.invokeActEvent(packet);
   }

   @Inject(
      method = {"onBoatPaddleState"},
      at = {@At("RETURN")}
   )
   public void onBoatPaddleState(ServerboundPaddleBoatPacket packet, CallbackInfo ci) {
      this.invokeActEvent(packet);
   }

   @Inject(
      method = {"onPlayerInteractEntity"},
      at = {@At("RETURN")}
   )
   public void onPlayerInteractEntity(ServerboundInteractPacket packet, CallbackInfo ci) {
      this.invokeActEvent(packet);
   }
}
