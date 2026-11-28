@file:JvmName("HexstructionAbstractions")

package org.agent.hexstruction

import org.agent.hexstruction.registry.HexstructionRegistrar

fun initRegistries(vararg registries: HexstructionRegistrar<*>) {
    for (registry in registries) {
        initRegistry(registry)
    }
}

fun <T : Any> initRegistry(registrar: HexstructionRegistrar<T>) {
    val deferred=net.neoforged.neoforge.registries.DeferredRegister.create(registrar.registryKey,Hexstruction.MODID)
    registrar.init { id,value -> deferred.register(id.path) { -> value } }
    deferred.register(Hexstruction.modBus)
}
