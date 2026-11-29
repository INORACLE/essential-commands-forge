package com.fibermc.essentialcommands.types;

import com.fibermc.essentialcommands.commands.CommandUtil;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.HashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

public class NamedLocationStorage extends HashMap<String, NamedMinecraftLocation> implements NbtSerializable {
   public NamedLocationStorage() {
   }

   public NamedLocationStorage(CompoundTag nbt) {
      this();
      this.loadNbt(nbt);
   }

   @Override
   public CompoundTag writeNbt(CompoundTag nbt) {
      this.forEach((key, value) -> nbt.put(key, value.asNbt()));
      return nbt;
   }

   public void loadNbt(Tag nbt) {
      if (nbt.getId() == 9) {
         for (Tag t : (ListTag)nbt) {
            CompoundTag homeTag = (CompoundTag)t;
            String homeName = homeTag.getString("homeName");
            super.put(homeName, NamedMinecraftLocation.fromNbt(homeTag, homeName));
         }
      } else {
         CompoundTag nbtCompound = (CompoundTag)nbt;
         nbtCompound.getAllKeys().forEach(key -> super.put(key, NamedMinecraftLocation.fromNbt(nbtCompound.getCompound(key), key)));
      }
   }

   public MinecraftLocation putCommand(String name, MinecraftLocation location) throws CommandSyntaxException {
      return this.putCommand(name, new NamedMinecraftLocation(location, name));
   }

   private MinecraftLocation putCommand(String name, NamedMinecraftLocation location) throws CommandSyntaxException {
      if (this.get(name) == null) {
         return super.put(name, location);
      } else {
         throw CommandUtil.createSimpleException(ECText.getInstance().getText("cmd.home.set.error.exists", TextFormatType.Error, Component.literal(name)));
      }
   }
}
