package draconic_dominion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;


import draconic_dominion.Stormveil.Dragon;

final class Frost {
 static boolean cold(DamageSource source){
  return source.is(DamageTypes.FREEZE)||source.is(DamageTypeTags.IS_FREEZING)||source.is(ICE);
 }
 private static final net.minecraft.tags.TagKey<DamageType> ICE=net.minecraft.tags.TagKey.create(
   net.minecraft.core.registries.Registries.DAMAGE_TYPE,net.minecraft.resources.Identifier.fromNamespaceAndPath("c","is_ice"));
 static void shards(ServerLevel level,LivingEntity e){
  Vec3 p=e.getBoundingBox().getCenter();
  level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,
    net.minecraft.world.level.block.Blocks.BLUE_ICE.defaultBlockState()),p.x,p.y,p.z,15,.32,.32,.32,.14);
 }
 static boolean enemy(Dragon d,LivingEntity e){
  return e!=null&&e!=d&&e.isAlive()&&!e.isSpectator()&&!e.isInvulnerable()
    &&!Factions.spare(d,e)&&d.canAttack(e)&&!d.isAlliedTo(e)&&!(e instanceof Dragon other&&other.ice());
 }
 static void chill(LivingEntity e,Dragon d,int amount){
  if(!e.canFreeze())return;
  int max=e.getTicksRequiredToFreeze();
  int ticks=Math.min(max,e.getTicksFrozen()+amount);
  e.setTicksFrozen(ticks);
  int strength=ticks>=max?3:ticks*3>=max*2?2:ticks*3>=max?1:0;
  e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,40,strength,false,false),d);
  if(ticks>=max)e.addEffect(new MobEffectInstance(MobEffects.FREEZING,40,0,false,true),d);
 }
 static boolean nova(ServerLevel level,Dragon d,LivingEntity target){
  if(!enemy(d,target)||d.distanceToSqr(target)>36||!d.hasLineOfSight(target))return false;
  Vec3 center=d.getBoundingBox().getCenter();
  d.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE,1.4f,.65f);
  d.playSound(SoundEvents.APPLY_EFFECT_FREEZING,1.1f,1.4f);
  level.sendParticles(ParticleTypes.SNOWFLAKE,center.x,center.y,center.z,80,.75,.45,.75,.38);
  DamageSource source=new DamageSource(d.damageSources().freeze().typeHolder(),d);
  for(LivingEntity e:level.getEntitiesOfClass(LivingEntity.class,d.getBoundingBox().inflate(6),
     m->enemy(d,m)&&d.distanceToSqr(m)<=36&&d.hasLineOfSight(m))){
   e.hurtServer(level,source,(float)d.getAttributeValue(Attributes.ATTACK_DAMAGE));
   shards(level,e);chill(e,d,70);
  }
  return true;
 }
}
