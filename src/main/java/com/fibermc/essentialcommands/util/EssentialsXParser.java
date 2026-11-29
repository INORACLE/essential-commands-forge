package com.fibermc.essentialcommands.util;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.mixin.PersistentStateManagerInvoker;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataFactory;
import com.fibermc.essentialcommands.types.NamedLocationStorage;
import com.fibermc.essentialcommands.types.NamedMinecraftLocation;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import org.yaml.snakeyaml.Yaml;

public final class EssentialsXParser {
   private EssentialsXParser() {
   }

   public static NamedLocationStorage parsePlayerHomes(File yamlSource, Map<UUID, ResourceKey<Level>> uuidRegistryKeyMap) {
      NamedLocationStorage homes = new NamedLocationStorage();
      String yamlStr = null;

      try {
         yamlStr = Files.readString(yamlSource.toPath());
      } catch (IOException var7) {
         EssentialCommands.LOGGER.error("Error while reading yaml file {}", yamlSource);
         EssentialCommands.LOGGER.error("Err Detail:", var7);
      }

      Yaml yaml = new Yaml();
      Map<Object, Object> ydoc = (Map<Object, Object>)yaml.load(yamlStr);
      Map<String, Map<String, Object>> homesMap = (Map<String, Map<String, Object>>)ydoc.get("homes");
      if (homesMap == null) {
         EssentialCommands.LOGGER.info("No homes key in file '{}'. Skipping.", yamlSource.toPath().toString());
         return homes;
      } else {
         EssentialCommands.LOGGER.info("Found {} homes in file '{}'.", homesMap.size(), yamlSource.toPath().toString());
         homesMap.forEach(
            (name, locData) -> {
               String worldIdentifier = (String)locData.get("world");
               UUID worldUuid = null;

               ResourceKey<Level> worldRegistryKey;
               try {
                  worldUuid = UUID.fromString(worldIdentifier);
                  worldRegistryKey = uuidRegistryKeyMap.get(worldUuid);
               } catch (Exception var10) {
                  worldRegistryKey = switch (worldIdentifier) {
                     case "world" -> Level.OVERWORLD;
                     case "world_nether" -> Level.NETHER;
                     case "world_the_end" -> Level.END;
                     default -> null;
                  };
               }

               if (worldRegistryKey == null) {
                  String worldName = (String)locData.get("world-name");
                  if (worldName != null) {
                     worldRegistryKey = switch (worldName) {
                        case "world" -> {
                           if (worldUuid != null) {
                              uuidRegistryKeyMap.putIfAbsent(worldUuid, Level.OVERWORLD);
                           }

                           yield Level.OVERWORLD;
                        }
                        case "world_nether" -> {
                           if (worldUuid != null) {
                              uuidRegistryKeyMap.putIfAbsent(worldUuid, Level.NETHER);
                           }

                           yield Level.NETHER;
                        }
                        case "world_the_end" -> {
                           if (worldUuid != null) {
                              uuidRegistryKeyMap.putIfAbsent(worldUuid, Level.END);
                           }

                           yield Level.END;
                        }
                        default -> Level.OVERWORLD;
                     };
                  }
               }

               homes.put(
                  name,
                  new NamedMinecraftLocation(
                     worldRegistryKey,
                     (Double)locData.get("x"),
                     (Double)locData.get("y"),
                     (Double)locData.get("z"),
                     ((Double)locData.get("yaw")).floatValue(),
                     ((Double)locData.get("pitch")).floatValue(),
                     name
                  )
               );
            }
         );
         return homes;
      }
   }

   public static Map<UUID, ResourceKey<Level>> getWorldUids(MinecraftServer server) {
      Map<UUID, ResourceKey<Level>> uuidRegistryKeyMap = new LinkedHashMap<>();
      server.getAllLevels()
         .forEach(
            world -> {
               PersistentStateManagerInvoker persistentStateManager = (PersistentStateManagerInvoker)world.getDataStorage();
               File uidFile = persistentStateManager.invokeGetFile("uid");
               if (!uidFile.exists()) {
                  uidFile = persistentStateManager.invokeGetFile("../uid");
               }

               try {
                  EssentialCommands.LOGGER.info(String.format("Attempting to read file: %s", uidFile.getPath()));
                  byte[] uuidBytes = Files.readAllBytes(uidFile.toPath());
                  EssentialCommands.LOGGER.info(String.format("File: %s, UUID: %s", uidFile.getPath(), UUID.nameUUIDFromBytes(uuidBytes)));
                  uuidRegistryKeyMap.put(UUID.nameUUIDFromBytes(uuidBytes), world.dimension());
               } catch (IOException var5) {
                  EssentialCommands.LOGGER
                     .log(
                        org.apache.logging.log4j.Level.WARN,
                        String.format(
                           "World, %s, did not have a valid uid.dat file. EssentialsX homes set in this dim will likely be remapped to %s.",
                           world.dimension().location().toString(),
                           Level.OVERWORLD.location().toString()
                        )
                     );
               }
            }
         );
      return uuidRegistryKeyMap;
   }

   public static void convertPlayerDataDir(File sourceDir, File targetDir, MinecraftServer server) throws NotDirectoryException, FileNotFoundException {
      if (!sourceDir.exists()) {
         throw new FileNotFoundException(sourceDir.getAbsolutePath() + " does not exist!");
      } else if (!sourceDir.isDirectory()) {
         throw new NotDirectoryException(sourceDir.getAbsolutePath() + " is not a directory!");
      } else {
         Map<UUID, ResourceKey<Level>> worldUuidRegistryKeyMap = getWorldUids(server);
         targetDir.mkdir();
         Path targetPath = targetDir.toPath();
         File[] filesArr = Objects.requireNonNull(sourceDir.listFiles());
         EssentialCommands.LOGGER.info("Preparing to convert homes for {} players in directory '{}'", filesArr.length, sourceDir);
         int filesAttempted = 0;
         int filesSucceeded = 0;

         for (File file : Arrays.stream(filesArr).filter(filex -> filex.getName().endsWith("yml")).toList()) {
            filesAttempted++;
            EssentialCommands.LOGGER.info("Begin parsing homes for '{}'", file);
            String fileName = file.getName();
            String fileNameAsDat = fileName.substring(0, fileName.indexOf(".yml")) + ".dat";
            String targetFilePathStr = targetPath.resolve(fileNameAsDat).toString();
            File targetFile = new File(targetFilePathStr);

            try {
               NamedLocationStorage homes = parsePlayerHomes(file, worldUuidRegistryKeyMap);
               EssentialCommands.LOGGER.info("Creating temporary playerdata for '{}', with {} homes.", file, homes.size());
               PlayerData playerData = PlayerDataFactory.create(homes, targetFile);
               playerData.save();
               filesSucceeded++;
            } catch (Exception var17) {
               EssentialCommands.LOGGER.error("An unexpected error occurred while parsing player data file '{}'", targetFile.getPath(), var17);
            }
         }

         EssentialCommands.LOGGER
            .info(
               "Finished converting EssentialsX homes to EssentialCommands homes. (Players Attempted: {}, Players Succeeded: {})",
               filesAttempted,
               filesSucceeded
            );
      }
   }
}
