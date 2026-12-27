package draconic_dominion;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;

final class Geology {
 static final int LIFE=20;
 static float growth(float t){return Math.max(.01f,Math.min(1f,Math.min(t/3f,(LIFE-t)/7f)));}
 static float adjusted(float amount,boolean physical,boolean pickaxe){
  return amount*(pickaxe?1.5f:physical?.5f:1f);
 }
 static float damage(DamageSource s,float amount){
  boolean melee=s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypes.MOB_ATTACK)||s.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
   ||s.is(DamageTypes.SPEAR)||s.is(DamageTypes.MACE_SMASH)||s.is(DamageTypeTags.IS_PLAYER_ATTACK);
  ItemStack weapon=melee?s.getWeaponItem():null;
  if(weapon!=null&&weapon.is(ItemTags.PICKAXES))return adjusted(amount,true,true);
  if(s.is(DamageTypeTags.IS_FIRE)||s.is(DamageTypeTags.IS_LIGHTNING)||s.is(DamageTypeTags.IS_FREEZING)
    ||s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC)||s.is(DamageTypes.WITHER_SKULL))return amount;
  boolean physical=melee||s.is(DamageTypeTags.IS_PROJECTILE)||s.is(DamageTypeTags.IS_EXPLOSION)
   ||s.is(DamageTypes.STALAGMITE)||s.is(DamageTypes.FALLING_BLOCK)||s.is(DamageTypes.FALLING_ANVIL)
   ||s.is(DamageTypes.FALLING_STALACTITE)||s.is(DamageTypes.THORNS)||s.is(DamageTypes.CACTUS)||s.is(DamageTypes.SWEET_BERRY_BUSH);
  return adjusted(amount,physical,false);
 }
 static boolean rock(BlockState b){
  return b.is(BlockTags.BASE_STONE_OVERWORLD)||b.is(BlockTags.BASE_STONE_NETHER)
   ||b.is(BlockTags.COPPER_ORES)||b.is(BlockTags.IRON_ORES)||b.is(BlockTags.GOLD_ORES)
   ||b.is(Blocks.DRIPSTONE_BLOCK)||b.is(Blocks.CALCITE)||b.is(Blocks.AMETHYST_BLOCK)
   ||b.is(Blocks.COAL_ORE)||b.is(Blocks.DEEPSLATE_COAL_ORE)||b.is(Blocks.DIAMOND_ORE)||b.is(Blocks.DEEPSLATE_DIAMOND_ORE)
   ||b.is(Blocks.REDSTONE_ORE)||b.is(Blocks.DEEPSLATE_REDSTONE_ORE)||b.is(Blocks.LAPIS_ORE)||b.is(Blocks.DEEPSLATE_LAPIS_ORE)
   ||b.is(Blocks.EMERALD_ORE)||b.is(Blocks.DEEPSLATE_EMERALD_ORE);
 }
 static boolean food(ItemStack s){
  return s.is(Items.COBBLESTONE)||s.is(Items.COBBLED_DEEPSLATE)||s.is(Items.RAW_IRON)||s.is(Items.RAW_COPPER)
    ||s.is(Items.RAW_GOLD)||s.is(Items.AMETHYST_SHARD)||s.is(Items.QUARTZ)||s.is(Items.COAL)
    ||s.is(Items.DIAMOND)||s.is(Items.EMERALD)||s.is(Items.LAPIS_LAZULI)||s.is(Items.REDSTONE)
    ||s.getItem() instanceof BlockItem block&&rock(block.getBlock().defaultBlockState());
 }
 static BlockParticleOption dust(){return new BlockParticleOption(ParticleTypes.BLOCK,Blocks.TUFF.defaultBlockState());}
 static void erupt(ServerLevel world,Stormveil.Dragon caster,Vec3 point,Set<UUID> hits){
  var spike=new Bramble(Stormveil.SPIKES.get(),world);
  spike.setPos(point);
  if(!world.addFreshEntity(spike))return;
  world.sendParticles(dust(),point.x,point.y+.25,point.z,10,.41,.3,.41,.12);
  if(spike.getId()%4==0)spike.playSound(SoundEvents.POINTED_DRIPSTONE_LAND,.54f,.75f);
  var source=caster.damageSources().mobAttack(caster);
  for(var mob:world.getEntitiesOfClass(LivingEntity.class,spike.getBoundingBox())){
   if(mob==caster||!mob.isAlive()||mob.isSpectator()||!hits.add(mob.getUUID()))continue;
   if(mob.hurtServer(world,source,(float)caster.getAttributeValue(Attributes.ATTACK_DAMAGE))&&mob.isAlive()){
    var v=mob.getDeltaMovement();
    mob.setDeltaMovement(v.x,Math.max(.68,v.y),v.z);
    mob.syncVelocity=true;
   }
  }
 }
}
