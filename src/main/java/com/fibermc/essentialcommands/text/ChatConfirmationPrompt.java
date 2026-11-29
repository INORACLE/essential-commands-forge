package com.fibermc.essentialcommands.text;

import com.fibermc.essentialcommands.commands.CommandUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import dev.jpcode.eccore.util.TextUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.server.level.ServerPlayer;

public final class ChatConfirmationPrompt {
   private final ServerPlayer player;
   private final MutableComponent text;

   public ChatConfirmationPrompt(
      CommandContext<CommandSourceStack> context,
      CommandNode<CommandSourceStack> confirmCommand,
      CommandNode<CommandSourceStack> denyCommand,
      MutableComponent confirmText,
      MutableComponent denyText
   ) throws CommandSyntaxException {
      this(
         ((CommandSourceStack)context.getSource()).getPlayer(),
         CommandUtil.getCommandString((CommandSourceStack)context.getSource(), confirmCommand),
         CommandUtil.getCommandString((CommandSourceStack)context.getSource(), denyCommand),
         confirmText,
         denyText
      );
   }

   public ChatConfirmationPrompt(ServerPlayer player, String confirmCommandStr, String denyCommandStr, MutableComponent confirmText, MutableComponent denyText) {
      this.player = player;
      this.text = TextUtil.spaceBetween(
         new Component[]{
            confirmText.setStyle(confirmText.getStyle().withClickEvent(new ClickEvent(Action.RUN_COMMAND, confirmCommandStr))),
            denyText.setStyle(denyText.getStyle().withClickEvent(new ClickEvent(Action.RUN_COMMAND, denyCommandStr)))
         },
         64,
         14
      );
   }

   public ChatConfirmationPrompt(ServerPlayer player, String commandStr, MutableComponent text) {
      this.player = player;
      this.text = Component.literal(" ".repeat(15))
         .append(text.setStyle(text.getStyle().withClickEvent(new ClickEvent(Action.RUN_COMMAND, commandStr))));
   }

   public void send() {
      this.player.sendSystemMessage(this.text);
   }

   public MutableComponent getText() {
      return this.text;
   }
}
