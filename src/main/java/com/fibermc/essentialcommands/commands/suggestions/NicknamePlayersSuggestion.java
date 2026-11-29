package com.fibermc.essentialcommands.commands.suggestions;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public final class NicknamePlayersSuggestion {
   public static final SuggestionProvider<CommandSourceStack> STRING_SUGGESTIONS_PROVIDER = ListSuggestion.ofContext(
      context -> PlayerDataManager.getInstance()
            .getAllPlayerData()
            .stream()
            .map(PlayerData::getNickname)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .<String>map(Component::getString)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList()
   );

   private NicknamePlayersSuggestion() {
   }
}
