package com.fibermc.essentialcommands.util;

import com.fibermc.essentialcommands.EssentialCommands;
import io.netty.util.CharsetUtil;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.logging.log4j.Level;

public final class FileUtil {
   static Charset[] charsetsToTry = new Charset[]{CharsetUtil.UTF_8, CharsetUtil.UTF_16};

   private FileUtil() {
   }

   public static Path getOrCreateWorldDirectory(MinecraftServer server, String subdir) throws IOException {
      Path dataDirectoryPath;
      try {
         dataDirectoryPath = Files.createDirectories(server.getWorldPath(LevelResource.ROOT).resolve(subdir));
      } catch (NullPointerException var4) {
         dataDirectoryPath = Files.createDirectories(Paths.get("./world/%s".formatted(subdir)));
         EssentialCommands.log(Level.WARN, "Session save path could not be found. Defaulting to ./world/{}", subdir);
      }

      return dataDirectoryPath;
   }

   public static String readString(Path filePath) throws IOException {
      for (Charset charset : charsetsToTry) {
         try {
            return Files.readString(filePath, charset);
         } catch (Exception var6) {
         }
      }

      throw new IOException("Failed to read string from file: %s".formatted(filePath));
   }
}
