package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerDataFactory;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class ClearPlayerDataCommand implements Command<CommandSourceStack> {
   static final int INITIAL_LAST_EXEC_TIME = -1073741824;
   static final int MAX_SECONDS_FOR_CONFIRM = 30;
   static final HashMap<UUID, Integer> LAST_EXEC_TIME_PER_PLAYER_MAP = new HashMap<>();
   static int lastConsoleExecTime = -1073741824;

   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      if (!EssentialCommands.CONFIG.ENABLE_DELETE_ALL_PLAYER_DATA) {
         source.sendFailure(Component.literal("This command is not enabled"));
         return -1;
      } else {
         MinecraftServer server = source.getServer();
         int currentTicks = server.getTickCount();
         int lastExecTime;
         if (source.isPlayer()) {
            UUID playerId = source.getPlayerOrException().getUUID();
            lastExecTime = LAST_EXEC_TIME_PER_PLAYER_MAP.getOrDefault(playerId, -1073741824);
            LAST_EXEC_TIME_PER_PLAYER_MAP.put(playerId, currentTicks);
         } else {
            lastExecTime = lastConsoleExecTime;
            lastConsoleExecTime = currentTicks;
         }

         if (currentTicks - lastExecTime > 600) {
            source.sendSuccess(
               () -> Component.literal(
                     "Are you sure you want to disconnect all players and permanently delete ALL Essential Commands player data? This action is irreversible. Run the command again to confirm."
                  ),
               true
            );
            return 0;
         } else {
            server.getPlayerList().removeAll();

            try {
               Path playerDataDirPath = PlayerDataFactory.getPlayerDataDirectoryPath(server);
               File[] files = playerDataDirPath.toFile().listFiles();

               assert files != null;

               Arrays.stream(files).forEach(File::delete);
               return 1;
            } catch (IOException var8) {
               throw new RuntimeException(var8);
            }
         }
      }
   }
}
