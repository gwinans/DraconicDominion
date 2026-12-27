package draconic_dominion;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import draconic_dominion.Stormveil.Dragon;

final class Inferno {
 static int roof(Level l){return l.getMinY()+l.dimensionType().logicalHeight();}
 static boolean nativeFloor(BlockState g){
  return g.is(Blocks.NETHERRACK)||g.is(Blocks.CRIMSON_NYLIUM)||g.is(Blocks.WARPED_NYLIUM)
    ||g.is(Blocks.SOUL_SAND)||g.is(Blocks.SOUL_SOIL)||g.is(Blocks.BASALT)||g.is(Blocks.BLACKSTONE)
    ||g.is(Blocks.MAGMA_BLOCK)||g.is(Blocks.NETHER_GOLD_ORE)||g.is(Blocks.NETHER_QUARTZ_ORE);
 }
 static boolean habitat(ServerLevel l,BlockPos p,Tier tier){
  if(l.dimension()!=Level.NETHER||p.getY()+9>=roof(l)||!nativeFloor(l.getBlockState(p.below())))return false;
  int pad=Math.max(1,(int)Math.ceil(1.25*tier.scale-.5));
  for(int i=-pad;i<=pad;i++)for(int j=-pad;j<=pad;j++){
   var base=p.offset(i,-1,j);
   if(!nativeFloor(l.getBlockState(base)))return false;
  }
  double half=Math.max(2.15,2.35*tier.scale);
  var box=new AABB(p.getX()+.5-half,p.getY()+.01,p.getZ()+.5-half,p.getX()+.5+half,p.getY()+Math.ceil(3.3*tier.scale)+6,p.getZ()+.5+half);
  return box.maxY<roof(l)&&Sea.loaded(l,box)&&l.noCollision(box)&&!l.containsAnyLiquid(box);
 }
 // Look for the largest dry chamber in this column, never above the roof.
 static int cavern(ServerLevel l,int x,int z,Tier tier){
  int best=Integer.MIN_VALUE,gap=0,high=0;
  for(int y=roof(l)-1;y>l.getMinY();y--){
   var p=new BlockPos(x,y,z);var state=l.getBlockState(p);
   if(state.isAir()){gap++;continue;}
   if(gap>high&&gap>=9&&nativeFloor(state)&&habitat(l,p.above(),tier)){best=y+1;high=gap;}
   gap=0;
  }
  return best;
 }
 static Vec3 landing(Dragon d,Vec3 candidate,int drop){
  Level l=d.level();
  int x=(int)Math.floor(candidate.x),z=(int)Math.floor(candidate.z),y=(int)Math.floor(d.getY());
  if(!l.hasChunkAt(new BlockPos(x,y,z)))return null;
  for(int i=0;i<=drop*2;i++){
   int h=y+((i&1)==0?-i/2:(i+1)/2);
   if(h<=l.getMinY()||h+d.getBbHeight()>=roof(l))continue;
   var b=new BlockPos(x,h-1,z);var g=l.getBlockState(b);
   if(!g.isFaceSturdy(l,b,Direction.UP)&&!g.is(Blocks.SOUL_SAND)||g.is(Blocks.BEDROCK)||!g.getFluidState().isEmpty())continue;
   Vec3 end=new Vec3(x+.5,h,z+.5);
   var box=d.getBoundingBox().move(end.subtract(d.position())).deflate(.001);
   if(Sea.loaded(l,box)&&l.noCollision(d,box)&&!l.containsAnyLiquid(box))return end;
  }
  return null;
 }
 static float damage(DamageSource s,float value){
  if(Frost.cold(s)||Sea.immune(s))return value*1.5f;
  if(s.is(DamageTypes.MOB_ATTACK)||s.is(DamageTypes.MOB_ATTACK_NO_AGGRO)||s.is(DamageTypes.PLAYER_ATTACK)
    ||s.is(DamageTypeTags.IS_PLAYER_ATTACK)||s.is(DamageTypeTags.IS_MACE_SMASH)||s.is(DamageTypeTags.IS_PROJECTILE)
    ||s.is(DamageTypes.STING)||s.is(DamageTypes.THORNS))return value*.75f;
  return value;
 }
 static boolean enemy(Dragon d,LivingEntity e){
  return e!=d&&Vortex.vulnerable(e)&&!d.isAlliedTo(e)&&!Factions.spare(d,e)&&d.canAttack(e)&&!(e instanceof Dragon other&&other.doom());
 }
 static boolean slam(ServerLevel l,Dragon d){
  LivingEntity target=d.getTarget();
  double r=2.2+3.8*d.getScale();
  if(!d.onGround()||target==null||!enemy(d,target)||d.distanceToSqr(target)>r*r||!d.hasLineOfSight(target))return false;
  for(var e:l.getEntitiesOfClass(LivingEntity.class,d.getBoundingBox().inflate(r,2,r))){
   Vec3 delta=e.position().subtract(d.position());
   if(!enemy(d,e)||delta.horizontalDistance()>r||Math.abs(delta.y)>2.2||!d.hasLineOfSight(e))continue;
   if(e.hurtServer(l,d.damageSources().mobAttack(d),(float)d.getAttributeValue(Attributes.ATTACK_DAMAGE)*.8f))
    Vortex.blow(e,delta.horizontal().normalize().scale(1.15).add(0,.52,0));
  }
  d.playSound(SoundEvents.GENERIC_EXPLODE,.85f,.54f);
  for(int i=0;i<56;i++){
   Vec3 p=d.position().add(r*Math.cos(i*Math.PI/28),.18,r*Math.sin(i*Math.PI/28));
   l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,p.x,p.y,p.z,2,.11,.14,.11,.03);
  }
  return true;
 }
 static void fly(ServerLevel l,Vortex ball,Dragon d,Vec3 end){
  Vec3 p=ball.position(),step=end.subtract(p);
  double speed=Math.min(.85,step.length());
  Vec3 q=p.add(step.normalize().scale(speed));
  if(!Sea.loaded(l,new AABB(p,q).inflate(.35))){ball.discard();return;}
  var hit=l.clip(new ClipContext(p,q,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,ball));
  boolean impact=hit.getType()!=HitResult.Type.MISS||speed<.85;
  if(hit.getType()!=HitResult.Type.MISS)q=hit.getLocation().subtract(step.normalize().scale(.04));
  for(var e:l.getEntitiesOfClass(LivingEntity.class,new AABB(p,q).inflate(.32))){
   if(!enemy(d,e))continue;
   var box=e.getBoundingBox().inflate(.27);
   var clip=box.clip(p,q);
   if(box.contains(p)){q=p;impact=true;break;}
   if(clip.isPresent()){q=clip.get();impact=true;}
  }
  ball.setPos(q);
  l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,q.x,q.y,q.z,9,.21,.21,.21,.02);
  if(!impact)return;
  l.sendParticles(ParticleTypes.EXPLOSION,q.x,q.y,q.z,1,0,0,0,0);
  l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,q.x,q.y,q.z,80,.65,.65,.65,.22);
  ball.playSound(SoundEvents.GENERIC_EXPLODE,1.45f,.78f);
  for(var e:l.getEntitiesOfClass(LivingEntity.class,ball.getBoundingBox().inflate(4))){
   if(!enemy(d,e))continue;
   Vec3 center=e.getBoundingBox().getCenter(),delta=center.subtract(q);
   if(delta.length()>4||l.clip(new ClipContext(q,center,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,ball)).getType()!=HitResult.Type.MISS)continue;
   if(e.hurtServer(l,d.damageSources().explosion(ball,d),(float)(d.getAttributeValue(Attributes.ATTACK_DAMAGE)*(1.25-.2*delta.length())))){
    if(!e.fireImmune())e.igniteForSeconds(4);
    Vortex.blow(e,delta.normalize().scale(.95).add(0,.32,0));
   }
  }
  ball.discard();
 }
}
