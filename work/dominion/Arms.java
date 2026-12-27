package draconic_dominion;

import static draconic_dominion.Blood.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;

final class Arms {
 static final String MARK="draconic_dominion_shot";
 static final String[] NAMES={"Thunderstrike","Entanglement","Inferno","Earthshatter","Tempest","Frostbite","Undertow","Virulence","Corrosion","Soulreaper","Hellburst","Voidrend","Necromancy","Prismatic Edge"};
 static final String[] TIPS={
  "Every fifth hit calls lightning",
  "Roots for 2s • 20% melee, guaranteed ranged",
  "Ignites for 5s • burning kills explode",
  "Charged hits can erupt stone spikes",
  "Knocks back and can launch enemies",
  "Three hits freeze for 2 seconds",
  "Pulls foes together • +25% underwater",
  "Stacks poison up to level III",
  "Reduces armor by 30% for 8 seconds",
  "Leeches 10% • kills heal one extra heart",
  "15% chance of a soul-fire blast",
  "15% chance of armor-piercing damage",
  "25% chance to raise a guard on kill",
  "30% chance to unleash a random element"
 };
 static String name(Blood b){return NAMES[b.ordinal()];}
 static void tip(java.util.List<Component> tips,Blood b,boolean weapon){
  tips.add(Component.literal((weapon?b.label+" • ":"Weapon • ")+name(b)).withColor(b.rgb));
  if(weapon)tips.add(Component.literal(TIPS[b.ordinal()]).withColor(0xded7ef));
 }
 static final java.util.regex.Pattern WEAPONS=java.util.regex.Pattern.compile("minecraft:((wooden|stone|copper|iron|golden|diamond|netherite)_(axe|sword|spear)|mace|trident|bow|crossbow)");
 static boolean weapon(ItemStack s){
  if(s.isEmpty())return false;
  String k=BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
  return WEAPONS.matcher(k).matches();
 }
 static Blood element(ItemStack s){
  if(s==null||s.isEmpty())return null;
  var a=s.get(DataComponents.ITEM_MODEL);
  if(a==null||!a.getNamespace().equals("draconic_dominion")||!a.getPath().startsWith("arms/"))return null;
  int end=a.getPath().indexOf('/',5);
  if(end<6||!weapon(s))return null;
  String k=a.getPath().substring(5,end);
  for(var b:ALL)if(b.id.equals(k))return b;
  return null;
 }
 static ItemStack infuse(ItemStack s,Blood b){
  var out=s.copy();
  var id=BuiltInRegistries.ITEM.getKey(s.getItem());
  out.set(DataComponents.ITEM_MODEL,b==null?id:key("arms/"+b.id+"/"+id.getPath()));
  return out;
 }
 static void register(){
  var bus=NeoForge.EVENT_BUS;
  bus.addListener(Arms::launch);bus.addListener(Arms::trail);bus.addListener(Arms::impact);
  bus.addListener(Arms::attack);bus.addListener(Arms::strike);bus.addListener(Arms::kill);
  bus.addListener(Arms::playerTick);bus.addListener(Arms::boost);
 }
 static class State {
  int hits,attackAt=-1,primary;
  boolean charged;
  long[] next=new long[Blood.ALL.length];
  UUID last;
  int frost,poison;
  long frostEnd,poisonEnd;
  boolean swinging;
  boolean ready(Blood b,long now,int ticks){
   if(now<next[b.ordinal()])return false;
   next[b.ordinal()]=now+ticks;return true;
  }
 }
 static final Map<ServerPlayer,State> states=new WeakHashMap<>();
 static State state(ServerPlayer p){return states.computeIfAbsent(p,k->new State());}
 static final Map<LivingEntity,Scorch> scorched=new WeakHashMap<>();
 record Scorch(UUID player,long until){}
 static final Map<Projectile,Blood> shots=new WeakHashMap<>();
 static void launch(EntityJoinLevelEvent e){
  if(!(e.getLevel() instanceof ServerLevel)||!(e.getEntity() instanceof Projectile q)||!(q instanceof AbstractArrow||q instanceof FireworkRocketEntity))return;
  var data=((IEntityExtension)q).getPersistentData();
  if(e.loadedFromDisk()){
   String id=data.getStringOr(MARK,"");for(var b:ALL)if(b.id.equals(id))shots.put(q,b);return;
  }
  if(!(q.getOwner() instanceof ServerPlayer p))return;
  Blood b=null;
  if(q instanceof AbstractArrow a)b=element(a.getWeaponItem());
  else if(q instanceof FireworkRocketEntity r&&r.isShotAtAngle()){
   var main=p.getMainHandItem();var off=p.getOffhandItem();
   b=element(main.is(Items.CROSSBOW)?main:off.is(Items.CROSSBOW)?off:null);
  }
  if(b!=null){shots.put(q,b);data.putString(MARK,b.id);}
 }
 static void attack(AttackEntityEvent e){
  if(e.getEntity() instanceof ServerPlayer p){
   var st=state(p);st.attackAt=p.tickCount;st.primary=e.getTarget().getId();
   st.charged=p.getAttackStrengthScale(.5f)>=.99f;
  }
 }
 static boolean charged(ServerPlayer p,DamageSource s,LivingEntity t){
  if(s.getDirectEntity() instanceof AbstractArrow a)return a instanceof ThrownTrident||a.isCritArrow()||a.getWeaponItem()!=null&&a.getWeaponItem().is(Items.CROSSBOW);
  if(s.getDirectEntity() instanceof FireworkRocketEntity)return true;
  var st=state(p);
  return st.attackAt==p.tickCount?st.primary==t.getId()&&st.charged:p.getAttackStrengthScale(.5f)>=.99f;
 }
 static Blood source(ServerPlayer p,DamageSource s){
  if(s.getDirectEntity() instanceof Projectile q)return shots.get(q);
  if(s.getDirectEntity()!=p||!(Powers.melee(s)||s.is(DamageTypes.SPEAR)))return null;
  var stack=s.getWeaponItem();return element(stack==null?p.getMainHandItem():stack);
 }
 static boolean friend(ServerPlayer p,LivingEntity t){
  if(t==p||p.isAlliedTo(t)||t.isAlliedTo(p)||t instanceof BoneGuard||t instanceof Player other&&(!p.canHarmPlayer(other)||other.isCreative()||other.isSpectator()))return true;
  if(t instanceof OwnableEntity pet&&pet.getOwnerReference()!=null)return true;
  return false;
 }
 static void boost(LivingIncomingDamageEvent e){
  var s=e.getSource();
  if(s.getEntity() instanceof ServerPlayer p&&p.isUnderWater()&&source(p,s)==TIDEBREAKER&&!friend(p,e.getEntity()))e.setAmount(e.getAmount()*1.25f);
 }
 static void trail(EntityTickEvent.Post event){
  if(!(event.getEntity() instanceof Projectile q)||!(q.level() instanceof ServerLevel l)||q.getDeltaMovement().lengthSqr()<.01)return;
  Blood b=shots.get(q);if(b==null)return;
  var a=q.position();
  dust(l,b,a,2,.06);
  if(b==GRAVECREST)l.sendParticles(q.tickCount%2==0?ParticleTypes.SOUL:new ItemParticleOption(ParticleTypes.ITEM,Items.BONE),a.x,a.y,a.z,1,.03,.03,.03,.002);
 }
 static void playerTick(PlayerTickEvent.Post event){
  if(!(event.getEntity() instanceof ServerPlayer p)||p.isSpectator())return;
  var st=state(p);boolean swing=p.isSwinging();
  if(swing&&!st.swinging){
   var b=element(p.getMainHandItem());
   if(b!=null){
    var forward=p.getLookAngle();var right=Vec3.directionFromRotation(0,p.getYRot()+90);
    for(int i=-3;i<=3;i++)dust(p.level(),b,p.getEyePosition().add(forward.scale(1.15-.04*i*i)).add(right.scale(.22*i)).add(0,-.28+.06*i,0),1,.03);
   }
  }
  st.swinging=swing;
 }
 static void dust(ServerLevel l,Blood b,Vec3 a,int n,double size){
  l.sendParticles(new DustParticleOptions(b.rgb,.95f),a.x,a.y,a.z,n,size,size,size,.01);
 }
 static void sound(ServerLevel l,Vec3 a,SoundEvent s,float pitch){
  l.playSound(null,a.x,a.y,a.z,s,SoundSource.PLAYERS,.63f,pitch);
 }
 static List<LivingEntity> near(ServerPlayer p,Vec3 v,double r){
  return p.level().getEntitiesOfClass(LivingEntity.class,new AABB(v,v).inflate(r),t->{
   if(!Vortex.vulnerable(t)||friend(p,t)||t.getType()==EntityTypes.ARMOR_STAND||t.getBoundingBox().getCenter().distanceToSqr(v)>r*r)return false;
   Vec3 center=t.getBoundingBox().getCenter();return Grave.clip(p,v,center).distanceToSqr(center)<.001;
  });
 }
 static ResourceKey<DamageType> keyDamage(String kind){return ResourceKey.create(Registries.DAMAGE_TYPE,key(kind));}
 static void hit(ServerPlayer p,LivingEntity t,String kind,float amount){
  if(!t.isAlive()||friend(p,t))return;
  var type=keyDamage(kind);
  t.hurtServer(p.level(),new DamageSource(p.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type),p),amount);
 }
 static void blast(ServerPlayer p,Vec3 at,boolean soul){
  var l=p.level();
  l.sendParticles(ParticleTypes.EXPLOSION,at.x,at.y,at.z,1,.05,.05,.05,0);
  l.sendParticles(soul?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.FLAME,at.x,at.y,at.z,38,.7,.55,.7,.1);
  sound(l,at,SoundEvents.GENERIC_EXPLODE.value(),soul?.68f:1.28f);
  for(var mob:near(p,at,3.5)){
   hit(p,mob,soul?"hellburst":"inferno_blast",soul?6:4);
   if(mob.isAlive()){var push=mob.position().subtract(at).horizontal().normalize().scale(.42);mob.push(push.x,.23,push.z);mob.syncVelocity=true;}
  }
 }
 static void roots(ServerPlayer p,LivingEntity mob){
  if(!mob.isAlive()||friend(p,mob))return;
  var l=p.level();var a=mob.position();
  mob.addEffect(new MobEffectInstance(Stormveil.GRASP,40,0,false,false,false),p);
  Vortex.blow(mob,Vec3.ZERO);
  var vine=new Bramble(Stormveil.VINES.get(),l);vine.weaponRoot=true;vine.setPos(a);l.addFreshEntity(vine);
  sound(l,a,SoundEvents.BONE_MEAL_USE,.77f);
 }
 static void spikes(ServerPlayer p,Vec3 a){
  var l=p.level();sound(l,a,SoundEvents.POINTED_DRIPSTONE_LAND,.84f);
  for(int i=0;i<7;i++){
   var v=i==0?a:a.add(2*Math.cos(i*Math.PI/3),0,2*Math.sin(i*Math.PI/3));
   var r=l.clip(new ClipContext(v.add(0,1,0),v.add(0,-3,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
   if(r.getType()!=HitResult.Type.BLOCK||r.getDirection()!=net.minecraft.core.Direction.UP)continue;
   var spike=new Bramble(Stormveil.SPIKES.get(),l);spike.setPos(r.getLocation());l.addFreshEntity(spike);
  }
  for(var mob:near(p,a,3.1))if(mob.onGround()){hit(p,mob,"earthshatter",5);mob.push(0,.48,0);mob.syncVelocity=true;}
 }
 static void impact(ProjectileImpactEvent event){
  var q=event.getProjectile();
  if(!(q.level() instanceof ServerLevel l)||!(event.getRayTraceResult() instanceof BlockHitResult block)||!(q.getOwner() instanceof ServerPlayer p))return;
  Blood b=shots.get(q);if(b==null)return;
  Vec3 a=block.getLocation().add(Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i()).scale(.15));
  dust(l,b,a,9,.18);
  if(b==BRIARWOOD&&state(p).ready(b,l.getGameTime(),40))for(var t:near(p,a,2.3))roots(p,t);
  if(b==CINDERMAW&&q instanceof AbstractArrow arrow&&arrow.getWeaponItem()!=null&&arrow.getWeaponItem().is(Items.CROSSBOW)&&state(p).ready(b,l.getGameTime(),30))blast(p,a,false);
 }
 static void strike(LivingDamageEvent.Post e){
  if(e.getHealthDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
  var s=e.getSource();Blood b=source(p,s);var mob=e.getEntity();
  if(b==null||friend(p,mob)||mob.getType()==EntityTypes.ARMOR_STAND)return;
  var st=state(p);if(!mob.getUUID().equals(st.last)){st.last=mob.getUUID();st.frost=st.poison=0;}
  var l=p.level();var a=mob.getBoundingBox().getCenter();
  boolean projectile=s.getDirectEntity() instanceof Projectile;
  boolean bolt=s.getDirectEntity() instanceof AbstractArrow arrow&&arrow.getWeaponItem()!=null&&arrow.getWeaponItem().is(Items.CROSSBOW);
  dust(l,b,a,8,.22);
  apply(p,mob,b,charged(p,s,mob),projectile,bolt,false,e.getHealthDamage());
 }
 static final Blood[] PRISM={STORMVEIL,BRIARWOOD,CINDERMAW,STONEHORN,GALEWING,RIMEFANG,TIDEBREAKER,VENOMQUILL,BOGMAW,DREADWING,DOOMSCALE,NULLWYRM};
 static void apply(ServerPlayer p,LivingEntity t,Blood b,boolean strong,boolean ranged,boolean bolt,boolean prism,float dealt){
  var l=p.level();var a=t.getBoundingBox().getCenter();var st=state(p);var rng=p.getRandom();long now=l.getGameTime();
  switch(b){
   case VENOMQUILL,BOGMAW -> sound(l,a,SoundEvents.SLIME_ATTACK,b==BOGMAW?.65f:1.45f);
   case CINDERMAW -> sound(l,a,SoundEvents.FIRECHARGE_USE,1.45f);
   case DREADWING -> sound(l,a,SoundEvents.SCULK_CLICKING,.72f);
   default -> {}
  }
  switch(b){
   case STORMVEIL->{
    if(!prism&&++st.hits<5)return;
    if(!prism)st.hits=0;
    var flash=EntityTypes.LIGHTNING_BOLT.create(l,EntitySpawnReason.COMMAND);
    if(flash!=null){flash.setVisualOnly(true);flash.setCause(p);flash.setPos(t.position());l.addFreshEntity(flash);}
    hit(p,t,"thunderstrike",8);
   }
   case BRIARWOOD->{if((prism||ranged||rng.nextInt(5)==0)&&st.ready(b,now,50))roots(p,t);}
   case CINDERMAW->{
    if(t.isAlive()&&!t.fireImmune()){t.igniteForSeconds(5);scorched.put(t,new Scorch(p.getUUID(),now+105));}
    if(bolt&&st.ready(b,now,30))blast(p,a,false);
   }
   case STONEHORN->{if((prism||strong&&rng.nextInt(4)==0)&&st.ready(b,now,45))spikes(p,a);}
   case GALEWING->{
    boolean up=(prism||rng.nextInt(5)==0)&&st.ready(b,now,45);
    Vec3 v=t.position().subtract(p.position()).horizontal().normalize().scale(.65);
    t.push(v.x,up?.85:.14,v.z);t.syncVelocity=true;sound(l,a,SoundEvents.BREEZE_SHOOT,1.35f);
   }
   case RIMEFANG->{
    if(now>=st.frostEnd)st.frost=0;
    st.frostEnd=now+80;
    if(prism||++st.frost>=3){
     st.frost=0;
     if(st.ready(b,now,65)&&t.canFreeze()){
      t.addEffect(new MobEffectInstance(Stormveil.GRASP,40,0,false,false,false),p);
      Vortex.blow(t,Vec3.ZERO);t.setTicksFrozen(t.getTicksRequiredToFreeze());
      l.sendParticles(ParticleTypes.SNOWFLAKE,a.x,a.y,a.z,28,.42,.65,.42,.05);
      sound(l,a,SoundEvents.AMETHYST_BLOCK_RESONATE,.83f);
     }
    }else t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,32,0),p);
   }
   case TIDEBREAKER->{
    if(!st.ready(b,now,20))return;
    for(var mob:near(p,a,5))if(mob!=t&&(mob instanceof Enemy||mob instanceof Player||mob instanceof Mob m&&m.getTarget()==p)){
     var v=a.subtract(mob.getBoundingBox().getCenter()).normalize().scale(.7);
     Vortex.blow(mob,v.add(0,.13,0));
    }
    l.sendParticles(ParticleTypes.SPLASH,a.x,a.y,a.z,30,.8,.3,.8,.05);sound(l,a,SoundEvents.GENERIC_SPLASH,1.1f);
   }
   case VENOMQUILL->{
    if(now>=st.poisonEnd)st.poison=0;
    st.poisonEnd=now+100;st.poison=Math.min(3,st.poison+1);
    t.addEffect(new MobEffectInstance(MobEffects.POISON,100,st.poison-1),p);
   }
   case BOGMAW->t.addEffect(new MobEffectInstance(Stormveil.CORROSION,160,0),p);
   case DREADWING->p.heal(dealt*.10f);
   case DOOMSCALE->{if((prism||rng.nextInt(100)<15)&&st.ready(b,now,50))blast(p,a,true);}
   case NULLWYRM->{if((prism||rng.nextInt(100)<15)&&st.ready(b,now,30)){
    hit(p,t,"voidrend",6);l.sendParticles(ParticleTypes.REVERSE_PORTAL,a.x,a.y,a.z,24,.45,.65,.45,.03);
    sound(l,a,SoundEvents.ENDERMAN_TELEPORT,1.38f);
   }}
   case GLIMMERSTONE->{if(rng.nextInt(10)<3&&st.ready(b,now,24)){
    sound(l,a,SoundEvents.AMETHYST_BLOCK_CHIME,1.4f);Blood pick=PRISM[rng.nextInt(PRISM.length)];dust(l,pick,a,18,.48);
    apply(p,t,pick,true,ranged,bolt,true,dealt);
   }}
   case GRAVECREST->{}
  }
 }
 static void kill(LivingDeathEvent event){
  var mob=event.getEntity();if(!(mob.level() instanceof ServerLevel l)||mob instanceof BoneGuard||mob.getType()==EntityTypes.ARMOR_STAND)return;
  var s=event.getSource();var fire=scorched.remove(mob);
  ServerPlayer p=s.getEntity() instanceof ServerPlayer sp?sp:null;
  Blood b=p==null?null:source(p,s);
  if(b==null&&s.is(DamageTypeTags.IS_FIRE)&&!s.is(keyDamage("inferno_blast"))&&fire!=null&&fire.until>=l.getGameTime()){
   p=l.getServer().getPlayerList().getPlayer(fire.player);b=CINDERMAW;
  }
  if(p==null||p.level()!=l||!p.isAlive()||friend(p,mob))return;
  // Lethal strikes can dispatch death before the post-damage ignition.
  if(b==CINDERMAW&&(mob.isOnFire()||!mob.fireImmune()&&source(p,s)==CINDERMAW)&&state(p).ready(b,l.getGameTime(),30))blast(p,mob.getBoundingBox().getCenter(),false);
  if(b==DREADWING)p.heal(2);
  if(b==GRAVECREST&&p.getRandom().nextInt(4)==0&&state(p).ready(b,l.getGameTime(),40))BoneGuard.raise(p,mob.position());
 }
}
