package com.fibermc.essentialcommands.events;

import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.server.level.ServerPlayer;

public interface PlayerLeaveCallback {
   Event<PlayerLeaveCallback> EVENT = Event.createArrayBacked(PlayerLeaveCallback.class, listeners -> player -> {
         for (PlayerLeaveCallback event : listeners) {
            event.onPlayerLeave(player);
         }
      });

   void onPlayerLeave(ServerPlayer var1);
}
