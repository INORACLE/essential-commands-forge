package com.fibermc.essentialcommands;

import com.fibermc.essentialcommands.config.EssentialCommandsConfig;
import com.fibermc.essentialcommands.config.EssentialCommandsConfigSnapshot;
import com.fibermc.essentialcommands.event.ServerEvents;
import com.fibermc.essentialcommands.text.ECText;
import dev.jpcode.eccore.util.TimeUtil;
import java.io.IOException;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(EssentialCommands.MOD_ID)
public final class EssentialCommands {
    public static final String MOD_ID = "essential_commands";
    public static final String VERSION = "0.35.3";
    public static final Logger LOGGER = LogManager.getLogger("EssentialCommands");
    public static final EssentialCommandsConfig BACKING_CONFIG = new EssentialCommandsConfig(
        java.nio.file.Path.of("./config/EssentialCommands.properties"),
        "Essential Commands Config",
        "https://github.com/John-Paul-R/Essential-Commands/wiki/Config-Documentation"
    );
    public static EssentialCommandsConfigSnapshot CONFIG = EssentialCommandsConfigSnapshot.create(BACKING_CONFIG);
    public static boolean VANISH_PRESENT;

    public static void log(Level level, String message, Object... args) {
        LOGGER.log(level, "[EssentialCommands]: ".concat(message), args);
    }

    public static void refreshConfigSnapshot() {
        CONFIG = EssentialCommandsConfigSnapshot.create(BACKING_CONFIG);
    }

    public EssentialCommands() {
        log(Level.INFO, "Mod Load Initiated.");
        BACKING_CONFIG.registerLoadHandler(backingConfig -> CONFIG = EssentialCommandsConfigSnapshot.create(backingConfig));
        BACKING_CONFIG.loadOrCreateProperties();

        ManagerLocator.getInstance().init();
        MinecraftForge.EVENT_BUS.register(new ForgeHooks());
        log(Level.INFO, "Mod Load Complete.");
    }

    /** Bridges Forge's event bus onto the mod's internal lifecycle events. */
    public static final class ForgeHooks {
        @SubscribeEvent
        public void onServerStarting(ServerStartingEvent event) {
            var server = event.getServer();
            ECText.init(server);
            TimeUtil.init(server);
            ManagerLocator.getInstance().onServerStart(server);
            ECPerms.init();
            ServerEvents.fireServerStarting(server);
            if (CONFIG.ENABLE_RULES) {
                try {
                    com.fibermc.essentialcommands.commands.RulesCommand.reload(server);
                } catch (IOException e) {
                    LOGGER.error("An error occurred while loading EssentialCommands rules file.", e);
                }
            }
        }

        @SubscribeEvent
        public void onServerStarted(ServerStartedEvent event) {
            ServerEvents.fireServerStarted(event.getServer());
            if (CONFIG.CHECK_FOR_UPDATES) {
                Updater.checkForUpdates();
            }
        }

        @SubscribeEvent
        public void onServerStopping(ServerStoppingEvent event) {
            ServerEvents.fireServerStopping(event.getServer());
        }

        @SubscribeEvent
        public void onRegisterCommands(RegisterCommandsEvent event) {
            EssentialCommandRegistry.register(event.getDispatcher(), event.getBuildContext());
        }

        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                ServerEvents.fireEndTick(event.getServer());
            }
        }

        @SubscribeEvent
        public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                ServerEvents.firePlayerJoin(player);
            }
        }

        @SubscribeEvent
        public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                ServerEvents.firePlayerDisconnect(player);
            }
        }
    }
}
