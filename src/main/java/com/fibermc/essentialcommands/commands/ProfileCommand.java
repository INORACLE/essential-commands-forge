package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.playerdata.PlayerProfile;
import com.fibermc.essentialcommands.types.ProfileOption;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Map.Entry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ProfileCommand {
   private ProfileCommand() {
   }

   public static LiteralCommandNode<CommandSourceStack> buildNode() {
      LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("profile");
      LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
      LiteralArgumentBuilder<CommandSourceStack> get = Commands.literal("get");

      for (Entry<String, ProfileOption<?>> entry : PlayerProfile.OPTIONS.entrySet()) {
         String name = entry.getKey();
         ProfileOption<?> option = entry.getValue();
         set.then(Commands.literal(name).then(Commands.argument("value", option.argumentType()).executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
            PlayerProfile profile = ((ServerPlayerEntityAccess)player).ec$getProfile();
            option.profileSetter().setValue(context, "value", profile);
            profile.setDirty();
            profile.save();
            return 0;
         })));
         get.then(
            Commands.literal(name)
               .executes(
                  context -> {
                     ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
                     PlayerProfile profile = ((ServerPlayerEntityAccess)player).ec$getProfile();
                     ((CommandSourceStack)context.getSource())
                        .sendSuccess(
                           () -> Component.literal(option.profileGetter().getValue(profile).toString()), EssentialCommands.CONFIG.BROADCAST_TO_OPS
                        );
                     return 0;
                  }
               )
         );
      }

      root.then(set);
      root.then(get);
      return root.build();
   }
}
