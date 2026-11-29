package com.fibermc.essentialcommands.types;

import com.fibermc.essentialcommands.ECPerms;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public class WarpLocation extends NamedMinecraftLocation {
   private String permissionString;

   private WarpLocation() {
   }

   public WarpLocation(NamedMinecraftLocation location, String permissionString) {
      super(location, location.getName());
      this.permissionString = permissionString;
   }

   public WarpLocation(MinecraftLocation location, String permissionString, String name) {
      super(location, name);
      this.permissionString = permissionString;
   }

   public static WarpLocation fromNbt(CompoundTag tag, String name) {
      String permissionString1 = tag.getString("permissionString");
      if (Objects.equals(permissionString1, "")) {
         permissionString1 = null;
      }

      WarpLocation loc = new WarpLocation();
      loc.loadNbt(tag, name);
      loc.permissionString = permissionString1;
      return loc;
   }

   @Override
   public CompoundTag asNbt() {
      return this.writeNbt(new CompoundTag());
   }

   @Override
   public CompoundTag writeNbt(CompoundTag tag) {
      super.writeNbt(tag);
      if (this.permissionString != null) {
         tag.putString("permissionString", this.permissionString);
      }

      return tag;
   }

   public String getPermissionString() {
      return this.permissionString;
   }

   public boolean hasPermission(ServerPlayer player) {
      return this.permissionString == null
         || ECPerms.check(player.createCommandSourceStack(), String.format("%s.%s", "essentialcommands.warp.tp_named", this.permissionString));
   }
}
