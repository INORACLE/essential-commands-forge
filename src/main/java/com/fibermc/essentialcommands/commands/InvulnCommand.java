package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.AbilityCompat;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class InvulnCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer targetPlayer = CommandUtil.getCommandTargetPlayer(context);

      boolean shouldEnableInvuln;
      try {
         shouldEnableInvuln = BoolArgumentType.getBool(context, "invuln_enabled");
      } catch (IllegalArgumentException var7) {
         shouldEnableInvuln = !targetPlayer.isInvulnerable();
      }

      exec(targetPlayer, shouldEnableInvuln);
      ServerPlayerEntityAccess senderPlayerAccess = (ServerPlayerEntityAccess)source.getPlayerOrException();
      MutableComponent enabledText = senderPlayerAccess.ec$getEcText()
         .getText(shouldEnableInvuln ? "generic.enabled" : "generic.disabled", TextFormatType.Accent);
      senderPlayerAccess.ec$getPlayerData().sendCommandFeedback("cmd.invuln.feedback", enabledText, targetPlayer.getDisplayName());
      return 0;
   }

   public static void exec(ServerPlayer target, boolean shouldEnableInvuln) {
      if (shouldEnableInvuln) {
         AbilityCompat.grantInvulnerable(target);
      } else {
         AbilityCompat.revokeInvulnerable(target);
      }

      target.onUpdateAbilities();
   }
}
