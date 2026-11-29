package com.fibermc.essentialcommands;

import com.fibermc.essentialcommands.commands.AfkCommand;
import com.fibermc.essentialcommands.commands.BackCommand;
import com.fibermc.essentialcommands.commands.BedCommand;
import com.fibermc.essentialcommands.commands.ClearPlayerDataCommand;
import com.fibermc.essentialcommands.commands.CommandUtil;
import com.fibermc.essentialcommands.commands.FlyCommand;
import com.fibermc.essentialcommands.commands.FlySpeedCommand;
import com.fibermc.essentialcommands.commands.HomeCommand;
import com.fibermc.essentialcommands.commands.HomeDeleteCommand;
import com.fibermc.essentialcommands.commands.HomeOverwriteCommand;
import com.fibermc.essentialcommands.commands.HomeSetCommand;
import com.fibermc.essentialcommands.commands.HomeTeleportOtherCommand;
import com.fibermc.essentialcommands.commands.InvulnCommand;
import com.fibermc.essentialcommands.commands.ListCommandFactory;
import com.fibermc.essentialcommands.commands.ModInfoCommand;
import com.fibermc.essentialcommands.commands.MotdCommand;
import com.fibermc.essentialcommands.commands.NicknameClearCommand;
import com.fibermc.essentialcommands.commands.NicknameSetCommand;
import com.fibermc.essentialcommands.commands.ProfileCommand;
import com.fibermc.essentialcommands.commands.RandomTeleportCommand;
import com.fibermc.essentialcommands.commands.RealNameCommand;
import com.fibermc.essentialcommands.commands.RulesCommand;
import com.fibermc.essentialcommands.commands.SpawnCommand;
import com.fibermc.essentialcommands.commands.SpawnSetCommand;
import com.fibermc.essentialcommands.commands.TeleportAcceptCommand;
import com.fibermc.essentialcommands.commands.TeleportAskCommand;
import com.fibermc.essentialcommands.commands.TeleportAskHereCommand;
import com.fibermc.essentialcommands.commands.TeleportCancelCommand;
import com.fibermc.essentialcommands.commands.TeleportDenyCommand;
import com.fibermc.essentialcommands.commands.WarpDeleteCommand;
import com.fibermc.essentialcommands.commands.WarpSetCommand;
import com.fibermc.essentialcommands.commands.WarpTpCommand;
import com.fibermc.essentialcommands.commands.bench.AnvilCommand;
import com.fibermc.essentialcommands.commands.bench.EnderchestCommand;
import com.fibermc.essentialcommands.commands.bench.GrindstoneCommand;
import com.fibermc.essentialcommands.commands.bench.StonecutterCommand;
import com.fibermc.essentialcommands.commands.bench.WastebinCommand;
import com.fibermc.essentialcommands.commands.bench.WorkbenchCommand;
import com.fibermc.essentialcommands.commands.suggestions.ListSuggestion;
import com.fibermc.essentialcommands.commands.suggestions.NicknamePlayersSuggestion;
import com.fibermc.essentialcommands.commands.suggestions.TeleportResponseSuggestion;
import com.fibermc.essentialcommands.commands.suggestions.WarpSuggestion;
import com.fibermc.essentialcommands.commands.utility.DayCommand;
import com.fibermc.essentialcommands.commands.utility.ExtinguishCommand;
import com.fibermc.essentialcommands.commands.utility.FeedCommand;
import com.fibermc.essentialcommands.commands.utility.GametimeCommand;
import com.fibermc.essentialcommands.commands.utility.HealCommand;
import com.fibermc.essentialcommands.commands.utility.NearCommand;
import com.fibermc.essentialcommands.commands.utility.NightCommand;
import com.fibermc.essentialcommands.commands.utility.RepairCommand;
import com.fibermc.essentialcommands.commands.utility.SuicideCommand;
import com.fibermc.essentialcommands.commands.utility.TopCommand;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.NamedMinecraftLocation;
import com.fibermc.essentialcommands.util.EssentialsConvertor;
import com.fibermc.essentialcommands.util.EssentialsXParser;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.io.FileNotFoundException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.function.Predicate;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.Level;
import org.spongepowered.asm.util.IConsumer;

