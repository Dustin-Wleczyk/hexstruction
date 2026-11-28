package org.agent.hexstruction

import java.util.ServiceLoader
import java.util.UUID
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level

/** Read access used by codecs and casts. The loader owns world save registration. */
interface StructureStorage {
    fun get(world: Level, reference: UUID): CompoundTag?
    fun isSaved(world: Level, reference: UUID): Boolean
}

internal object StructureAccess {
    val storage: StructureStorage by lazy {
        ServiceLoader.load(StructureStorage::class.java, StructureStorage::class.java.classLoader)
            .findFirst().orElseThrow { IllegalStateException("No Hexstruction structure storage provider") }
    }
}
