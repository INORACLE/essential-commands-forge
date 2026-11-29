package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.text.ECText;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.util.TextUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ModInfoCommand implements Command<CommandSourceStack> {
   private final String modVersion = EssentialCommands.VERSION;

   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ServerPlayer senderPlayer = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      ECText ecText = ECText.access(senderPlayer);
      PlayerData.access(senderPlayer)
         .sendCommandFeedback(
            TextUtil.concat(
               new Component[]{ecText.literal("Essential Commands"), Component.literal(" "), ecText.accent(this.modVersion)}
            )
         );
      return 0;
   }
}
