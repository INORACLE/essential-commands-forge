package com.fibermc.essentialcommands.commands.utility;

import com.fibermc.essentialcommands.teleportation.PlayerTeleporter;
import com.fibermc.essentialcommands.text.ECText;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.OptionalInt;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

public class TopCommand implements Command<CommandSourceStack> {
   public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      ServerPlayer player = source.getPlayerOrException();
      Level world = source.getLevel();
      BlockPos playerPos = player.blockPosition();
      int new_x = playerPos.getX();
      int new_z = playerPos.getZ();
      BlockPos targetXZ = new BlockPos(new_x, 0, new_z);
      ChunkAccess chunk = world.getChunk(targetXZ);
      OptionalInt new_y = getTop(chunk, new_x, new_z);
      if (new_y.isEmpty()) {
         return -1;
      } else {
         PlayerTeleporter.requestTeleport(
            player,
            new MinecraftLocation(world.dimension(), (double)new_x, (double)new_y.getAsInt(), (double)new_z, player.getYHeadRot(), player.getXRot()),
            ECText.access(player).getText("cmd.top.location_name")
         );
         return 0;
      }
   }

   public static OptionalInt getTop(ChunkAccess chunk, int x, int z) {
      int maxY = calculateMaxY(chunk);
      int bottomY = chunk.getMinBuildHeight();
      if (maxY <= bottomY) {
         return OptionalInt.empty();
      } else {
         MutableBlockPos mutablePos = new MutableBlockPos(x, maxY, z);
         boolean isAir1 = chunk.getBlockState(mutablePos).isAir();
         boolean isAir2 = chunk.getBlockState(mutablePos.move(Direction.DOWN)).isAir();

         while (mutablePos.getY() > bottomY) {
            boolean isAir3 = chunk.getBlockState(mutablePos.move(Direction.DOWN)).isAir();
            if (!isAir3 && isAir2 && isAir1) {
               return OptionalInt.of(mutablePos.getY() + 1);
            }

            isAir1 = isAir2;
            isAir2 = isAir3;
         }

         return OptionalInt.empty();
      }
   }

   private static int calculateMaxY(ChunkAccess chunk) {
      int maxY = chunk.getMaxBuildHeight();
      LevelChunkSection[] sections = chunk.getSections();
      int maxSectionIndex = Math.min(sections.length - 1, maxY >> 4);

      for (int index = maxSectionIndex; index >= 0; index--) {
         if (!sections[index].hasOnlyAir()) {
            return Math.min(index << 19, maxY);
         }
      }

      return Integer.MAX_VALUE;
   }
}
