package draconic_dominion;

import java.util.HashSet;
import java.util.SplittableRandom;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

final class WildDragons {
 static final class Marker {static final MapCodec<Boolean> CODEC=Codec.BOOL.fieldOf("spawned");}
 static final DeferredRegister<AttachmentType<?>> DATA=DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,"draconic_dominion");
 private static final Supplier<AttachmentType<Boolean>> SETTLED=DATA.register("wild_spawn",
   ()->AttachmentType.builder(()->false).serialize(Marker.CODEC).build());

 private static final Supplier<AttachmentType<Boolean>> JUNGLE=DATA.register("jungle_spawn",
   ()->AttachmentType.builder(()->false).serialize(Marker.CODEC).build());
 private static final org.slf4j.Logger LOG=org.slf4j.LoggerFactory.getLogger("draconic_dominion.spawning");
 static void tick(LevelTickEvent.Post event){
  if(!(event.getLevel() instanceof ServerLevel level)||(level.dimension()!=Level.OVERWORLD&&level.dimension()!=Level.NETHER&&level.dimension()!=Level.END))return;
  Factions.players(level);
  int now=level.getServer().getTickCount();
  if(now%60!=0||level.players().isEmpty()||!level.getGameRules().get(GameRules.SPAWN_MOBS))return;
  var seen=new java.util.HashSet<WildSite>();
  var regions=Regions.get(level);
  for(var player:level.players()){
   if(player.isSpectator()||!player.isAlive())continue;
   for(int size:level.dimension()!=Level.OVERWORLD?new int[]{384}:new int[]{1024,128,256,384}){
    int rx=Math.floorDiv(player.blockPosition().getX(),size),rz=Math.floorDiv(player.blockPosition().getZ(),size);
    int range=size==128?2:1;
    for(int a=rx-range;a<=rx+range;a++)for(int b=rz-range;b<=rz+range;b++){
     if(regions.taken(size,a*(size/16),b*(size/16)))continue;
     var site=WildSite.pick(level.getSeed(),a,b,size);
     if(!site.near(player.getX(),player.getZ())||!seen.add(site))continue;
     String result=spawn(level,site);
     if(result.startsWith("spawned")){
      LOG.info("Wild site chunk [{},{}] {} {}",site.cx(),site.cz(),site.tier(),result);
      return;
     }
    }
   }
  }
 }
 static boolean room(ServerLevel l,Stormveil.Dragon incoming,Tier tier,boolean jungle){
  var center=incoming.position();
  int total=0,regular=0;
  for(var other:l.getEntitiesOfClass(Stormveil.Dragon.class,incoming.getBoundingBox().inflate(128),d->!d.tame()&&d.isAlive())){
   double r=other.position().subtract(center).horizontalDistance();
   if(r>=128)continue;
   if(tier==Tier.ANCIENT||other.getScale()>=2||r<(jungle||other.venom()?20:40))return false;
   if(++total>=4)return false;
   if(!other.venom()&&++regular>=2&&!jungle)return false;
  }
  return true;
 }
 static boolean extensive(ServerLevel l,BlockPos p,Habitat h){
  int count=0;
  for(int n=0;n<8;n++){
   var q=p.offset((int)Math.round(40*Math.cos(n*Math.PI/4)),0,(int)Math.round(40*Math.sin(n*Math.PI/4)));
   if(!l.hasChunkAt(q))continue;
   if(h.rank(l.getBiome(q).unwrapKey().orElse(null))>0)count++;
  }
  return count>=6;
 }
 private static String spawn(ServerLevel level,WildSite site){
  boolean nether=level.dimension()==Level.NETHER;
  boolean end=level.dimension()==Level.END;
  if((nether||end)?site.grid()!=384:level.dimension()!=Level.OVERWORLD)return "wrong dimension";
  int cx=site.cx(),cz=site.cz();
  var chunk=level.getChunkSource().getChunkNow(cx,cz);
  if(chunk==null||!level.canSpawnEntitiesInChunk(chunk.getPos()))return "inactive";
  var regions=Regions.get(level);
  boolean jungle=site.grid()==128;
  int shared=jungle?128:256;
  if(regions.taken(shared,cx,cz)||regions.taken(site.grid(),cx,cz))return "already spawned";
  IAttachmentHolder saved=(IAttachmentHolder)chunk;
  var marker=jungle?JUNGLE:SETTLED;
  if(Boolean.TRUE.equals(saved.getExistingDataOrNull(marker.get()))){
   regions.record(shared,cx,cz);
   return "already spawned";
  }
  // A rare anchor can be in another chunk than this region's pre-upgrade marker.
  if(site.grid()==384||site.grid()==1024){
   var legacy=WildSite.pick(level.getSeed(),cx>>4,cz>>4,256);
   var old=level.getChunkSource().getChunkNow(legacy.cx(),legacy.cz());
   if(old!=null&&Boolean.TRUE.equals(((IAttachmentHolder)old).getExistingDataOrNull(SETTLED.get()))){
    regions.record(256,cx,cz);return "already spawned";
   }
  }
  var dice=new SplittableRandom(level.getSeed()^WildSite.key(cx,cz)^0x67834CB1L);
  var candidates=new java.util.ArrayList<Habitat>();
  var models=new java.util.EnumMap<Habitat,Stormveil.Dragon>(Habitat.class);
  boolean graveSite=site.grid()==1024&&Grave.site(level,cx,cz);
  boolean rareFree=!regions.taken(384,cx,cz);
  for(int n=0;n<(jungle?32:site.grid()==256?36:16);n++){
   int index=(site.first()+n*5)&15;
   int x=cx*16+3+3*(index%4),z=cz*16+3+3*(index/4);
   int surface=nether?Inferno.cavern(level,x,z,site.tier()):chunk.getHeight(Heightmap.Types.MOTION_BLOCKING,x,z)+1;
   if(surface==Integer.MIN_VALUE)continue;
   int y=n<16?surface:chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z)+1;
   if(n>=16&&n<32&&y==surface)continue;
   if(n>=32){
    // Look below the heightmap for a dry dripstone cavern with headroom.
    y=cave(level,x,surface-5,z,site.tier());
    if(y==Integer.MIN_VALUE)continue;
   }
   var pos=new BlockPos(x,y,z);
   if(!level.isInWorldBounds(pos.below())||!level.isPositionEntityTicking(pos)||!level.getWorldBorder().isWithinBounds(pos))continue;
   if(level.players().stream().anyMatch(p->!p.isSpectator()&&WildSite.tooClose(p.getX(),p.getZ(),x+.5,z+.5)))continue;
   var biome=level.getBiome(pos);
   var key=biome.unwrapKey().orElse(null);
   if(key==null||Habitat.sanctuary(level,pos))continue;
   candidates.clear();
   boolean nativeGrid=false;
   for(Habitat h:Habitat.values()){
    if((site.grid()==1024)!=(h.spacing==1024)||h==Habitat.GRAVE&&!graveSite)continue;
    if(nether!=(h==Habitat.DOOM)||end!=(h==Habitat.WYRM))continue;
    if(jungle!=(h==Habitat.VENOM)||h.rank(key)==0||h.spacing==384&&!rareFree)continue;
    if(h==Habitat.DREAD&&site.grid()!=384)continue;
    if(n>=32&&h!=Habitat.STONE)continue;
    if(!h.environment(level,pos,biome.value())||!h.type().canSpawn(level))continue;
    if(end&&!Rift.habitat(level,pos,site.tier()))continue;
    Tier actual=h==Habitat.GRAVE?Tier.ANCIENT:site.tier().capped(Stormveil.smallSpecies(h.type()));
    if(actual==Tier.ANCIENT&&!extensive(level,pos,h))continue;
    var d=models.computeIfAbsent(h,k->{
     var m=k.type().create(level,EntitySpawnReason.NATURAL);
     if(m!=null)m.setTier(actual);
     return m;
    });
    if(d==null)continue;
    if(h==Habitat.TIDE){
     var pool=Sea.pool(d,x,z);
     if(pool==null||h.rank(level.getBiome(BlockPos.containing(pool)).unwrapKey().orElse(null))==0)continue;
     d.snapTo(pool.x,pool.y,pool.z,site.yaw(),0);
    }else if(h==Habitat.BOG&&Mire.depth(level,pos.below())>0){
     d.snapTo(x+.5,pos.getY()-.6,z+.5,site.yaw(),0);
    }else d.snapTo(pos,site.yaw(),0);
    var box=d.getBoundingBox();
    if(!level.getWorldBorder().isWithinBounds(box)||!level.isInWorldBounds(BlockPos.containing(x,box.maxY,z))
       ||h!=Habitat.TIDE&&h!=Habitat.BOG&&level.containsAnyLiquid(box)||!level.noCollision(d,box))continue;
    if(!room(level,d,actual,jungle))continue;
    candidates.add(h);
    if(h.spacing==site.grid())nativeGrid=true;
   }
   // Only open a lottery on a matching grid. In overlaps, draw from all eligible species.
   if(!nativeGrid)continue;
   while(!candidates.isEmpty()){
    var selected=Habitat.choose(candidates,key,dice);
    candidates.remove(selected);
    var dragon=models.get(selected);
    if(!EventHooks.checkSpawnPosition(dragon,level,EntitySpawnReason.NATURAL))continue;
    EventHooks.finalizeMobSpawn(dragon,level,level.getCurrentDifficultyAt(pos),EntitySpawnReason.NATURAL,null);
    dragon.setPersistenceRequired();
    if(!level.addFreshEntity(dragon))return "entity join rejected";
    saved.setData(marker.get(),true);chunk.markUnsaved();
    regions.record(selected.spacing,cx,cz);
    return "spawned "+selected+" tier="+dragon.sizeTier()+" at "+dragon.blockPosition()+" biome="+key.identifier()+" grid="+selected.spacing;
   }
  }
  return "no eligible habitat or capacity";
 }
 private static int cave(ServerLevel l,int x,int start,int z,Tier tier){
  int high=(int)Math.ceil(3.55*tier.scale),free=0;
  for(int y=start;y>l.getMinY()+1;y--){
   var p=new BlockPos(x,y,z);
   var state=l.getBlockState(p);
   if(state.isAir()){free++;continue;}
   if(free>=high&&Habitat.rock(state)&&l.getBiome(p.above()).is(net.minecraft.world.level.biome.Biomes.DRIPSTONE_CAVES))return y+1;
   free=0;
  }
  return Integer.MIN_VALUE;
 }
}

