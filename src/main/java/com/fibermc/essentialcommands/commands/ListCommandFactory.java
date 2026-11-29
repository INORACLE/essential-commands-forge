package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.commands.suggestions.SuggestionListProvider;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.IStyleProvider;
import com.mojang.brigadier.Command;
import dev.jpcode.eccore.util.TextUtil;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ListCommandFactory {
   private ListCommandFactory() {
   }

   public static <T> Command<CommandSourceStack> create(
      String responsePreText, String commandExecText, SuggestionListProvider<Entry<String, T>> suggestionsProvider
   ) {
      return context -> {
         PlayerProfile styleProvider = PlayerProfile.accessFromContextOrThrow(context);
         Collection<Entry<String, T>> suggestionsList = suggestionsProvider.getSuggestionList(context);
         ((CommandSourceStack)context.getSource())
            .sendSuccess(
               () -> getSuggestionText(responsePreText, commandExecText, suggestionsList, Entry::getKey, styleProvider),
               EssentialCommands.CONFIG.BROADCAST_TO_OPS
            );
         return 0;
      };
   }

   public static <T> Command<CommandSourceStack> create(
      String responsePreText, String commandExecText, SuggestionListProvider<T> suggestionsProvider, Function<T, String> nameAccessor
   ) {
      return context -> {
         PlayerProfile styleProvider = PlayerProfile.accessFromContextOrThrow(context);
         Collection<T> suggestionsList = suggestionsProvider.getSuggestionList(context);
         ((CommandSourceStack)context.getSource())
            .sendSuccess(
               () -> getSuggestionText(responsePreText, commandExecText, suggestionsList, nameAccessor, styleProvider),
               EssentialCommands.CONFIG.BROADCAST_TO_OPS
            );
         return 0;
      };
   }

   public static <T> Component getSuggestionText(
      String responsePreText, String commandExecText, Collection<T> suggestionsList, Function<T, String> nameAccessor, IStyleProvider styleProvider
   ) {
      MutableComponent responseText = Component.empty()
         .append(Component.literal(responsePreText).setStyle(styleProvider.getStyle(TextFormatType.Default)));
      List<Component> suggestionTextList = suggestionsList.stream()
         .map(nameAccessor)
         .map(
            name -> TextUtil.clickableTeleport(
                  Component.literal(name).setStyle(styleProvider.getStyle(TextFormatType.Accent)), name, String.format("/%s", commandExecText)
               )
         )
         .collect(Collectors.toList());
      if (suggestionTextList.size() > 0) {
         responseText.append(TextUtil.join(suggestionTextList, Component.literal(", ").setStyle(styleProvider.getStyle(TextFormatType.Default))));
      } else {
         responseText.append(ECText.getInstance().getText("cmd.list.feedback.empty", TextFormatType.Error, styleProvider));
      }

      return responseText;
   }
}
