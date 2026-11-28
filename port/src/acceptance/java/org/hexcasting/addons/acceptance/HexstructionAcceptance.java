package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import org.agent.hexstruction.*;
import org.agent.hexstruction.misc.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.item.*;
import at.petrak.hexcasting.common.lib.HexItems;


import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("hexstruction_acceptance")
public final class HexstructionAcceptance {
 public HexstructionAcceptance(){
  NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) -> {
   var server = event.getServer();
   int tick = server.getTickCount();
   if (FMLPaths.GAMEDIR.get().getFileName().toString().contains("preview-lifetime")) {
    if (tick == 25 || tick == 28 || tick == 48) {
     try {
      previewLifetime(server.overworld(), FMLPaths.GAMEDIR.get(), tick);
     } catch (Throwable failure) {
      org.slf4j.LoggerFactory.getLogger("HexstructionAcceptance").error("HEXSTRUCTION PREVIEW FAIL", failure);
      server.halt(false);
     }
    }
   } else if (tick == 10) started(new ServerStartedEvent(server));
  });
 }
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("hexstruction",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static Vec3Iota pos(int x,int y,int z){return new Vec3Iota(new net.minecraft.world.phys.Vec3(x,y,z));}
 static void block(ServerLevel l,int x,int y,int z,Block b){check(l.getBlockState(new BlockPos(x,y,z)).is(b),"block at "+x+","+y+","+z+" actual "+l.getBlockState(new BlockPos(x,y,z)));}
 static void fund(ServerPlayer p){p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(HexItems.AMETHYST_DUST.get(),64));}
 static StructureIota transform(ServerPlayer p,StructureIota i,String id){return (StructureIota)top(cast(p,List.of(i),pattern(id),true));}
 static void codecs(StructureIota i,ServerLevel l){
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());var c=IotaType.TYPED_CODEC;var tag=c.encodeStart(ops,i).getOrThrow();var d=(StructureIota)c.parse(ops,tag).getOrThrow();check(d.getUuid().equals(i.getUuid())&&d.getReferenceExists()&&d.getSettings().getRotation()==i.getSettings().getRotation(),"typed NBT reference and settings");
  var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());try{var wire=IotaType.TYPED_STREAM_CODEC;wire.encode(buf,i);var w=(StructureIota)wire.decode(buf);check(w.getUuid().equals(i.getUuid())&&w.getReferenceExists()&&buf.readableBytes()==0,"wire reference roundtrip");}finally{buf.release();}
 }
 void capture(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  l.setBlockAndUpdate(new BlockPos(1,80,1),Blocks.GOLD_BLOCK.defaultBlockState());
  l.setBlockAndUpdate(new BlockPos(2,80,1),Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST));
  l.setBlockAndUpdate(new BlockPos(1,81,1),Blocks.CHEST.defaultBlockState());
  ((ChestBlockEntity)l.getBlockEntity(new BlockPos(1,81,1))).setItem(0,new ItemStack(Items.DIAMOND,7));
  l.setBlockAndUpdate(new BlockPos(2,81,1),Blocks.BEDROCK.defaultBlockState());
  l.setBlockAndUpdate(new BlockPos(3,80,1),Blocks.BUDDING_AMETHYST.defaultBlockState());
  var i=(StructureIota)top(cast(p,List.of(pos(1,80,1),pos(3,81,1)),pattern("save_structure"),true));
  for(var b:List.of(new BlockPos(1,80,1),new BlockPos(2,80,1),new BlockPos(1,81,1)))check(l.getBlockState(b).isAir(),"eligible source consumed "+b);
  block(l,2,81,1,Blocks.BEDROCK);block(l,3,80,1,Blocks.BUDDING_AMETHYST);
  var tag=StructureManager.GetStructure(l,i.getUuid());check(tag.getListOrEmpty("blocks").size()==3,"capture filters forbidden and air");
  numbers(top(cast(p,List.of(i),pattern("bounding_box"),true)),2,2,1);
  codecs(i,l);check(StructureManager.CheckStructureSaved(l.getServer().getLevel(net.minecraft.world.level.Level.NETHER),i.getUuid()),"global UUID lookup across dimensions");
  Files.writeString(dir.resolve("captured-template.snbt"),tag.toString());
  Files.writeString(dir.resolve("captured-uuid.txt"),i.getUuid().toString());
  Files.writeString(dir.resolve("captured-iota.snbt"),i.serialize().toString());
 }
 void restore(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var uuid=UUID.fromString(Files.readString(dir.resolve("captured-uuid.txt")));
  check(StructureManager.CheckStructureSaved(l,uuid),"UUID persisted across complete JVM restart");
  var i=StructureIota.Companion.deserialize(TagParser.parseCompoundFully(Files.readString(dir.resolve("captured-iota.snbt"))),l);
  check(i.getUuid().equals(uuid)&&i.getReferenceExists(),"persisted custom iota resolves saved structure");
  var original=StructureManager.GetStructure(l,uuid).copy();
  i=transform(p,i,"rotate_clockwise");i=transform(p,i,"mirror_front_back");codecs(i,l);
  numbers(top(cast(p,List.of(i),pattern("transformations"),true)),Mirror.FRONT_BACK.ordinal(),0,0,Rotation.CLOCKWISE_90.ordinal(),0);
  l.setBlockAndUpdate(new BlockPos(7,80,8),Blocks.IRON_BLOCK.defaultBlockState());
  cast(p,List.of(pos(7,80,7),i),pattern("load_structure"),false);check(StructureManager.CheckStructureSaved(l,uuid),"obstruction preserves UUID");
  l.setBlockAndUpdate(new BlockPos(7,80,8),Blocks.AIR.defaultBlockState());
  p.getInventory().clearContent();cast(p,List.of(pos(7,80,7),i),pattern("load_structure"),false);check(StructureManager.CheckStructureSaved(l,uuid),"unfunded placement preserves UUID");
  fund(p);cast(p,List.of(pos(7,80,7),i),pattern("load_structure"),true);
  block(l,7,80,9,Blocks.GOLD_BLOCK);block(l,7,80,8,Blocks.OAK_STAIRS);block(l,7,81,9,Blocks.CHEST);
  check(l.getBlockState(new BlockPos(7,80,8)).getValue(StairBlock.FACING)==Direction.NORTH,"mirror plus Y rotation block orientation");
  var chest=(ChestBlockEntity)l.getBlockEntity(new BlockPos(7,81,9));check(chest.getItem(0).is(Items.DIAMOND)&&chest.getItem(0).getCount()==7,"chest inventory survives capture restart and placement");
  check(!StructureManager.CheckStructureSaved(l,uuid)&&!i.getReferenceExists(),"placement consumes UUID and invalidates reference");cast(p,List.of(pos(7,80,7),i),pattern("load_structure"),false);
  var x=new StructureIota(StructureManager.SaveStructure(l,original.copy()),new ExtendedStructurePlaceSettings(),l);x=transform(p,x,"rotate_clockwise_x");fund(p);cast(p,List.of(pos(8,80,3),x),pattern("load_structure"),true);block(l,8,80,3,Blocks.GOLD_BLOCK);block(l,9,80,3,Blocks.OAK_STAIRS);block(l,8,80,4,Blocks.CHEST);
  var z=new StructureIota(StructureManager.SaveStructure(l,original.copy()),new ExtendedStructurePlaceSettings(),l);z=transform(p,z,"rotate_clockwise_z");z=transform(p,z,"mirror_vertical");fund(p);cast(p,List.of(pos(8,84,1),z),pattern("load_structure"),true);block(l,9,86,1,Blocks.GOLD_BLOCK);block(l,9,85,1,Blocks.OAK_STAIRS);block(l,8,86,1,Blocks.CHEST);
  var preview=new StructureIota(StructureManager.SaveStructure(l,original.copy()),new ExtendedStructurePlaceSettings(),l);fund(p);cast(p,List.of(pos(3,84,7),preview,new DoubleIota(2)),pattern("display_structure"),true);
  int count=0;for(var e:l.getAllEntities())if(e instanceof TimedBlockDisplay display){count++;check(display.lifeTime==2&&!display.isRemoved(),"native timed preview entity");display.tick();}check(count==3,"three native block previews");
  StructureManager.RemoveStructure(l,preview.getUuid());
 }
 private List<net.minecraft.world.entity.Display.BlockDisplay> previewDisplays(ServerLevel world) {
  var area = new net.minecraft.world.phys.AABB(5, 83, 5, 13, 90, 13);
  return world.getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, area);
 }

 private void previewLifetime(ServerLevel world, Path profile, int tick) throws Exception {
  var marker = profile.resolve("preview-captured.txt");
  if (Files.exists(marker)) {
   if (tick == 48) {
    check(previewDisplays(world).isEmpty(), "a separate JVM contains no permanent vanilla displays from saved-world previews");
    previewDone(world, profile, true);
   }
   return;
  }

  if (tick == 25) {
   var server = world.getServer();
   var player = new ServerPlayer(server, world, new com.mojang.authlib.GameProfile(
       UUID.fromString("13711840-fab4-4ced-8ff6-918b837a9bb2"), "StructureFixture"), ClientInformation.createDefault());
   player.connection = FakePlayerFactory.getMinecraft(world).connection;
   player.setPos(5, 81, 5);
   world.addNewPlayer(player);
   fund(player);
   world.setBlockAndUpdate(new BlockPos(1, 80, 1), Blocks.GOLD_BLOCK.defaultBlockState());
   world.setBlockAndUpdate(new BlockPos(2, 80, 1), Blocks.OAK_STAIRS.defaultBlockState()
       .setValue(StairBlock.FACING, Direction.EAST));
   var iota = (StructureIota) top(cast(player, List.of(pos(1, 80, 1), pos(2, 80, 1)), pattern("save_structure"), true));
   var rotated = transform(player, iota, "rotate_clockwise_z");
   cast(player, List.of(pos(6, 84, 6), rotated, new DoubleIota(12)), pattern("display_structure"), true);
   cast(player, List.of(pos(10, 84, 10), iota, new DoubleIota(1000)), pattern("display_structure"), true);
   var displays = previewDisplays(world);
   check(displays.size() == 4 && displays.stream().allMatch(display -> display instanceof TimedBlockDisplay
       && !display.shouldBeSaved()), "native preview emitted two visible pairs flagged transient");
  } else if (tick == 28) {
   var displays = previewDisplays(world);
   check(displays.size() == 4 && displays.stream().filter(display -> display.getX() < 9).count() == 2,
       "asymmetric transformed short preview is present before its deadline");
  } else {
   var displays = previewDisplays(world);
   check(displays.size() == 2 && displays.stream().allMatch(display -> display.getX() >= 9
       && !display.isRemoved()), "short previews expire through real server ticking while long previews remain alive");
   Files.writeString(marker, "long native previews exist at world save");
   previewDone(world, profile, false);
  }
 }

 private void previewDone(ServerLevel world, Path profile, boolean restart) throws Exception {
  Files.writeString(profile.resolve("acceptance-result.txt"), "PASS " + Files.readString(profile.resolve("expected-token.txt")));
  org.slf4j.LoggerFactory.getLogger("HexstructionAcceptance")
      .info(restart ? "HEXSTRUCTION PREVIEW RESTART PASS" : "HEXSTRUCTION PREVIEW CAPTURE PASS");
  world.getServer().halt(false);
 }

 void started(ServerStartedEvent event){var dir=FMLPaths.GAMEDIR.get();try{var l=event.getServer().overworld();var p=new ServerPlayer(event.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("13711840-fab4-4ced-8ff6-918b837a9bb2"),"StructureFixture"),ClientInformation.createDefault());p.connection=FakePlayerFactory.getMinecraft(l).connection;p.setPos(5,81,5);
  if(Files.exists(dir.resolve("captured-uuid.txt")))restore(p,l,dir);else capture(p,l,dir);
  Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("HexstructionAcceptance").info("HEXSTRUCTION ACCEPTANCE PASS");
 }catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HexstructionAcceptance").error("HEXSTRUCTION ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{event.getServer().halt(false);}}
}
