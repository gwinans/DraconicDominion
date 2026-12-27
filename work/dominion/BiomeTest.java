package draconic_dominion;
import static net.minecraft.world.level.biome.Biomes.*;
import java.util.*;
final class BiomeTest {
 static void check(boolean ok){if(!ok)throw new AssertionError("habitat test");}
 static void run(){
  for(Tier tier:Tier.values()){
   check(tier.capped(true)==(tier==Tier.BABY?Tier.BABY:Tier.SMALL));
   check(tier.capped(false)==tier);
  }
  for(int grid:new int[]{128,256,384,1024}){
   int[] count=new int[5];
   for(int x=-160;x<160;x++)for(int z=-160;z<160;z++){
    WildSite site=WildSite.pick(48512131,x,z,grid);
    check(Math.floorDiv(site.cx(),grid/16)==x&&Math.floorDiv(site.cz(),grid/16)==z);
    check(site.equals(WildSite.pick(48512131,x,z,grid)));
    check(site.tier()!=Tier.MEDIUM);
    count[site.tier().rank()]++;
    check(site.near(site.cx()*16+264,site.cz()*16+8)&&!site.near(site.cx()*16+265,site.cz()*16+8));
   }
   double[] expected=grid==128?new double[]{.3,.7,0,0,0}:new double[]{.1,.25,.5,.12,.03};
   for(int k=0;k<5;k++)check(Math.abs(count[k]/102400.-expected[k])<.01);
   System.out.println("Grid "+grid+" "+Arrays.toString(count));
  }
  check(Habitat.BOG.rank(MANGROVE_SWAMP)==3&&Habitat.BOG.rank(SWAMP)==1&&Habitat.BOG.spacing==256);
  check(Nightmare.night(13000)&&Nightmare.night(22999)&&!Nightmare.night(23000)&&!Nightmare.night(12999));
  check(Habitat.DREAD.rank(PALE_GARDEN)==3&&Habitat.DREAD.rank(DARK_FOREST)==1&&Habitat.DREAD.spacing==384);
  for(var b:List.of(NETHER_WASTES,BASALT_DELTAS,SOUL_SAND_VALLEY,CRIMSON_FOREST,WARPED_FOREST))
   check(Habitat.DOOM.rank(b)==3&&Habitat.DOOM.spacing==384);
  check(!Rift.outer(1023,0)&&Rift.outer(-1024,0)&&Rift.outer(800,-800));
  for(var b:List.of(END_HIGHLANDS,END_MIDLANDS,END_BARRENS,SMALL_END_ISLANDS))
   check(Habitat.WYRM.rank(b)>0&&Habitat.WYRM.spacing==384);
  check(Habitat.GEM.rank(MEADOW)==3&&Habitat.GEM.rank(NETHER_WASTES)==0&&Habitat.GEM.spacing==1024);
  var rare=new Regions();rare.record(1024,-1,63);
  check(rare.taken(1024,-64,0)&&rare.taken(256,-1,63)&&!rare.taken(1024,0,63));
  var all=Arrays.stream(Habitat.values()).filter(h->h!=Habitat.GEM).toList();var r=new SplittableRandom(745);
  for(var b:List.of(MUSHROOM_FIELDS,DEEP_DARK,LUSH_CAVES,THE_END,ICE_CAVES))
   check(Habitat.choose(all,b,r)==null);
  int main=0,storm=0,gale=0;
  for(int i=0;i<100000;i++){
   if(Habitat.choose(all,MEADOW,r)==Habitat.GALE)main++;
   var h=Habitat.choose(all,WINDSWEPT_HILLS,r);
   if(h==Habitat.STORM)storm++;if(h==Habitat.GALE)gale++;
  }
  check(Math.abs(main-75000)<1000&&Math.abs(storm-37500)<1000&&Math.abs(gale-37500)<1000);
  check(Habitat.choose(List.of(Habitat.STONE),WINDSWEPT_HILLS,r)==Habitat.STONE);
  check(Habitat.choose(all,DRIPSTONE_CAVES,r)==Habitat.STONE);
  check(Habitat.choose(all,SAVANNA,r)==Habitat.STORM);
  check(Habitat.choose(all,RIVER,r)==Habitat.TIDE);
  check(WildSite.tooClose(0,0,31,0)&&!WildSite.tooClose(0,0,32,0));
  var map=new Regions();map.record(384,-1,17);
  var ops=com.mojang.serialization.JsonOps.INSTANCE;
  var copy=Regions.CODEC.parse(ops,Regions.CODEC.encodeStart(ops,map).getOrThrow()).getOrThrow();
  check(copy.taken(384,-24,0)&&copy.taken(256,-16,31)&&!copy.taken(128,-1,17)&&!copy.taken(384,0,0));
  System.out.println("Weighted roll meadow="+main+" windswept="+storm+"/"+gale+" quotas passed");
 }
}
