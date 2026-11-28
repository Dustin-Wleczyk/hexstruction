package org.agent.hexstruction.networking

import org.agent.hexstruction.Hexstruction
import org.agent.hexstruction.config.HexstructionConfig
import org.agent.hexstruction.networking.msg.MsgSyncConfigS2C
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

object HexstructionNetworking {
    fun init() { Hexstruction.modBus.addListener(::register) }
    private fun register(event: RegisterPayloadHandlersEvent) {
        event.registrar("1").playToClient(MsgSyncConfigS2C.TYPE, MsgSyncConfigS2C.CODEC) { msg, ctx ->
            ctx.enqueueWork { HexstructionConfig.onSyncConfig(msg.serverConfig) }
        }
    }
}
