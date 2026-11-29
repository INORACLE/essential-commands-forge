package com.fibermc.essentialcommands.playerdata;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.types.NamedLocationStorage;
import com.fibermc.essentialcommands.util.FileUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.Level;

public final class PlayerDataFactory {
   private PlayerDataFactory() {
   }

   private static PlayerData create(ServerPlayer player, File playerDataFile) {
      PlayerData pData = new PlayerData(player, playerDataFile);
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
            EssentialCommands.log(Level.WARN, "Failed to load essential_commands player data for {%s}", player.getName().getString());
            var5.printStackTrace();
         }
      } else {
         pData.setDirty();
         pData.save();
      }

      return pData;
   }

   public static PlayerData create(NamedLocationStorage homes, File saveFile) {
      String fileName = saveFile.getName();
      UUID playerUuid = UUID.fromString(fileName.substring(0, fileName.indexOf(".dat")));
      PlayerData pData = new PlayerData(playerUuid, saveFile);
      if (Files.exists(saveFile.toPath()) && saveFile.length() != 0L) {
         try {
            CompoundTag nbtCompound3 = NbtIo.readCompressed(new FileInputStream(saveFile));
            pData.fromNbt(nbtCompound3);
            pData.homes.putAll(homes);
         } catch (IOException var7) {
            EssentialCommands.log(Level.WARN, "Failed to load essential_commands player data for {" + playerUuid + "}");
            var7.printStackTrace();
         }
      } else {
         try {
            saveFile.createNewFile();
         } catch (IOException var6) {
            var6.printStackTrace();
         }
      }

      pData.setDirty();
      return pData;
   }

   public static PlayerData create(ServerPlayer player) {
      try {
         return create(player, getPlayerDataFile(player));
      } catch (IOException var2) {
         EssentialCommands.log(
            Level.ERROR,
            "Failed to create player data file for player with id '{}'. Player data may fail to save, or other unexpected behavior may occur.",
            player.getStringUUID()
         );
         EssentialCommands.LOGGER.error(var2);
         return new PlayerData(player, null);
      }
   }

   public static Path getPlayerDataDirectoryPath(MinecraftServer server) throws IOException {
      return FileUtil.getOrCreateWorldDirectory(server, "modplayerdata");
   }

   private static File getPlayerDataFile(ServerPlayer player) throws IOException {
      return getPlayerDataDirectoryPath(player.getServer()).resolve(player.getStringUUID() + ".dat").toFile();
   }
}
