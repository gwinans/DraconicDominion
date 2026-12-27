package draconic_dominion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.minecraft.sounds.SoundEvents;
import draconic_dominion.Stormveil.Dragon;

final class Mire {
 static final ResourceKey<DamageType> ACID=key("acid"),POOL=key("acid_pool");
 static ResourceKey<DamageType> key(String name){return ResourceKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion",name));}
 static final TagKey<DamageType> TAG=TagKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("c","is_acid"));
 static final class Corrosion extends MobEffect {
  Corrosion(){
   super(MobEffectCategory.HARMFUL,0xb6d637);
   addAttributeModifier(Attributes.ARMOR,Identifier.fromNamespaceAndPath("draconic_dominion","corrosion"),-.30,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  }
 }
 static DamageSource source(Dragon d,boolean pool){
  return new DamageSource(d.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(pool?POOL:ACID),d);
 }
 static boolean immune(DamageSource s){
  return s.is(ACID)||s.is(POOL)||s.is(TAG)||Venom.immune(s)||s.is(DamageTypes.DROWN)||s.is(DamageTypeTags.IS_DROWNING);
 }
 static float damage(DamageSource s,float value){
  if(Frost.cold(s)||s.is(DamageTypes.LIGHTNING_BOLT)||s.is(DamageTypeTags.IS_LIGHTNING))return value*1.5f;
  if(s.is(DamageTypes.MOB_ATTACK)||s.is(DamageTypes.MOB_ATTACK_NO_AGGRO)||s.is(DamageTypes.PLAYER_ATTACK)
     ||s.is(DamageTypeTags.IS_PLAYER_ATTACK)||s.is(DamageTypeTags.IS_MACE_SMASH)||s.is(DamageTypeTags.IS_PROJECTILE)
     ||s.is(DamageTypes.STING)||s.is(DamageTypes.THORNS))return value*.75f;
  return value;
 }
 static final java.util.Set<String> FOOD=java.util.Set.of("minecraft:frog","minecraft:cod","minecraft:salmon","minecraft:tropical_fish","minecraft:pufferfish","minecraft:chicken","minecraft:pig","minecraft:sheep","minecraft:cow","minecraft:villager","minecraft:pillager","minecraft:vindicator","minecraft:evoker","minecraft:illusioner");
 static boolean preferred(Mob m){return FOOD.contains(EntityType.getKey(m.getType()).toString());}
 static boolean muck(net.minecraft.world.level.block.state.BlockState g){
  return g.is(Blocks.MUD)||g.is(Blocks.MUDDY_MANGROVE_ROOTS);
 }
 // Search the banks and bed of the same pond, never loading new chunks.
 static boolean habitat(ServerLevel l,BlockPos p){
  boolean mud=false,plants=false,water=false;
  for(int r=0;r<=10;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
   if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
   var at=p.offset(dx,0,dz);
   if(!l.hasChunkAt(at))continue;
   for(int h=2;h>=-4;h--){
    var b=at.above(h);var g=l.getBlockState(b);
    if(muck(g))mud=true;
    if(g.is(BlockTags.LOGS)||g.is(BlockTags.LEAVES)||g.is(Blocks.MANGROVE_ROOTS)||g.is(Blocks.VINE)
      ||g.is(Blocks.LILY_PAD)||g.is(Blocks.SHORT_GRASS)||g.is(Blocks.TALL_GRASS)||g.is(Blocks.SEAGRASS)||g.is(Blocks.SUGAR_CANE))plants=true;
    if(!water&&Math.abs(h)<=2&&g.getFluidState().is(FluidTags.WATER)&&l.getFluidState(b.above()).isEmpty()
      &&g.getCollisionShape(l,b).isEmpty()&&depth(l,b)>0)water=true;
    if(mud&&plants&&water)return true;
   }
  }
  return false;
 }
 static int depth(Level l,BlockPos top){
  for(int i=0;i<=3;i++){
   var at=top.below(i);
   if(!l.getFluidState(at).is(FluidTags.WATER))return l.getBlockState(at).getCollisionShape(l,at).isEmpty()?0:i;
  }
  return 0;
 }
 static int surface(Level l,BlockPos p){
  int y=p.getY();
  for(int i=0;i<10&&l.getFluidState(new BlockPos(p.getX(),y,p.getZ())).is(FluidTags.WATER);i++)y++;
  return y;
 }
 static Vec3 floor(ServerLevel l,Dragon owner,Vec3 p){
  var hit=l.clip(new ClipContext(p,p.add(0,-8,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
  if(hit.getType()!=HitResult.Type.BLOCK||hit.getDirection()!=net.minecraft.core.Direction.UP)return null;
  var at=hit.getLocation().add(0,.035,0);
  return l.getFluidState(BlockPos.containing(at)).isEmpty()?at:null;
 }
 static void spit(ServerLevel l,Dragon owner,Bolt.Cone cone,Vec3 aim){
  double depth=Math.min(cone.length-.12,Math.max(.2,aim.subtract(cone.origin).dot(cone.axis)));
  Vec3 across=cone.axis.cross(Math.abs(cone.axis.y)>.95?Vec3.X_AXIS:Vec3.Y_AXIS).normalize();
  for(int i:new int[]{0,-1,1,2}){
   double d=i==2?depth*.57:depth;
   Vec3 p=cone.origin.add(cone.axis.scale(d)).add(across.scale(i==2?0:i*Math.min(3.8,d*cone.slope*.77)));
   Vec3 floor=floor(l,owner,p);
   if(floor==null||!l.hasChunkAt(BlockPos.containing(floor))||!l.getWorldBorder().isWithinBounds(floor))continue;
   if(l.clip(new ClipContext(cone.origin,floor,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getType()!=HitResult.Type.MISS)continue;
   if(!l.getEntitiesOfClass(Vortex.class,new AABB(floor,floor).inflate(4),e->e.getType()==Stormveil.ACID_POOL.get()&&e.distanceToSqr(floor)<12.25).isEmpty())continue;
   Vortex.acid(l,owner,floor);
  }
 }
 static void pool(ServerLevel l,Vortex pool,Dragon owner){
  Vec3 p=pool.position();
  if(pool.tickCount>120||owner==null||owner.level()!=l||!l.getFluidState(pool.blockPosition()).isEmpty()||l.getBlockState(BlockPos.containing(p.add(0,-.08,0))).getCollisionShape(l,BlockPos.containing(p.add(0,-.08,0))).isEmpty()){pool.discard();return;}
  if(pool.tickCount%4==0)l.sendParticles(ParticleTypes.ITEM_SLIME,p.x,p.y+.06,p.z,3,.65,.05,.65,.024);
  // Allow the initial breath hit's invulnerability window to expire.
  if(pool.tickCount%20!=0)return;
  for(var e:l.getEntitiesOfClass(LivingEntity.class,pool.getBoundingBox().inflate(.1,.16,.1))){
   if(Factions.spare(owner,e)||e==owner||!Vortex.vulnerable(e)||owner.isAlliedTo(e)||e.position().subtract(p).horizontalDistance()>1.72||Math.abs(e.getY()-p.y)>.38)continue;
   if(l.clip(new ClipContext(p,e.position().add(0,.18,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,pool)).getType()==HitResult.Type.MISS)
    e.hurtServer(l,source(owner,true),owner.wildDamage(2));
  }
 }
 static boolean sweep(ServerLevel l,Dragon d){
  double radius=4.6*d.getScale()+.6;
  boolean hit=false;
  var facing=Vec3.directionFromRotation(0,d.getYRot());
  for(var e:l.getEntitiesOfClass(LivingEntity.class,d.getBoundingBox().inflate(radius,1,radius))){
   if(e==d||!Vortex.vulnerable(e)||d.isAlliedTo(e)||!d.hasLineOfSight(e)||Factions.spare(d,e)||!d.canAttack(e)
      ||e instanceof Dragon dragon&&dragon.bog())continue;
   Vec3 away=e.position().subtract(d.position()).horizontal();
   if(away.length()>radius||away.normalize().dot(facing)>.45)continue;
   Vortex.blow(e,away.normalize().scale(1.18*d.getScale()).add(0,.42,0));hit=true;
  }
  if(hit)d.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1,.62f);
  return hit;
 }
}
