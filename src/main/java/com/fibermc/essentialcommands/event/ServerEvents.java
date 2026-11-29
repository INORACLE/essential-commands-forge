package com.fibermc.essentialcommands.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Lifecycle hooks dispatched by the Forge entry point. */
public final class ServerEvents {
    private ServerEvents() {}

    public interface ServerStarting {
        void onServerStarting(MinecraftServer server);
    }

    public interface ServerStarted {
        void onServerStarted(MinecraftServer server);
    }

    public interface ServerStopping {
        void onServerStopping(MinecraftServer server);
    }

    public interface EndTick {
        void onEndTick(MinecraftServer server);
    }

    public interface PlayConnectionJoin {
        void onPlayReady(ServerPlayer player);
    }

    public interface PlayConnectionDisconnect {
        void onPlayDisconnect(ServerPlayer player);
    }

    public static final Event<ServerStarting> SERVER_STARTING = Event.createArrayBacked(
        ServerStarting.class, listeners -> server -> {
            for (ServerStarting listener : listeners) {
                listener.onServerStarting(server);
            }
        });

    public static final Event<ServerStarted> SERVER_STARTED = Event.createArrayBacked(
        ServerStarted.class, listeners -> server -> {
            for (ServerStarted listener : listeners) {
                listener.onServerStarted(server);
            }
        });

    public static final Event<ServerStopping> SERVER_STOPPING = Event.createArrayBacked(
        ServerStopping.class, listeners -> server -> {
            for (ServerStopping listener : listeners) {
                listener.onServerStopping(server);
            }
        });

    public static final Event<EndTick> END_TICK = Event.createArrayBacked(
        EndTick.class, listeners -> server -> {
            for (EndTick listener : listeners) {
                listener.onEndTick(server);
            }
        });

    public static final Event<PlayConnectionJoin> PLAY_CONNECTION_JOIN = Event.createArrayBacked(
        PlayConnectionJoin.class, listeners -> player -> {
            for (PlayConnectionJoin listener : listeners) {
                listener.onPlayReady(player);
            }
        });

    public static final Event<PlayConnectionDisconnect> PLAY_CONNECTION_DISCONNECT = Event.createArrayBacked(
        PlayConnectionDisconnect.class, listeners -> player -> {
            for (PlayConnectionDisconnect listener : listeners) {
                listener.onPlayDisconnect(player);
            }
        });

    public static void fireServerStarting(MinecraftServer server) {
        SERVER_STARTING.invoker().onServerStarting(server);
    }

    public static void fireServerStarted(MinecraftServer server) {
        SERVER_STARTED.invoker().onServerStarted(server);
    }

    public static void fireServerStopping(MinecraftServer server) {
        SERVER_STOPPING.invoker().onServerStopping(server);
    }

    public static void fireEndTick(MinecraftServer server) {
        END_TICK.invoker().onEndTick(server);
    }

    public static void firePlayerJoin(ServerPlayer player) {
        PLAY_CONNECTION_JOIN.invoker().onPlayReady(player);
    }

    public static void firePlayerDisconnect(ServerPlayer player) {
        PLAY_CONNECTION_DISCONNECT.invoker().onPlayDisconnect(player);
    }
}
