package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.PlayerTeleporter;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class SpawnCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
      Optional<MinecraftLocation> loc = worldDataManager.getSpawn();
      PlayerData playerData = PlayerData.accessFromContextOrThrow(context);
      if (loc.isEmpty()) {
         playerData.sendCommandError("cmd.spawn.tp.error.no_spawn_set");
         return -2;
      } else {
         ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
         MutableComponent styledLocationName = ECText.access(senderPlayer).getText("cmd.spawn.location_name");
         PlayerTeleporter.requestTeleport(senderPlayer, loc.get(), styledLocationName);
         return 1;
      }
   }
}
