package draconic_dominion;
import java.util.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;

// A transient, non-colliding bramble. All effects are tied to the fixed patch.
public final class Bramble extends Entity {

 private Stormveil.Dragon caster;
 private float damage=DAMAGE;
 static final int LIFE=80;
 static final float DAMAGE=2f;
 static final class Fan {
  // Project the breath onto terrain. For steep shots, center the wide
  // part on the impact and use the dragon's facing as a fallback.
  record Bud(Vec3 point,int delay){}
  static List<Bud> pattern(Vec3 throat,Vec3 aim,float yaw){return pattern(throat,aim,yaw,1f);}
  static List<Bud> pattern(Vec3 throat,Vec3 aim,float yaw,float scale){
   Vec3 delta=aim.subtract(throat).horizontal();
   double distance=delta.length(),angle=Math.toRadians(yaw);
   Vec3 axis=distance>.05?delta.normalize():new Vec3(-Math.sin(angle),0,Math.cos(angle));
   Vec3 side=new Vec3(axis.z,0,-axis.x);
   double finish=Math.min(Bolt.RANGE,distance+3.2);
   double begin=Math.min(2.0*scale,distance*.30);
   // Scale outside edge to outside edge, including each 1.8-block cluster.
   double spread=.75*(Math.min(5.0,2.85+.17*(finish-9))+.9)-.9;
   int rows=(int)Math.ceil((finish-begin)/1.65);
   List<Bud> sites=new ArrayList<>();
   for(int row=0;row<=rows;row++){
    double fraction=row/(double)rows;
    double along=begin+fraction*(finish-begin);
    double half=spread*fraction;
    int count=1+(int)Math.ceil(2*half/1.65);
    if(half<.45)count=1;
    Vec3 center=throat.add(axis.scale(along));
    for(int col=0;col<count;col++){
     double offset=count==1?0:half*(2.0*col/(count-1)-1);
     sites.add(new Bud(center.add(side.scale(offset)),row*2));
    }
   }
   return sites;
  }
 }
 static final class Timing {
  static final double SLOWDOWN=.20;
  static boolean inside(AABB patch,AABB body){return patch.intersects(body);}
  static boolean hit(int age,int now,Integer last){return pulse(age)&&(last==null||now-last>=20);}
  static boolean pulse(int t){return t>=1&&t<=LIFE&&(t-1)%20==0;}}
 boolean weaponRoot;
 public Bramble(EntityType<? extends Bramble> type,Level level){
  super(type,level);noPhysics=true;setNoGravity(true);
 }
 static void raise(ServerLevel level,Stormveil.Dragon dragon,Vec3 point){
  Bramble vine=new Bramble(Stormveil.VINES.get(),level);
  vine.caster=dragon;vine.damage=dragon.vineDamage();vine.setPos(point);
  level.addFreshEntity(vine);
 }
 @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b){}
 @Override protected void addAdditionalSaveData(ValueOutput out){}
 @Override protected void readAdditionalSaveData(ValueInput in){}
 @Override public boolean hurtServer(ServerLevel world,DamageSource s,float amount){return false;}
 // Process all patches together after movement. A creature can have only
 // one slowdown and one damage pulse per second across overlapping patches.
 private static final Identifier SLOW=Identifier.fromNamespaceAndPath("draconic_dominion","bramble_slow");
 private static final AttributeModifier DRAG=new AttributeModifier(SLOW,-Timing.SLOWDOWN,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
 private static final class Batch {
  final List<Bramble> active=new ArrayList<>();
  final Map<LivingEntity,Bramble> inside=new IdentityHashMap<>();
  final Map<LivingEntity,Integer> last=new WeakHashMap<>();
  final Set<LivingEntity> slowed=Collections.newSetFromMap(new WeakHashMap<>());
 }
 private static final ThreadLocal<Batch> BATCH=ThreadLocal.withInitial(Batch::new);
 static void finish(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
  Batch b=BATCH.get();
  if(b.active.isEmpty()&&b.slowed.isEmpty()){
   if(!b.last.isEmpty())b.last.entrySet().removeIf(e->event.getServer().getTickCount()-e.getValue()>=20);
   return;
  }
  int now=event.getServer().getTickCount();
  for(Bramble vine:b.active){
   if(vine.isRemoved()||!(vine.level() instanceof ServerLevel level))continue;
   var patch=vine.getBoundingBox();
   for(LivingEntity mob:level.getEntitiesOfClass(LivingEntity.class,patch)){
    if(!mob.isAlive()||Factions.spare(vine.caster,mob)||mob==vine.caster||mob.isSpectator()||mob instanceof Player player&&player.isCreative())continue;
    if(!Timing.inside(patch,mob.getBoundingBox()))continue;
    Bramble prior=b.inside.get(mob);
    // Simultaneous pulses use the strongest tier without stacking.
    if(prior==null||(Timing.pulse(vine.tickCount)&&(!Timing.pulse(prior.tickCount)||vine.damage>prior.damage)))
     b.inside.put(mob,vine);
   }
  }
  b.active.clear();
  b.slowed.removeIf(mob->{
   if(b.inside.containsKey(mob))return false;
   var speed=mob.getAttribute(Attributes.MOVEMENT_SPEED);
   if(speed!=null)speed.removeModifier(SLOW);
   return true;
  });
  b.inside.forEach((mob,vine)->{
   var speed=mob.getAttribute(Attributes.MOVEMENT_SPEED);
   if(speed!=null){
    if(!speed.hasModifier(SLOW))speed.addTransientModifier(DRAG);
    b.slowed.add(mob);
   }
   if(Timing.hit(vine.tickCount,now,b.last.get(mob))&&vine.level() instanceof ServerLevel level){
    b.last.put(mob,now);
    if(mob.hurtServer(level,vine.damageSources().indirectMagic(vine,vine.caster),vine.damage)){
     level.sendParticles(ParticleTypes.HAPPY_VILLAGER,mob.getX(),mob.getY()+.6,mob.getZ(),4,.24,.38,.24,.03);
     mob.playSound(SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH,.7f,.8f);
    }
   }
  });
  b.inside.clear();
 }
 @Override public void tick(){
  super.tick();
  if(!(level() instanceof ServerLevel server))return;
  if(getType()==Stormveil.SPIKES.get()){
   if(tickCount>=Geology.LIFE)discard();
   return;
  }
  if(weaponRoot){if(tickCount>=40)discard();return;}
  if(tickCount>LIFE){discard();return;}
  BATCH.get().active.add(this);
  if(Timing.pulse(tickCount))server.sendParticles(ParticleTypes.COMPOSTER,getX(),getY()+.45,getZ(),2,.55,.38,.55,.04);
 }
}
