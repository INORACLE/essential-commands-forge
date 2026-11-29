package com.fibermc.essentialcommands.events;

import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public interface PlayerDamageCallback {
   Event<PlayerDamageCallback> EVENT = Event.createArrayBacked(PlayerDamageCallback.class, listeners -> (playerId, damageSource) -> {
         for (PlayerDamageCallback event : listeners) {
            event.onPlayerDamaged(playerId, damageSource);
         }
      });

   void onPlayerDamaged(ServerPlayer var1, DamageSource var2);
}
