package com.fibermc.essentialcommands.commands.helpers;

import com.fibermc.essentialcommands.commands.utility.TopCommand;
import java.util.OptionalInt;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public enum HeightFindingStrategy implements HeightFinder {
   SKY_TO_SURFACE__FIRST_SOLID(TopCommand::getTop),
   BOTTOM_TO_SKY__FIRST_SAFE_AIR(HeightFindingStrategy::findYBottomUp);

   private final HeightFinder heightFinder;

   private HeightFindingStrategy(HeightFinder heightFinder) {
      this.heightFinder = heightFinder;
   }

   public static HeightFindingStrategy forWorld(ResourceKey<Level> worldRegistryKey) {
      if (worldRegistryKey == Level.OVERWORLD || worldRegistryKey == Level.END) {
         return SKY_TO_SURFACE__FIRST_SOLID;
      } else {
         return worldRegistryKey == Level.NETHER ? BOTTOM_TO_SKY__FIRST_SAFE_AIR : SKY_TO_SURFACE__FIRST_SOLID;
      }
   }

   @Override
   public OptionalInt getY(ChunkAccess chunk, int x, int z) {
      return this.heightFinder.getY(chunk, x, z);
   }

   private static OptionalInt findYBottomUp(ChunkAccess chunk, int x, int z) {
      int topY = getChunkHighestNonEmptySectionYOffsetOrTopY(chunk);
      int bottomY = chunk.getMinBuildHeight();
      if (topY <= bottomY) {
         return OptionalInt.empty();
      } else {
         MutableBlockPos mutablePos = new MutableBlockPos(x, bottomY, z);
         BlockState bsFeet1 = chunk.getBlockState(mutablePos);
         BlockState bsBody2 = chunk.getBlockState(mutablePos.move(Direction.UP));

         while (mutablePos.getY() < topY) {
            BlockState bsHead3 = chunk.getBlockState(mutablePos.move(Direction.UP));
            if (bsFeet1.isSolid() && bsBody2.isAir() && bsHead3.isAir()) {
               return OptionalInt.of(mutablePos.getY() - 1);
            }

            bsFeet1 = bsBody2;
            bsBody2 = bsHead3;
         }

         return OptionalInt.empty();
      }
   }

   public static int getChunkHighestNonEmptySectionYOffsetOrTopY(ChunkAccess chunk) {
      int i = chunk.getHighestFilledSectionIndex();
      return i == chunk.getMaxBuildHeight() ? chunk.getMinBuildHeight() : SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
   }
}
