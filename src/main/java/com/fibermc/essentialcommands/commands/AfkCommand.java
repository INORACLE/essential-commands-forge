package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandRuntimeException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class AfkCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer player = source.getPlayerOrException();
      ServerPlayerEntityAccess playerAccess = (ServerPlayerEntityAccess)player;
      PlayerData playerData = playerAccess.ec$getPlayerData();
      PlayerProfile playerProfile = playerAccess.ec$getProfile();
      if (EssentialCommands.CONFIG.INVULN_WHILE_AFK && playerData.isInCombat()) {
         throw new CommandRuntimeException(playerAccess.ec$getEcText().getText("cmd.afk.error.in_combat", TextFormatType.Error, playerProfile));
      } else {
         playerData.setAfk(!playerData.isAfk());
         playerData.updateLastActionTick();
         return 0;
      }
   }
}
