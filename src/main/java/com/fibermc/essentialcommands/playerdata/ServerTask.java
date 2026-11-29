package com.fibermc.essentialcommands.playerdata;

import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public interface ServerTask {
   @Nullable
   String id();

   Consumer<MinecraftServer> task();

   static ServerTask of(@Nullable String id, Runnable runnable) {
      return new ServerTask() {
         @Nullable
         @Override
         public String id() {
            return null;
         }

         @Override
         public Consumer<MinecraftServer> task() {
            return ignServer -> runnable.run();
         }
      };
   }

   static ServerTask of(@Nullable String id, Consumer<MinecraftServer> task) {
      return new ServerTask() {
         @Nullable
         @Override
         public String id() {
            return id;
         }

         @Override
         public Consumer<MinecraftServer> task() {
            return task;
         }
      };
   }
}
