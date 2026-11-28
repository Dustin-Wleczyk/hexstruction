package org.agent.hexstruction;

import com.mojang.serialization.Codec;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.*;

/** Original overworld-wide UUID store; native SavedData codecs retain the map's string UUID keys. */
public final class StructureManager extends SavedData {
 public Map<UUID,CompoundTag> structureRegistry=new HashMap<>();
 public static final Codec<StructureManager> CODEC=Codec.unboundedMap(Codec.STRING,CompoundTag.CODEC).xmap(entries->{var store=new StructureManager();entries.forEach((key,value)->store.structureRegistry.put(UUID.fromString(key),value));return store;},store->{Map<String,CompoundTag> entries=new HashMap<>();store.structureRegistry.forEach((key,value)->entries.put(key.toString(),value));return entries;});
 public static final SavedDataType<StructureManager> TYPE =
         new SavedDataType<>(Hexstruction.id("structures"), StructureManager::loadLegacy, level -> CODEC);

 private static StructureManager loadLegacy(ServerLevel level) {
  var server = level.getServer();
  var path = server.getWorldPath(LevelResource.ROOT).resolve("data/hexstruction.dat");
  if (Files.notExists(path)) return new StructureManager();
  try {
   var wrapper = NbtIo.readCompressed(path, NbtAccounter.create(256L * 1024 * 1024));
   var data = wrapper.getCompound("data")
           .orElseThrow(() -> new IllegalArgumentException("Missing original Hexstruction data compound"));
   var store = CODEC.parse(NbtOps.INSTANCE, data).getOrThrow();
   int version = SharedConstants.getCurrentVersion().dataVersion().version();
   store.structureRegistry.replaceAll((id, template) -> {
    // The original Forge/Fabric store used Minecraft 1.20.1.
    int originalVersion = template.getIntOr("DataVersion", wrapper.getIntOr("DataVersion", 3465));
    var updated = DataFixTypes.STRUCTURE.updateToCurrentVersion(server.getFixerUpper(), template, originalVersion);
    updated.putInt("DataVersion", Math.max(version, originalVersion));
    return updated;
   });
   // Even an empty imported registry must replace the legacy fallback on the next load.
   store.setDirty();
   return store;
  } catch (IOException error) {
   throw new UncheckedIOException("Could not import the original Hexstruction data at " + path, error);
  }
 }
 private static StructureManager GetServerManager(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(TYPE);}
 public static UUID SaveStructure(Level world,CompoundTag nbt){var store=GetServerManager(Objects.requireNonNull(world.getServer()));var uuid=UUID.randomUUID();store.structureRegistry.put(uuid,nbt);store.setDirty();return uuid;}
 public static UUID SaveStructure(Level world,StructureTemplate structure){return SaveStructure(world,structure.save(new CompoundTag()));}
 public static CompoundTag GetStructure(Level world,UUID uuid){return GetServerManager(Objects.requireNonNull(world.getServer())).structureRegistry.get(uuid);}
 public static void RemoveStructure(Level world,UUID uuid){var store=GetServerManager(Objects.requireNonNull(world.getServer()));store.structureRegistry.remove(uuid);store.setDirty();}
 public static Boolean CheckStructureSaved(Level world,UUID uuid){return GetServerManager(Objects.requireNonNull(world.getServer())).structureRegistry.containsKey(uuid);}
 public static UUID[] GetAllStructure(Level world){return GetServerManager(Objects.requireNonNull(world.getServer())).structureRegistry.keySet().toArray(UUID[]::new);}
}
