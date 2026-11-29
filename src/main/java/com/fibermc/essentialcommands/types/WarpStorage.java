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

public class WarpStorage extends HashMap<String, WarpLocation> implements NbtSerializable {
   public WarpStorage() {
   }

   public WarpStorage(CompoundTag nbt) {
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
            String name = homeTag.getString("homeName");
            super.put(name, WarpLocation.fromNbt(homeTag, name));
         }
      } else {
         CompoundTag nbtCompound = (CompoundTag)nbt;
         nbtCompound.getAllKeys().forEach(key -> super.put(key, WarpLocation.fromNbt(nbtCompound.getCompound(key), key)));
      }
   }

   public WarpLocation putCommand(String name, WarpLocation location) throws CommandSyntaxException {
      if (this.get(name) == null) {
         return super.put(name, location);
      } else {
         throw CommandUtil.createSimpleException(ECText.getInstance().getText("cmd.warp.set.error.exists", TextFormatType.Error, Component.literal(name)));
      }
   }
}
