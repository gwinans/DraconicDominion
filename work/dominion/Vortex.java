package draconic_dominion;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;

public final class Vortex extends Entity {
 static final int LIFE=48,TRAVEL=32;
 private Stormveil.Dragon owner;
 private Vec3 start,end;
 private final Map<UUID,Integer> caught=new HashMap<>();
 private final Set<UUID> thrown=new HashSet<>();
 public Vortex(EntityType<? extends Vortex> type,Level level){
  super(type,level);noPhysics=true;setNoGravity(true);
 }
 static void whirlpool(ServerLevel l,Stormveil.Dragon dragon,Vec3 at){
  if(!l.hasChunkAt(BlockPos.containing(at))||!l.getWorldBorder().isWithinBounds(at))return;
  var pool=new Vortex(Stormveil.WHIRL.get(),l);
  pool.owner=dragon;pool.start=pool.end=at;pool.setPos(at);l.addFreshEntity(pool);
 }
 static void acid(ServerLevel l,Stormveil.Dragon dragon,Vec3 at){
  if(!l.hasChunkAt(BlockPos.containing(at))||!l.getWorldBorder().isWithinBounds(at))return;
  var pool=new Vortex(Stormveil.ACID_POOL.get(),l);
  pool.owner=dragon;pool.start=pool.end=at;pool.setPos(at);l.addFreshEntity(pool);
 }
 private void swirl(ServerLevel l){
  if(tickCount%16==1)playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT,1.5f,.8f);
  l.sendParticles(isInWater()?ParticleTypes.BUBBLE:ParticleTypes.SPLASH,getX(),getY()+.2,getZ(),12,1.8,.35,1.8,.1);
  for(var e:l.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(1,3,1))){
   if(Factions.spare(owner,e)||e==owner||!vulnerable(e)||owner.isAlliedTo(e)||e instanceof Stormveil.Dragon d&&d.tide())continue;
   Vec3 delta=position().subtract(e.position());
   if(delta.lengthSqr()>36||!clear(position(),e.getBoundingBox().getCenter()))continue;
   Vec3 inward=delta.horizontal().scale(Math.min(.24,.48/Math.max(.01,delta.horizontalDistance())));
   double y=e.isInWater()?Math.max(-.22,Math.min(.22,delta.y*.15)):Math.min(.04,e.getDeltaMovement().y);
   blow(e,inward.add(Vec3.Y_AXIS.cross(inward).scale(.78)).add(0,y,0));
  }
 }
 private Set<UUID> volley;
 static void bone(ServerLevel l,Stormveil.Dragon d,Vec3 point,Vec3 velocity,Set<UUID> hits){
  var f=new Vortex(Stormveil.SHARD.get(),l);f.owner=d;f.setPos(point);f.end=velocity;f.volley=hits;l.addFreshEntity(f);
 }
 static void hand(ServerLevel l,Stormveil.Dragon d,Vec3 point){
  var f=new Vortex(Stormveil.HAND.get(),l);f.owner=d;f.setPos(point);l.addFreshEntity(f);
 }
 static void shoot(ServerLevel world,Stormveil.Dragon dragon,Vec3 mouth,Vec3 aim){
  var orb=new Vortex(Stormveil.ORB.get(),world);
  orb.owner=dragon;orb.start=mouth;orb.end=aim;orb.setPos(mouth);
  world.addFreshEntity(orb);
 }
 static void cast(ServerLevel world,Stormveil.Dragon dragon,Vec3 mouth,Vec3 destination){
  if(mouth.distanceTo(destination)<.2)return;
  var funnel=new Vortex(Stormveil.VORTEX.get(),world);
  funnel.owner=dragon;funnel.start=mouth;funnel.end=destination;
  funnel.setPos(mouth);
  world.addFreshEntity(funnel);
 }
 @Override protected void defineSynchedData(SynchedEntityData.Builder builder){}
 @Override protected void addAdditionalSaveData(ValueOutput out){}
 @Override protected void readAdditionalSaveData(ValueInput in){}
 @Override public boolean hurtServer(ServerLevel s,DamageSource source,float damage){return false;}
 static boolean vulnerable(LivingEntity e){
  return e.isAlive()&&!e.isSpectator()&&!e.isInvulnerable()&&!(e instanceof Player player&&player.isCreative());
 }
 static Vec3 blast(Vec3 outward,Vec3 axis){
  var d=outward.horizontal().normalize();
  if(d.lengthSqr()<.001)d=axis.horizontal().normalize();
  return d.scale(1.58).add(0,.56,0);
 }
 static Vec3 pull(Vec3 offset,Vec3 drift){
  var radial=offset.horizontal();
  var inward=radial.scale(Math.min(.26,.72/Math.max(.01,radial.length())));
  var spin=Vec3.Y_AXIS.cross(inward).scale(.62);
  return inward.add(spin).add(drift.horizontal().scale(.82)).add(0,Math.max(-.2,Math.min(.42,.11+offset.y*.14)),0);
 }
 static void blow(LivingEntity target,Vec3 motion){
  target.setDeltaMovement(motion);
  target.syncVelocity=true;
 }
 private boolean clear(Vec3 a,Vec3 b){
  return level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;
 }
 @Override public void tick(){
  super.tick();
  if(!(level() instanceof ServerLevel server))return;
  if(getType()==Stormveil.ACID_POOL.get()){Mire.pool(server,this,owner);return;}
  if(owner==null||owner.isRemoved()||owner.level()!=level()||tickCount>LIFE){discard();return;}
  if(getType()==Stormveil.SHARD.get()){Grave.fragment(server,this,owner,end,volley);return;}
  if(getType()==Stormveil.HAND.get()){Grave.grasp(server,this,owner);return;}
  if(getType()==Stormveil.ORB.get()){Inferno.fly(server,this,owner,end);return;}
  if(getType()==Stormveil.WHIRL.get()){swirl(server);return;}
  Vec3 next=start.lerp(end,Math.min(1,tickCount/(double)TRAVEL));
  if(!server.hasChunkAt(BlockPos.containing(next))||!server.getWorldBorder().isWithinBounds(next)
    ||!clear(position(),next)){discard();return;}
  Vec3 drift=next.subtract(position());
  setPos(next);
  if(tickCount%12==1)playSound(SoundEvents.BREEZE_WHIRL,.82f,.82f);
  if(tickCount%2==0)server.sendParticles(ParticleTypes.CLOUD,next.x,next.y+.3,next.z,3,.73,.75,.73,.04);
  AABB area=new AABB(next.add(-4,-2,-4),next.add(4,4.5,4));
  for(var e:server.getEntitiesOfClass(LivingEntity.class,area)){
   UUID id=e.getUUID();
   if(Factions.spare(owner,e)||e==owner||thrown.contains(id)||!vulnerable(e))continue;
   Vec3 center=e.getBoundingBox().getCenter();
   if(center.subtract(next).horizontalDistance()>4||!clear(next,center))continue;
   int ticks=caught.merge(id,1,Integer::sum);
   if(ticks<12&&tickCount<LIFE){
    blow(e,pull(next.subtract(center),drift));
   }else{
    thrown.add(id);
    e.hurtServer(server,owner.damageSources().mobAttack(owner),(float)owner.getAttributeValue(Attributes.ATTACK_DAMAGE));
    if(e.isAlive())blow(e,blast(center.subtract(next),end.subtract(start)).scale(.35).add(0,.82,0));
    server.sendParticles(ParticleTypes.GUST,center.x,center.y,center.z,1,0,0,0,0);
   }
  }
 }
}
