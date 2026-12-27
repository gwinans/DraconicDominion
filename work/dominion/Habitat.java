package draconic_dominion;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.biome.Biomes.*;
import static net.minecraft.world.level.levelgen.Heightmap.Types.*;
import draconic_dominion.Stormveil.Dragon;

enum Habitat {
 STORM(384,Set.of(PLAINS,SUNFLOWER_PLAINS,WINDSWEPT_HILLS),Set.of(MEADOW,SAVANNA,WINDSWEPT_FOREST)),
 BRIAR(256,Set.of(FOREST,BIRCH_FOREST,DARK_FOREST),Set.of(FLOWER_FOREST,CHERRY_GROVE,OLD_GROWTH_BIRCH_FOREST)),
 CINDER(256,Set.of(DESERT,BADLANDS,ERODED_BADLANDS),Set.of(WOODED_BADLANDS,SAVANNA_PLATEAU)),
 STONE(256,Set.of(STONY_PEAKS,WINDSWEPT_GRAVELLY_HILLS,JAGGED_PEAKS),Set.of(STONY_SHORE,WINDSWEPT_HILLS,DRIPSTONE_CAVES)),
 GALE(384,Set.of(WINDSWEPT_HILLS,WINDSWEPT_SAVANNA,MEADOW),Set.of(WINDSWEPT_FOREST,STONY_PEAKS,JAGGED_PEAKS,FROZEN_PEAKS)),
 RIME(384,Set.of(SNOWY_PLAINS,ICE_SPIKES,FROZEN_PEAKS),Set.of(SNOWY_TAIGA,SNOWY_SLOPES,GROVE,FROZEN_OCEAN,DEEP_FROZEN_OCEAN)),
 TIDE(256,Set.of(OCEAN,DEEP_OCEAN,WARM_OCEAN),Set.of(RIVER,LUKEWARM_OCEAN,DEEP_LUKEWARM_OCEAN,COLD_OCEAN,DEEP_COLD_OCEAN)),
 GRAVE(1024,Set.of(DESERT,BADLANDS,ERODED_BADLANDS),Set.of(WOODED_BADLANDS)),
 GEM(1024,Set.of(MEADOW,CHERRY_GROVE,FLOWER_FOREST,STONY_PEAKS,WINDSWEPT_HILLS,WINDSWEPT_GRAVELLY_HILLS,PLAINS,SUNFLOWER_PLAINS,FOREST,BIRCH_FOREST,GROVE),Set.of()),
 WYRM(384,Set.of(END_HIGHLANDS,END_MIDLANDS),Set.of(END_BARRENS,SMALL_END_ISLANDS)),
 DOOM(384,Set.of(NETHER_WASTES,BASALT_DELTAS,SOUL_SAND_VALLEY,CRIMSON_FOREST,WARPED_FOREST),Set.of()),
 DREAD(384,Set.of(PALE_GARDEN),Set.of(DARK_FOREST)),
 BOG(256,Set.of(MANGROVE_SWAMP),Set.of(SWAMP)),
 VENOM(128,Set.of(JUNGLE,BAMBOO_JUNGLE),Set.of(SPARSE_JUNGLE));

