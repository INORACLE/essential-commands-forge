package com.fibermc.essentialcommands.events;

import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;

public interface PlayerConnectCallback {
   Event<PlayerConnectCallback> EVENT = Event.createArrayBacked(PlayerConnectCallback.class, listeners -> (connection, player) -> {
         for (PlayerConnectCallback event : listeners) {
            event.onPlayerConnect(connection, player);
         }
      });

   void onPlayerConnect(Connection var1, ServerPlayer var2);
}
