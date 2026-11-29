package com.fibermc.essentialcommands.playerdata;

import com.fibermc.essentialcommands.AbilityCompat;

import com.fibermc.essentialcommands.ECPerms;
import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.access.ServerPlayerEntityAccess;
import com.fibermc.essentialcommands.commands.CommandUtil;
import com.fibermc.essentialcommands.commands.InvulnCommand;
import com.fibermc.essentialcommands.commands.helpers.IFeedbackReceiver;
import com.fibermc.essentialcommands.events.PlayerActCallback;
import com.fibermc.essentialcommands.teleportation.OutgoingTeleportRequests;
import com.fibermc.essentialcommands.teleportation.TeleportRequest;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.fibermc.essentialcommands.types.NamedLocationStorage;
import com.fibermc.essentialcommands.types.NamedMinecraftLocation;
import com.fibermc.essentialcommands.util.NicknameTextUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.util.TextUtil;
import dev.jpcode.eccore.util.TimeUtil;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import com.fibermc.essentialcommands.event.Event;
import com.fibermc.essentialcommands.event.Event;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class PlayerData extends SavedData implements IServerPlayerEntityData, IFeedbackReceiver {
   private ServerPlayer player;
   private UUID pUuid;
   private final File saveFile;
   private final OutgoingTeleportRequests outgoingTeleportRequests = new OutgoingTeleportRequests();
   private final LinkedHashMap<UUID, TeleportRequest> incomingTeleportRequests;
   NamedLocationStorage homes;
   private MinecraftLocation previousLocation;
   private int tpCooldown;
   private Component nickname;
   private MutableComponent fullNickname;
   private int timeUsedRtp;
   private boolean afk;
   private Vec3 lastTickPos;
   private boolean isInCombat;
   private int lastActionTick;
   private int lastMovedTick;
   private boolean hasMovedThisTick;
   public final Event<PlayerActCallback> playerActEvent = Event.createArrayBacked(PlayerActCallback.class, listeners -> packet -> {
         for (PlayerActCallback event : listeners) {
            event.onPlayerAct(packet);
         }
      });

   public PlayerData(ServerPlayer player, File saveFile) {
      this.player = player;
      this.lastTickPos = player.position();
      this.lastActionTick = player.server.getTickCount();
      this.pUuid = player.getUUID();
      this.saveFile = saveFile;
      this.incomingTeleportRequests = new LinkedHashMap<>();
      this.homes = new NamedLocationStorage();
      this.playerActEvent.register((PlayerActCallback)packet -> {
         this.updateLastActionTick();
         this.setAfk(false);
      });
   }

   public PlayerData(UUID playerUuid, File saveFile) {
      this.pUuid = playerUuid;
      this.saveFile = saveFile;
      this.incomingTeleportRequests = new LinkedHashMap<>();
      this.homes = new NamedLocationStorage();
   }

   public OutgoingTeleportRequests getSentTeleportRequests() {
      return this.outgoingTeleportRequests;
   }

   public void addSentTeleportRequest(TeleportRequest request) {
      this.outgoingTeleportRequests.add(request);
   }

   public void removeSentTeleportRequest(TeleportRequest request) {
      this.outgoingTeleportRequests.remove(request);
   }

   public LinkedHashMap<UUID, TeleportRequest> getIncomingTeleportRequests() {
      return this.incomingTeleportRequests;
   }

   public TeleportRequest getIncomingTeleportRequest(UUID tpAsker) {
      return this.incomingTeleportRequests.get(tpAsker);
   }

   public void addIncomingTeleportRequest(TeleportRequest teleportRequest) {
      this.incomingTeleportRequests.put(teleportRequest.getSenderPlayer().getUUID(), teleportRequest);
   }

   public void removeIncomingTeleportRequest(UUID tpAsker) {
      this.incomingTeleportRequests.remove(tpAsker);
   }

   @Override
   public ServerPlayer getPlayer() {
      return this.player;
   }

   public void addHome(String homeName, MinecraftLocation minecraftLocation) throws CommandSyntaxException {
      int playerMaxHomes = ECPerms.getHighestNumericPermission(this.player.createCommandSourceStack(), String.join(",", ECPerms.Registry.Group.home_limit_group));
      if (this.homes.size() < playerMaxHomes) {
         this.homes.putCommand(homeName, minecraftLocation);
         this.setDirty();
      } else {
         ECText ecText = ECText.access(this.player);
         MutableComponent homeNameText = ecText.accent(homeName);
         MutableComponent maxHomesText = ecText.accent(String.valueOf(playerMaxHomes));
         throw CommandUtil.createSimpleException(ecText.getText("cmd.home.set.error.limit", TextFormatType.Error, homeNameText, maxHomesText));
      }
   }

   public boolean existsHome(String homeName) {
      return this.homes.containsKey(homeName);
   }

   @Override
   public void sendCommandFeedback(Component text) {
      this.player.createCommandSourceStack().sendSuccess(() -> text, EssentialCommands.CONFIG.BROADCAST_TO_OPS);
   }

   @Override
   public void sendCommandFeedback(String messageKey, Component... args) {
      this.sendCommandFeedback(ECText.access(this.player).getText(messageKey, TextFormatType.Default, args));
   }

   @Override
   public void sendCommandError(Component text) {
      this.player.createCommandSourceStack().sendFailure(text);
   }

   @Override
   public void sendCommandError(String messageKey, Component... args) {
      this.sendCommandError(ECText.access(this.player).getText(messageKey, TextFormatType.Error, args));
   }

   public void sendMessage(String messageKey, Component... args) {
      this.player.sendSystemMessage(ECText.access(this.player).getText(messageKey, TextFormatType.Default, args));
   }

   public void sendError(String messageKey, Component... args) {
      this.player.sendSystemMessage(ECText.access(this.player).getText(messageKey, TextFormatType.Error, args));
   }

   public Set<String> getHomeNames() {
      return this.homes.keySet();
   }

   public Set<Entry<String, NamedMinecraftLocation>> getHomeEntries() {
      return this.homes.entrySet();
   }

   public NamedMinecraftLocation getHomeLocation(String homeName) {
      return this.homes.get(homeName);
   }

   public void setAfk(boolean afk) {
      if (this.afk != afk) {
         if (afk) {
            if (!EssentialCommands.CONFIG.ENABLE_AFK) {
               return;
            }

            if (EssentialCommands.CONFIG.INVULN_WHILE_AFK) {
               AbilityCompat.grantInvulnerable(this.player);
            }

            this.player.server.getPlayerList().broadcastSystemMessage(ECText.getInstance().getText("player.afk.enter", this.player.getDisplayName()), false);
            this.afk = true;
         } else {
            this.afk = false;
            AbilityCompat.revokeInvulnerable(this.player);
            this.player.server.getPlayerList().broadcastSystemMessage(ECText.getInstance().getText("player.afk.exit", this.player.getDisplayName()), false);
         }

         PlayerDataManager.getInstance().markNicknameDirty(this);
      }
   }

   public boolean isAfk() {
      return this.afk;
   }

   public void onTickEnd() {
      int ticks = this.player.server.getTickCount();
      Vec3 currentPos = this.player.position();
      this.hasMovedThisTick = !this.lastTickPos.equals(currentPos);
      if (this.hasMovedThisTick) {
         this.lastMovedTick = ticks;
      }

      if (this.afk) {
         if (EssentialCommands.CONFIG.INVULN_WHILE_AFK) {
            this.player.teleportTo(this.lastTickPos.x, this.lastTickPos.y, this.lastTickPos.z);
         } else if (this.hasMovedThisTick) {
            this.setAfk(false);
         }
      } else if (EssentialCommands.CONFIG.AUTO_AFK_ENABLED
         && ticks - Math.max(this.lastMovedTick, this.lastActionTick) > EssentialCommands.CONFIG.AUTO_AFK_TICKS) {
         this.setAfk(true);
      }

      this.lastTickPos = this.player.position();
   }

   public Vec3 getLastTickPos() {
      return this.lastTickPos;
   }

   public boolean isInCombat() {
      return this.isInCombat;
   }

   public void setInCombat(boolean inCombat) {
      this.isInCombat = inCombat;
   }

   public boolean hasMovedThisTick() {
      return this.hasMovedThisTick;
   }

   public double distanceMovedThisTick() {
      return this.lastTickPos.distanceTo(this.player.position());
   }

   public int getLastActionTick() {
      return this.lastActionTick;
   }

   public int ticksSinceLastActionOrMove() {
      return this.player.server.getTickCount() - Math.max(this.lastMovedTick, this.lastActionTick);
   }

   public void updateLastActionTick() {
      this.lastActionTick = this.player.server.getTickCount();
   }

   public void fromNbt(CompoundTag tag) {
      CompoundTag dataTag = tag.getCompound("data");
      this.pUuid = dataTag.getUUID("playerUuid");
      NamedLocationStorage homes = new NamedLocationStorage();
      Tag homesTag = dataTag.get("homes");
      if (homesTag != null) {
         homes.loadNbt(homesTag);
      }

      this.homes = homes;
      if (dataTag.contains("nickname")) {
         this.nickname = Serializer.fromJson(dataTag.getString("nickname"));

         try {
            this.reloadFullNickname();
         } catch (NullPointerException var6) {
            EssentialCommands.LOGGER.warn("Could not refresh player full nickanme, as ServerPlayerEntity was null in PlayerData.");
         }
      }

      if (dataTag.contains("timeUsedRtpEpochMs")) {
         this.timeUsedRtp = TimeUtil.epochTimeMsToTicks(dataTag.getLong("timeUsedRtpEpochMs"));
      }

      if (EssentialCommands.CONFIG.PERSIST_BACK_LOCATION && dataTag.contains("previousLocation")) {
         this.previousLocation = MinecraftLocation.fromNbt(dataTag.getCompound("previousLocation"));
      }

      if (this.player != null) {
         this.updatePlayerEntity(this.player);
      }
   }

   public CompoundTag save(CompoundTag tag) {
      tag.putUUID("playerUuid", this.pUuid);
      CompoundTag homesNbt = new CompoundTag();
      this.homes.writeNbt(homesNbt);
      tag.put("homes", homesNbt);
      tag.putString("nickname", Serializer.toJson(this.nickname));
      tag.putLong("timeUsedRtpEpochMs", TimeUtil.tickTimeToEpochMs(this.timeUsedRtp));
      if (EssentialCommands.CONFIG.PERSIST_BACK_LOCATION && this.previousLocation != null) {
         tag.put("previousLocation", this.previousLocation.asNbt());
      }

      return tag;
   }

   public void setPreviousLocation(MinecraftLocation location) {
      this.previousLocation = location;
      this.setDirty();
   }

   public MinecraftLocation getPreviousLocation() {
      return this.previousLocation;
   }

   public boolean removeHome(String homeName) {
      MinecraftLocation old = this.homes.remove(homeName);
      if (old != null) {
         this.setDirty();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void updatePlayerEntity(ServerPlayer serverPlayerEntity) {
      this.player = serverPlayerEntity;
      PlayerDataManager.getInstance().scheduleTask(this::updateFlight);
   }

   private void updateFlight() {
      this.player.onUpdateAbilities();
   }

   public void setFlight(boolean canFly) {
      this.setFlight(canFly, false);
   }

   public void setFlight(boolean canFly, boolean flyImmediately) {
      Abilities abilities = this.player.getAbilities();
      if (canFly) {
         AbilityCompat.grantFly(this.player);
         if (flyImmediately) {
            abilities.flying = true;
         }
      } else {
         AbilityCompat.revokeFly(this.player);
      }

      this.player.onUpdateAbilities();
   }

   public void clearAbilitiesWithoutPermisisons() {
      List<String> grantedAbilityPerms = ECPerms.getGrantedStatefulPlayerAbilityPermissions(this.player).toList();
      List<String> flyPermisisons = List.of(ECPerms.Registry.Group.fly_group);
      if (grantedAbilityPerms.stream().noneMatch(flyPermisisons::contains)) {
         this.setFlight(false);
      }

      List<String> invulnPermissions = List.of(ECPerms.Registry.Group.invuln_group);
      if (grantedAbilityPerms.stream().noneMatch(invulnPermissions::contains)) {
         InvulnCommand.exec(this.player, false);
      }
   }

   public void tickTpCooldown() {
      this.tpCooldown--;
   }

   public int getTpCooldown() {
      return this.tpCooldown;
   }

   public void setTpCooldown(int cooldown) {
      this.tpCooldown = cooldown;
   }

   public Optional<MutableComponent> getNickname() {
      return Optional.ofNullable(this.nickname != null ? this.nickname.copy() : null);
   }

   public MutableComponent getFullNickname() {
      return this.fullNickname;
   }

   public MutableComponent copyFullNickname() {
      return this.fullNickname != null ? TextUtil.deepCopy(this.fullNickname) : null;
   }

   public int setNickname(Component nickname) {
      int resultCode = 0;
      if (nickname == null) {
         this.nickname = null;
         resultCode = 1;
         EssentialCommands.LOGGER.info(String.format("Cleared %s's nickname", this.player.getGameProfile().getName()));
      } else {
         if (nickname.getString().length() > EssentialCommands.CONFIG.NICKNAME_MAX_LENGTH) {
            return -2;
         }

         boolean hasRequiredPerms = NicknameTextUtil.checkPerms(nickname, this.player.createCommandSourceStack());
         if (!hasRequiredPerms) {
            EssentialCommands.LOGGER
               .info(
                  String.format("%s attempted to set nickname to '%s', with insufficient permissions to do so.", this.player.getGameProfile().getName(), nickname)
               );
            return -1;
         }

         EssentialCommands.LOGGER.info(String.format("Set %s's nickname to '%s'.", this.player.getGameProfile().getName(), nickname));
         this.nickname = nickname;
      }

      this.reloadFullNickname();
      PlayerDataManager.getInstance().markNicknameDirty(this);
      this.setDirty();
      return resultCode;
   }

   public void save() {
      super.save(this.saveFile);
   }

   public void setTimeUsedRtp(int i) {
      this.timeUsedRtp = i;
      this.setDirty();
   }

   public int getTimeUsedRtp() {
      return this.timeUsedRtp;
   }

   private void reloadFullNickname() {
      MutableComponent baseName = Component.literal(this.getPlayer().getGameProfile().getName());
      MutableComponent tempFullNickname = Component.empty();
      if (this.nickname != null) {
         tempFullNickname.append(EssentialCommands.CONFIG.NICKNAME_PREFIX).append(this.nickname);
      } else {
         tempFullNickname.append(baseName);
      }

      if (EssentialCommands.CONFIG.NICK_REVEAL_ON_HOVER) {
         tempFullNickname.setStyle(tempFullNickname.getStyle().withHoverEvent(Action.SHOW_TEXT.deserializeFromLegacy(baseName)));
      }

      this.fullNickname = tempFullNickname;
   }

   public static PlayerData access(@NotNull ServerPlayer player) {
      return ((ServerPlayerEntityAccess)player).ec$getPlayerData();
   }

   public static PlayerData accessFromContextOrThrow(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      return access(((CommandSourceStack)context.getSource()).getPlayerOrException());
   }

   private static final class StorageKey {
      static final String PLAYER_UUID = "playerUuid";
      static final String HOMES = "homes";
      static final String NICKNAME = "nickname";
      static final String TIME_USED_RTP_EPOCH_MS = "timeUsedRtpEpochMs";
      static final String PREVIOUS_LOCATION = "previousLocation";
   }
}