 final int spacing;
 final Set<ResourceKey<Biome>> primary,secondary;
 Habitat(int spacing,Set<ResourceKey<Biome>> primary,Set<ResourceKey<Biome>> secondary){
  this.spacing=spacing;this.primary=primary;this.secondary=secondary;
 }
 EntityType<Dragon> type(){
  return switch(this){
   case STORM->Stormveil.DRAGON.get();case BRIAR->Stormveil.BRIAR.get();case CINDER->Stormveil.CINDER.get();
   case STONE->Stormveil.STONE.get();case GALE->Stormveil.GALE.get();case RIME->Stormveil.RIME.get();
   case GRAVE->Stormveil.GRAVE.get();
   case GEM->Stormveil.GEM.get();
   case WYRM->Stormveil.WYRM.get();
   case DOOM->Stormveil.DOOM.get();
   case DREAD->Stormveil.DREAD.get();
   case BOG->Stormveil.BOG.get();
   case TIDE->Stormveil.TIDE.get();case VENOM->Stormveil.VENOM.get();
  };
 }
 int rank(ResourceKey<Biome> b){return b==null?0:primary.contains(b)?3:secondary.contains(b)?1:0;}
 static Habitat choose(List<Habitat> allowed,ResourceKey<Biome> biome,SplittableRandom rng){
  int p=0,s=0;
  for(var h:allowed){if(h.rank(biome)==3)p++;else if(h.rank(biome)==1)s++;}
  if(p+s==0)return null;
  boolean main=s==0||p>0&&rng.nextInt(4)<3;
  int pick=rng.nextInt(main?p:s);
  for(var h:allowed)if(h.rank(biome)==(main?3:1)&&pick--==0)return h;
  throw new IllegalStateException();
 }
 static boolean rock(BlockState g){
  return g.is(BlockTags.BASE_STONE_OVERWORLD)||g.is(Blocks.GRAVEL)||g.is(Blocks.DRIPSTONE_BLOCK)
    ||g.is(Blocks.CALCITE)||g.is(Blocks.TUFF);
 }
 static boolean floor(BlockState g){
  return g.is(BlockTags.GRASS_BLOCKS)||g.is(BlockTags.DIRT)||rock(g)||g.is(BlockTags.SAND)
    ||g.is(BlockTags.TERRACOTTA)||g.is(Blocks.SNOW_BLOCK)||g.is(BlockTags.ICE);
 }
 static boolean greenery(Level world,BlockPos pos,boolean jungle){
  int plants=0;
  for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){
   int x=pos.getX()+dx,z=pos.getZ()+dz;
   if(!world.hasChunkAt(new BlockPos(x,pos.getY(),z)))continue;
   int top=world.getHeight(MOTION_BLOCKING,x,z);
   var crown=world.getBlockState(new BlockPos(x,top-1,z));
   if(Math.abs(top-pos.getY())<40&&(crown.is(BlockTags.LEAVES)||crown.is(BlockTags.LOGS)||crown.is(Blocks.BAMBOO)))return true;
   var a=world.getBlockState(new BlockPos(x,pos.getY(),z));
   if(a.is(BlockTags.LOGS)||a.is(BlockTags.LEAVES)||a.is(Blocks.BAMBOO)||a.is(Blocks.VINE)||a.is(Blocks.COCOA))return true;
   if(!jungle&&(a.is(BlockTags.FLOWERS)||a.is(Blocks.SHORT_GRASS)||a.is(Blocks.TALL_GRASS)||a.is(Blocks.FERN))&&++plants>=6)return true;
  }
  return false;
 }
 static boolean outcrop(Level l,BlockPos p){
  int count=0;
  for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
   var at=p.offset(i,0,j);
   if(!l.hasChunkAt(at))continue;
   for(int y=1;y>=-2;y--){
    var b=at.above(y);
    if(rock(l.getBlockState(b))&&l.getBlockState(b.above()).isAir()){
     if(++count>=7)return true;
     break;
    }
   }
  }
  return false;
 }
 boolean environment(ServerLevel l,BlockPos p,Biome biome){
  var below=p.below();var g=l.getBlockState(below);
  if(this==WYRM)return l.dimension()==Level.END&&Rift.outer(p.getX(),p.getZ())&&g.is(Blocks.END_STONE);
  if(this==DOOM)return l.dimension()==Level.NETHER&&Inferno.nativeFloor(g);
  if(this==BOG)return (Mire.muck(g)||floor(g)||Mire.depth(l,below)>0)&&Mire.habitat(l,p);
  if(this==TIDE)return Sea.water(l,p.getX(),below.getY(),p.getZ());
  boolean canopy=(this==VENOM||this==BRIAR||this==DREAD)&&(g.is(BlockTags.LEAVES)||g.is(BlockTags.LOGS));
  if(!canopy&&(!floor(g)||!g.isFaceSturdy(l,below,Direction.UP)))return false;
  if(!g.getFluidState().isEmpty()||!l.getFluidState(p).isEmpty())return false;
  boolean open=l.getHeight(WORLD_SURFACE,p.getX(),p.getZ())<=p.getY()+1&&l.canSeeSky(p);
  return switch(this){
   case DREAD->Nightmare.habitat(l,p,canopy);
   case GRAVE->open&&Nightmare.night(l);
   case GEM->l.dimension()==Level.OVERWORLD&&open;
   case STORM->open;
   case BRIAR,VENOM->canopy||greenery(l,p,this==VENOM);
   case CINDER->!biome.hasPrecipitation()&&biome.getBaseTemperature()>=1f;
   case STONE->outcrop(l,p);
   case GALE->p.getY()>=l.getSeaLevel()+24||open;
   case RIME->biome.coldEnoughToSnow(p,l.getSeaLevel());
   case WYRM,DOOM,BOG,TIDE->false;
  };
 }
 // Sample neighboring biome columns without loading terrain or recording a home.
 static Vec3 direction(Dragon d){
  Vec3 company=Factions.company(d);if(company!=null)return company;
  Level l=d.level();
  if(l.dimension()!=Level.OVERWORLD||d.getRandom().nextInt(3)!=0)return null;
  Habitat species=null;
  for(var h:values())if(h.type()==d.getType()){species=h;break;}
  if(species==null)return null;
  int best=species.rank(l.getBiome(d.blockPosition()).unwrapKey().orElse(null));
  if(best==3)return null;
  double phase=d.getRandom().nextDouble()*Math.PI*2;
  Vec3 result=null;
  for(int n=0;n<24;n++){
   double a=phase+n*Math.PI/4;
   Vec3 dir=new Vec3(Math.cos(a),0,Math.sin(a));
   BlockPos test=BlockPos.containing(d.position().add(dir.scale(22+(n/8)*36)));
   if(!l.hasChunkAt(test))continue;
   int height=l.getHeight(MOTION_BLOCKING,test.getX(),test.getZ());
   int score=species.rank(l.getBiome(new BlockPos(test.getX(),height,test.getZ())).unwrapKey().orElse(null));
   if(score>best){best=score;result=dir;if(best==3)break;}
  }
  return result;
 }
 static boolean sanctuary(Level l,BlockPos p){
  if(l.dimension()!=Level.OVERWORLD||!l.hasChunkAt(p))return false;
  return l.getBiome(p).is(MUSHROOM_FIELDS)||l.getBiome(new BlockPos(p.getX(),l.getHeight(MOTION_BLOCKING,p.getX(),p.getZ()),p.getZ())).is(MUSHROOM_FIELDS);
 }
}
