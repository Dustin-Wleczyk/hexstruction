package org.agent.hexstruction

import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

@Mod(Hexstruction.MODID)
class HexstructionNeoForge(bus: IEventBus, container: ModContainer) {
    init {
        Hexstruction.modBus = bus
        Hexstruction.init()
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener { e:net.neoforged.neoforge.event.RegisterCommandsEvent -> org.agent.hexstruction.registry.HexstructionCommands.register(e.dispatcher) }
        if (FMLEnvironment.getDist().isClient) {
            bus.addListener { event: FMLClientSetupEvent -> event.enqueueWork { HexstructionClient.init() } }
            container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent -> HexstructionClient.getConfigScreen(parent) })
        }
    }
}
