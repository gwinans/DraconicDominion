package draconic_dominion;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import draconic_dominion.Stormveil.Dragon;

final class Grave {
 static final String DEFY="draconic_dominion_death_defiance_until";
 static final class Grasp extends MobEffect {
  Grasp(){
   super(MobEffectCategory.HARMFUL,0x48dfcd);
   for(var attr:List.of(Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH))
    addAttributeModifier(attr,Blood.key("grave_grasp"),-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  }
 }
 static boolean undead(Entity e){
  return e!=null&&(e.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)||e instanceof Dragon d&&d.grave());
 }
 static boolean immune(DamageSource s){
  return Venom.immune(s)||s.is(net.neoforged.neoforge.common.NeoForgeMod.POISON_DAMAGE)||s.is(DamageTypes.WITHER);
 }
 static float damage(Dragon d,DamageSource s,float amount){
  var weapon=s.getWeaponItem();
  boolean smite=weapon!=null&&EnchantmentHelper.getItemEnchantmentLevel(d.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SMITE),weapon)>0;
  return amount*(s.is(DamageTypeTags.IS_PROJECTILE)?.5f:1)*(smite||s.is(DamageTypeTags.IS_FIRE)?1.5f:1);
 }
 static void copyCooldown(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event){
  var old=((net.neoforged.neoforge.common.extensions.IEntityExtension)event.getOriginal()).getPersistentData();
  long until=old.getLongOr(DEFY,0);
  if(until>0)((net.neoforged.neoforge.common.extensions.IEntityExtension)event.getEntity()).getPersistentData().putLong(DEFY,until);
 }
 static void death(LivingDeathEvent event){
  var e=event.getEntity();
  if(!(e.level() instanceof ServerLevel l)||event.getSource().is(DamageTypes.GENERIC_KILL)||event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD))return;
  if(e instanceof Dragon d&&d.grave()&&!d.reassembled){
   d.reassembled=true;
   e.setHealth(e.getMaxHealth()*.25f);
   e.playSound(SoundEvents.SKELETON_HORSE_AMBIENT,2,.65f);
   l.sendParticles(dust(),e.getX(),e.getY()+2,e.getZ(),95,1.5,1.8,1.5,.26);
  }else if(e instanceof ServerPlayer p){
   // During a lethal hit the armor may break before the death hook runs.
   var st=Powers.state(p);
   if(Powers.full(p)!=Blood.GRAVECREST&&(st.defianceTick!=p.tickCount||st.defianceHit==null||st.defianceHit.get()!=event.getSource()))return;
   var data=((net.neoforged.neoforge.common.extensions.IEntityExtension)p).getPersistentData();
   if(l.getGameTime()<data.getLongOr(DEFY,0))return;
   data.putLong(DEFY,l.getGameTime()+12000L);
   p.setHealth(4);p.sendOverlayMessage(Component.literal("Death's Defiance • 10 minute cooldown"));
   p.playSound(SoundEvents.TOTEM_USE,.7f,.7f);
  }else return;
  event.setCanceled(true);e.clearFire();e.resetFallDistance();e.damageCooldownTime=20;
  l.sendParticles(ParticleTypes.SOUL,e.getX(),e.getY()+e.getBbHeight()*.45,e.getZ(),46,.85,1,.85,.12);
 }
 static void harvest(ServerLevel l,Dragon d,LivingEntity victim){
  if(!d.isAlive()||victim==d||undead(victim)||victim.getType()==EntityTypes.ARMOR_STAND)return;
  d.heal(d.getMaxHealth()*.10f);
  Vec3 a=victim.getEyePosition(),b=d.position().add(0,2.75,0);
  for(int i=0;i<16;i++){var v=a.lerp(b,i/16.);l.sendParticles(ParticleTypes.SOUL,v.x,v.y,v.z,2,.12,.12,.12,.02);}
 }
 // A stable roll per rare site. Nearby loaded fossil sections improve it from 1/3 to 1.
 static boolean site(ServerLevel l,int cx,int cz){
  if(!Nightmare.night(l))return false;
  if(new SplittableRandom(l.getSeed()^WildSite.key(cx,cz)^0x67BA29L).nextInt(3)==0)return true;
  for(int x=cx-1;x<=cx+1;x++)for(int z=cz-1;z<=cz+1;z++){
   var chunk=l.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
   for(var section:chunk.getSections())if(!section.hasOnlyAir()&&section.maybeHas(s->s.is(Blocks.BONE_BLOCK)))return true;
  }
  return false;
 }
 static BlockParticleOption dust(){return new BlockParticleOption(ParticleTypes.BLOCK,Blocks.BONE_BLOCK.defaultBlockState());}
 static boolean enemy(Dragon d,LivingEntity t){
  return t!=d&&Vortex.vulnerable(t)&&!d.isAlliedTo(t)&&!Factions.spare(d,t)&&!t.isPassenger();
 }
 static Vec3 clip(Entity e,Vec3 from,Vec3 to){
  return e.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e)).getLocation();
 }
 static void barrage(ServerLevel l,Dragon d,Vec3 throat,Vec3 aim){
  var direction=aim.subtract(throat).normalize();
  Vec3 muzzle=throat.add(direction.scale(Math.min(7.3,throat.distanceTo(aim)*.65)));
  if(clip(d,throat,muzzle).distanceToSqr(muzzle)>.001)return;
  d.playSound(SoundEvents.SKELETON_SHOOT,2,.54f);
  var hits=new HashSet<UUID>();
  for(int i=-4;i<=4;i++){
   var v=direction.yRot(i*.095f).add(0,i%2*.046,0).normalize().scale(1.32);
   Vortex.bone(l,d,muzzle,v,hits);
  }
 }
 static void fragment(ServerLevel l,Vortex f,Dragon d,Vec3 step,Set<UUID> hits){
  Vec3 a=f.position(),b=a.add(step);
  if(f.tickCount>18||!l.hasChunkAt(BlockPos.containing(b))||!l.getWorldBorder().isWithinBounds(b)){f.discard();return;}
  Vec3 stop=clip(f,a,b);LivingEntity hit=null;double closest=a.distanceToSqr(stop)+.0001;
  for(var t:l.getEntitiesOfClass(LivingEntity.class,new AABB(a,stop).inflate(.22),e->enemy(d,e))){
   var box=t.getBoundingBox().inflate(.17);
   var pt=box.contains(a)?a:box.clip(a,stop).orElse(null);
   if(pt!=null&&pt.distanceToSqr(a)<closest){hit=t;closest=pt.distanceToSqr(a);}
  }
  if(hit!=null||stop.distanceToSqr(b)>.0001){
   if(hit!=null&&hits.add(hit.getUUID()))hit.hurtServer(l,d.damageSources().mobProjectile(f,d),(float)(d.getAttributeValue(Attributes.ATTACK_DAMAGE)*.68));
   l.sendParticles(dust(),stop.x,stop.y,stop.z,7,.12,.12,.12,.05);f.discard();return;
  }
  f.setPos(b);l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,b.x,b.y,b.z,1,.03,.03,.03,.01);
 }
 static void erupt(ServerLevel l,Dragon d,LivingEntity target){
  var at=target.position();
  for(int i=0;i<7;i++){
   double angle=i*Math.PI/3;
   Vec3 a=i==0?at:at.add(1.65*Math.cos(angle),0,1.65*Math.sin(angle));
   if(!l.hasChunkAt(BlockPos.containing(a)))continue;
   var h=l.clip(new ClipContext(a.add(0,1,0),a.add(0,-3,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,d));
   if(h.getType()!=HitResult.Type.BLOCK||h.getDirection()!=net.minecraft.core.Direction.UP)continue;
   var q=h.getLocation();
   if(!l.getFluidState(BlockPos.containing(q.add(0,.1,0))).isEmpty()||!l.getWorldBorder().isWithinBounds(q))continue;
   Vortex.hand(l,d,q);l.sendParticles(dust(),q.x,q.y+.1,q.z,9,.34,.15,.34,.06);
  }
  d.playSound(SoundEvents.SKELETON_AMBIENT,1.8f,.55f);
 }
 static void grasp(ServerLevel l,Vortex f,Dragon d){
  if(f.tickCount>=37){f.discard();return;}
  if(f.tickCount!=7)return;
  for(var t:l.getEntitiesOfClass(LivingEntity.class,f.getBoundingBox(),e->enemy(d,e))){
   if(t.hasEffect(Stormveil.GRASP)||Math.abs(t.getY()-f.getY())>.8)continue;
   var a=f.position().add(0,.45,0);var b=t.getBoundingBox().getCenter();
   if(clip(f,a,b).distanceToSqr(b)>.001)continue;
   if(t.addEffect(new MobEffectInstance(Stormveil.GRASP,30,0,false,false,true),d)){
    Vortex.blow(t,Vec3.ZERO);
    t.hurtServer(l,d.damageSources().mobAttack(d),(float)(d.getAttributeValue(Attributes.ATTACK_DAMAGE)*.30));
   }
  }
 }
}
