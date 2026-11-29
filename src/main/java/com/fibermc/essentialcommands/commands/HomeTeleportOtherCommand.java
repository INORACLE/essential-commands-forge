package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.commands.suggestions.ListSuggestion;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.NamedMinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;

public class HomeTeleportOtherCommand extends HomeCommand implements Command<CommandSourceStack> {
   @Override
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      PlayerData senderPlayerData = ((ServerPlayerEntityAccess)((CommandSourceStack)context.getSource()).getPlayerOrException()).ec$getPlayerData();
      String homeName = StringArgumentType.getString(context, "home_name");
      return HomeCommand.exec(senderPlayerData, getTargetPlayerData(context), homeName);
   }

   private static PlayerData getTargetPlayerData(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      return ((ServerPlayerEntityAccess)EntityArgument.getPlayer(context, "target_player")).ec$getPlayerData();
   }

   @Override
   public int runDefault(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      PlayerData senderPlayerData = ((ServerPlayerEntityAccess)((CommandSourceStack)context.getSource()).getPlayerOrException()).ec$getPlayerData();
      PlayerData targetPlayerData = getTargetPlayerData(context);
      return HomeCommand.exec(senderPlayerData, targetPlayerData, HomeCommand.getSoleHomeName(targetPlayerData));
   }

   public int runOfflinePlayer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      PlayerData senderPlayerData = ((ServerPlayerEntityAccess)((CommandSourceStack)context.getSource()).getPlayerOrException()).ec$getPlayerData();
      String homeName = StringArgumentType.getString(context, "home_name");
      String targetPlayerName = StringArgumentType.getString(context, "target_player");
      ManagerLocator.getInstance().getOfflinePlayerRepo().getOfflinePlayerByNameAsync(targetPlayerName).whenComplete((playerEntity, err) -> {
         if (playerEntity == null) {
            ((CommandSourceStack)context.getSource()).sendFailure(Component.nullToEmpty("No player with the specified name found."));
         } else {
            PlayerData targetPlayerData = ((ServerPlayerEntityAccess)playerEntity).ec$getPlayerData();

            try {
               HomeCommand.exec(senderPlayerData, targetPlayerData, homeName);
            } catch (CommandSyntaxException var7) {
               ((CommandSourceStack)context.getSource()).sendFailure(ECText.access(senderPlayerData.getPlayer()).error(var7.getMessage()));
            }
         }
      });
      return 1;
   }

   public static int runListOffline(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      String targetPlayerName = StringArgumentType.getString(context, "target_player");
      PlayerProfile senderPlayerProfile = PlayerProfile.accessFromContextOrThrow(context);
      ManagerLocator.getInstance()
         .getOfflinePlayerRepo()
         .getOfflinePlayerByNameAsync(targetPlayerName)
         .whenComplete(
            (targetPlayerEntity, err) -> {
               if (targetPlayerEntity == null) {
                  ((CommandSourceStack)context.getSource()).sendFailure(Component.nullToEmpty("No player with the specified name found."));
               } else {
                  PlayerData targetPlayerData = ((ServerPlayerEntityAccess)targetPlayerEntity).ec$getPlayerData();
                  Component suggestionText = ListCommandFactory.getSuggestionText(
                     ECText.getInstance().getString("cmd.home.list.start"),
                     "home tp_offline %s".formatted(targetPlayerName),
                     targetPlayerData.getHomeEntries(),
                     Entry::getKey,
                     senderPlayerProfile
                  );
                  ((CommandSourceStack)context.getSource()).sendSuccess(() -> suggestionText, EssentialCommands.CONFIG.BROADCAST_TO_OPS);
               }
            }
         );
      return 0;
   }

   public static class Suggestion {
      public static final SuggestionProvider<CommandSourceStack> LIST_SUGGESTION_PROVIDER = ListSuggestion.ofContext(
         HomeTeleportOtherCommand.Suggestion::getSuggestionsList
      );

      public static List<String> getSuggestionsList(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
         return new ArrayList<>(HomeTeleportOtherCommand.getTargetPlayerData(context).getHomeNames());
      }

      public static Set<Entry<String, NamedMinecraftLocation>> getSuggestionEntries(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
         return HomeTeleportOtherCommand.getTargetPlayerData(context).getHomeEntries();
      }
   }
}
