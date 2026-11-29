package com.fibermc.essentialcommands.events;

import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public interface PlayerDeathCallback {
   Event<PlayerDeathCallback> EVENT = Event.createArrayBacked(PlayerDeathCallback.class, listeners -> (player, damageSource) -> {
         for (PlayerDeathCallback event : listeners) {
            event.onDeath(player, damageSource);
         }
      });

   void onDeath(ServerPlayer var1, DamageSource var2);
}
