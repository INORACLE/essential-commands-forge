package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ECPerms;
import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.commands.helpers.FeedbackReceiver;
import com.fibermc.essentialcommands.commands.helpers.IFeedbackReceiver;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.util.TextUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class NicknameSetCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      return exec(context, ComponentArgument.getComponent(context, "nickname"));
   }

   public static int runStringToText(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      exec(context, TextUtil.parseText(StringArgumentType.getString(context, "nickname_placeholder_api")));
      return 1;
   }

   public static int exec(CommandContext<CommandSourceStack> context, Component rawNicknameText) throws CommandSyntaxException {
      ServerPlayer targetPlayer = CommandUtil.getCommandTargetPlayer(context);
      Component nicknameWithContext = (Component)(ECPerms.check(
            (SharedSuggestionProvider)context.getSource(), "essentialcommands.nickname.style.selector_and_context", 2
         )
         ? ComponentUtils.updateForEntity((CommandSourceStack)context.getSource(), rawNicknameText, targetPlayer, 0)
         : rawNicknameText);
      Component nicknameText = ECPerms.check((SharedSuggestionProvider)context.getSource(), "essentialcommands.nickname.placeholders", 2)
         ? nicknameWithContext
         : nicknameWithContext;
      int successCode = PlayerData.access(targetPlayer).setNickname(nicknameText);
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayer();
      IFeedbackReceiver senderFeedbackReceiver = FeedbackReceiver.ofSource((CommandSourceStack)context.getSource());
      ECText ecText = ECText.access(senderPlayer);
      if (successCode >= 0) {
         senderFeedbackReceiver.sendCommandFeedback(
            "cmd.nickname.set.feedback", (Component)(nicknameText != null ? nicknameText : Component.literal(targetPlayer.getGameProfile().getName()))
         );
      } else {
         MutableComponent failReason = switch (successCode) {
            case -2 -> ecText.getText(
            "cmd.nickname.set.error.length",
            TextFormatType.Error,
            ecText.accent(String.valueOf(nicknameText.getString().length())),
            ecText.accent(String.valueOf(EssentialCommands.CONFIG.NICKNAME_MAX_LENGTH))
         );
            case -1 -> ecText.getText("cmd.nickname.set.error.perms", TextFormatType.Error);
            default -> ecText.getText("generic.error.unknown", TextFormatType.Error);
         };
         senderFeedbackReceiver.sendCommandError("cmd.nickname.set.error", nicknameText, failReason);
      }

      return successCode;
   }
}
