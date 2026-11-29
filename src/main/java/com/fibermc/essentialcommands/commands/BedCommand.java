package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.teleportation.PlayerTeleporter;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.commands.CommandRuntimeException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BedCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer player = source.getPlayerOrException();
      Optional<MinecraftLocation> safeSpawnPos = getSafeSpawnPos(player);
      if (safeSpawnPos.isEmpty()) {
         throw new CommandRuntimeException(ECText.access(player).getText("cmd.bed.error.none_set", TextFormatType.Error));
      } else {
         PlayerTeleporter.requestTeleport(player, safeSpawnPos.get(), ECText.access(player).getText("cmd.bed.bed_destination_name", TextFormatType.Accent));
         return 0;
      }
   }

   private static Optional<MinecraftLocation> getSafeSpawnPos(ServerPlayer player) {
      BlockPos spawnPos = player.getRespawnPosition();
      if (spawnPos == null) {
         return Optional.empty();
      } else {
         ResourceKey<Level> spawnDim = player.getRespawnDimension();
         float spawnAngle = player.getRespawnAngle();
         ServerLevel world = Objects.requireNonNull(player.getServer()).getLevel(spawnDim);
         if (world == null) {
            throw new IllegalStateException(
               String.format("could not resolve the ServerWorld corresponding to the player's spawn dimension. dimension: '%s'", spawnDim.location())
            );
         } else {
            BlockState blockState = world.getBlockState(spawnPos);
            Block block = blockState.getBlock();
            Vec3 safeSpawnPos;
            if (block instanceof RespawnAnchorBlock
               && (Integer)blockState.getValue(RespawnAnchorBlock.CHARGE) > 0
               && RespawnAnchorBlock.canSetSpawn(world)) {
               Optional<Vec3> optional = RespawnAnchorBlock.findStandUpPosition(EntityType.PLAYER, world, spawnPos);
               safeSpawnPos = optional.orElseGet(
                  () -> new Vec3((double)spawnPos.getX() + 0.5, (double)spawnPos.getY() + 1.0, (double)spawnPos.getZ() + 0.5)
               );
            } else if (block instanceof BedBlock && BedBlock.canSetSpawn(world)) {
               Optional<Vec3> optional = BedBlock.findStandUpPosition(
                  EntityType.PLAYER, world, spawnPos, (Direction)blockState.getValue(BedBlock.FACING), spawnAngle
               );
               safeSpawnPos = optional.orElseGet(
                  () -> new Vec3((double)spawnPos.getX() + 0.5, (double)spawnPos.getY() + 0.5625, (double)spawnPos.getZ() + 0.5)
               );
            } else {
               boolean bl = block.isPossibleToRespawnInThis(blockState);
               BlockState blockState2 = world.getBlockState(spawnPos.above());
               boolean bl2 = blockState2.getBlock().isPossibleToRespawnInThis(blockState2);
               if (bl && bl2) {
                  safeSpawnPos = new Vec3((double)spawnPos.getX() + 0.5, (double)spawnPos.getY() + 0.1, (double)spawnPos.getZ() + 0.5);
               } else {
                  safeSpawnPos = Vec3.atBottomCenterOf(spawnPos);
               }
            }

            return Optional.of(new MinecraftLocation(spawnDim, safeSpawnPos.x(), safeSpawnPos.y(), safeSpawnPos.z()));
         }
      }
   }
}
