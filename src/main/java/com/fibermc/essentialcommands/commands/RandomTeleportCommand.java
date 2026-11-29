package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.ECPerms;
import com.fibermc.essentialcommands.EssentialCommands;
import com.fibermc.essentialcommands.ManagerLocator;
import com.fibermc.essentialcommands.commands.helpers.HeightFinder;
import com.fibermc.essentialcommands.commands.helpers.HeightFindingStrategy;
import com.fibermc.essentialcommands.playerdata.PlayerData;
import com.fibermc.essentialcommands.teleportation.PlayerTeleporter;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.text.TextFormatType;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.google.common.base.Stopwatch;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jpcode.eccore.util.TextUtil;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.Iterator;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import net.minecraft.commands.CommandRuntimeException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class RandomTeleportCommand implements Command<CommandSourceStack> {
   private final UncaughtExceptionHandler exceptionHandler = (thread, throwable) -> EssentialCommands.LOGGER
         .error("Exception in RTP calculator thread", throwable);
   private final Executor threadExecutor = Executors.newCachedThreadPool(runnable -> {
      Thread thread = new Thread(runnable, "RTP Location Calculator Thread");
      thread.setUncaughtExceptionHandler(this.exceptionHandler);
      return thread;
   });

   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      ServerLevel world = ((CommandSourceStack)context.getSource()).getLevel();
      ECText ecText = ECText.access(player);
      if (!EssentialCommands.CONFIG.RTP_ENABLED_WORLDS.contains(world.dimension())) {
         Component currentWorldAsText = Component.nullToEmpty(world.dimension().location().toString());
         throw new CommandRuntimeException(
            TextUtil.concat(
               new Component[]{
                  ecText.getText("cmd.rtp.error.pre", TextFormatType.Error),
                  ecText.getText("cmd.rtp.error.world_not_enabled", TextFormatType.Error, currentWorldAsText)
               }
            )
         );
      } else {
         if (EssentialCommands.CONFIG.RTP_COOLDOWN > 0
            && !ECPerms.check((SharedSuggestionProvider)context.getSource(), "essentialcommands.bypass.randomteleport_cooldown")) {
            int curServerTickTime = ((CommandSourceStack)context.getSource()).getServer().getTickCount();
            PlayerData playerData = PlayerData.access(player);
            int rtpCooldownEndTime = playerData.getTimeUsedRtp() + EssentialCommands.CONFIG.RTP_COOLDOWN * 20;
            int rtpCooldownRemaining = rtpCooldownEndTime - curServerTickTime;
            if (rtpCooldownRemaining > 0) {
               throw new CommandRuntimeException(
                  ecText.getText("cmd.rtp.error.cooldown", TextFormatType.Error, ecText.accent(String.format("%.1f", (double)rtpCooldownRemaining / 20.0)))
               );
            }

            playerData.setTimeUsedRtp(curServerTickTime);
         }

         this.threadExecutor.execute(() -> {
            EssentialCommands.LOGGER.info(String.format("Starting RTP location search for %s", player.getGameProfile().getName()));
            Stopwatch timer = Stopwatch.createStarted();
            exec(player, world);
            Stopwatch totalTime = timer.stop();
            EssentialCommands.LOGGER.info(String.format("Total RTP Time: %s", totalTime));
         });
         return 1;
      }
   }

   private static void exec(ServerPlayer player, ServerLevel world) {
      Optional<Vec3i> centerOpt = getRtpCenter(player);
      if (!centerOpt.isEmpty()) {
         Vec3i center = centerOpt.get();
         RandomTeleportCommand.ExecutionContext executionContext = new RandomTeleportCommand.ExecutionContext(world);
         HeightFindingStrategy heightFinder = HeightFindingStrategy.forWorld(world.dimension());
         int timesRun = 0;

         Optional<BlockPos> pos;
         do {
            timesRun++;
            pos = findRtpPosition(world, center, heightFinder, executionContext);
         } while (pos.isEmpty() && timesRun <= EssentialCommands.CONFIG.RTP_MAX_ATTEMPTS);

         if (!pos.isEmpty()) {
            PlayerTeleporter.requestTeleport(
               player, new MinecraftLocation(world.dimension(), (Vec3i)pos.get(), 0.0F, 0.0F), ECText.access(player).getText("cmd.rtp.location_name")
            );
         }
      }
   }

   private static Optional<Vec3i> getRtpCenter(ServerPlayer player) {
      Optional<MinecraftLocation> worldSpawn = ManagerLocator.getInstance().getWorldDataManager().getSpawn();
      if (worldSpawn.isEmpty()) {
         ECText ecText = ECText.access(player);
         PlayerData.access(player)
            .sendCommandError(
               TextUtil.concat(
                  new Component[]{
                     ecText.getText("cmd.rtp.error.pre", TextFormatType.Error), ecText.getText("cmd.rtp.error.no_spawn_set", TextFormatType.Error)
                  }
               )
            );
         return Optional.empty();
      } else {
         return Optional.of(worldSpawn.get().intPos());
      }
   }

   private static Optional<BlockPos> findRtpPosition(ServerLevel world, Vec3i center, HeightFinder heightFinder, RandomTeleportCommand.ExecutionContext ctx) {
      BlockPos targetXZ = getRandomXZ(center);
      ChunkAccess chunk = world.getChunk(targetXZ);

      for (MutableBlockPos candidateBlock : getChunkCandidateBlocks(chunk.getPos())) {
         int x = candidateBlock.getX();
         int z = candidateBlock.getZ();
         OptionalInt yOpt = heightFinder.getY(chunk, x, z);
         if (!yOpt.isEmpty()) {
            int y = yOpt.getAsInt();
            if (isSafePosition(chunk, new BlockPos(x, y - 2, z), ctx)) {
               return Optional.of(new BlockPos(x, y, z));
            }
         }
      }

      return Optional.empty();
   }

   private static BlockPos getRandomXZ(Vec3i center) {
      Random rand = new Random();
      int r_max = EssentialCommands.CONFIG.RTP_RADIUS;
      int r_min = EssentialCommands.CONFIG.RTP_MIN_RADIUS;
      int r = r_max == r_min ? r_max : rand.nextInt(r_min, r_max);
      double angle = rand.nextDouble() * 2.0 * Math.PI;
      double delta_x = (double)r * Math.cos(angle);
      double delta_z = (double)r * Math.sin(angle);
      int new_x = center.getX() + (int)delta_x;
      int new_z = center.getZ() + (int)delta_z;
      return new BlockPos(new_x, 0, new_z);
   }

   private static boolean isSafePosition(ChunkAccess chunk, BlockPos pos, RandomTeleportCommand.ExecutionContext ctx) {
      if (pos.getY() <= chunk.getMinBuildHeight()) {
         return false;
      } else {
         BlockState blockState = chunk.getBlockState(pos);
         return pos.getY() < ctx.topY && blockState.getFluidState().isEmpty() && blockState.getBlock() != Blocks.FIRE;
      }
   }

   public static Iterable<MutableBlockPos> getChunkCandidateBlocks(ChunkPos chunkPos) {
      return () -> new Iterator<MutableBlockPos>() {
            private int _idx = -1;
            private final MutableBlockPos _pos = new MutableBlockPos();

            @Override
            public boolean hasNext() {
               return this._idx < 4;
            }

            public MutableBlockPos next() {
               this._idx++;

               return switch (this._idx) {
                  case 0 -> this._pos.set(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ());
                  case 1 -> this._pos.set(chunkPos.getMinBlockX(), 0, chunkPos.getMaxBlockZ());
                  case 2 -> this._pos.set(chunkPos.getMaxBlockX(), 0, chunkPos.getMinBlockZ());
                  case 3 -> this._pos.set(chunkPos.getMaxBlockX(), 0, chunkPos.getMaxBlockZ());
                  case 4 -> this._pos.set(chunkPos.getMiddleBlockX(), 0, chunkPos.getMiddleBlockZ());
                  default -> throw new IllegalStateException("Unexpected value: " + this._idx);
               };
            }
         };
   }

   static final class ExecutionContext {
      public final int topY;
      public final int bottomY;

      public ExecutionContext(ServerLevel world) {
         this.topY = world.getMaxBuildHeight();
         this.bottomY = world.getMinBuildHeight();
      }
   }
}
