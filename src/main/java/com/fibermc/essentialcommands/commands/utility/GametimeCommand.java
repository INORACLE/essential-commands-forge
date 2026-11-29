package com.fibermc.essentialcommands.commands.utility;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.IStyleProvider;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.Action;

public class GametimeCommand implements Command<CommandSourceStack> {
   private final String modVersion = EssentialCommands.VERSION;
   private static final int TICKS_PER_SECOND = 20;
   private static final int SECONDS_PER_MINUTE = 60;
   private static final int MINUTES_PER_HOUR = 60;
   private static final int MINUTES_PER_MINECRAFT_DAY = 20;
   private static final double TICKS_PER_DAY = 24000.0;
   private static final int HOURS_PER_DAY = 24;
   private static final int MINUTES_PER_DAY = 1440;

   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      Component t = getFormattedTime(((CommandSourceStack)context.getSource()).getLevel().getDayTime(), PlayerProfile.accessFromContextOrThrow(context));
      ((CommandSourceStack)context.getSource()).sendSuccess(() -> t, false);
      return 0;
   }

   private static String formatGameTimeOfDay(long tickTime) {
      int tickTimeOfDay = (int)(tickTime % 24000L);
      double dayPercentComplete = (double)tickTimeOfDay / 24000.0;
      int dayHoursComplete = (int)(dayPercentComplete * 24.0);
      int dayMinutesComplete = (int)Math.round((dayPercentComplete - (double)dayHoursComplete / 24.0) * 1440.0);
      return String.format("%02d:%02d", dayHoursComplete, dayMinutesComplete);
   }

   private static Component getFormattedTime(long time, IStyleProvider styleProvider) {
      return Component.translatable(
            "commands.time.query", new Object[]{Component.literal(formatGameTimeOfDay(time)).setStyle(styleProvider.getStyle(TextFormatType.Accent))}
         )
         .setStyle(
            styleProvider.getStyle(TextFormatType.Default)
               .withHoverEvent(new HoverEvent(Action.SHOW_TEXT, Component.literal(String.valueOf(time % 24000L))))
         );
   }
}
