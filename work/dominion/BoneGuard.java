package draconic_dominion;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;

final class BoneGuard extends Skeleton {
 private static final Map<ServerPlayer,List<java.lang.ref.WeakReference<BoneGuard>>> guards=new WeakHashMap<>();
 final UUID owner;
 final long until;
 BoneGuard(ServerPlayer p){
  super(EntityTypes.SKELETON,p.level());
  owner=p.getUUID();until=p.level().getGameTime()+600;
  setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE_SWORD));
  setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.LEATHER_HELMET));
  setCanPickUpLoot(false);setPersistenceRequired();
  setDropChance(EquipmentSlot.MAINHAND,0);setDropChance(EquipmentSlot.HEAD,0);
  setCustomName(net.minecraft.network.chat.Component.literal(p.getName().getString()+"'s Bone Guard"));
 }
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 @Override public boolean shouldBeSaved(){return false;}
 @Override public boolean shouldDropExperience(){return false;}
 @Override protected boolean shouldDropLoot(ServerLevel l){return false;}
 @Override public boolean canBeLeashed(){return false;}
 @Override public boolean canAttack(LivingEntity target){
  if(!(level() instanceof ServerLevel l)||owner==null||target==null||!target.isAlive())return false;
  var p=l.getServer().getPlayerList().getPlayer(owner);
  return p!=null&&!Arms.friend(p,target)&&super.canAttack(target)
   &&(target instanceof Enemy||target.getLastHurtMob()==p||target==p.getLastHurtMob());
 }
 static boolean raise(ServerPlayer p,Vec3 at){
  var l=p.level();var list=guards.computeIfAbsent(p,k->new ArrayList<>());
  list.removeIf(r->{var m=r.get();return m==null||!m.isAlive()||m.until<=l.getGameTime();});
  if(list.size()>=3)return false;
  var g=new BoneGuard(p);g.setPos(at);
  if(!l.noCollision(g,g.getBoundingBox())||!l.addFreshEntity(g))return false;
  list.add(new java.lang.ref.WeakReference<>(g));g.playSound(SoundEvents.SKELETON_AMBIENT,1,.74f);
  l.sendParticles(ParticleTypes.SOUL,at.x,at.y+.8,at.z,20,.28,.52,.28,.05);return true;
 }
 @Override public void tick(){
  if(!(level() instanceof ServerLevel l))return;
  var p=l.getServer().getPlayerList().getPlayer(owner);
  if(p==null||!p.isAlive()||p.level()!=l||l.getGameTime()>=until||distanceToSqr(p)>64*64){
   l.sendParticles(ParticleTypes.SOUL,getX(),getY()+1,getZ(),8,.25,.5,.25,.03);discard();return;
  }
  if(getTarget()!=null&&!canAttack(getTarget()))setTarget(null);
  if(tickCount%10==0){
   LivingEntity chosen=p.getLastHurtMob();
   if(!canAttack(chosen)||distanceToSqr(chosen)>18*18)chosen=l.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(14),e->e!=this&&canAttack(e)&&hasLineOfSight(e)).stream().min(Comparator.comparingDouble(e->distanceToSqr(e))).orElse(null);
   setTarget(chosen);
   if(chosen==null&&distanceToSqr(p)>16)getNavigation().moveTo(p,1.15);
   l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,getX(),getEyeY(),getZ(),2,.16,.1,.16,.008);
  }
  super.tick();
 }
}
