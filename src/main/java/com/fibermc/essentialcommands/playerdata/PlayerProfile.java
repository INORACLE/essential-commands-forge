package com.fibermc.essentialcommands.playerdata;

import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.types.IStyleProvider;
import com.fibermc.essentialcommands.types.ProfileOption;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.config.ConfigUtil;
import java.io.File;
import java.util.Map;
import java.util.Optional;
import java.util.AbstractMap.SimpleEntry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerProfile extends SavedData implements IServerPlayerEntityData, IStyleProvider {
   private ServerPlayer player;
   private final File saveFile;
   private PlayerProfile.ProfileOptions profileOptions;
   public static final Map<String, ProfileOption<?>> OPTIONS = Map.ofEntries(
      new SimpleEntry<>(
         "printTeleportCoordinates",
         new ProfileOption<>(
            BoolArgumentType.bool(),
            false,
            (context, name, profile) -> profile.profileOptions.printTeleportCoordinates = BoolArgumentType.getBool(context, name),
            profile -> profile.profileOptions.printTeleportCoordinates
         )
      ),
      new SimpleEntry<>(
         "formattingDeault",
         new ProfileOption<>(
            StringArgumentType.greedyString(),
            null,
            (context, name, profile) -> profile.profileOptions.formattingDefault = ConfigUtil.parseStyle(StringArgumentType.getString(context, name)),
            profile -> ConfigUtil.serializeStyle(profile.profileOptions.formattingDefault)
         )
      ),
      new SimpleEntry<>(
         "formattingAccent",
         new ProfileOption<>(
            StringArgumentType.greedyString(),
            null,
            (context, name, profile) -> profile.profileOptions.formattingAccent = ConfigUtil.parseStyle(StringArgumentType.getString(context, name)),
            profile -> ConfigUtil.serializeStyle(profile.profileOptions.formattingAccent)
         )
      )
   );

   public PlayerProfile(@NotNull ServerPlayer player, File saveFile) {
      this.player = player;
      this.saveFile = saveFile;
      this.profileOptions = new PlayerProfile.ProfileOptions();
   }

   public boolean shouldPrintTeleportCoordinates() {
      return this.profileOptions.printTeleportCoordinates;
   }

   @Nullable
   @Override
   public Style getFormattingDefault() {
      return this.profileOptions.formattingDefault;
   }

   @Nullable
   @Override
   public Style getFormattingAccent() {
      return this.profileOptions.formattingAccent;
   }

   @Nullable
   @Override
   public Style getFormattingError() {
      return this.profileOptions.formattingError;
   }

   public void fromNbt(CompoundTag tag) {
      CompoundTag dataTag = tag.getCompound("data");
      this.profileOptions = new PlayerProfile.ProfileOptions();
      this.profileOptions.formattingDefault = Optional.of(dataTag.getString("formattingDeault")).<Style>map(ConfigUtil::parseStyle).orElse(null);
      this.profileOptions.formattingAccent = Optional.of(dataTag.getString("formattingAccent")).<Style>map(ConfigUtil::parseStyle).orElse(null);
      this.profileOptions.formattingError = Optional.of(dataTag.getString("formattingError")).<Style>map(ConfigUtil::parseStyle).orElse(null);
      this.profileOptions.printTeleportCoordinates = dataTag.getBoolean("printTeleportCoordinates");
   }

   public CompoundTag save(CompoundTag tag) {
      if (this.profileOptions.formattingDefault != null) {
         tag.putString("formattingDeault", ConfigUtil.serializeStyle(this.profileOptions.formattingDefault));
      }

      if (this.profileOptions.formattingAccent != null) {
         tag.putString("formattingAccent", ConfigUtil.serializeStyle(this.profileOptions.formattingAccent));
      }

      if (this.profileOptions.formattingError != null) {
         tag.putString("formattingError", ConfigUtil.serializeStyle(this.profileOptions.formattingError));
      }

      tag.putBoolean("printTeleportCoordinates", this.profileOptions.printTeleportCoordinates);
      return tag;
   }

   public void save() {
      super.save(this.saveFile);
   }

   @Override
   public ServerPlayer getPlayer() {
      return this.player;
   }

   @Override
   public void updatePlayerEntity(ServerPlayer newPlayerEntity) {
      this.player = newPlayerEntity;
   }

   public static PlayerProfile access(@NotNull ServerPlayer player) {
      return ((ServerPlayerEntityAccess)player).ec$getProfile();
   }

   public static PlayerProfile accessFromContextOrThrow(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      return access(((CommandSourceStack)context.getSource()).getPlayerOrException());
   }

   private static class ProfileOptions {
      private Style formattingDefault;
      private Style formattingAccent;
      private Style formattingError;
      private boolean printTeleportCoordinates = true;
   }

   private static final class StorageKey {
      static final String FORMATTING_DEAULT = "formattingDeault";
      static final String FORMATTING_ACCENT = "formattingAccent";
      static final String FORMATTING_ERROR = "formattingError";
      static final String PRINT_TELEPORT_COORDINATES = "printTeleportCoordinates";
   }
}
