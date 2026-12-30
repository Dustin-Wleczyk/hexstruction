package org.agent.hexstruction;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public final class NeoForgeStructureStorage implements StructureStorage {
    @Override
    public CompoundTag get(Level world, UUID reference) {
        return StructureManager.GetStructure(world, reference);
    }

    @Override
    public boolean isSaved(Level world, UUID reference) {
        return StructureManager.CheckStructureSaved(world, reference);
    }
}
