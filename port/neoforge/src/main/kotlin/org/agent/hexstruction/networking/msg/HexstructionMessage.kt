package org.agent.hexstruction.networking.msg

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.PacketDistributor

sealed interface HexstructionMessage : CustomPacketPayload
sealed interface HexstructionMessageC2S : HexstructionMessage {
    fun sendToServer() = net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(this)
}
sealed interface HexstructionMessageS2C : HexstructionMessage {
    fun sendToPlayer(player: ServerPlayer) = PacketDistributor.sendToPlayer(player, this)
    fun sendToPlayers(players: Iterable<ServerPlayer>) { players.forEach(::sendToPlayer) }
}
