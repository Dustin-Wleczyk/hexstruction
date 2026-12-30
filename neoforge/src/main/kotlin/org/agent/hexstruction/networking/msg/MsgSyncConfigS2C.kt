package org.agent.hexstruction.networking.msg

import org.agent.hexstruction.Hexstruction
import org.agent.hexstruction.config.HexstructionConfig
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class MsgSyncConfigS2C(val serverConfig: HexstructionConfig.ServerConfig) : HexstructionMessageS2C {
    override fun type() = TYPE
    fun encode(buf: FriendlyByteBuf) = serverConfig.encode(buf)
    companion object {
        @JvmField val TYPE = CustomPacketPayload.Type<MsgSyncConfigS2C>(Hexstruction.id("sync_config"))
        @JvmField val CODEC: StreamCodec<RegistryFriendlyByteBuf, MsgSyncConfigS2C> = object : StreamCodec<RegistryFriendlyByteBuf, MsgSyncConfigS2C> {
            override fun decode(buf: RegistryFriendlyByteBuf) = MsgSyncConfigS2C(HexstructionConfig.ServerConfig.decode(buf))
            override fun encode(buf: RegistryFriendlyByteBuf, value: MsgSyncConfigS2C) = value.encode(buf)
        }
        fun decode(buf: FriendlyByteBuf) = MsgSyncConfigS2C(HexstructionConfig.ServerConfig.decode(buf))
    }
}
