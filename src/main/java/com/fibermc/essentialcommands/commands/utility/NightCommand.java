package com.fibermc.essentialcommands.commands.utility;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;

public class NightCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      PlayerData playerData = PlayerData.accessFromContextOrThrow(context);
      ServerLevel world = source.getServer().overworld();
      if (world.isNight()) {
         playerData.sendCommandFeedback("cmd.night.error.already_nighttime");
         return -1;
      } else {
         long time = world.getDayTime();
         long timeToNight = 13000L - time % 24000L;
         world.setDayTime(time + timeToNight);
         playerData.sendCommandFeedback("cmd.night.feedback");
         return 1;
      }
   }
}
