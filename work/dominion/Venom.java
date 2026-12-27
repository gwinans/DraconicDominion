package draconic_dominion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import draconic_dominion.Stormveil.Dragon;

final class Venom {
 static final ResourceKey<DamageType> SPRAY=ResourceKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","venom"));
 static final TagKey<DamageType> POISON=TagKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("c","is_poison"));
 static boolean immune(DamageSource source){return source.is(SPRAY)||source.is(POISON);}
 static DamageSource spray(Dragon d){
  return new DamageSource(d.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(SPRAY),d);
 }
 static void poison(Dragon d,LivingEntity e,int duration,int amplifier){
  if(e.isAlive())e.addEffect(new MobEffectInstance(MobEffects.POISON,duration,amplifier),d);
 }
 static void cloud(ServerLevel world,Dragon d,Vec3 at){
  var cloud=new AreaEffectCloud(world,at.x,at.y,at.z);
  cloud.setOwner(d);cloud.setWaitTime(0);cloud.setDuration(100);
  cloud.setRadius(2+2*d.getScale());cloud.setRadiusPerTick(-.012f);
  cloud.setPotionDurationScale(1f);
  cloud.addEffect(new MobEffectInstance(MobEffects.POISON,60,0));
  world.addFreshEntity(cloud);
 }
 static boolean sting(ServerLevel world,Dragon d,LivingEntity target){
  if(target==null||!target.isAlive()||!d.canAttack(target)||d.isAlliedTo(target)||!d.hasLineOfSight(target)
    ||d.distanceToSqr(target)>Math.pow(1.5+3*d.getScale(),2)||!Vortex.vulnerable(target))return false;
  if(!target.hurtServer(world,d.damageSources().mobAttack(d),(float)d.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)))return false;
  poison(d,target,80,0);
  target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,0),d);
  d.playSound(SoundEvents.BEE_STING,1,.76f);
  Vec3 p=target.getBoundingBox().getCenter();
  world.sendParticles(ParticleTypes.WITCH,p.x,p.y,p.z,15,.25,.3,.25,.045);
  return true;
 }
}
