package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.util.TextUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class RulesCommand {
   private static Component rulesText;

   private RulesCommand() {
   }

   public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ((CommandSourceStack)context.getSource()).sendSuccess(() -> rulesText, false);
      return 0;
   }

   public static int reloadCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      PlayerData playerData = PlayerData.accessFromContextOrThrow(context);

      try {
         reload(((CommandSourceStack)context.getSource()).getServer());
         playerData.sendCommandFeedback("rules.reload.success");
      } catch (IOException var3) {
         playerData.sendCommandError("rules.reload.error.unexpected");
         var3.printStackTrace();
      }

      return 0;
   }

   public static void reload(MinecraftServer server) throws IOException {
      Path mcDir = server.getServerDirectory().toPath();
      File rulesFile = mcDir.resolve("config/essentialcommands/rules.txt").toFile();
      rulesFile.getParentFile().mkdirs();
      if (rulesFile.createNewFile()) {
         EssentialCommands.LOGGER.info("Created rules file at path: " + rulesFile.toPath());
      }

      String rulesStr = String.join(System.lineSeparator(), Files.readAllLines(rulesFile.toPath()));
      rulesText = TextUtil.parseText(rulesStr);
   }
}
