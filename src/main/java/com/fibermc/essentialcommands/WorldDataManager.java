package com.fibermc.essentialcommands;

import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.fibermc.essentialcommands.types.WarpLocation;
import com.fibermc.essentialcommands.types.WarpStorage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Stream;
import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.logging.log4j.Level;

public class WorldDataManager extends SavedData {
   private final WarpStorage warps;
   private MinecraftLocation spawnLocation;
   private Path saveDir;
   private File worldDataFile;
   private static final String SPAWN_KEY = "spawn";
   private static final String WARPS_KEY = "warps";
   public final Event<Consumer<WarpStorage>> warpsLoadEvent = Event.createArrayBacked(Consumer.class, listeners -> warps -> {
         for (Consumer<WarpStorage> event : listeners) {
            event.accept(warps);
         }
      });

   public WorldDataManager() {
      this.warps = new WarpStorage();
      this.spawnLocation = null;
   }

   public static WorldDataManager createForServer(MinecraftServer server) {
      WorldDataManager worldDataManager = new WorldDataManager();
      worldDataManager.onServerStart(server);
      return worldDataManager;
   }

   public void onServerStart(MinecraftServer server) {
      this.saveDir = server.getWorldPath(LevelResource.ROOT).resolve("essentialcommands");

      try {
         Files.createDirectories(this.saveDir);
      } catch (IOException var3) {
         var3.printStackTrace();
      }

      this.worldDataFile = this.saveDir.resolve("world_data.dat").toFile();

      try {
         boolean fileExisted = !this.worldDataFile.createNewFile();
         if (fileExisted && this.worldDataFile.length() > 0L) {
            this.fromNbt(NbtIo.readCompressed(this.worldDataFile).getCompound("data"));
         } else {
            this.setDirty();
            this.save();
         }
      } catch (IOException var4) {
         EssentialCommands.log(
            Level.ERROR,
            String.format("An unexpected error occoured while loading the Essential Commands World Data file (Path: '%s')", this.worldDataFile.getPath())
         );
         var4.printStackTrace();
      }
   }

   private File getDataFile() {
      return this.worldDataFile;
   }

   public void fromNbt(CompoundTag tag) {
      MinecraftLocation tempSpawnLocation = MinecraftLocation.fromNbt(tag.getCompound("spawn"));
      if (tempSpawnLocation.dim().location().getPath().isEmpty()) {
         this.spawnLocation = null;
      } else {
         this.spawnLocation = tempSpawnLocation;
      }

      CompoundTag warpsNbt = tag.getCompound("warps");
      this.warps.loadNbt(warpsNbt);
      ((Consumer)this.warpsLoadEvent.invoker()).accept(this.warps);
   }

   public void save() {
      EssentialCommands.log(Level.INFO, "Saving world_data.dat (Spawn/Warps)...");
      super.save(this.worldDataFile);
      EssentialCommands.log(Level.INFO, "world_data.dat saved.");
   }

   public CompoundTag save(CompoundTag tag) {
      Tag spawnNbt = this.spawnLocation != null ? this.spawnLocation.asNbt() : new CompoundTag();
      tag.put("spawn", spawnNbt);
      CompoundTag warpsNbt = new CompoundTag();
      this.warps.writeNbt(warpsNbt);
      tag.put("warps", warpsNbt);
      return tag;
   }

   public void setWarp(String warpName, MinecraftLocation location, boolean requiresPermission) throws CommandSyntaxException {
      this.warps.putCommand(warpName, new WarpLocation(location, requiresPermission ? warpName : null, warpName));
      this.setDirty();
      this.save();
   }

   public boolean delWarp(String warpName) {
      MinecraftLocation prevValue = this.warps.remove(warpName);
      this.setDirty();
      this.save();
      return prevValue != null;
   }

   public WarpLocation getWarp(String warpName) {
      return this.warps.get(warpName);
   }

   public List<String> getWarpNames() {
      return this.warps.keySet().stream().toList();
   }

   public Stream<WarpLocation> getAccessibleWarps(ServerPlayer player) {
      Stream<WarpLocation> warpsStream = this.warps.values().stream();
      return EssentialCommands.CONFIG.USE_PERMISSIONS_API ? warpsStream.filter(loc -> loc.hasPermission(player)) : warpsStream;
   }

   public Set<Entry<String, WarpLocation>> getWarpEntries() {
      return this.warps.entrySet();
   }

   public void setSpawn(MinecraftLocation location) {
      this.spawnLocation = location;
      this.setDirty();
      this.save();
   }

   public Optional<MinecraftLocation> getSpawn() {
      return Optional.ofNullable(this.spawnLocation);
   }
}
