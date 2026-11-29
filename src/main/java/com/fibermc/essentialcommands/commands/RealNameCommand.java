package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class RealNameCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      String nicknameStr = StringArgumentType.getString(context, "player_nickname");
      List<PlayerData> nicknamePlayers = PlayerDataManager.getInstance().getPlayerDataMatchingNickname(nicknameStr);
      MutableComponent responseText = Component.empty();
      ECText ecText = ECText.access(((CommandSourceStack)context.getSource()).getPlayerOrException());
      MutableComponent nicknameText = ecText.accent(nicknameStr);
      if (nicknamePlayers.size() == 0) {
         responseText.append(ecText.getText("cmd.realname.feedback.none_match", nicknameText));
      } else {
         responseText.append(ecText.getText("cmd.realname.feedback.matching", nicknameText));

         for (PlayerData nicknamePlayer : nicknamePlayers) {
            responseText.append("\n  ");
            responseText.append(nicknamePlayer.getPlayer().getGameProfile().getName());
         }
      }

      ((CommandSourceStack)context.getSource()).sendSuccess(() -> responseText, EssentialCommands.CONFIG.BROADCAST_TO_OPS);
      return 0;
   }
}
