package com.fibermc.essentialcommands.commands.bench;

import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuConstructor;
import org.jetbrains.annotations.NotNull;

public abstract class SimpleScreenCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      PlayerData senderPlayerData = PlayerData.access(senderPlayer);
      senderPlayer.openMenu(this.createNamedScreenHandlerFactory());
      senderPlayerData.sendCommandFeedback("cmd.workbench.feedback", this.getScreenTitle());
      this.onOpen(senderPlayer);
      return 0;
   }

   protected MenuProvider createNamedScreenHandlerFactory() {
      return new SimpleMenuProvider(this.getScreenHandlerFactory(), this.getScreenTitle());
   }

   protected abstract Component getScreenTitle();

   @NotNull
   protected abstract MenuConstructor getScreenHandlerFactory();

   protected abstract void onOpen(ServerPlayer var1);
}
