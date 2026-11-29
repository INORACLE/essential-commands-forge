package com.fibermc.essentialcommands.access;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.teleportation.QueuedTeleport;
import com.fibermc.essentialcommands.text.ECText;

public interface ServerPlayerEntityAccess {
   QueuedTeleport ec$getQueuedTeleport();

   void ec$setQueuedTeleport(QueuedTeleport var1);

   QueuedTeleport ec$endQueuedTeleport();

   PlayerData ec$getPlayerData();

   void ec$setPlayerData(PlayerData var1);

   PlayerProfile ec$getProfile();

   void ec$setProfile(PlayerProfile var1);

   ECText ec$getEcText();
}
