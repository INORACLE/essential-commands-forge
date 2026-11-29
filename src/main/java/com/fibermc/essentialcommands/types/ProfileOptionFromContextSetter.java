package com.fibermc.essentialcommands.types;

import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;

@FunctionalInterface
public interface ProfileOptionFromContextSetter<T> {
   void setValue(CommandContext<CommandSourceStack> var1, String var2, PlayerProfile var3);
}
