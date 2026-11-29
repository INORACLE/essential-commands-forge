package com.fibermc.essentialcommands.util;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.WorldDataManager;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.Yaml;

public final class EssentialsConvertor {
   private static final Yaml YAML_INSTANCE = new Yaml();
   private static final Map<String, String> COMPARISON_TABLE = new HashMap<String, String>() {
      {
         this.put("world", "minecraft:overworld");
         this.put("world_nether", "minecraft:the_nether");
         this.put("world_the_end", "minecraft:the_end");
      }
   };
   public static final Path OLD_USERDATA_PATH = Path.of("./config", "EssentialCommands", "Old-Config", "UsersData");

   private EssentialsConvertor() {
   }

   @NotNull
   private static List<File> getAllFile(File dirFile) {
      List<File> files = new ArrayList<>();
      if (!Objects.isNull(dirFile) && dirFile.exists() && !dirFile.isFile()) {
         File[] childrenFiles = dirFile.listFiles();
         if (!Objects.isNull(childrenFiles) && childrenFiles.length != 0) {
            for (File childFile : childrenFiles) {
               if (childFile.isFile()) {
                  files.add(childFile);
               }
            }

            return files;
         } else {
            return files;
         }
      } else {
         return files;
      }
   }

   public static void homeConvert(MinecraftServer server) {
      File oldUsersDataDictionary = OLD_USERDATA_PATH.toFile();
      if (!oldUsersDataDictionary.exists() || oldUsersDataDictionary.isFile()) {
         oldUsersDataDictionary.mkdirs();
      }

      List<File> oldUserDataFiles = getAllFile(oldUsersDataDictionary);
      if (oldUserDataFiles.size() > 0) {
         EssentialCommands.LOGGER.info("Found the old home file(s), converting!");
         Map<String, ServerLevel> worldMap = new HashMap<>();
         int counter = 0;

         for (ServerLevel world : server.getAllLevels()) {
            worldMap.put(world.dimension().location().toString(), world);
         }

         for (File oldUserDataFile : oldUserDataFiles) {
            try {
               if ((oldUserDataFile.getName().contains("yaml") || oldUserDataFile.getName().contains("yml"))
                  && !oldUserDataFile.getName().contains(".converted")) {
                  Map<String, Object> data = (Map<String, Object>)YAML_INSTANCE.load(new FileInputStream(oldUserDataFile));
                  if (data.containsKey("homes")) {
                     String playerName = (String)data.get("last-account-name");
                     Optional<GameProfile> playerCache = server.getProfileCache().get(playerName);
                     GameProfile playerProfile = new GameProfile(
                        UUID.fromString(oldUserDataFile.getName().replaceAll(".yml", "").replaceAll(".yaml", "")), playerName
                     );
                     Map<String, Map<String, Object>> homesMap = (Map<String, Map<String, Object>>)data.get("homes");

                     for (Entry<String, Map<String, Object>> entry : homesMap.entrySet()) {
                        ServerLevel world = worldMap.get(COMPARISON_TABLE.get((String)entry.getValue().get("world-name")));
                        ServerPlayer player = new ServerPlayer(server, world, playerProfile);
                        PlayerData playerData = ((ServerPlayerEntityAccess)player).ec$getPlayerData();
                        double x = (Double)entry.getValue().get("x");
                        double y = (Double)entry.getValue().get("y");
                        double z = (Double)entry.getValue().get("z");
                        float yaw = (float)((Double)entry.getValue().get("yaw")).doubleValue();
                        float pitch = (float)((Double)entry.getValue().get("pitch")).doubleValue();
                        String homeName = entry.getKey();
                        playerData.addHome(homeName, new MinecraftLocation(world.dimension(), x, y, z, yaw, pitch));
                        playerData.save();
                        oldUserDataFile.renameTo(new File(oldUsersDataDictionary, oldUserDataFile.getName() + ".converted"));
                        counter++;
                     }
                  } else {
                     oldUserDataFile.renameTo(new File(oldUsersDataDictionary, oldUserDataFile.getName() + ".converted"));
                  }
               }
            } catch (CommandSyntaxException var26) {
               EssentialCommands.LOGGER.error("An unexpected error occurred while converting home config: {}", oldUserDataFile.getName());
               var26.printStackTrace();
            } catch (Exception var27) {
               EssentialCommands.LOGGER.error("An unexpected error occurred while converting home config: {}", oldUserDataFile.getName());
               var27.printStackTrace();
               return;
            }
         }

         EssentialCommands.LOGGER.info("Convert finished, converted " + counter + " file(s)!");
      }
   }

   public static void warpConvert(MinecraftServer server, File essentialsXWarpsDirectory) {
      List<File> oldWarpFiles = getAllFile(essentialsXWarpsDirectory);
      if (oldWarpFiles.size() == 0) {
         EssentialCommands.LOGGER.info("Found 0 warps to convert in '{}'. Exiting.", essentialsXWarpsDirectory.getPath());
      } else {
         EssentialCommands.LOGGER.info("Found {} old warp file(s), converting!", oldWarpFiles.size());
         WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
         Map<String, Level> worldMap = new HashMap<>();
         Map<String, MinecraftLocation> locationMap = new HashMap<>();

         for (Level world : server.getAllLevels()) {
            worldMap.put(world.dimension().location().toString(), world);
         }

         for (File oldWarpFile : oldWarpFiles) {
            try {
               if (oldWarpFile.getName().endsWith("yaml") || oldWarpFile.getName().endsWith("yml")) {
                  Map<String, Object> data = (Map<String, Object>)YAML_INSTANCE.load(new FileInputStream(oldWarpFile));
                  double x = (Double)data.get("x");
                  double y = (Double)data.get("y");
                  double z = (Double)data.get("z");
                  float yaw = (float)((Double)data.get("yaw")).doubleValue();
                  float pitch = (float)((Double)data.get("pitch")).doubleValue();
                  String worldName = (String)data.get("world-name");
                  String warpName = (String)data.get("name");
                  locationMap.put(warpName, new MinecraftLocation(worldMap.get(COMPARISON_TABLE.get(worldName)).dimension(), x, y, z, yaw, pitch));
               }
            } catch (Exception var20) {
               EssentialCommands.LOGGER.error("An unexpected error occurred while converting warp config: {}", oldWarpFile.getName());
               var20.printStackTrace();
            }
         }

         int successfulConversionCount = 0;

         for (Entry<String, MinecraftLocation> entry : locationMap.entrySet()) {
            try {
               worldDataManager.setWarp(entry.getKey(), entry.getValue(), false);
               successfulConversionCount++;
            } catch (Exception var19) {
               EssentialCommands.LOGGER.error("There was an error occurred while putting warp config: {}", entry.getKey());
               var19.printStackTrace();
            }
         }

         EssentialCommands.LOGGER.info("Convert finished, successfully converted {} / {} file(s)!", successfulConversionCount, oldWarpFiles.size());
      }
   }
}
