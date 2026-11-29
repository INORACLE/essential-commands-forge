package com.fibermc.essentialcommands.commands.suggestions;

import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class OfflinePlayerRepo {
   private final HashMap<String, GameProfile> gameProfileCache = new HashMap<>();
   private final MinecraftServer server;

   public OfflinePlayerRepo(MinecraftServer server) {
      this.server = server;
   }

   public CompletableFuture<ServerPlayer> getOfflinePlayerByNameAsync(String playerName) {
      return this.getGameProfile(playerName).handle((gameProfile, throwable) -> gameProfile == null ? null : this.getOfflinePlayer(gameProfile));
   }

   public ServerPlayer getOfflinePlayer(GameProfile playerProfile) {
      ServerPlayer player = new ServerPlayer(this.server, this.server.overworld(), playerProfile);
      this.server.getPlayerList().load(player);
      return player;
   }

   public CompletableFuture<GameProfile> getGameProfile(String playerName) {
      GameProfile profile = this.gameProfileCache.get(playerName);
      if (profile != null) {
         CompletableFuture.completedFuture(profile);
      }

      return this.requestGameProfile(playerName).whenComplete((gameProfile, err) -> {
         if (gameProfile != null) {
            this.gameProfileCache.put(gameProfile.getName(), gameProfile);
         }
      });
   }

   private CompletableFuture<GameProfile> requestGameProfile(String playerName) {
      final CompletableFuture<GameProfile> out = new CompletableFuture<>();
      this.server.getProfileRepository().findProfilesByNames(new String[]{playerName}, Agent.MINECRAFT, new ProfileLookupCallback() {
         public void onProfileLookupSucceeded(GameProfile profile) {
            System.out.println(profile.toString());
            out.complete(profile);
         }

         public void onProfileLookupFailed(GameProfile profile, Exception exception) {
            out.complete(null);
         }
      });
      return out;
   }
}
