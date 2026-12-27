package draconic_dominion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import draconic_dominion.Stormveil.Dragon;

// Encounters are local to loaded entities. Re-evaluate after a save or dimension change.
final class Factions {
 enum Clan { INFERNAL,TEMPEST,TIDAL,VERDANT,BLIGHT,ABYSSAL,PRISMATIC,DEATH }
 enum Bond { ALLIED,FRIENDLY,NEUTRAL,RIVAL,HOSTILE }
 static final String[] TABLE={"ARHHNFNR","RAFFNRNN","HFAFHNNN","HFFAHHFH","NNHHAFNN","FRNHFANF","NNNFNNAN","RNNHNFNA"};
 static Bond bond(Clan a,Clan b){
  return switch(TABLE[a.ordinal()].charAt(b.ordinal())){
   case 'A'->Bond.ALLIED;case 'F'->Bond.FRIENDLY;case 'N'->Bond.NEUTRAL;
   case 'R'->Bond.RIVAL;case 'H'->Bond.HOSTILE;default->throw new AssertionError();
  };
 }
 static Clan clan(Dragon d){
  if(d.grave())return Clan.DEATH;
  if(d.gem())return Clan.PRISMATIC;
  if(d.doom()||d.cinder())return Clan.INFERNAL;
  if(d.tide()||d.ice())return Clan.TIDAL;
  if(d.stone()||d.forest())return Clan.VERDANT;
  if(d.bog()||d.venom())return Clan.BLIGHT;
  if(d.dread()||d.wyrm())return Clan.ABYSSAL;
  return Clan.TEMPEST;
 }
 static Bond bond(Dragon a,Dragon b){if(a.grave()&&b.dread()||b.grave()&&a.dread())return Bond.ALLIED;return bond(clan(a),clan(b));}
 static boolean spare(Dragon a,LivingEntity e){
  if(!(e instanceof Dragon b))return false;
  return a==null||a==b||a.gem()||b.gem()||a.isAlliedTo(b)||bond(a,b)==Bond.ALLIED
    ||a.social.foe!=b&&b.social.foe!=a;
 }
 Dragon foe,rival,departing;
 Vec3 boundary;
 boolean controlled;
 LivingEntity assist;
 int cooldown,escape,aidUntil;
 Vec3 motion,face,away,center,offset;
 long start;
 boolean spread,air;
 static boolean near(Dragon a,LivingEntity b,double radius){
  return b!=null&&b.isAlive()&&!b.isRemoved()&&a.level()==b.level()&&a.distanceToSqr(b)<=radius*radius;
 }
 static boolean weak(Dragon a){return a.getHealth()<a.getMaxHealth()*.25f;}
 static boolean free(Dragon a){return a.isAlive()&&!a.isNoAi()&&!a.isPassenger()&&!a.isLeashed();}
 boolean idle(Dragon a){return !a.tame()&&free(a)&&foe==null&&rival==null&&a.getTarget()==null&&escape==0&&cooldown==0;}
 static boolean aura(ServerLevel l,LivingEntity e){
  return !l.getEntitiesOfClass(Dragon.class,e.getBoundingBox().inflate(48),
   g->g.gem()&&near(g,e,g.harmonyRadius())).isEmpty();
 }
 // One symmetric roll per pair per minute, never re-roll on each AI scan.
 static boolean calm(Bond b,int roll){return b==Bond.RIVAL||b==Bond.HOSTILE&&(roll&3)!=0;}
 static boolean truce(ServerLevel l,Dragon a,Dragon b){
  Bond kind=bond(a,b);
  return calm(kind,a.getUUID().hashCode()^b.getUUID().hashCode()^(int)(l.getGameTime()/1200))
      &&(aura(l,a)||aura(l,b));
 }
 static void heal(ServerLevel l,LivingEntity e){
  if(e.isAlive()&&e.getHealth()<e.getMaxHealth()){
   e.heal(1);l.sendParticles(ParticleTypes.HAPPY_VILLAGER,e.getX(),e.getY()+1,e.getZ(),3,.55,.35,.55,0);
  }
 }
 static void players(ServerLevel l){
  if(l.getGameTime()%200==0)for(var p:l.players())if(!p.isSpectator()&&aura(l,p))heal(l,p);
 }
 void clear(Dragon a){
  if(a.getTarget()==foe||a.getTarget()==assist)a.setTarget(null);
  departing=null;foe=null;assist=null;rival=null;motion=null;spread=false;
 }
 void disengage(Dragon a){
  Dragon b=rival!=null?rival:foe;
  clear(a);cooldown=160;
  if(b!=null&&(b.social.rival==a||b.social.foe==a)){
   b.social.clear(b);b.social.cooldown=160;
  }
 }
 void flee(Dragon a,LivingEntity b){
  boolean won=b instanceof Dragon d&&d.social.foe==a&&!weak(d)&&!d.hungryNow();
  disengage(a);
  // Chase a defeated opponent out of the territory without continuing to deal damage.
  if(won){
   Dragon victor=(Dragon)b;
   victor.social.departing=a;victor.social.boundary=a.position();
  }
  escape=140;cooldown=360;
  a.setTarget(null);a.setLastHurtByMob(null);
  away=a.position().subtract(b.position()).multiply(1,0,1).normalize();
  if(away.lengthSqr()<.1)away=new Vec3(1,0,0);
 }
 void fight(Dragon a,Dragon b){
  rival=null;spread=false;motion=null;foe=b;a.setTarget(b);
 }
 void hurt(ServerLevel l,Dragon a,LivingEntity e){
  if(a.tame()||a.gem()||!free(a)||e==a||!near(a,e,64)||!Vortex.vulnerable(e)||a.isAlliedTo(e))return;
  if(weak(a)||a.rank()==0){flee(a,e);}
  else if(!(e instanceof Dragon)&&escape==0){
   if(rival!=null||foe!=null)disengage(a);
   if(a.canAttack(e))a.setTarget(e);
  }
  for(Dragon ally:l.getEntitiesOfClass(Dragon.class,a.getBoundingBox().inflate(32))){
   if(ally==a||ally==e||!near(a,ally,32)||bond(a,ally)!=Bond.ALLIED||!ally.social.idle(ally)
      ||ally.rank()==0||weak(ally)||ally.hungryNow()||!near(ally,e,64)||ally.isAlliedTo(e)||!ally.canAttack(e))continue;
   if(e instanceof Dragon d){
    if(d.gem()||d.social.escape>0||d.rank()-ally.rank()>=2||truce(l,ally,d))continue;
    ally.social.fight(ally,d);
   }else{
    ally.social.assist=e;ally.social.aidUntil=ally.tickCount+200;ally.setTarget(e);
   }
  }
 }
 void challenge(Dragon a,Dragon b){
  rival=b;start=a.level().getGameTime();center=a.position().lerp(b.position(),.5);
  offset=a.position().subtract(center);a.playSound(SoundEvents.ENDER_DRAGON_GROWL,.85f,1.24f-.12f*a.rank());
 }
 void scan(ServerLevel l,Dragon a){
  Dragon best=null;double limit=48*48;
  for(Dragon b:l.getEntitiesOfClass(Dragon.class,a.getBoundingBox().inflate(48))){
   if(a==b||b.gem()||!Vortex.vulnerable(b)||!b.social.idle(b)||a.isAlliedTo(b)||!a.canAttack(b)||!b.canAttack(a))continue;
   Bond r=bond(a,b);double dist=a.distanceToSqr(b);
   if((r==Bond.HOSTILE||r==Bond.RIVAL&&dist<=32*32)&&dist<=limit&&a.hasLineOfSight(b)&&!truce(l,a,b)){
    best=b;limit=dist;
   }
  }
  if(best==null)return;
  Dragon small=a.rank()<best.rank()?a:best,big=small==a?best:a;
  int gap=big.rank()-small.rank();
  if(gap>=2||small.rank()==0||gap==1&&a.getRandom().nextBoolean()){
   small.social.flee(small,big);if(gap==2)small.social.escape=65;return;
  }
  if(weak(a)||a.hungryNow()){cooldown=80;return;}
  if(weak(best)||best.hungryNow()){best.social.cooldown=80;return;}
  if(bond(a,best)==Bond.RIVAL){challenge(a,best);best.social.challenge(best,a);}
  else{fight(a,best);best.social.fight(best,a);}
 }
 void steer(ServerLevel l,Dragon a,Vec3 step,Vec3 look,boolean flying){
  air=flying;face=look;motion=Vec3.ZERO;
  for(Vec3 v:new Vec3[]{step,new Vec3(0,.35,0),step.yRot(.9f),step.yRot(-.9f)}){
   var box=a.getBoundingBox().deflate(.001).expandTowards(v);
   if(box.maxY<l.getMaxY()&&l.getWorldBorder().isWithinBounds(box)&&Sea.loaded(l,box)
      &&l.noCollision(a,box)&&(!a.tide()||v.y>=0||Sea.afloat(l,box.move(0,-.7,0))||l.noCollision(a,box.move(0,-.7,0)))){
    motion=v;break;
   }
  }
 }
 void tick(ServerLevel l,Dragon a){
  motion=null;spread=false;
  if(!a.isAlive()||a.isNoAi()){
   if(foe!=null||rival!=null||assist!=null||departing!=null)disengage(a);
   escape=0;return;
  }
  long now=l.getGameTime();
  if(now%100==0&&a.getHealth()<a.getMaxHealth()&&(aura(l,a)
    ||now%200==0&&a.wellFed()&&a.getTarget()==null&&escape==0&&a.hurtTime==0))heal(l,a);
  if(a.tame()){if(!a.isPassenger())a.companion(l);return;}
  if(a.gem())return;
  if(cooldown>0)cooldown--;
  if(!free(a)){
   if(foe!=null||rival!=null||assist!=null||departing!=null)disengage(a);
   escape=0;return;
  }
  if(assist!=null){
   if(a.tickCount>=aidUntil||!near(a,assist,64)||!Vortex.vulnerable(assist)||a.getTarget()!=null&&a.getTarget()!=assist)clear(a);
   else if(a.getTarget()==null)a.setTarget(assist);
  }
  LivingEntity target=a.getTarget();
  if(target!=null&&weak(a)&&escape==0)flee(a,target);
  if(escape>0){
   escape--;a.setTarget(null);
   steer(l,a,away.scale(.49).add(0,escape>105?.29:0,0),away,true);return;
  }
  boolean scan=(a.tickCount+a.getId())%10==0;
  if(departing!=null){
   if(departing.social.escape<=0||!near(a,departing,64)||target!=null||weak(a)||a.hungryNow()
       ||departing.position().distanceToSqr(boundary)>=4096||scan&&truce(l,a,departing))departing=null;
   else{
    Vec3 dir=departing.position().subtract(a.position());
    steer(l,a,dir.normalize().scale(Math.min(.42,Math.max(0,(dir.length()-6)*.15))),dir,true);
    return;
   }
  }
  if(foe!=null||rival!=null){
   Dragon b=foe!=null?foe:rival;
   if(!near(a,b,64)||!free(b)||b.social.escape>0||target!=null&&target!=b||a.isAlliedTo(b)
        ||scan&&truce(l,a,b)){disengage(a);return;}
   if(weak(a)||a.hungryNow()){flee(a,b);return;}
   if(weak(b)||b.hungryNow()){b.social.flee(b,a);if(foe==b||rival==b)disengage(a);return;}
   if(foe!=null){if(target!=b)a.setTarget(b);return;}
   if(b.social.rival!=a){disengage(a);return;}
   long age=now-start;
   if(age>=140){
    if(!a.hasLineOfSight(b)||a.getRandom().nextBoolean()){
     Dragon loser=a.rank()<b.rank()?a:b;loser.social.flee(loser,loser==a?b:a);
    }else{fight(a,b);b.social.fight(b,a);}
    return;
   }
   Vec3 look=b.position().subtract(a.position());
   spread=age<40;
   double t=Math.max(0,age-40)/100.0;
   Vec3 radial=offset.multiply(1,0,1).normalize();
   if(radial.lengthSqr()<.1)radial=new Vec3(a.getId()<b.getId()?1:-1,0,0);
   Vec3 goal=center.add(radial.yRot((float)(t*2*Math.PI)).scale(7)).add(0,6,0);
   Vec3 delta=goal.subtract(a.position());
   steer(l,a,spread?Vec3.ZERO:delta.scale(Math.min(1,.48/Math.max(.01,delta.length()))),look,!spread||!a.onGround());
  }else if(scan&&idle(a)&&Vortex.vulnerable(a))scan(l,a);
 }
 static Vec3 company(Dragon a){
  if(a.getTarget()!=null||a.hungryNow()||a.getRandom().nextInt(4)!=0)return null;
  for(Dragon b:a.level().getEntitiesOfClass(Dragon.class,a.getBoundingBox().inflate(40))){
   if(bond(a,b)==Bond.FRIENDLY&&near(a,b,40)&&b.getTarget()==null&&b.social.motion==null&&a.hasLineOfSight(b)){
    Vec3 v=b.position().add(b.getDeltaMovement().scale(40)).subtract(a.position()).multiply(1,0,1);
    if(v.lengthSqr()>64)return v.normalize();
   }
  }
  return null;
 }
}