record WildSite(int cx,int cz,int grid,Tier tier,int first,float yaw){
 static long key(int rx,int rz){return ((long)rx<<32)|(rz&0xffffffffL);}
 static WildSite pick(long seed,int rx,int rz,int grid){
  long mix=seed^key(rx,rz);
  if(grid==128){
   var r=new SplittableRandom(mix^0x5B0E7B32DADC78F1L);
   return new WildSite(rx*8+r.nextInt(8),rz*8+r.nextInt(8),grid,r.nextInt(10)<3?Tier.BABY:Tier.SMALL,r.nextInt(16),(float)r.nextDouble(360));
  }
  int cx,cz;
  SplittableRandom rng;
  if(grid==1024){
   rng=new SplittableRandom(mix^0x693c695aeff528a1L);
   cx=rx*64+rng.nextInt(64);cz=rz*64+rng.nextInt(64);
  }else if(grid==256){
   int q=new SplittableRandom(mix^0x76F308CC2DA40E19L).nextInt(4);
   int a=rx*2+(q&1),b=rz*2+(q>>1);
   rng=new SplittableRandom(seed^key(a,b)^0x19AB37DC12A58543L);
   cx=a*8+1+rng.nextInt(6);cz=b*8+1+rng.nextInt(6);
  }else{
   rng=new SplittableRandom(mix^0x573241FAB3D2125BL);
   cx=rx*24+rng.nextInt(24);cz=rz*24+rng.nextInt(24);
  }
  int roll=rng.nextInt(100);
  Tier tier=roll<10?Tier.BABY:roll<35?Tier.SMALL:roll<85?Tier.LARGE:roll<97?Tier.HUGE:Tier.ANCIENT;
  if(grid==256)rng.nextInt(3); // preserve the legacy surface offset
  return new WildSite(cx,cz,grid,tier,rng.nextInt(16),(float)rng.nextDouble(360));
 }
 boolean near(double x,double z){
  double dx=x-(cx*16+8),dz=z-(cz*16+8);
  return dx*dx+dz*dz<=256*256;
 }
 static boolean tooClose(double px,double pz,double x,double z){
  double dx=px-x,dz=pz-z;
  return dx*dx+dz*dz<32*32;
 }
}
