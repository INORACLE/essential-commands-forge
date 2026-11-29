package com.fibermc.essentialcommands.playerdata;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.util.FileUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.Level;

public final class PlayerProfileFactory {
   private PlayerProfileFactory() {
   }

   private static PlayerProfile create(ServerPlayer player, File playerDataFile) {
      PlayerProfile pData = new PlayerProfile(player, playerDataFile);
      boolean fileExisted = false;

      try {
         fileExisted = !playerDataFile.createNewFile();
      } catch (IOException var6) {
         var6.printStackTrace();
      }

      if (fileExisted && playerDataFile.length() != 0L) {
         try {
            pData.fromNbt(NbtIo.readCompressed(new FileInputStream(playerDataFile)));
         } catch (IOException var5) {
            EssentialCommands.log(Level.WARN, "Failed to load essential_commands player profile for {}", player.getName().getString());
            var5.printStackTrace();
         }
      } else {
         pData.setDirty();
         pData.save();
      }

      return pData;
   }

   public static PlayerProfile create(ServerPlayer player) {
      try {
         return create(player, getPlayerProfileFile(player));
      } catch (IOException var2) {
         EssentialCommands.log(
            Level.ERROR,
            "Failed to create player profile file for player with id '{}'. Player profile may fail to save, or other unexpected behavior may occur.",
            player.getStringUUID()
         );
         EssentialCommands.LOGGER.error(var2);
         return new PlayerProfile(player, null);
      }
   }

   private static File getPlayerProfileFile(ServerPlayer player) throws IOException {
      return FileUtil.getOrCreateWorldDirectory(player.getServer(), "ec_player_profiles").resolve(player.getStringUUID() + ".dat").toFile();
   }
}
