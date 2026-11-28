package org.agent.hexstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
/** Native equivalent of the original Forge block-break permission/event check. */
public final class HexstructionPlatform {
 private HexstructionPlatform(){}
 public static boolean isBreakingAllowed(ServerLevel level,BlockPos pos,BlockState state,ServerPlayer player){return player==null||!NeoForge.EVENT_BUS.post(new BreakBlockEvent(level,pos,state,player)).isCanceled();}
}
