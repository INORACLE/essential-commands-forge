package com.fibermc.essentialcommands.commands.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;

@FunctionalInterface
public interface SuggestionListProvider<T> {
   Collection<T> getSuggestionList(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;
}
