package com.fibermc.essentialcommands.commands.helpers;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class FeedbackReceiver implements IFeedbackReceiver {
   private final CommandSourceStack commandSource;

   private FeedbackReceiver(CommandSourceStack commandSource) {
      this.commandSource = commandSource;
   }

   public static IFeedbackReceiver ofSource(CommandSourceStack commandSource) {
      ServerPlayer player = commandSource.getPlayer();
      return (IFeedbackReceiver)(player != null ? PlayerData.access(player) : new FeedbackReceiver(commandSource));
   }

   @Override
   public void sendCommandFeedback(Component text) {
      this.commandSource.sendSuccess(() -> text, EssentialCommands.CONFIG.BROADCAST_TO_OPS);
   }

   @Override
   public void sendCommandFeedback(String messageKey, Component... args) {
      this.sendCommandFeedback(ECText.getInstance().getText(messageKey, TextFormatType.Default, args));
   }

   @Override
   public void sendCommandError(Component text) {
      this.commandSource.sendFailure(text);
   }

   @Override
   public void sendCommandError(String messageKey, Component... args) {
      this.sendCommandError(ECText.getInstance().getText(messageKey, TextFormatType.Error, args));
   }
}
