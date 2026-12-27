package draconic_dominion;
import static draconic_dominion.Blood.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
final class Powers {
 static class State {
  boolean jump,used,armed;
  int defianceTick=-1;
  java.lang.ref.WeakReference<DamageSource> defianceHit;
  int crouch,expiry,blink,resist,arc;
 }
 static final Map<Player,State> states=new WeakHashMap<>();
 static final Map<LivingEntity,Integer> burning=new WeakHashMap<>();
 static State state(Player p){return states.computeIfAbsent(p,k->new State());}
 static int count(Player p,Blood b){
  int n=0;for(var slot:SLOTS)if(of(p.getItemBySlot(slot))==b)n++;return n;
 }
 static Blood full(Player p){
  Blood b=of(p.getItemBySlot(EquipmentSlot.HEAD));return b!=null&&count(p,b)==4?b:null;
 }
 static boolean peace(Player p,Stormveil.Dragon d){
  return full(p)==GLIMMERSTONE&&Math.floorMod(p.getUUID().hashCode()^d.getUUID().hashCode(),4)!=0;
 }
 static void adjust(Player p,Holder<Attribute> attr,double value){
  var a=p.getAttribute(attr);if(a==null)return;
  var id=key("infusion");var m=a.getModifier(id);
  if(value==0){if(m!=null)a.removeModifier(id);}
  else if(m==null||m.amount()!=value)a.addOrUpdateTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
 }
 static void heal(LivingHealEvent e){if(e.getEntity() instanceof Player p)e.setAmount(e.getAmount()*(1+.05f*count(p,BRIARWOOD)));}
 static void incoming(LivingIncomingDamageEvent e){
  var s=e.getSource();float a=e.getAmount();
  if(e.getEntity() instanceof ServerPlayer p){
   State st=state(p);
   st.defianceTick=full(p)==GRAVECREST?p.tickCount:-1;
   st.defianceHit=st.defianceTick>=0?new java.lang.ref.WeakReference<>(s):null;
   if(Grave.undead(s.getEntity()))a*=1-.05*count(p,GRAVECREST);
   if(s.is(DamageTypeTags.IS_FIRE)){
    int n=count(p,CINDERMAW);if(n==4){e.setCanceled(true);p.clearFire();return;}a*=1-.15*n;
   }
   if(Frost.cold(s))a*=1-.15*count(p,RIMEFANG);
   if(s.is(DamageTypeTags.IS_EXPLOSION))a*=1-.1*count(p,DOOMSCALE);
   if(s.is(DamageTypeTags.IS_FALL)&&full(p)==GALEWING)a*=.5;
   boolean poison=Venom.immune(s)||s.is(NeoForgeMod.POISON_DAMAGE)||s.is(DamageTypes.MAGIC)&&p.hasEffect(MobEffects.POISON)&&s.getEntity()==null;
   boolean magic=s.is(Nightmare.MAGIC)||s.is(Nightmare.BREATH)||s.is(Rift.VOID)||s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC);
   if(poison)a*=1-.15*count(p,VENOMQUILL);
   else if(magic)a*=1-.10*count(p,NULLWYRM);
   else if(s.is(DamageTypeTags.IS_PROJECTILE)||s.is(DamageTypeTags.IS_PLAYER_ATTACK)||s.is(DamageTypes.MOB_ATTACK)||s.is(DamageTypes.MOB_ATTACK_NO_AGGRO)||s.is(DamageTypes.STING))a*=1-.05*count(p,STONEHORN);
  }
  if(s.getEntity() instanceof ServerPlayer p){
   if(Nightmare.night(p.level()))a*=1+.05*count(p,DREADWING);
   if(melee(s)&&full(p)==BOGMAW&&state(p).armed)a*=1.75;
  }
  if(a!=e.getAmount())e.setAmount(a);
 }
 static boolean melee(DamageSource s){return s.getEntity()==s.getDirectEntity()&&(s.is(DamageTypeTags.IS_PLAYER_ATTACK)||s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypeTags.IS_MACE_SMASH));}
 static void after(LivingDamageEvent.Post e){
  if(e.getHealthDamage()<=0||!(e.getEntity().level() instanceof ServerLevel l))return;
  var t=e.getEntity();var s=e.getSource();
  if(t instanceof ServerPlayer defender){
   var b=full(defender);
   if(b==RIMEFANG&&s.getDirectEntity() instanceof LivingEntity enemy&&enemy!=t)enemy.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,60,1),t);
   if(b==STONEHORN&&defender.getHealth()<=defender.getMaxHealth()*.30&&state(defender).resist<=defender.tickCount){
    state(defender).resist=defender.tickCount+600;defender.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,100,1));
   }
  }
  if(!(s.getEntity() instanceof ServerPlayer p)||!melee(s)||p==t||p.isAlliedTo(t))return;
  var b=full(p);if(b==null)return;
  var st=state(p);
  switch(b){
   case DREADWING->p.heal(Math.min(4,e.getHealthDamage()*.15f));
   case BOGMAW->{if(st.armed){st.armed=false;st.crouch=0;}}
   case VENOMQUILL->{if(p.getRandom().nextInt(4)==0&&t.isAlive())t.addEffect(new MobEffectInstance(MobEffects.POISON,80,0),p);}
   case DOOMSCALE->{if(p.getRandom().nextInt(4)==0&&!t.fireImmune()&&t.isAlive()){t.igniteForSeconds(4);burning.put(t,t.tickCount+80);}}
   case STORMVEIL->{if(st.arc<=p.tickCount&&p.getRandom().nextInt(4)==0){
    st.arc=p.tickCount+30;int jumps=0;
    for(var enemy:l.getEntitiesOfClass(Mob.class,t.getBoundingBox().inflate(5))){
     if(enemy==t||!enemy.isAlive()||p.isAlliedTo(enemy)||enemy.distanceToSqr(t)>25||!t.hasLineOfSight(enemy)
       ||!(enemy instanceof net.minecraft.world.entity.monster.Enemy||enemy.getTarget()==p))continue;
     for(int i=0;i<12;i++){Vec3 q=t.getEyePosition().lerp(enemy.getEyePosition(),i/12.);l.sendParticles(ParticleTypes.ELECTRIC_SPARK,q.x,q.y,q.z,2,.04,.04,.04,.02);}
     enemy.hurtServer(l,p.damageSources().indirectMagic(p,p),5);
     if(++jumps==3)break;
    }
   }}
   default->{}
  }
 }
 static void soul(EntityTickEvent.Post event){
  if(burning.isEmpty()||!(event.getEntity() instanceof LivingEntity t)||!(t.level() instanceof ServerLevel l))return;
  Integer until=burning.get(t);if(until==null)return;
  if(t.tickCount>=until||!t.isOnFire()||!t.isAlive()){burning.remove(t);return;}
  if(t.tickCount%3==0)l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,t.getX(),t.getY()+.8,t.getZ(),6,.35,.5,.35,.02);
  if((until-t.tickCount)%20==0)t.hurtServer(l,t.damageSources().inFire(),2);
 }
 static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!p.isAlive())return;
  ServerLevel l=p.level();
  var st=state(p);var b=full(p);int now=p.tickCount;
  if(now%5==0){
   adjust(p,Attributes.ATTACK_SPEED,.05*count(p,STORMVEIL));
   adjust(p,Attributes.MAX_HEALTH,.05*count(p,GLIMMERSTONE));
   adjust(p,NeoForgeMod.SWIM_SPEED,.10*count(p,TIDEBREAKER));
   var slow=p.getEffect(MobEffects.SLOWNESS);
   double penalty=slow==null?0:Math.min(.95,.15*(slow.getAmplifier()+1));
   adjust(p,Attributes.MOVEMENT_SPEED,(1+.05*count(p,GALEWING))*(1+.1*count(p,BOGMAW)*penalty/(1-penalty))-1);
   if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
  }
  boolean down=p.getLastClientInput().jump(),pressed=down&&!st.jump;st.jump=down;
  if(p.onGround()||p.isInWater())st.used=false;
  if(b!=BOGMAW){st.armed=false;st.crouch=0;}
  if(b==null||p.isSpectator())return;
  if(now%24==0&&!p.isInvisible())l.sendParticles(new DustParticleOptions(b.rgb,.75f),p.getX(),p.getY()+.85,p.getZ(),3,.27,.42,.27,.02);
  switch(b){
   case CINDERMAW->p.clearFire();
   case BRIARWOOD->{if(now%80==0&&p.onGround()){
    var ground=l.getBlockState(p.blockPosition().below());
    if(ground.is(Blocks.GRASS_BLOCK)||ground.is(Blocks.PODZOL)||ground.is(Blocks.MYCELIUM)||ground.is(BlockTags.DIRT)||ground.is(BlockTags.SAND)||ground.is(BlockTags.BASE_STONE_OVERWORLD)||ground.is(Blocks.MOSS_BLOCK))p.heal(1);
   }}
   case TIDEBREAKER->{if(p.isUnderWater()&&now%20==0){
    p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,42,0,true,false,false));
    p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,240,0,true,false,false));
   }}
   case BOGMAW->{
    if(p.isShiftKeyDown()){if(++st.crouch==20){st.armed=true;p.sendOverlayMessage(Component.literal("Ambush ready"));}st.expiry=now+40;}
    else {st.crouch=0;if(now>st.expiry)st.armed=false;}
   }
   case GALEWING->{if(pressed&&!p.onGround()&&!p.isInLiquid()&&!p.isPassenger()&&!p.isFallFlying()&&!p.getAbilities().flying&&!st.used){
    st.used=true;Vec3 v=p.getDeltaMovement();p.setDeltaMovement(v.x,.52,v.z);p.syncVelocity=true;p.resetFallDistance();
    l.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY(),p.getZ(),10,.25,.08,.25,.03);
   }}
   case NULLWYRM->{if(pressed&&p.getLastClientInput().shift()&&!p.isPassenger()&&!p.isSleeping()){
    if(now<st.blink)p.sendOverlayMessage(Component.literal("Void Shift • "+((st.blink-now+19)/20)+"s"));
    else if(blink(l,p))st.blink=now+160;
   }}
   default->{}
  }
 }
 static boolean blink(ServerLevel l,ServerPlayer p){
  Vec3 dir=p.getLookAngle();Vec3 end=null;
  for(int i=1;i<=32;i++){
   Vec3 delta=dir.scale(i*.25);var box=p.getBoundingBox().move(delta);
   if(!Sea.loaded(l,box)||!l.noCollision(p,box)||l.containsAnyLiquid(box))break;
   if(i>=4)end=p.position().add(delta);
  }
  if(end==null)return false;
  l.sendParticles(ParticleTypes.PORTAL,p.getX(),p.getY()+1,p.getZ(),24,.35,.5,.35,.08);
  p.teleportTo(end.x,end.y,end.z);p.resetFallDistance();p.playSound(SoundEvents.ENDERMAN_TELEPORT,.8f,1.3f);return true;
 }
}
