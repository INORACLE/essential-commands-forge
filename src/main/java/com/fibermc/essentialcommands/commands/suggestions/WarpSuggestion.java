package com.fibermc.essentialcommands.commands.suggestions;

import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.types.NamedMinecraftLocation;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;

public final class WarpSuggestion {
   public static final SuggestionProvider<CommandSourceStack> STRING_SUGGESTIONS_PROVIDER = ListSuggestion.ofContext(
      ctx -> ManagerLocator.getInstance()
            .getWorldDataManager()
            .getAccessibleWarps(((CommandSourceStack)ctx.getSource()).getPlayerOrException())
            .map(NamedMinecraftLocation::getName)
            .toList()
   );

   private WarpSuggestion() {
   }
}
