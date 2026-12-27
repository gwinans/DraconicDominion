package draconic_dominion;

import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import draconic_dominion.Stormveil.Dragon;

final class Rift {
 static final ResourceKey<DamageType> VOID=ResourceKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","void_breath"));
 static DamageSource source(Dragon d){
  return new DamageSource(d.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(VOID),d);
 }
 static boolean outer(int x,int z){return (long)x*x+(long)z*z>=1024L*1024;}
 static boolean habitat(ServerLevel l,BlockPos p,Tier tier){
  if(l.dimension()!=Level.END||!outer(p.getX(),p.getZ()))return false;
  int pad=Math.max(2,(int)Math.ceil(tier.scale+1));
  for(int x=-pad;x<=pad;x++)for(int z=-pad;z<=pad;z++){
   var b=p.offset(x,-1,z);
   if(!l.hasChunkAt(b)||!l.getBlockState(b).is(Blocks.END_STONE))return false;
  }
  return l.canSeeSky(p)&&l.noCollision(new AABB(p).inflate(pad,0,pad).expandTowards(0,5*tier.scale,0));
 }
 static boolean enemy(Dragon d,LivingEntity e){
  return e!=d&&Vortex.vulnerable(e)&&!d.isAlliedTo(e)&&!Factions.spare(d,e)&&d.canAttack(e)
   &&e.getType()!=EntityTypes.ENDER_DRAGON&&!(e instanceof Dragon other&&other.wyrm());
 }
 static float damage(DamageSource s,float value){
  if(s.is(Sea.TIDAL)||s.is(Sea.WATER)||s.is(DamageTypes.LIGHTNING_BOLT)||s.is(DamageTypeTags.IS_LIGHTNING))return value*1.5f;
  if(s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC)||s.is(Nightmare.MAGIC)||s.is(DamageTypeTags.IS_PROJECTILE))return value*.5f;
  return value;
 }
 static boolean pulse(ServerLevel l,Dragon d){
  LivingEntity target=d.getTarget();
  if(target==null||!enemy(d,target)||d.distanceToSqr(target)>144||!d.hasLineOfSight(target))return false;
  d.playSound(SoundEvents.ENDERMAN_TELEPORT,1.1f,.52f);
  return true;
 }
 static void pull(ServerLevel l,Dragon d){
  Vec3 center=d.position().add(0,1.4*d.getScale(),0);
  for(var e:l.getEntitiesOfClass(LivingEntity.class,d.getBoundingBox().inflate(12))){
   if(!enemy(d,e)||d.distanceToSqr(e)>144||!d.hasLineOfSight(e))continue;
   Vec3 delta=center.subtract(e.getBoundingBox().getCenter());
   if(delta.length()<1.8*d.getScale()+.55)continue;
   Vec3 force=delta.normalize().scale(Math.min(.52,.12+delta.length()*.06));
   Vortex.blow(e,new Vec3(force.x,Math.min(.19,Math.max(-.19,force.y)),force.z));
  }
 }
 static Vec3 safe(Dragon d,BlockPos p){
  Level l=d.level();
  if(!l.hasChunkAt(p)||!l.isInWorldBounds(p)||Habitat.sanctuary(l,p))return null;
  Vec3 pos=new Vec3(p.getX()+.5,p.getY(),p.getZ()+.5);
  AABB b=d.getBoundingBox().move(pos.subtract(d.position())).deflate(.001);
  if(!Sea.loaded(l,b)||!l.noCollision(d,b)||l.containsAnyLiquid(b))return null;
  for(int x=(int)Math.floor(b.minX);x<=Math.floor(b.maxX);x++)for(int z=(int)Math.floor(b.minZ);z<=Math.floor(b.maxZ);z++){
   var floor=new BlockPos(x,p.getY()-1,z);var g=l.getBlockState(floor);
   if(!g.isFaceSturdy(l,floor,Direction.UP)||!g.getFluidState().isEmpty()||g.is(Blocks.MAGMA_BLOCK)||g.is(Blocks.CAMPFIRE)||g.is(Blocks.SOUL_CAMPFIRE))return null;
  }
  return pos;
 }
 static Vec3 surface(Dragon d,int x,int z){
  var l=d.level();
  if(!l.hasChunkAt(new BlockPos(x,0,z)))return null;
  int y=l.getHeight(Heightmap.Types.MOTION_BLOCKING,x,z);
  return y<=l.getMinY()?null:safe(d,new BlockPos(x,y,z));
 }
 static Vec3 dodge(Dragon d){
  for(int i=0;i<12;i++){
   double a=d.getRandom().nextDouble()*Math.PI*2,r=4+d.getRandom().nextDouble()*4;
   var p=surface(d,(int)Math.floor(d.getX()+Math.cos(a)*r),(int)Math.floor(d.getZ()+Math.sin(a)*r));
   if(p==null||Math.abs(p.y-d.getY())>3)continue;
   var sight=d.level().clip(new ClipContext(d.getEyePosition(),p.add(0,d.getEyeHeight(),0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,d));
   if(sight.getType()==HitResult.Type.MISS)return p;
  }
  return null;
 }
 static Vec3 rescue(Dragon d,BlockPos last){
  if(last!=null){
   var p=safe(d,last);
   if(p!=null)return p;
  }
  for(int i=0;i<96;i++){
   double a=i*2.399963,r=i*.8;
   var p=surface(d,(int)Math.floor(d.getX()+Math.cos(a)*r),(int)Math.floor(d.getZ()+Math.sin(a)*r));
   if(p!=null)return p;
  }
  return null;
 }
 static void blink(ServerLevel l,Dragon d,Vec3 p){
  l.sendParticles(ParticleTypes.PORTAL,d.getX(),d.getY()+1,d.getZ(),45,.6,1,.6,.3);
  d.getNavigation().stop();d.teleportTo(p.x,p.y,p.z);d.setDeltaMovement(Vec3.ZERO);d.resetFallDistance();
  d.playSound(SoundEvents.ENDERMAN_TELEPORT,1,.84f);
  l.sendParticles(ParticleTypes.REVERSE_PORTAL,p.x,p.y+1,p.z,45,.6,1,.6,.14);
 }
}
