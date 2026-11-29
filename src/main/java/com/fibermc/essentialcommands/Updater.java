package com.fibermc.essentialcommands;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.fibermc.essentialcommands.event.ServerEvents;

public final class Updater {
    private Updater() {}

    public static void checkForUpdates() {
        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(1500))
            .build();
        client.sendAsync(
            HttpRequest.newBuilder()
                .uri(URI.create("https://www.jpcode.dev/essentialcommands/latest_version"))
                .version(HttpClient.Version.HTTP_2)
                .GET()
                .build(),
            HttpResponse.BodyHandlers.ofString()
        ).thenAcceptAsync((HttpResponse<String> response) -> {
            String latestVersionStr = response.body();
            if (latestVersionStr == null || latestVersionStr.isBlank()) {
                return;
            }
            String currentVersionStr = EssentialCommands.VERSION;
            if (compareVersions(stripMinecraftVersion(latestVersionStr.trim()), stripMinecraftVersion(currentVersionStr)) > 0) {
                String updateMessage = String.format(
                    "A new version of Essential Commands is available. Current: '%s' Latest: '%s'. Get it at %s",
                    currentVersionStr, latestVersionStr, "https://modrinth.com/mod/essential-commands"
                );
                EssentialCommands.LOGGER.info(updateMessage);
                ServerEvents.SERVER_STARTED.register(server -> EssentialCommands.LOGGER.info(updateMessage));
            } else {
                EssentialCommands.LOGGER.info("Essential Commands is up to date!");
            }
        });
    }

    private static String stripMinecraftVersion(String versionStr) {
        int idx = versionStr.indexOf("-mc");
        return idx < 0 ? versionStr : versionStr.substring(0, idx);
    }

    private static int compareVersions(String a, String b) {
        String[] as = a.split("[.\\-+]");
        String[] bs = b.split("[.\\-+]");
        int len = Math.max(as.length, bs.length);
        for (int i = 0; i < len; i++) {
            int ai = i < as.length ? parseIntSafe(as[i]) : 0;
            int bi = i < bs.length ? parseIntSafe(bs[i]) : 0;
            if (ai != bi) {
                return Integer.compare(ai, bi);
            }
        }
        return 0;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
