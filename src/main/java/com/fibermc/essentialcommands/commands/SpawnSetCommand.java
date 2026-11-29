package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class SpawnSetCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      PlayerData playerData = PlayerData.access(senderPlayer);
      MinecraftLocation loc = new MinecraftLocation(senderPlayer);
      worldDataManager.setSpawn(loc);
      playerData.sendCommandFeedback("cmd.spawn.set.feedback", loc.toText(PlayerProfile.access(senderPlayer)));
      return 1;
   }
}
