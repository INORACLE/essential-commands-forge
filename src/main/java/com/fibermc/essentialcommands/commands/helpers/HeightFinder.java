package com.fibermc.essentialcommands.commands.helpers;

import java.util.OptionalInt;
import net.minecraft.world.level.chunk.ChunkAccess;

@FunctionalInterface
public interface HeightFinder {
   OptionalInt getY(ChunkAccess var1, int var2, int var3);
}
