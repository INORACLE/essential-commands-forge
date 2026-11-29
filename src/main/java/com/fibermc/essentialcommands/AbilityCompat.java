package com.fibermc.essentialcommands;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

/** Applies flight and invulnerability flags directly to a player. */
public final class AbilityCompat {
    private AbilityCompat() {}

    public static void grantFly(ServerPlayer player) {
        Abilities abilities = player.getAbilities();
        abilities.mayfly = true;
        player.onUpdateAbilities();
    }

    public static void revokeFly(ServerPlayer player) {
        Abilities abilities = player.getAbilities();
        abilities.mayfly = player.isCreative() || player.isSpectator();
        if (!abilities.mayfly) {
            abilities.flying = false;
        }
        player.onUpdateAbilities();
    }

    public static void grantInvulnerable(ServerPlayer player) {
        player.setInvulnerable(true);
    }

    public static void revokeInvulnerable(ServerPlayer player) {
        player.setInvulnerable(false);
    }
}
