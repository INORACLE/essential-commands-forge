package com.fibermc.essentialcommands.mixin;

import java.io.File;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes {@code DimensionDataStorage#getDataFile} so the EssentialsX converter can
 * read {@code uid.dat} entries.
 */
@Mixin(DimensionDataStorage.class)
public interface PersistentStateManagerInvoker {

    @Invoker("getDataFile")
    File invokeGetFile(String id);
}
