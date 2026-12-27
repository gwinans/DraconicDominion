package draconic_dominion;

import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import draconic_dominion.Stormveil.Dragon;

final class Ecosystem {
 static final ModConfigSpec.Builder B=new ModConfigSpec.Builder();
 static final ModConfigSpec.IntValue RATE=B.comment("Combined chance per 10000 new dragons. Zero disables rare variants.").defineInRange("rareVariantsPer10000",350,0,10000);
 static final ModConfigSpec.BooleanValue ICE=B.comment("Rimefang forms small patches of vanilla frosted ice.").define("freezeWater",true);
 static final ModConfigSpec.BooleanValue GREEN=B.comment("Briarwood accelerates nearby crop, berry, grass and fern growth.").define("growPlants",true);
 static final ModConfigSpec.BooleanValue SNOW=B.comment("Cindermaw melts one snow layer at a time.").define("meltSnow",true);
 static final ModConfigSpec.BooleanValue CRYSTAL=B.comment("Glimmerstone grows buds around budding amethyst.").define("growAmethyst",true);
 static final ModConfigSpec.BooleanValue STORM=B.comment("Stormveil attracts nearby thunderstorm bolts. Redirected bolts can damage or ignite their surroundings.").define("attractLightning",true);
 static final ModConfigSpec CONFIG=B.build();
 static void strike(EntityJoinLevelEvent event){
  if(!(event.getEntity() instanceof LightningBolt bolt)||!(event.getLevel() instanceof ServerLevel l)
   ||event.loadedFromDisk()||bolt.getCause()!=null||!STORM.get()||!l.isThundering())return;
  BlockPos rod=bolt.blockPosition().below();
  if(!l.hasChunkAt(rod)||l.getBlockState(rod).is(BlockTags.LIGHTNING_RODS)
    ||l.getBlockState(rod.above()).is(BlockTags.LIGHTNING_RODS))return;
  Dragon best=null;double distance=48*48;
  for(Dragon d:l.getEntitiesOfClass(Dragon.class,bolt.getBoundingBox().inflate(48))){
   double r=d.distanceToSqr(bolt);
   if(d.getType()==Stormveil.DRAGON.get()&&r<=distance&&d.isAlive()&&!d.isNoAi()
    &&l.canSeeSky(d.blockPosition())&&EventHooks.canEntityGrief(l,d)){best=d;distance=r;}
  }
  if(best!=null)bolt.setPos(best.getX(),best.getY(),best.getZ());
 }
 static boolean change(ServerLevel l,Dragon d,BlockPos p,BlockState before,BlockState after){
  if(!l.getWorldBorder().isWithinBounds(p)||before.hasBlockEntity()||!after.canSurvive(l,p)
     ||!EventHooks.onEntityDestroyBlock(d,p,before)||l.getBlockState(p)!=before)return false;
  return l.setBlock(p,after,3);
 }
 static void pulse(ServerLevel l,Dragon d){
  if(!d.isAlive()||d.isNoAi()||d.isPassenger())return;
  boolean ice=d.ice()&&ICE.get(),snow=d.cinder()&&SNOW.get(),green=d.forest()&&GREEN.get(),gem=d.gem()&&CRYSTAL.get();
  if(!(ice||snow||green||gem)||!EventHooks.canEntityGrief(l,d))return;
  int radius=ice?2:4;
  BlockPos center=d.blockPosition();
  if(!l.hasChunksAt(center.getX()-radius-2,center.getZ()-radius-2,center.getX()+radius+2,center.getZ()+radius+2))return;
  BlockPos pick=null;int candidates=0,changed=0;
  for(BlockPos p:BlockPos.betweenClosed(center.offset(-radius,-2,-radius),center.offset(radius,gem?3:1,radius))){
   if(p.distSqr(center)>radius*radius+1||!l.isInWorldBounds(p))continue;
   BlockState s=l.getBlockState(p);
   if(ice){
    if(p.getY()>=d.getY()||!s.is(Blocks.WATER)||!s.getFluidState().isSource()
      ||!l.isEmptyBlock(p.above())||!l.getEntities(d,new AABB(p)).isEmpty()||d.getBoundingBox().intersects(new AABB(p)))continue;
    if(change(l,d,p,s,Blocks.FROSTED_ICE.defaultBlockState())){
     l.scheduleTick(p.immutable(),Blocks.FROSTED_ICE,45+d.getRandom().nextInt(46));
     if(++changed>=3)return;
    }
    continue;
   }
   boolean match=snow&&s.is(Blocks.SNOW)||gem&&s.is(Blocks.BUDDING_AMETHYST)
    ||green&&(s.getBlock() instanceof CropBlock crop&&!crop.isMaxAge(s)
      ||s.is(Blocks.SWEET_BERRY_BUSH)&&s.getValue(SweetBerryBushBlock.AGE)<3
      ||(s.is(Blocks.SHORT_GRASS)||s.is(Blocks.FERN))&&l.isEmptyBlock(p.above()));
   if(match&&d.getRandom().nextInt(++candidates)==0)pick=p.immutable();
  }
  if(pick==null)return;
  BlockState s=l.getBlockState(pick);
  if(snow){
   int n=s.getValue(SnowLayerBlock.LAYERS);
   if(!change(l,d,pick,s,n==1?Blocks.AIR.defaultBlockState():s.setValue(SnowLayerBlock.LAYERS,n-1)))return;
  }else if(gem){
   int start=d.getRandom().nextInt(6);
   for(int i=0;i<6;i++){
    Direction dir=Direction.values()[(start+i)%6];
    BlockPos target=pick.relative(dir);
    BlockState old=l.getBlockState(target);
    Block next;
    if(BuddingAmethystBlock.canClusterGrowAtState(old))next=Blocks.SMALL_AMETHYST_BUD;
    else if(old.is(Blocks.SMALL_AMETHYST_BUD))next=Blocks.MEDIUM_AMETHYST_BUD;
    else if(old.is(Blocks.MEDIUM_AMETHYST_BUD))next=Blocks.LARGE_AMETHYST_BUD;
    else continue;
    if(old.hasProperty(BlockStateProperties.FACING)&&old.getValue(BlockStateProperties.FACING)!=dir)continue;
    BlockState bud=next.defaultBlockState().setValue(BlockStateProperties.FACING,dir)
      .setValue(BlockStateProperties.WATERLOGGED,!old.getFluidState().isEmpty());
    if(l.isUnobstructed(bud,target,net.minecraft.world.phys.shapes.CollisionContext.empty())&&change(l,d,target,old,bud)){
     l.sendParticles(ParticleTypes.END_ROD,target.getX()+.5,target.getY()+.5,target.getZ()+.5,3,.15,.15,.15,.01);
     return;
    }
   }
   return;
  }else if(s.getBlock() instanceof CropBlock crop){
   if(!change(l,d,pick,s,crop.getStateForAge(crop.getAge(s)+1)))return;
  }else if(s.is(Blocks.SWEET_BERRY_BUSH)){
   if(!change(l,d,pick,s,s.cycle(SweetBerryBushBlock.AGE)))return;
  }else{
   BlockState tall=(s.is(Blocks.FERN)?Blocks.LARGE_FERN:Blocks.TALL_GRASS).defaultBlockState();
   if(!l.isEmptyBlock(pick.above())||!tall.canSurvive(l,pick)||!EventHooks.onEntityDestroyBlock(d,pick,s))return;
   DoublePlantBlock.placeAt(l,tall,pick,3);
  }
  l.sendParticles(snow?ParticleTypes.CLOUD:ParticleTypes.HAPPY_VILLAGER,pick.getX()+.5,pick.getY()+.7,pick.getZ()+.5,4,.2,.18,.2,.02);
 }
}
