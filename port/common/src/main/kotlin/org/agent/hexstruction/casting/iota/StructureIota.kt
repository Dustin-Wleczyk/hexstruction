package org.agent.hexstruction

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import at.petrak.hexcasting.api.utils.darkGreen
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.*
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.RegistryOps
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import org.agent.hexstruction.misc.ExtendedStructurePlaceSettings
import java.util.UUID

class StructureIota @JvmOverloads constructor(val uuid:UUID,val settings:ExtendedStructurePlaceSettings,var world:Level?,private var knownReference:Boolean=false):Iota({ TYPE }) {
    val referenceExists:Boolean get() = world?.takeIf { it.server!=null }?.let { StructureAccess.storage.isSaved(it,uuid) } ?: knownReference
    override fun isTruthy(env:CastingEnvironment?):Boolean = env?.let { StructureAccess.storage.isSaved(it.world,uuid) } ?: referenceExists
    override fun toleratesOther(that:Iota)=that is StructureIota && uuid==that.uuid
    override fun hashCode()=uuid.hashCode()
    override fun display():Component = if(referenceExists) {
        "hexstruction.iota.structure.identifier".asTranslatedComponent(uuid.toString().substring(0,8)).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(net.minecraft.network.chat.FontDescription.Resource(net.minecraft.resources.Identifier.parse("minecraft:illageralt")))).append(
            "hexstruction.iota.structure.display".asTranslatedComponent(settings.mirror.toString(),settings.verticalMirror.toString(),settings.rotationX.toString(),settings.rotation.toString(),settings.rotationZ.toString()).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(net.minecraft.network.chat.FontDescription.DEFAULT)).darkGreen)
    } else "hexstruction.iota.structure.empty".asTranslatedComponent.darkGreen
    fun serialize():CompoundTag=TYPE.codec().codec().encodeStart(NbtOps.INSTANCE,this).orThrow as CompoundTag
    companion object {
        private val mirrorCodec=Codec.STRING.xmap(Mirror::valueOf,Mirror::name)
        private val rotationCodec=Codec.STRING.xmap(Rotation::valueOf,Rotation::name)
        val SETTINGS:Codec<ExtendedStructurePlaceSettings> = RecordCodecBuilder.create { i ->
            i.group(mirrorCodec.fieldOf("mirror").forGetter(ExtendedStructurePlaceSettings::getMirror),
                rotationCodec.fieldOf("rotation").forGetter(ExtendedStructurePlaceSettings::getRotation),
                Codec.BOOL.fieldOf("vertical_mirror").forGetter(ExtendedStructurePlaceSettings::getVerticalMirror),
                rotationCodec.fieldOf("rotationX").forGetter(ExtendedStructurePlaceSettings::getRotationX),
                rotationCodec.fieldOf("rotationZ").forGetter(ExtendedStructurePlaceSettings::getRotationZ)
            ).apply(i) { m,r,v,x,z -> ExtendedStructurePlaceSettings().also { it.mirror=m;it.rotation=r;it.verticalMirror=v;it.rotationX=x;it.rotationZ=z } }
        }
        @JvmField val TYPE:IotaType<StructureIota> = object:IotaType<StructureIota>() {
            private val data:MapCodec<StructureIota> = RecordCodecBuilder.mapCodec { i ->
                i.group(UUIDUtil.CODEC.fieldOf("uuid").forGetter(StructureIota::uuid),Codec.BOOL.fieldOf("referenceExists").forGetter(StructureIota::referenceExists),SETTINGS.fieldOf("settings").forGetter(StructureIota::settings)).apply(i) { u,e,s -> StructureIota(u,s,null,e) }
            }
            override fun codec()=data
            override fun streamCodec():StreamCodec<RegistryFriendlyByteBuf,StructureIota> = ByteBufCodecs.fromCodecWithRegistries(data.codec())
            override fun validate(iota:StructureIota,world:ServerLevel):Boolean { iota.world=world;iota.knownReference=StructureAccess.storage.isSaved(world,iota.uuid);return true }
            override fun color()=0x118840
        }
        fun deserialize(tag:Tag,world:ServerLevel):StructureIota=TYPE.codec().codec().parse(RegistryOps.create(NbtOps.INSTANCE,world.registryAccess()),tag).orThrow.also { it.world=world }
        fun display(tag:Tag):Component=TYPE.codec().codec().parse(NbtOps.INSTANCE,tag).orThrow.display()
    }
}
