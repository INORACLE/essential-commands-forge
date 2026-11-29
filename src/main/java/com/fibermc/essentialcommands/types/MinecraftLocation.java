package com.fibermc.essentialcommands.types;

import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.text.TextFormatType;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MinecraftLocation {
   private Vec3 pos;
   private float pitch;
   private float headYaw;
   private ResourceKey<Level> dim;

   protected MinecraftLocation() {
   }

   public MinecraftLocation(ResourceKey<Level> dim, double x, double y, double z) {
      this.dim = dim;
      this.pos = new Vec3(x, y, z);
      this.pitch = 0.0F;
      this.headYaw = 0.0F;
   }

   public MinecraftLocation(ResourceKey<Level> dim, double x, double y, double z, float headYaw, float pitch) {
      this.dim = dim;
      this.pos = new Vec3(x, y, z);
      this.headYaw = headYaw;
      this.pitch = pitch;
   }

   public MinecraftLocation(ResourceKey<Level> dim, Vec3i vec3i, float headYaw, float pitch) {
      this.dim = dim;
      this.pos = Vec3.atCenterOf(vec3i);
      this.headYaw = headYaw;
      this.pitch = pitch;
   }

   public MinecraftLocation(ServerPlayer player) {
      this.dim = player.level().dimension();
      this.pos = Vec3.ZERO.add(player.position());
      this.headYaw = player.getYHeadRot();
      this.pitch = player.getXRot();
   }

   public MinecraftLocation(CompoundTag tag) {
      this.dim = ResourceKey.create(Registries.DIMENSION, ResourceLocation.tryParse(tag.getString("WorldRegistryKey")));
      this.pos = new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));
      this.headYaw = tag.getFloat("headYaw");
      this.pitch = tag.getFloat("pitch");
   }

   public static MinecraftLocation fromNbt(CompoundTag tag) {
      MinecraftLocation loc = new MinecraftLocation();
      loc.loadNbt(tag);
      return loc;
   }

   protected void loadNbt(CompoundTag tag) {
      this.dim = ResourceKey.create(Registries.DIMENSION, ResourceLocation.tryParse(tag.getString("WorldRegistryKey")));
      this.pos = new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));
      this.headYaw = tag.getFloat("headYaw");
      this.pitch = tag.getFloat("pitch");
   }

   public CompoundTag asNbt() {
      return this.writeNbt(new CompoundTag());
   }

   public CompoundTag writeNbt(CompoundTag tag) {
      tag.putString("WorldRegistryKey", this.dim().location().toString());
      tag.putDouble("x", this.pos().x);
      tag.putDouble("y", this.pos().y);
      tag.putDouble("z", this.pos().z);
      tag.putFloat("headYaw", this.headYaw());
      tag.putFloat("pitch", this.pitch());
      return tag;
   }

   protected MutableComponent toLiteralTextSimple() {
      return Component.literal(String.format("(%.1f, %.1f, %.1f)", this.pos().x, this.pos().y, this.pos().z));
   }

   public Component toText(PlayerProfile playerProfile) {
      return this.toLiteralTextSimple().setStyle(playerProfile.getStyle(TextFormatType.Accent));
   }

   public Vec3 pos() {
      return this.pos;
   }

   public Vec3i intPos() {
      return new Vec3i((int)this.pos.x, (int)this.pos.y, (int)this.pos.z);
   }

   public float pitch() {
      return this.pitch;
   }

   public float headYaw() {
      return this.headYaw;
   }

   public ResourceKey<Level> dim() {
      return this.dim;
   }
}
