package com.fibermc.essentialcommands.events;

import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.server.level.ServerPlayer;

public interface PlayerRespawnCallback {
   Event<PlayerRespawnCallback> EVENT = Event.createArrayBacked(PlayerRespawnCallback.class, listeners -> (oldPlayer, newPlayer) -> {
         for (PlayerRespawnCallback event : listeners) {
            event.onPlayerRespawn(oldPlayer, newPlayer);
         }
      });

   void onPlayerRespawn(ServerPlayer var1, ServerPlayer var2);
}
