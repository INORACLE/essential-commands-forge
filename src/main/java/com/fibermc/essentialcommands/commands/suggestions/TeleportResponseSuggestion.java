package com.fibermc.essentialcommands.commands.suggestions;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;

public final class TeleportResponseSuggestion {
   public static final SuggestionProvider<CommandSourceStack> STRING_SUGGESTIONS_PROVIDER = ListSuggestion.ofContext(
      context -> ((ServerPlayerEntityAccess)((CommandSourceStack)context.getSource()).getPlayer())
            .ec$getPlayerData()
            .getIncomingTeleportRequests()
            .values()
            .stream()
            .map(entry -> entry.getSenderPlayer().getGameProfile().getName())
            .collect(Collectors.toList())
   );

   private TeleportResponseSuggestion() {
   }
}
