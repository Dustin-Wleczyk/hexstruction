package org.agent.hexstruction.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class HexstructionBlockTags {
    public static final TagKey<Block> STRUCTURE_SAVE_BANNED = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("hexstruction", "structure_save_banned"));
}
