package com.fibermc.essentialcommands;

import com.fibermc.essentialcommands.types.WarpStorage;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public final class ECPerms {
    private ECPerms() {
    }

    static void init() {
        WorldDataManager worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
        if (worldDataManager == null) {
            return;
        }
        ECPerms.Registry.per_warp_permissions = worldDataManager.getWarpNames().toArray(String[]::new);
        worldDataManager.warpsLoadEvent.register(
            (Consumer<WarpStorage>) warps -> ECPerms.Registry.per_warp_permissions = warps.keySet().toArray(String[]::new));
    }

    @NotNull
    public static Predicate<CommandSourceStack> require(@NotNull String permission, int defaultRequireLevel) {
        return player -> check(player, permission, defaultRequireLevel);
    }

    @NotNull
    public static Predicate<CommandSourceStack> requireAny(@NotNull String[] permissions, int defaultRequireLevel) {
        return player -> checkAny(player, permissions, defaultRequireLevel);
    }

    public static boolean check(@NotNull SharedSuggestionProvider source, @NotNull String permission) {
        return check(source, permission, 0);
    }

    public static boolean check(@NotNull CommandSourceStack source, @NotNull String permission) {
        return check((SharedSuggestionProvider) source, permission, 0);
    }

    public static boolean check(@NotNull SharedSuggestionProvider source, @NotNull String permission, int defaultRequireLevel) {
        return source.hasPermission(defaultRequireLevel);
    }

    public static boolean checkAny(@NotNull SharedSuggestionProvider source, @NotNull String[] permissions, int defaultRequireLevel) {
        return Stream.of(permissions).anyMatch(p -> check(source, p, defaultRequireLevel));
    }

    public static boolean check(@NotNull ServerPlayer player, @NotNull String permission, int defaultRequireLevel) {
        return check(player.createCommandSourceStack(), permission, defaultRequireLevel);
    }

    public static boolean checkAny(@NotNull ServerPlayer player, @NotNull String[] permissions, int defaultRequireLevel) {
        return checkAny(player.createCommandSourceStack(), permissions, defaultRequireLevel);
    }

    public static int getHighestNumericPermission(SharedSuggestionProvider source, String permissionPrefix) {
        for (int level = 4; level >= 0; level--) {
            if (source.hasPermission(level)) {
                return level;
            }
        }
        return 0;
    }

    public static Stream<String> getGrantedStatefulPlayerAbilityPermissions(ServerPlayer player) {
        return Stream.of(Registry.Group.fly_group)
            .filter(p -> player.createCommandSourceStack().hasPermission(2))
            .limit(1);
    }

    public static String[] makeNumericPermissionGroup(String prefix, java.util.List<Integer> limits) {
        if (limits == null || limits.isEmpty()) {
            return new String[]{prefix};
        }
        return limits.stream().map(l -> prefix + "." + l).toArray(String[]::new);
    }

    public static final class Registry {
        public static String[] per_warp_permissions = new String[0];

        private Registry() {
        }

        public static final class Group {
            public static final String[] home_group = {"essentialcommands.home"};
            public static final String[] warp_group = {"essentialcommands.warp"};
            public static final String[] nickname_group = {"essentialcommands.nickname"};
            public static final String[] config_group = {"essentialcommands.config"};
            public static String[] home_limit_group = {"essentialcommands.home.limit"};
            public static final String[] fly_group = {"essentialcommands.fly"};
            public static final String[] invuln_group = {"essentialcommands.invuln"};
            public static final String[] TELEPORT = {"essentialcommands.tpa", "essentialcommands.tpahere"};
            public static final String[] WARP = {"essentialcommands.warp"};

            private Group() {
            }



        }
    }
}
