package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.AbilityCompat;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

public class FlyCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer targetPlayer = CommandUtil.getCommandTargetPlayer(context);

      boolean shouldEnableFly;
      try {
         shouldEnableFly = BoolArgumentType.getBool(context, "flight_enabled");
      } catch (IllegalArgumentException var8) {
         try {
            shouldEnableFly = !targetPlayer.getAbilities().mayfly;
         } catch (NoClassDefFoundError var7) {
            shouldEnableFly = !targetPlayer.getAbilities().mayfly;
         }
      }

      exec(source, targetPlayer, shouldEnableFly);
      return 0;
   }

   public static void exec(CommandSourceStack source, ServerPlayer target, boolean shouldEnableFly) throws CommandSyntaxException {
      Abilities playerAbilities = target.getAbilities();
      PlayerData playerData = ((ServerPlayerEntityAccess)target).ec$getPlayerData();

      try {
         playerData.setFlight(shouldEnableFly);
      } catch (NoClassDefFoundError var10) {
         playerAbilities.mayfly = shouldEnableFly;
         if (!shouldEnableFly) {
            playerAbilities.flying = false;
         }
      }

      target.onUpdateAbilities();
      ServerPlayer senderPlayer = source.getPlayerOrException();
      PlayerData senderPlayerData = PlayerData.access(senderPlayer);
      ECText ecTextTarget = ECText.access(target);
      String enabledString = ecTextTarget.getString(shouldEnableFly ? "generic.enabled" : "generic.disabled");
      if (!Objects.equals(senderPlayer, target)) {
         ECText ecTextSender = ECText.access(senderPlayer);
         senderPlayerData.sendCommandFeedback("cmd.fly.feedback", ecTextSender.accent(enabledString), target.getDisplayName());
      }

      playerData.sendCommandFeedback("cmd.fly.feedback", ecTextTarget.accent(enabledString), target.getDisplayName());
   }
}
