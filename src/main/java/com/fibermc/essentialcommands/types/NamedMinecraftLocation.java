package com.fibermc.essentialcommands.types;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class NamedMinecraftLocation extends MinecraftLocation {
   private String name;

   protected NamedMinecraftLocation() {
   }

   public NamedMinecraftLocation(MinecraftLocation location, String name) {
      super(location.dim(), location.pos().x, location.pos().y, location.pos().z, location.headYaw(), location.pitch());
      this.name = name;
   }

   public NamedMinecraftLocation(ResourceKey<Level> dim, double x, double y, double z, float headYaw, float pitch, String name) {
      super(dim, x, y, z, headYaw, pitch);
      this.name = name;
   }

   protected void loadNbt(CompoundTag tag, String name) {
      super.loadNbt(tag);
      this.name = name;
   }

   public static NamedMinecraftLocation fromNbt(CompoundTag tag, String name) {
      NamedMinecraftLocation loc = new NamedMinecraftLocation();
      loc.loadNbt(tag, name);
      return loc;
   }

   public String getName() {
      return this.name;
   }
}
