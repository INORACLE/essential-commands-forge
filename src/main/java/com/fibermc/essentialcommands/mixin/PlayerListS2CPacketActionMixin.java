package com.fibermc.essentialcommands.mixin;

import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Reserved for tab-list display-name customisation.
 *
 * <p>1.20.1 builds the ADD_PLAYER entry from {@code ServerPlayer#getPlayerListName()},
 * which {@link ServerPlayerEntityMixin} already overrides, so no packet-level
 * rewrite is needed here.
 */
@Mixin(ClientboundPlayerInfoUpdatePacket.class)
public class PlayerListS2CPacketActionMixin {
}
