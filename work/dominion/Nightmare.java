package draconic_dominion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import draconic_dominion.Stormveil.Dragon;

final class Nightmare {
 static final ResourceKey<DamageType> BREATH=ResourceKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","nightmare"));
 static final TagKey<DamageType> MAGIC=TagKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("c","is_magic"));
 static boolean night(long ticks){
  long t=Math.floorMod(ticks,24000);
  return t>=13000&&t<23000;
 }
 static boolean night(Level l){return l.dimension()==Level.OVERWORLD&&night(l.getOverworldClockTime());}
 static boolean habitat(ServerLevel l,BlockPos p,boolean canopy){
  return night(l)&&l.getMaxLocalRawBrightness(p)<=7&&(canopy||Habitat.greenery(l,p,true));
 }
 static boolean sun(Dragon d){
  var l=d.level();
  return l.dimension()==Level.OVERWORLD&&l.isBrightOutside()&&!l.isRaining()&&l.canSeeSky(BlockPos.containing(d.getEyePosition()));
 }
 static float damage(Dragon d,DamageSource s,float amount){
  float elemental=s.is(DamageTypeTags.IS_FIRE)?1.5f:s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC)||s.is(BREATH)||s.is(MAGIC)?.5f:1;
  return amount*elemental*(sun(d)?1.25f:1);
 }
 static DamageSource source(Dragon d){
  return new DamageSource(d.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BREATH),d);
 }
 static boolean enemy(Dragon d,LivingEntity e){
  return e!=d&&Vortex.vulnerable(e)&&!d.isAlliedTo(e)&&!Factions.spare(d,e)&&d.canAttack(e)&&!(e instanceof Dragon other&&other.dread());
 }
 static void haunt(Dragon d,LivingEntity e){
  e.addEffect(new MobEffectInstance(MobEffects.DARKNESS,100),d);
  e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100),d);
 }
 static void drain(ServerLevel l,Dragon d,float dealt){
  if(dealt<=0||d.getHealth()>=d.getMaxHealth())return;
  d.heal(dealt*.35f);
  l.sendParticles(ParticleTypes.SOUL,d.getX(),d.getY()+1.6*d.getScale(),d.getZ(),9,.45,.55,.45,.03);
 }
 static boolean shriek(ServerLevel l,Dragon d){
  var target=d.getTarget();
  if(target==null||!enemy(d,target)||d.distanceToSqr(target)>64||!d.hasLineOfSight(target))return false;
  d.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK,1.15f,.78f);
  for(var e:l.getEntitiesOfClass(LivingEntity.class,d.getBoundingBox().inflate(8))){
   if(!enemy(d,e)||d.distanceToSqr(e)>64||!d.hasLineOfSight(e))continue;
   Vec3 away=e.position().subtract(d.position()).horizontal().normalize();
   e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60),d);
   e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,40),d);
   Vortex.blow(e,away.scale(.82).add(0,.26,0));
   if(e instanceof PathfinderMob mob&&!mob.isNoAi()){
    Vec3 escape=net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(mob,12,5,d.position());
    if(escape!=null)mob.getNavigation().moveTo(escape.x,escape.y,escape.z,1.3);
   }
  }
  return true;
 }
}
