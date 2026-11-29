package com.fibermc.essentialcommands.mixin;

import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.Reader;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.Writer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Action.class})
public class PlayerListS2CPacketActionMixin {
   @Mutable
   @Final
   @Shadow
   Writer writer;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   public void ctor(String string, int i, Reader reader, Writer argWriter, CallbackInfo ci) {
      if ("ADD_PLAYER".equals(string)) {
         Writer vanillaWriter = this.writer;
         this.writer = (buf, entry) -> {
            if ((Boolean)EssentialCommands.BACKING_CONFIG.NICKNAME_ABOVE_HEAD.getValue()) {
               UUID id = entry.profileId();
               PlayerData playerData = PlayerDataManager.getInstance().getByUuid(id);
               if (playerData == null) {
                  vanillaWriter.write(buf, entry);
                  return;
               }

               Component displayName = playerData.getPlayer().getDisplayName();
               String displayNameString = displayName.getString(16);
               buf.writeUtf(displayNameString, 16);
               buf.writeGameProfileProperties(entry.profile().getProperties());
            } else {
               vanillaWriter.write(buf, entry);
            }
         };
      }
   }
}
