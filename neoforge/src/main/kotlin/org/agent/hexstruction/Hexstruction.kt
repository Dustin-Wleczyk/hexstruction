package org.agent.hexstruction

import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.agent.hexstruction.config.HexstructionConfig
import org.agent.hexstruction.networking.HexstructionNetworking
import org.agent.hexstruction.registry.HexstructionActions
import org.agent.hexstruction.registry.HexstructionIotaTypes

object Hexstruction {
    lateinit var modBus: net.neoforged.bus.api.IEventBus
    const val MODID = "hexstruction"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(MODID)

    @JvmStatic
    fun id(path: String) = Identifier.fromNamespaceAndPath(MODID, path)

    fun init() {
        HexstructionConfig.init()
        initRegistries(
            HexstructionActions,
            HexstructionIotaTypes
        )
        HexstructionNetworking.init()
    }
}