public final class EssentialCommandRegistry {
   private EssentialCommandRegistry() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandRegistryAccess) {
      register(dispatcher, commandRegistryAccess, CommandSelection.ALL);
   }

   public static void register(
      CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandRegistryAccess, CommandSelection registrationEnvironment
   ) {
      RootCommandNode<CommandSourceStack> rootNode = dispatcher.getRoot();
      LiteralCommandNode<CommandSourceStack> ecInfoNode = ((LiteralArgumentBuilder)Commands.literal("info").executes(new ModInfoCommand())).build();
      LiteralCommandNode<CommandSourceStack> essentialCommandsRootNode = ((LiteralArgumentBuilder)Commands.literal("essentialcommands")
            .executes(ecInfoNode.getCommand()))
         .build();
      essentialCommandsRootNode.addChild(ecInfoNode);
      HashSet<String> excludedTopLevelCommands = new HashSet<>(EssentialCommands.CONFIG.EXCLUDED_TOP_LEVEL_COMMANDS);
      IConsumer<LiteralCommandNode<CommandSourceStack>> registerNode = EssentialCommands.CONFIG.REGISTER_TOP_LEVEL_COMMANDS ? node -> {
         if (excludedTopLevelCommands.contains(node.getLiteral())) {
            excludedTopLevelCommands.remove(node.getLiteral());
         } else {
            rootNode.addChild(node);
         }

         essentialCommandsRootNode.addChild(node);
      } : essentialCommandsRootNode::addChild;
      if (EssentialCommands.CONFIG.ENABLE_TPA) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tpa").requires(ECPerms.require("essentialcommands.tpa", 0)))
                  .then(CommandUtil.targetPlayerArgument().executes(new TeleportAskCommand())))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tpcancel").requires(ECPerms.require("essentialcommands.tpa", 0)))
                  .executes(new TeleportCancelCommand()))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tpaccept")
                        .requires(ECPerms.require("essentialcommands.tpaccept", 0)))
                     .executes(new TeleportAcceptCommand()::runDefault))
                  .then(
                     CommandUtil.targetPlayerArgument().suggests(TeleportResponseSuggestion.STRING_SUGGESTIONS_PROVIDER).executes(new TeleportAcceptCommand())
                  ))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tpdeny")
                        .requires(ECPerms.require("essentialcommands.tpdeny", 0)))
                     .executes(new TeleportDenyCommand()::runDefault))
                  .then(CommandUtil.targetPlayerArgument().suggests(TeleportResponseSuggestion.STRING_SUGGESTIONS_PROVIDER).executes(new TeleportDenyCommand())))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tpahere").requires(ECPerms.require("essentialcommands.tpahere", 0)))
                  .then(CommandUtil.targetPlayerArgument().executes(new TeleportAskHereCommand())))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_HOME) {
         LiteralArgumentBuilder<CommandSourceStack> homeBuilder = Commands.literal("home");
         LiteralArgumentBuilder<CommandSourceStack> homeSetBuilder = Commands.literal("set");
         LiteralArgumentBuilder<CommandSourceStack> homeTpBuilder = Commands.literal("tp");
         LiteralArgumentBuilder<CommandSourceStack> homeTpOtherBuilder = Commands.literal("tp_other");
         LiteralArgumentBuilder<CommandSourceStack> homeTpOfflineBuilder = Commands.literal("tp_offline");
         LiteralArgumentBuilder<CommandSourceStack> homeDeleteBuilder = Commands.literal("delete");
         LiteralArgumentBuilder<CommandSourceStack> homeListBuilder = Commands.literal("list");
         LiteralArgumentBuilder<CommandSourceStack> homeListOfflineBuilder = Commands.literal("list_offline");
         LiteralArgumentBuilder<CommandSourceStack> homeOverwriteBuilder = Commands.literal("overwritehome");
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)homeSetBuilder.requires(ECPerms.require("essentialcommands.home.set", 0)))
               .executes(new HomeSetCommand()::runDefault))
            .then(Commands.argument("home_name", StringArgumentType.word()).executes(new HomeSetCommand()));
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)homeTpBuilder.requires(ECPerms.require("essentialcommands.home.tp", 0)))
               .executes(new HomeCommand()::runDefault))
            .then(
               Commands.argument("home_name", StringArgumentType.word())
                  .suggests(HomeCommand.Suggestion.LIST_SUGGESTION_PROVIDER)
                  .executes(new HomeCommand())
            );
         ((LiteralArgumentBuilder)homeTpOtherBuilder.requires(ECPerms.require("essentialcommands.home_tp_others", 2)))
            .then(
               Commands.argument("target_player", EntityArgument.player())
                  .then(
                     Commands.argument("home_name", StringArgumentType.word())
                        .suggests(HomeTeleportOtherCommand.Suggestion.LIST_SUGGESTION_PROVIDER)
                        .executes(new HomeTeleportOtherCommand())
                  )
            );
         ((LiteralArgumentBuilder)homeTpOfflineBuilder.requires(ECPerms.require("essentialcommands.home_tp_others", 2)))
            .then(
               Commands.argument("target_player", StringArgumentType.word())
                  .then(Commands.argument("home_name", StringArgumentType.word()).executes(new HomeTeleportOtherCommand()::runOfflinePlayer))
            );
         ((LiteralArgumentBuilder)homeDeleteBuilder.requires(ECPerms.require("essentialcommands.home.delete", 0)))
            .then(
               Commands.argument("home_name", StringArgumentType.word())
                  .suggests(HomeCommand.Suggestion.LIST_SUGGESTION_PROVIDER)
                  .executes(new HomeDeleteCommand())
            );
         ((LiteralArgumentBuilder)homeListBuilder.requires(ECPerms.require("essentialcommands.home.tp", 0)))
            .executes(ListCommandFactory.create(ECText.getInstance().getString("cmd.home.list.start"), "home tp", HomeCommand.Suggestion::getSuggestionEntries));
         ((LiteralArgumentBuilder)homeListOfflineBuilder.requires(ECPerms.require("essentialcommands.home_tp_others", 2)))
            .then(Commands.argument("target_player", StringArgumentType.word()).executes(HomeTeleportOtherCommand::runListOffline));
         ((LiteralArgumentBuilder)homeOverwriteBuilder.requires(ECPerms.require("essentialcommands.home.set", 0)))
            .then(Commands.argument("home_name", StringArgumentType.word()).executes(new HomeOverwriteCommand()));
         LiteralCommandNode<CommandSourceStack> homeNode = ((LiteralArgumentBuilder)homeBuilder.requires(
               ECPerms.requireAny(ECPerms.Registry.Group.home_group, 0)
            ))
            .build();
         homeNode.addChild(homeTpBuilder.build());
         homeNode.addChild(homeTpOtherBuilder.build());
         homeNode.addChild(homeTpOfflineBuilder.build());
         homeNode.addChild(homeSetBuilder.build());
         homeNode.addChild(homeDeleteBuilder.build());
         homeNode.addChild(homeListBuilder.build());
         homeNode.addChild(homeListOfflineBuilder.build());
         registerNode.accept(homeNode);
         essentialCommandsRootNode.addChild(homeOverwriteBuilder.build());
      }

      if (EssentialCommands.CONFIG.ENABLE_BACK) {
         LiteralArgumentBuilder<CommandSourceStack> backBuilder = Commands.literal("back");
         ((LiteralArgumentBuilder)backBuilder.requires(ECPerms.require("essentialcommands.back", 0))).executes(new BackCommand());
         LiteralCommandNode<CommandSourceStack> backNode = backBuilder.build();
         rootNode.addChild(backNode);
         essentialCommandsRootNode.addChild(backNode);
      }

      if (EssentialCommands.CONFIG.ENABLE_WARP) {
         LiteralArgumentBuilder<CommandSourceStack> warpBuilder = Commands.literal("warp");
         LiteralArgumentBuilder<CommandSourceStack> warpSetBuilder = Commands.literal("set");
         LiteralArgumentBuilder<CommandSourceStack> warpTpBuilder = Commands.literal("tp");
         LiteralArgumentBuilder<CommandSourceStack> warpTpOtherBuilder = Commands.literal("tp_other");
         LiteralArgumentBuilder<CommandSourceStack> warpDeleteBuilder = Commands.literal("delete");
         LiteralArgumentBuilder<CommandSourceStack> warpListBuilder = Commands.literal("list");
         ((LiteralArgumentBuilder)warpSetBuilder.requires(ECPerms.require("essentialcommands.warp.set", 4)))
            .then(
               ((RequiredArgumentBuilder)Commands.argument("warp_name", StringArgumentType.word()).executes(new WarpSetCommand()))
                  .then(Commands.argument("requires_permission", BoolArgumentType.bool()).executes(new WarpSetCommand()))
            );
         ((LiteralArgumentBuilder)warpTpBuilder.requires(ECPerms.require("essentialcommands.warp.tp", 0)))
            .then(
               Commands.argument("warp_name", StringArgumentType.word()).suggests(WarpSuggestion.STRING_SUGGESTIONS_PROVIDER).executes(new WarpTpCommand())
            );
         ((LiteralArgumentBuilder)warpTpOtherBuilder.requires(ECPerms.require("essentialcommands.home_tp_others", 2)))
            .then(
               Commands.argument("target_player", EntityArgument.player())
                  .then(
                     Commands.argument("warp_name", StringArgumentType.word())
                        .suggests(WarpSuggestion.STRING_SUGGESTIONS_PROVIDER)
                        .executes(new WarpTpCommand()::runOther)
                  )
            );
         ((LiteralArgumentBuilder)warpDeleteBuilder.requires(ECPerms.require("essentialcommands.warp.delete", 4)))
            .then(
               Commands.argument("warp_name", StringArgumentType.word())
                  .suggests(WarpSuggestion.STRING_SUGGESTIONS_PROVIDER)
                  .executes(new WarpDeleteCommand())
            );
         ((LiteralArgumentBuilder)warpListBuilder.requires(ECPerms.require("essentialcommands.warp.tp", 0)))
            .executes(
               ListCommandFactory.create(
                  ECText.getInstance().getString("cmd.warp.list.start"),
                  "warp tp",
                  context -> ManagerLocator.getInstance()
                        .getWorldDataManager()
                        .getAccessibleWarps(((CommandSourceStack)context.getSource()).getPlayerOrException())
                        .toList(),
                  NamedMinecraftLocation::getName
               )
            );
         LiteralCommandNode<CommandSourceStack> warpNode = ((LiteralArgumentBuilder)warpBuilder.requires(
               ECPerms.requireAny(ECPerms.Registry.Group.warp_group, 0)
            ))
            .build();
         warpNode.addChild(warpTpBuilder.build());
         warpNode.addChild(warpTpOtherBuilder.build());
         warpNode.addChild(warpSetBuilder.build());
         warpNode.addChild(warpDeleteBuilder.build());
         warpNode.addChild(warpListBuilder.build());
         registerNode.accept(warpNode);
      }

      if (EssentialCommands.CONFIG.ENABLE_SPAWN) {
         LiteralArgumentBuilder<CommandSourceStack> spawnBuilder = Commands.literal("spawn");
         LiteralArgumentBuilder<CommandSourceStack> spawnSetBuilder = Commands.literal("set");
         LiteralArgumentBuilder<CommandSourceStack> spawnTpBuilder = Commands.literal("tp");
         ((LiteralArgumentBuilder)spawnSetBuilder.requires(ECPerms.require("essentialcommands.spawn.set", 4))).executes(new SpawnSetCommand());
         SpawnCommand cmd = new SpawnCommand();
         ((LiteralArgumentBuilder)spawnBuilder.requires(ECPerms.require("essentialcommands.spawn.tp", 0))).executes(cmd);
         ((LiteralArgumentBuilder)spawnTpBuilder.requires(ECPerms.require("essentialcommands.spawn.tp", 0))).executes(cmd);
         LiteralCommandNode<CommandSourceStack> spawnNode = spawnBuilder.build();
         spawnNode.addChild(spawnSetBuilder.build());
         spawnNode.addChild(spawnTpBuilder.build());
         registerNode.accept(spawnNode);
      }

      if (EssentialCommands.CONFIG.ENABLE_NICK) {
         LiteralArgumentBuilder<CommandSourceStack> nickBuilder = Commands.literal("nickname");
         LiteralArgumentBuilder<CommandSourceStack> nickSetBuilder = Commands.literal("set");
         LiteralArgumentBuilder<CommandSourceStack> nickClearBuilder = Commands.literal("clear");
         LiteralArgumentBuilder<CommandSourceStack> nickRevealBuilder = Commands.literal("reveal");
         Predicate<CommandSourceStack> permissionSelf = ECPerms.require("essentialcommands.nickname.self", 2);
         Predicate<CommandSourceStack> permissionOther = ECPerms.require("essentialcommands.nickname.others", 2);
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)nickSetBuilder.requires(permissionSelf))
                  .then(Commands.argument("nickname", ComponentArgument.textComponent()).executes(new NicknameSetCommand())))
               .then(
                  ((RequiredArgumentBuilder)((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(permissionOther))
                        .then(Commands.argument("nickname", ComponentArgument.textComponent()).executes(new NicknameSetCommand())))
                     .then(Commands.argument("nickname_placeholder_api", StringArgumentType.greedyString()).executes(NicknameSetCommand::runStringToText))
               ))
            .then(Commands.argument("nickname_placeholder_api", StringArgumentType.greedyString()).executes(NicknameSetCommand::runStringToText));
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)nickClearBuilder.requires(ECPerms.require("essentialcommands.nickname.self", 2)))
               .executes(new NicknameClearCommand()))
            .then(
               ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.nickname.others", 2)))
                  .executes(new NicknameClearCommand())
            );
         ((LiteralArgumentBuilder)nickRevealBuilder.requires(ECPerms.require("essentialcommands.nickname.reveal", 2)))
            .then(
               Commands.argument("player_nickname", StringArgumentType.word())
                  .suggests(NicknamePlayersSuggestion.STRING_SUGGESTIONS_PROVIDER)
                  .executes(new RealNameCommand())
            );
         LiteralCommandNode<CommandSourceStack> nickNode = ((LiteralArgumentBuilder)nickBuilder.requires(
               ECPerms.requireAny(ECPerms.Registry.Group.nickname_group, 2)
            ))
            .build();
         nickNode.addChild(nickSetBuilder.build());
         nickNode.addChild(nickClearBuilder.build());
         nickNode.addChild(nickRevealBuilder.build());
         registerNode.accept(nickNode);
      }

      if (EssentialCommands.CONFIG.ENABLE_RTP) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("randomteleport")
                     .requires(ECPerms.require("essentialcommands.randomteleport", 2)))
                  .executes(new RandomTeleportCommand()))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("rtp").requires(ECPerms.require("essentialcommands.randomteleport", 2)))
                  .executes(new RandomTeleportCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_FLY) {
         LiteralArgumentBuilder<CommandSourceStack> flyBuilder = Commands.literal("fly");
         LiteralArgumentBuilder<CommandSourceStack> flySpeedBuilder = Commands.literal("speed");
         Predicate<CommandSourceStack> permissionSelf = ECPerms.require("essentialcommands.fly.self", 2);
         Predicate<CommandSourceStack> permissionOther = ECPerms.require("essentialcommands.fly.others", 2);
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)flyBuilder.requires(permissionSelf)).executes(new FlyCommand()))
               .then(Commands.argument("flight_enabled", BoolArgumentType.bool()).executes(new FlyCommand())))
            .then(
               ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(permissionOther))
                  .then(Commands.argument("flight_enabled", BoolArgumentType.bool()).executes(new FlyCommand()))
            );
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)flySpeedBuilder.requires(permissionSelf))
                  .then(Commands.literal("reset").executes(new FlySpeedCommand()::reset)))
               .then(Commands.argument("fly_speed", IntegerArgumentType.integer(0)).executes(new FlySpeedCommand())))
            .then(
               ((RequiredArgumentBuilder)((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(permissionOther))
                     .then(Commands.literal("reset").executes(new FlySpeedCommand()::reset)))
                  .then(Commands.argument("fly_speed", IntegerArgumentType.integer(0)).executes(new FlySpeedCommand()))
            );
         LiteralCommandNode<CommandSourceStack> flyNode = flyBuilder.build();
         flyNode.addChild(flySpeedBuilder.build());
         registerNode.accept(flyNode);
      }

      if (EssentialCommands.CONFIG.ENABLE_INVULN) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("invuln")
                        .requires(ECPerms.require("essentialcommands.invuln.self", 2)))
                     .executes(new InvulnCommand()))
                  .then(
                     ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.invuln.others", 2)))
                        .then(Commands.argument("invuln_enabled", BoolArgumentType.bool()).executes(new InvulnCommand()))
                  ))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_WORKBENCH) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("workbench").requires(ECPerms.require("essentialcommands.workbench", 0)))
                  .executes(new WorkbenchCommand()))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("stonecutter").requires(ECPerms.require("essentialcommands.stonecutter", 0)))
                  .executes(new StonecutterCommand()))
               .build()
         );
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("grindstone").requires(ECPerms.require("essentialcommands.grindstone", 0)))
                  .executes(new GrindstoneCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_ANVIL) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("anvil").requires(ECPerms.require("essentialcommands.anvil", 0)))
                  .executes(new AnvilCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_ENDERCHEST) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("enderchest").requires(ECPerms.require("essentialcommands.enderchest", 0)))
                  .executes(new EnderchestCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_WASTEBIN) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("wastebin").requires(ECPerms.require("essentialcommands.wastebin", 0)))
                  .executes(new WastebinCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_TOP) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("top").requires(ECPerms.require("essentialcommands.top", 2)))
                  .executes(new TopCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_GAMETIME) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("gametime").requires(ECPerms.require("essentialcommands.gametime", 0)))
                  .executes(new GametimeCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_AFK) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("afk").requires(ECPerms.require("essentialcommands.afk", 0)))
                  .executes(new AfkCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_BED) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bed").requires(ECPerms.require("essentialcommands.bed", 0)))
                  .executes(new BedCommand()))
               .build()
         );
      }

      registerNode.accept(
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("lastPos").requires(ECPerms.require("essentialcommands.admin.lastpos", 2)))
               .then(
                  Commands.argument("target_player", StringArgumentType.word())
                     .executes(
                        context -> {
                           String targetPlayerName = StringArgumentType.getString(context, "target_player");
                           ManagerLocator.getInstance()
                              .getOfflinePlayerRepo()
                              .getOfflinePlayerByNameAsync(targetPlayerName)
                              .whenComplete(
                                 (playerEntity, err) -> {
                                    if (playerEntity == null) {
                                       ((CommandSourceStack)context.getSource())
                                          .sendFailure(Component.nullToEmpty("No player with the specified name found."));
                                    } else {
                                       ((CommandSourceStack)context.getSource())
                                          .sendSuccess(
                                             () -> Component.nullToEmpty(playerEntity.position().toString()), EssentialCommands.CONFIG.BROADCAST_TO_OPS
                                          );
                                    }
                                 }
                              );
                           return 1;
                        }
                     )
               ))
            .build()
      );
      if (EssentialCommands.CONFIG.ENABLE_DAY) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("day").requires(ECPerms.require("essentialcommands.day", 2)))
                  .executes(new DayCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_RULES) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("rules")
                        .requires(ECPerms.require("essentialcommands.rules", 0)))
                     .executes(RulesCommand::run))
                  .then(
                     ((LiteralArgumentBuilder)Commands.literal("reload").requires(ECPerms.require("essentialcommands.rules_reload", 4)))
                        .executes(RulesCommand::reloadCommand)
                  ))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_FEED) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("feed")
                        .requires(ECPerms.require("essentialcommands.feed.self", 2)))
                     .executes(new FeedCommand()))
                  .then(
                     ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.feed.others", 2)))
                        .executes(new FeedCommand())
                  ))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_HEAL) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("heal")
                        .requires(ECPerms.require("essentialcommands.heal.self", 2)))
                     .executes(new HealCommand()))
                  .then(
                     ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.heal.others", 2)))
                        .executes(new HealCommand())
                  ))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_EXTINGUISH) {
         LiteralCommandNode<CommandSourceStack> node = ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                        "extinguish"
                     )
                     .requires(ECPerms.require("essentialcommands.extinguish.self", 2)))
                  .executes(new ExtinguishCommand()))
               .then(
                  ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.extinguish.others", 2)))
                     .executes(new ExtinguishCommand())
               ))
            .build();
         registerNode.accept(node);
         registerNode.accept(((LiteralArgumentBuilder)Commands.literal("ext").redirect(node)).build());
      }

      if (EssentialCommands.CONFIG.ENABLE_SUICIDE) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("suicide").requires(ECPerms.require("essentialcommands.suicide", 0)))
                  .executes(new SuicideCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_NIGHT) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("night").requires(ECPerms.require("essentialcommands.night", 2)))
                  .executes(new NightCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_REPAIR) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("repair")
                        .requires(ECPerms.require("essentialcommands.repair.self", 2)))
                     .executes(new RepairCommand()))
                  .then(
                     ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.repair.others", 2)))
                        .executes(new RepairCommand())
                  ))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_NEAR) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("near")
                        .requires(ECPerms.require("essentialcommands.near.self", 2)))
                     .executes(new NearCommand()))
                  .then(
                     ((RequiredArgumentBuilder)Commands.argument("range", IntegerArgumentType.integer()).executes(NearCommand::withRange))
                        .then(
                           ((RequiredArgumentBuilder)CommandUtil.targetPlayerArgument().requires(ECPerms.require("essentialcommands.near.others", 2)))
                              .executes(NearCommand::withRange)
                        )
                  ))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_MOTD) {
         registerNode.accept(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("motd").requires(ECPerms.require("essentialcommands.motd", 0)))
                  .executes(MotdCommand::run))
               .build()
         );
      }

      LiteralCommandNode<CommandSourceStack> profileNode = ProfileCommand.buildNode();
      essentialCommandsRootNode.addChild(profileNode);
      LiteralCommandNode<CommandSourceStack> configNode = ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                     "config"
                  )
                  .requires(ECPerms.requireAny(ECPerms.Registry.Group.config_group, 4)))
               .then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("reload").executes(context -> {
                  EssentialCommands.BACKING_CONFIG.loadOrCreateProperties();
                  ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
                  ECText ecText = player != null ? ECText.access(player) : ECText.getInstance();
                  ((CommandSourceStack)context.getSource()).sendSuccess(() -> ecText.getText("cmd.config.reload"), true);
                  return 1;
               })).requires(ECPerms.require("essentialcommands.config.reload", 4))).build()))
            .then(
               ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("display")
                        .requires(ECPerms.require("essentialcommands.config.reload", 4)))
                     .executes(context -> {
                        EssentialCommands.BACKING_CONFIG.loadOrCreateProperties();
                        ((CommandSourceStack)context.getSource()).sendSuccess(EssentialCommands.BACKING_CONFIG::stateAsText, false);
                        return 1;
                     }))
                  .then(
                     Commands.argument("config_property", StringArgumentType.word())
                        .suggests(ListSuggestion.of(EssentialCommands.BACKING_CONFIG::getPublicFieldNames))
                        .executes(context -> {
                           try {
                              Component t = EssentialCommands.BACKING_CONFIG.getFieldValueAsText(StringArgumentType.getString(context, "config_property"));
                              ((CommandSourceStack)context.getSource()).sendSuccess(() -> t, false);
                           } catch (NoSuchFieldException var2) {
                              var2.printStackTrace();
                           }

                           return 1;
                        })
                  )
            ))
         .build();
      essentialCommandsRootNode.addChild(configNode);
      if (EssentialCommands.CONFIG.ENABLE_DELETE_ALL_PLAYER_DATA) {
         essentialCommandsRootNode.addChild(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("deleteAllPlayerData").requires(source -> source.hasPermission(4)))
                  .executes(new ClearPlayerDataCommand()))
               .build()
         );
      }

      if (EssentialCommands.CONFIG.ENABLE_ESSENTIALSX_CONVERT) {
         essentialCommandsRootNode.addChild(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("convertEssentialsXPlayerHomes").requires(source -> source.hasPermission(4)))
                  .executes(
                     source -> {
                        Path mcDir = ((CommandSourceStack)source.getSource()).getServer().getServerDirectory().toPath();

                        try {
                           EssentialsXParser.convertPlayerDataDir(
                              mcDir.resolve("plugins/Essentials/userdata").toFile(),
                              mcDir.resolve("world/modplayerdata").toFile(),
                              ((CommandSourceStack)source.getSource()).getServer()
                           );
                           ((CommandSourceStack)source.getSource())
                              .sendSuccess(() -> Component.literal("Successfully converted data dirs."), EssentialCommands.CONFIG.BROADCAST_TO_OPS);
                        } catch (FileNotFoundException | NotDirectoryException var3x) {
                           var3x.printStackTrace();
                        }

                        return 0;
                     }
                  ))
               .build()
         );
         essentialCommandsRootNode.addChild(
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("convertEssentialsXWarps").requires(source -> source.hasPermission(4)))
                  .executes(
                     source -> {
                        Path mcDir = ((CommandSourceStack)source.getSource()).getServer().getServerDirectory().toPath();
                        EssentialsConvertor.warpConvert(
                           ((CommandSourceStack)source.getSource()).getServer(), mcDir.resolve("plugins/Essentials/warps").toFile()
                        );
                        ((CommandSourceStack)source.getSource())
                           .sendSuccess(() -> Component.literal("Successfully converted warps."), EssentialCommands.CONFIG.BROADCAST_TO_OPS);
                        return 0;
                     }
                  ))
               .build()
         );
      }

      rootNode.addChild(essentialCommandsRootNode);
      if (!excludedTopLevelCommands.isEmpty() && EssentialCommands.CONFIG.REGISTER_TOP_LEVEL_COMMANDS) {
         EssentialCommands.log(Level.ERROR, "The following commands were set to be excluded but don't exist: " + excludedTopLevelCommands);
      }
   }
}
