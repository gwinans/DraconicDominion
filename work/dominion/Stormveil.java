package draconic_dominion;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.syncher.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.minecraft.resources.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;
import java.util.function.Supplier;

@Mod("draconic_dominion")
public class Stormveil {
 static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"draconic_dominion");
 static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,"draconic_dominion");
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> DRAGON=TYPES.register("storm_dragon",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","storm_dragon"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> BRIAR=TYPES.register("briarwood",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","briarwood"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> GALE=TYPES.register("galewing",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","galewing"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> RIME=TYPES.register("rimefang",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","rimefang"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> GEM=TYPES.register("glimmerstone",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.9F,3.25F).eyeHeight(2.87F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","glimmerstone"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> WYRM=TYPES.register("nullwyrm",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,4.35F).eyeHeight(4F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","nullwyrm"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> DOOM=TYPES.register("doomscale",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).fireImmune().sized(2.5F,3.3F).eyeHeight(3F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","doomscale"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> DREAD=TYPES.register("dreadwing",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","dreadwing"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> GRAVE=TYPES.register("gravecrest",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(2.25F,3.4F).eyeHeight(2.65F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","gravecrest"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> BOG=TYPES.register("bogmaw",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(2.5F,2.4F).eyeHeight(2F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","bogmaw"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> VENOM=TYPES.register("venomquill",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","venomquill"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> TIDE=TYPES.register("tidebreaker",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","tidebreaker"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> STONE=TYPES.register("stonehorn",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","stonehorn"))));
 public static final DeferredHolder<EntityType<?>,EntityType<Dragon>> CINDER=TYPES.register("cindermaw",()->EntityType.Builder.of(Dragon::new,MobCategory.CREATURE).fireImmune().sized(1.85F,3.55F).eyeHeight(3.17F).clientTrackingRange(12).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","cindermaw"))));
 static final Supplier<Item> EGG=ITEMS.register("storm_dragon_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(DRAGON.get())));
 static final Supplier<Item> BRIAR_EGG=ITEMS.register("briarwood_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(BRIAR.get())));
 static final Supplier<Item> GALE_EGG=ITEMS.register("galewing_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(GALE.get())));
 static final Supplier<Item> RIME_EGG=ITEMS.register("rimefang_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(RIME.get())));
 static final Supplier<Item> GEM_EGG=ITEMS.register("glimmerstone_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(GEM.get())));
 static final Supplier<Item> WYRM_EGG=ITEMS.register("nullwyrm_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(WYRM.get())));
 static final Supplier<Item> DOOM_EGG=ITEMS.register("doomscale_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(DOOM.get())));
 static final Supplier<Item> DREAD_EGG=ITEMS.register("dreadwing_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(DREAD.get())));
 static final Supplier<Item> GRAVE_EGG=ITEMS.register("gravecrest_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(GRAVE.get())));
 static final Supplier<Item> BOG_EGG=ITEMS.register("bogmaw_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(BOG.get())));
 static final Supplier<Item> VENOM_EGG=ITEMS.register("venomquill_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(VENOM.get())));
 static final Supplier<Item> TIDE_EGG=ITEMS.register("tidebreaker_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(TIDE.get())));
 static final Supplier<Item> STONE_EGG=ITEMS.register("stonehorn_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(STONE.get())));
 static final Supplier<Item> CINDER_EGG=ITEMS.register("cindermaw_spawn_egg",id->new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)).spawns(CINDER.get())));
 static final DeferredHolder<EntityType<?>,EntityType<Bramble>> VINES=TYPES.register("spiked_vines",()->EntityType.Builder.of(Bramble::new,MobCategory.MISC).sized(1.8f,2.6f).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","spiked_vines"))));
 static final DeferredHolder<EntityType<?>,EntityType<Vortex>> VORTEX=TYPES.register("tornado",()->EntityType.Builder.of(Vortex::new,MobCategory.MISC).sized(5f,5f).updateInterval(1).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","tornado"))));
 static final DeferredHolder<EntityType<?>,EntityType<Vortex>> WHIRL=TYPES.register("whirlpool",()->EntityType.Builder.of(Vortex::new,MobCategory.MISC).sized(10f,1.5f).updateInterval(1).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","whirlpool"))));
 static final DeferredHolder<EntityType<?>,EntityType<Vortex>> ORB=TYPES.register("soul_fireball",()->EntityType.Builder.of(Vortex::new,MobCategory.MISC).sized(.6f,.6f).updateInterval(1).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","soul_fireball"))));
 static final DeferredHolder<EntityType<?>,EntityType<Vortex>> SHARD=TYPES.register("bone_shard",()->EntityType.Builder.of(Vortex::new,MobCategory.MISC).sized(.28f,.28f).updateInterval(1).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","bone_shard"))));
 static final DeferredHolder<EntityType<?>,EntityType<Vortex>> HAND=TYPES.register("grave_hand",()->EntityType.Builder.of(Vortex::new,MobCategory.MISC).sized(1.65f,1.6f).updateInterval(1).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","grave_hand"))));
 static final DeferredHolder<EntityType<?>,EntityType<Vortex>> ACID_POOL=TYPES.register("acid_pool",()->EntityType.Builder.of(Vortex::new,MobCategory.MISC).sized(3.45f,.25f).updateInterval(1).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","acid_pool"))));
 static final DeferredHolder<EntityType<?>,EntityType<Bramble>> SPIKES=TYPES.register("stone_spikes",()->EntityType.Builder.of(Bramble::new,MobCategory.MISC).sized(1.8f,2.6f).noSave().noSummon().clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","stone_spikes"))));
 static final DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,"draconic_dominion");
 static final DeferredHolder<net.minecraft.world.effect.MobEffect,Mire.Corrosion> CORROSION=EFFECTS.register("corrosion",Mire.Corrosion::new);
 static final DeferredHolder<net.minecraft.world.effect.MobEffect,Grave.Grasp> GRASP=EFFECTS.register("grave_grasp",Grave.Grasp::new);
 static boolean smallSpecies(EntityType<?> type){return type==VENOM.get()||type==BOG.get();}
 private static final ThreadLocal<Mob> MEAL=new ThreadLocal<>();
 private static void drops(LivingDropsEvent e){if(e.getEntity()==MEAL.get())e.setCanceled(true);}
 private static void xp(LivingExperienceDropEvent e){if(e.getEntity()==MEAL.get())e.setCanceled(true);}
 public Stormveil(IEventBus bus,net.neoforged.fml.ModContainer container){
  container.registerConfig(net.neoforged.fml.config.ModConfig.Type.LOCAL,Ecosystem.CONFIG,"draconic_dominion-common.toml");
  NeoForge.EVENT_BUS.addListener(Ecosystem::strike);
  Blood.register(bus);Hatchery.register(bus);
  WildDragons.DATA.register(bus);
  NeoForge.EVENT_BUS.addListener(WildDragons::tick);
  NeoForge.EVENT_BUS.addListener(Bramble::finish);
  NeoForge.EVENT_BUS.addListener(Stormveil::dragonDamage);
  NeoForge.EVENT_BUS.addListener(Grave::death);
  NeoForge.EVENT_BUS.addListener(Grave::copyCooldown);Arms.register();
  NeoForge.EVENT_BUS.addListener(Stormveil::drops);
  NeoForge.EVENT_BUS.addListener(Stormveil::xp);
  TYPES.register(bus); ITEMS.register(bus);EFFECTS.register(bus);
  bus.addListener(Stormveil::attributes);bus.addListener(Stormveil::tab);
 }
 // NeoForge reads the damage container after armor, not the vanilla hook's return value.
 static void dragonDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre e){
  if(e.getEntity() instanceof Dragon dragon){
   float before=e.getNewDamage();
   float after=dragon.adjustDamage(e.getSource(),before);
   if(after!=before)e.setNewDamage(after);
  }
 }
 static void tab(BuildCreativeModeTabContentsEvent e){
  if(e.getTabKey().identifier().getPath().equals("ingredients"))for(var b:Blood.ALL)e.accept(new ItemStack(b.vial.get()));
  if(e.getTabKey().identifier().getPath().equals("functional_blocks"))e.accept(new ItemStack(Blood.ITEM.get()));
  if(!e.getTabKey().identifier().toString().equals("minecraft:spawn_eggs"))return;
  for(var k:Hatchery.kinds)e.accept(new ItemStack(k.item().get()));
  eggs(e,EGG.get(),DRAGON.get());
  eggs(e,BRIAR_EGG.get(),BRIAR.get());
  eggs(e,GALE_EGG.get(),GALE.get());
  eggs(e,RIME_EGG.get(),RIME.get());
  eggs(e,GEM_EGG.get(),GEM.get());
  eggs(e,WYRM_EGG.get(),WYRM.get());
  eggs(e,DOOM_EGG.get(),DOOM.get());
  eggs(e,DREAD_EGG.get(),DREAD.get());
  e.accept(new ItemStack(GRAVE_EGG.get()));
  eggs(e,BOG_EGG.get(),BOG.get());
  eggs(e,VENOM_EGG.get(),VENOM.get());
  eggs(e,TIDE_EGG.get(),TIDE.get());
  eggs(e,STONE_EGG.get(),STONE.get());
  eggs(e,CINDER_EGG.get(),CINDER.get());
 }
 private static void eggs(BuildCreativeModeTabContentsEvent e,Item item,EntityType<Dragon> species){
  for(Tier tier:Tier.values()){
   if(tier==Tier.MEDIUM)continue;
   if(smallSpecies(species)&&tier!=Tier.BABY&&tier!=Tier.SMALL)continue;
   ItemStack stack=new ItemStack(item);
   if(tier!=(smallSpecies(species)?Tier.SMALL:Tier.LARGE)){
    var data=new net.minecraft.nbt.CompoundTag();
    data.putString(Tier.KEY,tier.label);
    stack.set(net.minecraft.core.component.DataComponents.ENTITY_DATA,
      net.minecraft.world.item.component.TypedEntityData.<EntityType<?>>of(species,data));
    stack.set(net.minecraft.core.component.DataComponents.ITEM_NAME,
      Component.translatable("item.draconic_dominion.tier_egg",tier.label,species.getDescription()));
   }
   e.accept(stack);
  }
 }
 static void attributes(EntityAttributeCreationEvent e){
  e.put(DRAGON.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(BRIAR.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(GALE.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(RIME.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(GEM.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,80).add(Attributes.ATTACK_DAMAGE,0).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(WYRM.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,120).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(DOOM.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,140).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(DREAD.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,100).add(Attributes.ATTACK_DAMAGE,10).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(GRAVE.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,160).add(Attributes.ATTACK_DAMAGE,10).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(BOG.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,120).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(VENOM.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(TIDE.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(STONE.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
  e.put(CINDER.get(),Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE,Pursuit.RANGE).add(Attributes.TEMPT_RANGE,10.0).add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,Pursuit.BASE).add(Attributes.ARMOR,8).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());
 }
 public static class Dragon extends PathfinderMob implements OwnableEntity {
  private EntityReference<LivingEntity> keeper;
  private boolean stay;
  private static final EntityDataAccessor<Integer> VARIANT=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.INT);
  Variant variation(){return Variant.ALL[getEntityData().get(VARIANT)];}
  void variation(Variant v){getEntityData().set(VARIANT,v.ordinal());}
  private static final EntityDataAccessor<Boolean> TAMED=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  public EntityReference<LivingEntity> getOwnerReference(){return keeper;}
  boolean tame(){return getEntityData().get(TAMED);}
  boolean ownedBy(Entity e){return keeper!=null&&e!=null&&keeper.getUUID().equals(e.getUUID());}
  long nextDonation;
  private long hatchedAt;
  private void growCompanion(ServerLevel l){
   if(keeper==null||!isAlive()||tickCount%20!=0||isPassenger())return;
   Tier next=Tier.grown(l.getOverworldClockTime()-hatchedAt,smallSpecies(getType()));
   if(next.scale<=tier.scale)return;
   // Wait for space instead of pushing a growing companion through walls.
   double ratio=next.scale/tier.scale;
   var room=getBoundingBox().inflate(getBbWidth()*(ratio-1)/2,0,getBbWidth()*(ratio-1)/2)
     .expandTowards(0,getBbHeight()*(ratio-1),0);
   if(!Sea.loaded(l,room)||!l.noCollision(this,room))return;
   setTier(next);
   l.sendParticles(ParticleTypes.HAPPY_VILLAGER,getX(),getEyeY(),getZ(),10,.35,.25,.35,.02);
   if(getOwner() instanceof Player owner)owner.sendSystemMessage(Component.literal("Your ").append(getName()).append(" grew to "+tier.label+"!"));
  }
  private void updateStrength(){
   if(level().isClientSide())return;
   Tier.wildStrength(getAttribute(Attributes.MAX_HEALTH),keeper==null);
   Tier.wildStrength(getAttribute(Attributes.ATTACK_DAMAGE),keeper==null);
   if(getHealth()>getMaxHealth())setHealth(getMaxHealth());
  }
  float wildDamage(float base){return keeper==null?(float)(base*(1+Tier.WILD_BONUS)):base;}
  void bondTo(java.util.UUID id){
   if(grave())return;
   hatchedAt=level().getOverworldClockTime();
   keeper=EntityReference.of(id);getEntityData().set(TAMED,true);updateStrength();setPersistenceRequired();setTarget(null);
  }
  @Override protected void dropCustomDeathLoot(ServerLevel l,DamageSource source,boolean playerKill){
   super.dropCustomDeathLoot(l,source,playerKill);
   if(!grave())Hatchery.drop(l,this);Blood.drop(l,this,source);
  }
  // Keep a companion near its owner without acquiring wild targets or wandering when the owner leaves.
  boolean eligibleRider(Entity rider){
   return rider instanceof Player && ownedBy(rider)&&tame()&&tier==Tier.MEDIUM&&!smallSpecies(getType())
     &&isAlive()&&rider.isAlive()&&!rider.isSpectator()&&!isPassenger();
  }
  @Override protected boolean canAddPassenger(Entity rider){
   return eligibleRider(rider)&&!isVehicle()&&!isLeashed()&&super.canAddPassenger(rider);
  }
  @Override protected Vec3 getPassengerAttachmentPoint(Entity rider,EntityDimensions dims,float yaw){
   double back=wyrm()?2.54:doom()?2.38:dread()||cinder()?2.21:gale()||ice()||stone()||tide()?1.9:2.06;
   return new Vec3(0,back*getScale(),0);
  }
  // Use the server's copy of vanilla rider input. Keep dragon movement server authoritative.
  private void ride(ServerLevel l,net.minecraft.server.level.ServerPlayer rider){
   var keys=rider.getLastClientInput();
   Vec3 forward=Vec3.directionFromRotation(0,rider.getYRot());
   int f=(keys.forward()?1:0)-(keys.backward()?1:0);
   int side=(keys.right()?1:0)-(keys.left()?1:0);
   boolean floor=!l.noCollision(this,getBoundingBox().move(0,-.07,0));
   boolean wet=isInWater();
   boolean air=keys.jump()||(!floor&&!wet)||tide()&&!wet;
   double pitch=Math.toRadians(rider.getXRot());
   double rise=keys.jump()?.32:air&&f>0&&Math.abs(rider.getXRot())>10?-.38*Math.sin(pitch):0;
   if(!air&&!wet)rise=-.09;
   if(wet&&!keys.jump())rise=tide()?0:.18;
   Vec3 flat=forward.scale(f).add(-forward.z*side,0,forward.x*side).normalize();
   double speed=air?.421:.27;
   if(f>0&&air&&!keys.jump())speed*=Math.cos(pitch);
   Vec3 step=flat.scale(speed).add(0,rise,0);
   var box=getBoundingBox();
   // Keep Tidebreakers clear of solid ground, including when crossing a shore.
   if(tide()&&!Sea.afloat(l,box.move(step))&&!l.noCollision(this,box.move(step).expandTowards(0,-.6,0))){
    step=l.noCollision(this,box.expandTowards(0,-.6,0))?Vec3.ZERO:new Vec3(0,.25,0);
   }
   var path=box.expandTowards(step);
   var head=rider.getBoundingBox().expandTowards(step);
   if(!Sea.loaded(l,path)||!Sea.loaded(l,head)||!l.noCollision(rider,head))step=Vec3.ZERO;
   social.air=air;social.face=forward;social.motion=step;
   rider.resetFallDistance();
  }
  void companion(ServerLevel l){
   if(getFirstPassenger() instanceof net.minecraft.server.level.ServerPlayer rider){
    if(eligibleRider(rider)){ride(l,rider);return;}
    rider.stopRiding();
   }
   var owner=getOwner();
   boolean follow=!stay&&owner instanceof Player&&owner.isAlive()&&!owner.isSpectator()&&owner.level()==l&&!isLeashed();
   Vec3 look=follow?owner.position().subtract(position()):Vec3.directionFromRotation(0,getYRot());
   if(follow&&look.lengthSqr()>20*20&&tickCount%10==0){
    for(int i=0;i<8;i++){
     Vec3 dest=owner.position().add(Vec3.directionFromRotation(0,i*45).scale(2.5)).add(0,1,0);
     var bounds=getBoundingBox().move(dest.subtract(position()));
     if(Sea.loaded(l,bounds)&&l.noCollision(this,bounds)&&!l.containsAnyLiquid(bounds)){
      teleportTo(dest.x,dest.y,dest.z);look=owner.position().subtract(position());break;
     }
    }
   }
   Vec3 step=Vec3.ZERO;
   if(follow&&look.lengthSqr()>16){
    Vec3 delta=look.add(0,1.15,0);
    step=delta.normalize().scale(.43);
    if(horizontalCollision)step=new Vec3(0,.35,0);
   }else if(!tide()&&!onGround()&&!isInLiquid()&&l.noCollision(this,getBoundingBox().move(0,-.15,0))
     &&!l.containsAnyLiquid(getBoundingBox().move(0,-.15,0))&&getY()>l.getMinY()+12){
    if(!follow||owner.onGround()&&getY()>owner.getY()+.25)step=new Vec3(0,-.14,0);
   }
   if(isInWater()&&!tide()&&!bog())step=new Vec3(0,.21,0);
   social.steer(l,this,step,look,tide()&&!isInWater()||step.lengthSqr()>0||!onGround()&&!isInLiquid()&&l.noCollision(this,getBoundingBox().move(0,-.16,0)));
  }

  private static final EntityDataAccessor<Boolean> DISPLAY=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  final Factions social=new Factions();
  boolean displaying(){return getEntityData().get(DISPLAY);}
  int rank(){return tier.rank();}
  Tier sizeTier(){return tier;}
  boolean hungryNow(){return food.hungry();}
  boolean wellFed(){return food.amount>=75;}
  @Override public boolean canAttack(LivingEntity other){
   if(tame()||other instanceof Dragon pet&&pet.tame())return false;
   if(other instanceof Dragon d&&(gem()||d.gem()||Factions.bond(this,d)==Factions.Bond.ALLIED))return false;
   return super.canAttack(other);
  }
  @Override public void setTarget(LivingEntity other){
   if(other!=null&&keeper!=null)return;
   if(other instanceof Player p&&Powers.peace(p,this))return;
   if(other!=null&&social!=null&&(social.escape>0||other instanceof Dragon d&&social.foe!=d))return;
   super.setTarget(other);
  }
  @Override public boolean addEffect(net.minecraft.world.effect.MobEffectInstance effect,Entity source){
   if(grave()&&(effect.getEffect()==net.minecraft.world.effect.MobEffects.POISON||effect.getEffect()==net.minecraft.world.effect.MobEffects.WITHER))return false;
   if(source instanceof net.minecraft.world.entity.AreaEffectCloud cloud&&cloud.getOwner() instanceof Dragon owner&&Factions.spare(owner,this))return false;
   if(source instanceof Dragon d&&d!=this&&Factions.spare(d,this))return false;
   return super.addEffect(effect,source);
  }
  private static final EntityDataAccessor<Boolean> AIR=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> GLIDE=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  private float coast,prevCoast;
  public float glide(float partial){
   float a=prevCoast+(coast-prevCoast)*partial;
   return a*a*(3-2*a);
  }
  private Vec3 flightMotion=Vec3.ZERO;
  private float wing,previousWing,roll,lastRoll;
  public float bank(float partial){return lastRoll+(roll-lastRoll)*partial;}
  @Override protected void defineSynchedData(SynchedEntityData.Builder data){
   super.defineSynchedData(data);data.define(VARIANT,0);data.define(TAMED,false);data.define(DISPLAY,false);data.define(AIR,false);data.define(CHARGE,false);data.define(DIP,0f);data.define(ARC,new org.joml.Vector3f());data.define(BITE,false);data.define(GLIDE,false);data.define(HIDDEN,false);data.define(ROLL_TIME,-100L);data.define(NOVA,-100L);
  }
  public float wingBlend(float partial){return previousWing+(wing-previousWing)*partial;}
  private final java.util.Set<java.util.UUID> spikeHits=new java.util.HashSet<>();
  private record Root(int due,Vec3 point,ServerLevel world){}
  private final java.util.ArrayDeque<Root> wave=new java.util.ArrayDeque<>();
  @Override public void tick(){
   if(level() instanceof ServerLevel arena){
    if(isAlive()&&!isNoAi())decideMeal();
    if((tickCount+getId())%(ice()?40:cinder()?80:gem()?400:200)==0)Ecosystem.pulse(arena,this);
    growCompanion(arena);
    boolean controlled=social.controlled;
    social.tick(arena,this);
    social.controlled=social.motion!=null;
    getEntityData().set(DISPLAY,social.spread);
    if(controlled&&social.motion==null){
     getEntityData().set(AIR,false);getEntityData().set(GLIDE,false);flightMotion=Vec3.ZERO;
     if(tide())pilot=null;
     setDeltaMovement(Vec3.ZERO);
    }
   }
   super.tick();
   while(!wave.isEmpty()&&wave.peekFirst().due()<=tickCount){
    Root root=wave.removeFirst();
    if(root.world()!=level())continue;
    Vec3 at=root.point();
    BlockPos base=BlockPos.containing(at.add(0,-.02,0));
    if(!root.world().hasChunkAt(base)||root.world().getBlockState(base).isAir())continue;
    if(!root.world().getFluidState(BlockPos.containing(at.add(0,.1,0))).isEmpty())continue;
    if(stone())Geology.erupt(root.world(),this,at,spikeHits);
    else Bramble.raise(root.world(),this,at);
   }
   if(!level().isClientSide()&&isAlive()&&!isNoAi())food.tick();
   if(gem()&&level() instanceof ServerLevel daylight&&isAlive()&&!isNoAi())glimmerTick(daylight);
   if(wyrm()&&level() instanceof ServerLevel endWorld&&isAlive()&&!isNoAi())riftTick(endWorld);
   if(doom()&&level() instanceof ServerLevel under&&isAlive()&&!isNoAi()&&tickCount>=novaReady
      &&!getEntityData().get(CHARGE)&&Inferno.slam(under,this)){
    novaReady=tickCount+140;getEntityData().set(NOVA,under.getGameTime());
   }
   if(grave()&&level() instanceof ServerLevel crypt&&isAlive()&&!isNoAi()&&getTarget()!=null&&Grave.enemy(this,getTarget())
      &&distanceToSqr(getTarget())<=22*22&&hasLineOfSight(getTarget())&&tickCount>=eruption){
    if(eruption==0)eruption=tickCount+48;
    else {Grave.erupt(crypt,this,getTarget());eruption=tickCount+240;}
   }
   if(dread()&&level() instanceof ServerLevel nightWorld&&isAlive()&&!isNoAi()&&tickCount>=novaReady
      &&!getEntityData().get(CHARGE)&&Nightmare.shriek(nightWorld,this)){
    novaReady=tickCount+240;getEntityData().set(NOVA,nightWorld.getGameTime());
   }
   if(level() instanceof ServerLevel server&&isAlive()&&!isNoAi()&&ice()
     &&tickCount>=novaReady&&!getEntityData().get(CHARGE)&&Frost.nova(server,this,getTarget())){
    novaReady=tickCount+120;getEntityData().set(NOVA,server.getGameTime());
   }
   if(level() instanceof ServerLevel server&&venom()&&isAlive()&&!isNoAi()&&!getEntityData().get(CHARGE)
      &&tickCount>=stingReady&&Venom.sting(server,this,getTarget())){
    stingReady=tickCount+100;getEntityData().set(NOVA,server.getGameTime());
   }
   previousBreath=breath;
   breath=Math.max(0,Math.min(1,breath+(getEntityData().get(CHARGE)?.09f:-.15f)));
   prevBite=bite;
   bite=Math.max(0,Math.min(1,bite+(getEntityData().get(BITE)?.2f:-.14f)));
   previousWing=wing;
   prevCoast=coast;
   coast=Math.max(0,Math.min(1,coast+(getEntityData().get(GLIDE)?.125f:-.125f)));
   lastRoll=roll;
   double change=Math.IEEEremainder(getYRot()-yRotO,360);
   float lean=(float)Math.max(-.38,Math.min(.38,-change*.095));
   if(venom())lean*=1.3f;
   if(gale())lean*=1.48f;
   roll+=.18f*(lean-roll);
   wing=Math.max(0,Math.min(1,wing+(getEntityData().get(AIR)?.1f:-.1f)));
  }
  @Override public boolean causeFallDamage(double distance,float scale,DamageSource source){return false;}
  @Override public void move(MoverType cause,Vec3 step){
   if(level() instanceof ServerLevel server&&step.horizontalDistance()>.0001){
    BlockPos to=BlockPos.containing(position().add(step));
    if(!to.equals(blockPosition())&&Habitat.sanctuary(server,to)&&!Habitat.sanctuary(server,blockPosition())){
     if(pilot!=null){pilot.goal=pilot.port=null;pilot.heading+=Math.PI;pilot.change=0;}
     flightMotion=Vec3.ZERO;
     super.move(cause,new Vec3(0,step.y,0));return;
    }
   }
   super.move(cause,step);
  }
  @Override public void travel(Vec3 input){
   if(social.motion!=null&&level() instanceof ServerLevel){
    if(pilot!=null&&pilot.breath.victim!=null)pilot.breath.stop();
    getEntityData().set(AIR,social.air);getEntityData().set(GLIDE,false);
    float yaw=(float)Math.toDegrees(Math.atan2(-social.face.x,social.face.z));
    setYRot(yaw);yBodyRot=yaw;setYHeadRot(yaw);
    setDeltaMovement(social.motion);move(MoverType.SELF,social.motion);resetFallDistance();return;
   }
   if(doom()&&isInLava()&&isAlive()&&!isNoAi()&&!isPassenger()){
    if(isLocalInstanceAuthoritative()){
     Vec3 push=Vec3.directionFromRotation(0,getYRot()).scale(.17).add(0,.24,0);
     if(horizontalCollision)setYRot(getYRot()+32);
     setDeltaMovement(push);move(MoverType.SELF,push);resetFallDistance();
    }
    return;
   }
   if(tide()&&isAlive()&&!isNoAi()){
    if(level() instanceof ServerLevel server&&!isPassenger()){
     if(pilot==null)pilot=new Pilot();
     pilot.tick(server);
     setDeltaMovement(flightMotion);move(MoverType.SELF,flightMotion);resetFallDistance();
    }
    return;
   }
   if((getEntityData().get(AIR)||bog()&&marshMotion)&&isAlive()&&!isNoAi()){
    if(isLocalInstanceAuthoritative()){
     setDeltaMovement(flightMotion);
     move(MoverType.SELF,flightMotion);
     resetFallDistance();
    }
    return;
   }
   if(!onGround()&&!isInLiquid()&&isAlive()&&getDeltaMovement().y<-.22){
    Vec3 m=getDeltaMovement();setDeltaMovement(m.x,-.22,m.z);
   }
   super.travel(input);
  }
   private Vec3 landing(Vec3 candidate,int maxDrop){
    if(wyrm()&&level().dimension()==Level.END){
     Vec3 site=Rift.surface(this,(int)Math.floor(candidate.x),(int)Math.floor(candidate.z));
     return site!=null&&Math.abs(site.y-getY())<=maxDrop?site:null;
    }
    if(doom()&&level().dimension()==Level.NETHER)return Inferno.landing(this,candidate,maxDrop);
    int x=(int)Math.floor(candidate.x),z=(int)Math.floor(candidate.z);
    int pad=(int)Math.ceil(getBbWidth()*.5);
    if(!level().hasChunksAt(x-pad,z-pad,x+pad,z+pad))return null;
    int y=level().getHeight(Heightmap.Types.MOTION_BLOCKING,x,z);
    if(Math.abs(y-getY())>maxDrop)return null;
    BlockPos below=new BlockPos(x,y-1,z);
    if(Habitat.sanctuary(level(),below.above()))return null;
    var ground=level().getBlockState(below);
    if((!ground.isFaceSturdy(level(),below,Direction.UP)&&!((venom()||dread())&&ground.is(net.minecraft.tags.BlockTags.LEAVES)))||!ground.getFluidState().isEmpty()
       ||ground.is(Blocks.MAGMA_BLOCK)||ground.is(Blocks.CACTUS)||ground.is(Blocks.POWDER_SNOW)
       ||ground.is(Blocks.CAMPFIRE)||ground.is(Blocks.SOUL_CAMPFIRE))return null;
    Vec3 end=new Vec3(candidate.x,y,candidate.z);
    var box=getBoundingBox().move(end.subtract(position())).deflate(.001);
    if(!level().getWorldBorder().isWithinBounds(box)||!level().noCollision(Dragon.this,box)||level().containsAnyLiquid(box))return null;
    return end;
   }
  public boolean cinder(){return getType()==CINDER.get();}
  private static final EntityDataAccessor<Long> NOVA=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.LONG);
  float novaAge(float partial){return (level().getGameTime()-getEntityData().get(NOVA))+partial;}
  private int novaReady;
  boolean tide(){return getType()==TIDE.get();}
  @Override public boolean canBreatheUnderwater(){return bog()||tide()||super.canBreatheUnderwater();}
  @Override public boolean isPushedByFluid(){return !bog()&&!tide()&&super.isPushedByFluid();}
  @Override public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader world){
   if(bog())return world.isUnobstructed(this)&&world.noCollision(this,getBoundingBox());
   if(!tide())return super.checkSpawnObstruction(world);
   return world.isUnobstructed(this)&&Sea.afloat(level(),getBoundingBox().deflate(.001));
  }
  private Pilot pilot;
  private final class Pilot {
   final LightningGoal breath=new LightningGoal();
   Vec3 goal,port;
   Mob prey;
   boolean wet,launch,initialized;
   int breach;
   int change,search,rest,depart,scan,biteReady,whirlReady,landAfter,stuck,chaseTime;
   double heading=getRandom().nextDouble()*6.28;
   void mode(boolean water){
    initialized=true;wet=water;goal=port=null;change=0;launch=false;stuck=0;
    getEntityData().set(AIR,!wet);
    if(water){
     rest=tickCount+45;depart=tickCount+200+getRandom().nextInt(221);
     playSound(SoundEvents.DOLPHIN_SPLASH,1,.72f);
    }else landAfter=tickCount+270+getRandom().nextInt(240);
   }
   boolean safe(Vec3 step,boolean swimming){
    var box=getBoundingBox().deflate(.001);
    var sweep=box.expandTowards(step);
    if(!Sea.loaded(level(),sweep)||!level().noCollision(Dragon.this,sweep))return false;
    var end=box.move(step);
    if(swimming)return Sea.afloat(level(),end);
    // Maintain air clearance even during pursuit, hunger dives and aborted approaches.
    return step.y>0&&step.horizontalDistance()<.001||level().noCollision(Dragon.this,end.expandTowards(new Vec3(0,-.85,0)));
   }
   void turn(Vec3 v){
    if(v.horizontalDistance()<.025)return;
    double yaw=Math.toDegrees(Math.atan2(-v.x,v.z));
    setYRot(getYRot()+(float)Math.max(-12,Math.min(12,Math.IEEEremainder(yaw-getYRot(),360))));
    setYHeadRot(getYRot());setYBodyRot(getYRot());
   }
   void steer(Vec3 destination,double speed){
    Vec3 delta=destination.subtract(position());
    Vec3 want=delta.normalize().scale(Math.min(speed,delta.length()));
    Vec3 step=flightMotion.lerp(want,.23);
    if(delta.length()<1.5)step=want.scale(.75);
    if(!safe(step,wet&&!launch)){
     stuck++;change=0;
     if(stuck>8){port=null;heading+=1.4;stuck=0;}
     Vec3 up=new Vec3(0,speed*.8,0);
     if(safe(up,wet&&!launch))step=up;
     else{
      step=Vec3.ZERO;
      for(int i=0;i<8;i++){
       double a=heading+i*.785;
       Vec3 side=new Vec3(Math.cos(a)*speed,0,Math.sin(a)*speed);
       if(safe(side,wet&&!launch)){step=side;heading=a;break;}
      }
     }
    }else stuck=0;
    flightMotion=step;turn(step);
    getEntityData().set(GLIDE,!wet&&step.y<.055&&(port!=null||tickCount%150<92));
   }
   void takeoff(){
    launch=true;
    Vec3 up=new Vec3(0,.36,0);
    if(!safe(up,false)){launch=false;depart=tickCount+60;change=0;return;}
    flightMotion=up;
    if(!isInWater()&&!Sea.afloat(level(),getBoundingBox().deflate(.001))){
     mode(false);playSound(SoundEvents.DOLPHIN_JUMP,1,.8f);
    }
   }
   void waterRoam(){
    if(tickCount>=depart||launch){takeoff();return;}
    if(tickCount<rest){
     Vec3 surface=Sea.pool(Dragon.this,getX(),getZ());
     if(surface!=null&&surface.y<getY()-.05)steer(surface,.16);
     else flightMotion=Vec3.ZERO;
     return;
    }
    if(goal==null||tickCount>=change||distanceToSqr(goal)<1){
     change=tickCount+70+getRandom().nextInt(75);goal=null;
     Vec3 bias=Habitat.direction(Dragon.this);
     if(bias!=null)heading=Math.atan2(bias.z,bias.x);
     for(int i=0;i<12;i++){
      double a=heading+(getRandom().nextDouble()-.5)*(i<5?2:6.28);
      double r=i<6?13:4;
      Vec3 spot=Sea.pool(Dragon.this,getX()+r*Math.cos(a),getZ()+r*Math.sin(a));
      if(spot==null)continue;
      heading=a;goal=spot;
      Vec3 deep=spot.add(0,-2-getRandom().nextDouble()*6,0);
      var box=getBoundingBox().move(deep.subtract(position())).deflate(.001);
      if(getRandom().nextBoolean()&&Sea.afloat(level(),box)&&level().noCollision(Dragon.this,box))goal=deep;
      break;
     }
     if(goal==null){flightMotion=Vec3.ZERO;rest=tickCount+18;return;}
    }
    steer(goal,.28);
   }
   void airRoam(){
    if(port==null&&tickCount>=landAfter&&tickCount>=search){
     search=tickCount+35;
     for(int i=0;i<48;i++){
      double a=heading+i*2.4,r=i==0?0:3+i*1.55;
      port=Sea.pool(Dragon.this,getX()+r*Math.cos(a),getZ()+r*Math.sin(a));
      if(port!=null)break;
     }
    }
    if(port!=null){
     Vec3 target=Sea.pool(Dragon.this,port.x,port.z);
     if(target==null){port=goal=null;change=0;}
     else{
      port=target;
      double dist=port.subtract(position()).horizontalDistance();
      steer(port.add(0,Math.min(14,Math.max(0,(dist-1)*.7)),0),cruise());
      return;
     }
    }
    if(goal==null||tickCount>=change||distanceToSqr(goal)<4){
     Vec3 bias=Habitat.direction(Dragon.this);
     heading=bias==null?heading+(getRandom().nextDouble()-.5)*2.25:Math.atan2(bias.z,bias.x);
     change=tickCount+75+getRandom().nextInt(70);
     int x=(int)Math.floor(getX()+46*Math.cos(heading)),z=(int)Math.floor(getZ()+46*Math.sin(heading));
     double y=level().hasChunkAt(new BlockPos(x,0,z))?level().getHeight(Heightmap.Types.MOTION_BLOCKING,x,z)+9+getRandom().nextInt(13):getY();
     goal=new Vec3(x+.5,Math.min(y,level().getMaxY()-getBbHeight()-1),z+.5);
    }
    double floor=level().getHeight(Heightmap.Types.MOTION_BLOCKING,blockPosition().getX(),blockPosition().getZ())+6;
    steer(new Vec3(goal.x,Math.max(goal.y,floor),goal.z),cruise());
   }
   void hunt(ServerLevel server){
    if(prey!=null&&(!edible(prey)||distanceToSqr(prey)>1600||++chaseTime>200)){prey=null;scan=tickCount+30;}
    if(prey!=null||tickCount<scan||!food.hungry())return;
    scan=tickCount+35;chaseTime=0;
    double best=32*32;
    for(Mob m:server.getEntitiesOfClass(Mob.class,getBoundingBox().inflate(32))){
     double cost=distanceToSqr(m);
     if(cost<best&&huntable(m)&&hasLineOfSight(m)){best=cost;prey=m;}
    }
   }
   void tick(ServerLevel server){
    var box=getBoundingBox().deflate(.001);
    boolean water=Sea.afloat(server,box);
    if(!initialized)mode(water);
    if(wet&&!water&&!launch)mode(false);
    if(!wet&&water){mode(true);flightMotion=Vec3.ZERO;}
    if(tickCount>=biteReady-10)getEntityData().set(BITE,false);
    if(launch){takeoff();return;}
    if(!wet&&(onGround()||!server.noCollision(Dragon.this,box.move(0,-.85,0)))){
     steer(position().add(0,5,0),cruise());return;
    }
    LivingEntity enemy=getTarget();
    if(!breath.valid(enemy)||!Pursuit.tracks(distanceToSqr(enemy)))enemy=null;
    if(enemy!=null)breach=0;
    if(breach>0){
     breach--;
     if(wet){
      Vec3 up=new Vec3(0,.48,0);
      if(safe(up,false)){flightMotion=up;return;}
      breach=0;
     }else{
      breach=0;landAfter=tickCount+24;
      playSound(SoundEvents.DOLPHIN_JUMP,1.3f,.65f);
      server.sendParticles(ParticleTypes.SPLASH,getX(),getY(),getZ(),44,1,.32,1,.25);
     }
    }
    if(enemy==null)hunt(server);else prey=null;
    LivingEntity victim=enemy==null?prey:enemy;
    boolean aquatic=victim!=null&&(victim.isInWater()||server.getFluidState(victim.blockPosition()).is(net.minecraft.tags.FluidTags.WATER));
    if(breath.victim!=null||enemy!=null&&aquatic==wet){
     if(breath.hoverAttack())return;
    }
    if(victim!=null){
     goal=port=null;

     if(wet&&!aquatic){takeoff();return;}
     Vec3 center=victim.getBoundingBox().getCenter();
     double range=distanceToSqr(victim);
     if(enemy!=null&&tickCount>=whirlReady&&range<=18*18&&hasLineOfSight(enemy)){
      Vortex.whirlpool(server,Dragon.this,victim.position().add(0,.25,0));whirlReady=tickCount+180;
     }
     if(!wet&&aquatic){
      Vec3 pool=Sea.pool(Dragon.this,victim.getX(),victim.getZ());
      if(pool!=null){steer(pool,cruise());return;}
      if(enemy!=null&&breath.hoverAttack())return;
     }
     if((wet||enemy==null&&(!aquatic||prey.getType()!=favorite()))&&range<Math.pow(2.8+getBbWidth()*.5,2)&&hasLineOfSight(victim)&&tickCount>=biteReady){
      biteReady=tickCount+20;getEntityData().set(BITE,true);swingForAttack(InteractionHand.MAIN_HAND);
      if(enemy!=null)enemy.hurtServer(server,Sea.pressure(Dragon.this),(float)getAttributeValue(Attributes.ATTACK_DAMAGE));
      else{
       float mealHealth=prey.getHealth();
    MEAL.set(prey);
       try{prey.kill(server);}finally{MEAL.remove();}
       if(prey.isDeadOrDying()){boolean squid=prey.getType()==favorite();
        prey.discard();finishMeal(server,squid);if(squid&&wet)breach=80;playSound(SoundEvents.GENERIC_EAT,1,.8f);}
       prey=null;scan=tickCount+40;
      }
      flightMotion=Vec3.ZERO;return;
     }
     Vec3 aim=center.add(0,wet?-getBbHeight()*.38:enemy==null?1.25:6,0);
     if(!wet&&enemy!=null){
      double a=tickCount*.025;
      aim=aim.add(9*Math.cos(a),2*Math.sin(a),9*Math.sin(a));
     }
     steer(aim,wet?.34:cruise());return;
    }
    if(searching()){
     if(wet){takeoff();return;}
     if(goal==null||tickCount>=change||distanceToSqr(goal)<5||regionDistance(goal.x,goal.z)>regionRadius()||goal.y>getY()+10){
      goal=null;change=tickCount+90;
      double a=regionDistance(getX(),getZ())>65?Math.atan2(searchCenter.getZ()-getZ(),searchCenter.getX()-getX()):heading;
      for(int i=0;i<14;i++){
       double dir=a+(getRandom().nextDouble()-.5)*(i<7?2:6.28);
       double x=getX()+32*Math.cos(dir),z=getZ()+32*Math.sin(dir);
       if(regionDistance(x,z)>regionRadius())continue;
       Vec3 pool=Sea.pool(Dragon.this,x,z);
       if(pool!=null){goal=pool.add(0,getBbHeight()*.58+2.7,0);heading=dir;break;}
      }
     }
     if(goal==null){
      // Shorter passes in a narrow bay. Stay airborne even when there is no room to dive.
      double a=Math.atan2(searchCenter.getZ()-getZ(),searchCenter.getX()-getX())+getRandom().nextDouble()-.5;
      int tx=(int)Math.floor(getX()+12*Math.cos(a)),tz=(int)Math.floor(getZ()+12*Math.sin(a));
      if(server.hasChunkAt(new BlockPos(tx,0,tz))){
       goal=new Vec3(tx+.5,server.getHeight(Heightmap.Types.MOTION_BLOCKING,tx,tz)+4,tz+.5);
       change=tickCount+30;
      }
     }
     if(goal!=null)steer(goal,cruise());else flightMotion=Vec3.ZERO;
     return;
    }
    if(wet)waterRoam();else airRoam();
   }
  }


  boolean bog(){return getType()==BOG.get();}
  static final EntityDataAccessor<Boolean> HIDDEN=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  static final EntityDataAccessor<Long> ROLL_TIME=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.LONG);
  float rollAge(float pt){return (level().getGameTime()-getEntityData().get(ROLL_TIME))+pt;}
  boolean lyingLow(){return getEntityData().get(HIDDEN);}
  private boolean marshMotion;
  private final class MarshGoal extends Goal {
   final LightningGoal acid=new LightningGoal();
   LivingEntity held;
   Mob prey;
   Vec3 shore,swim,from,to;
   int nextTrip,elapsed,nextWalk,nextScan,nextRoll,nextSweep,rolling,burst,ambushEnd,timeout,chew;
   boolean hidden,active;
   MarshGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   @Override public boolean canUse(){return isAlive()&&!isPassenger()&&!isLeashed();}
   @Override public boolean canContinueToUse(){return canUse();}
   @Override public void start(){nextTrip=tickCount+240+getRandom().nextInt(81);}
   @Override public void stop(){
    hide(false);land();held=null;prey=null;shore=swim=null;getNavigation().stop();
    if(acid.victim!=null)acid.stop();
    getEntityData().set(BITE,false);
   }
   void hide(boolean value){
    hidden=value;getEntityData().set(HIDDEN,value);
    if(value){ambushEnd=tickCount+(active?100:180);swim=null;getNavigation().stop();}
   }
   void motion(Vec3 step){
    marshMotion=true;flightMotion=step;getNavigation().stop();
   }
   void face(Vec3 step){
    if(step.horizontalDistance()<.02)return;
    float angle=(float)Math.toDegrees(Math.atan2(-step.x,step.z));
    setYRot(getYRot()+(float)Math.max(-18,Math.min(18,Math.IEEEremainder(angle-getYRot(),360))));
    setYBodyRot(getYRot());setYHeadRot(getYRot());
   }
   void land(){
    from=to=null;marshMotion=false;flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);
    getEntityData().set(AIR,false);getEntityData().set(GLIDE,false);resetFallDistance();
    nextTrip=tickCount+240+getRandom().nextInt(81);
   }
   Vec3 arcAt(int t){double u=t/120.;return from.lerp(to,u).add(0,7*Math.sin(Math.PI*u),0);}
   boolean clear(Vec3 a,Vec3 b){
    var box=getBoundingBox().deflate(.001).move(a.subtract(position())).expandTowards(b.subtract(a));
    return Sea.loaded(level(),box)&&level().noCollision(Dragon.this,box)&&!Habitat.sanctuary(level(),BlockPos.containing(b));
   }
   boolean takeOff(){
    nextTrip=tickCount+55;
    Vec3 bias=Habitat.direction(Dragon.this);
    for(int attempt=0;attempt<10;attempt++){
     double angle=bias!=null&&attempt<4?Math.atan2(bias.z,bias.x)+getRandom().nextDouble()-.5:getRandom().nextDouble()*6.283;
     double r=17+getRandom().nextDouble()*18;
     Vec3 dest=position().add(r*Math.cos(angle),0,r*Math.sin(angle));
     if(!level().hasChunkAt(BlockPos.containing(dest)))continue;
     int x=(int)Math.floor(dest.x),z=(int)Math.floor(dest.z);
     int y=level().getHeight(Heightmap.Types.MOTION_BLOCKING,x,z);
     if(Math.abs(y-getY())>6)continue;
     var base=new BlockPos(x,y-1,z);
     if(level().getFluidState(base).is(net.minecraft.tags.FluidTags.WATER))to=new Vec3(x+.5,y-.35,z+.5);
     else to=landing(dest,6);
     if(to==null)continue;
     from=position();boolean valid=true;
     for(int i=0;i<120;i+=5)if(!clear(arcAt(i),arcAt(i+5))){valid=false;break;}
     if(!valid||!level().getWorldBorder().isWithinBounds(BlockPos.containing(to))){from=to=null;continue;}
     elapsed=0;getNavigation().stop();getEntityData().set(AIR,true);
     playSound(SoundEvents.ENDER_DRAGON_FLAP,.7f,.76f);return true;
    }
    return false;
   }
   void fly(){
    if(elapsed>=120||horizontalCollision&&elapsed>3){land();return;}
    Vec3 dest=arcAt(++elapsed);
    if(!clear(position(),dest)){land();return;}
    Vec3 step=dest.subtract(position());
    if(step.length()>.8){land();return;}
    face(step);motion(step);
   }
   boolean shallow(){
    if(!isInWater())return false;
    int surface=Mire.surface(level(),blockPosition());
    return Mire.depth(level(),new BlockPos(blockPosition().getX(),surface-1,blockPosition().getZ()))>0;
   }
   Vec3 waterSite(boolean bank){
    for(int i=0;i<18;i++){
     double a=getRandom().nextDouble()*6.283,r=3+getRandom().nextDouble()*10;
     int x=(int)Math.floor(getX()+r*Math.cos(a)),z=(int)Math.floor(getZ()+r*Math.sin(a));
     if(!level().hasChunkAt(new BlockPos(x,0,z)))continue;
     int y=level().getHeight(Heightmap.Types.MOTION_BLOCKING,x,z);
     BlockPos p=new BlockPos(x,y-1,z);
     if(Math.abs(y-getY())>4||Habitat.sanctuary(level(),p))continue;
     if(Mire.depth(level(),p)>0)return new Vec3(x+.5,y-.65,z+.5);
     if(bank&&level().getBlockState(p).isFaceSturdy(level(),p,Direction.UP))return new Vec3(x+.5,y+.05,z+.5);
    }
    return null;
   }
   void paddle(Vec3 dest,double speed,boolean hide){
    int top=Mire.surface(level(),blockPosition());
    double waterY=top-(hide?1.68:.88)*getScale();
    Vec3 delta=dest==null?Vec3.ZERO:dest.subtract(position());
    if(dest!=null&&dest.y>=top-.1&&delta.horizontalDistance()<4)waterY=dest.y+.16;
    Vec3 step=delta.horizontal().normalize().scale(Math.min(speed,delta.horizontalDistance()));
    step=step.add(0,Math.max(-.19,Math.min(.22,(waterY-getY())*.34)),0);
    if(horizontalCollision&&!hide){step=step.add(0,.29,0);swim=null;}
    motion(step);face(step);
   }
   void meal(ServerLevel l,Mob m){
    if(!edible(m))return;
    MEAL.set(m);try{m.kill(l);}finally{MEAL.remove();}
    if(m.isDeadOrDying()){m.discard();finishMeal(l,m.getType()==favorite());playSound(SoundEvents.GENERIC_EAT,1,.65f);}
    prey=null;nextScan=tickCount+40;
   }
   void roll(ServerLevel l){
    var victim=held;
    if(victim.isPassenger()||victim.isVehicle()||isAlliedTo(victim)||!victim.isAlive()||victim.level()!=l||!Vortex.vulnerable(victim)||distanceToSqr(victim)>Math.pow(3+4*getScale(),2)
       ||!hasLineOfSight(victim)||rolling>=32){
     held=null;getEntityData().set(BITE,false);return;
    }
    motion(Vec3.ZERO);
    Vec3 f=Vec3.directionFromRotation(0,getYRot());
    Vec3 jaw=position().add(f.scale(2.75*getScale())).add(0,.38*getScale(),0);
    Vec3 pull=jaw.subtract(victim.position()).scale(.52);
    if(pull.length()>.55)pull=pull.normalize().scale(.55);
    Vortex.blow(victim,pull);
    if(rolling%10==0){
     playSound(SoundEvents.GENERIC_SPLASH,.83f,.74f);
     l.sendParticles(ParticleTypes.SPLASH,jaw.x,jaw.y,jaw.z,14,.45,.32,.45,.15);
     boolean hunting=victim==prey&&edible(prey);
     float amount=(float)getAttributeValue(Attributes.ATTACK_DAMAGE)*.30f;
     if(hunting&&(victim.getHealth()<=amount||rolling==30)){meal(l,prey);held=null;getEntityData().set(BITE,false);return;}
     victim.hurtServer(l,damageSources().mobAttack(Dragon.this),amount);
    }
    rolling++;
   }
   void hunt(ServerLevel l){
    if(prey!=null&&(!edible(prey)||tickCount>timeout||distanceToSqr(prey)>1600)){prey=null;nextScan=tickCount+20;}
    if(prey!=null||tickCount<nextScan||!food.hungry())return;
    nextScan=tickCount+(hidden?3:active?8:18);
    double radius=hidden?8:active?32:24,best=radius*radius+1;
    for(var m:l.getEntitiesOfClass(Mob.class,getBoundingBox().inflate(radius))){
     if(!huntable(m)||!hasLineOfSight(m)||distanceToSqr(m)>radius*radius)continue;
     double score=distanceToSqr(m);
     if(score<best){prey=m;best=score;}
    }
    if(prey!=null)timeout=tickCount+220;
   }
   @Override public void tick(){
    if(!(level() instanceof ServerLevel l))return;
    if(social.motion!=null)return;
    marshMotion=false;
    active=l.isRaining()||l.isDarkOutside();
    if(held instanceof Dragon&&held!=getTarget())held=null;
    if(held!=null){roll(l);return;}
    if(prey!=null&&!edible(prey))prey=null;
    getEntityData().set(BITE,tickCount<chew);
    LivingEntity enemy=getTarget();
    if(enemy!=null&&(!enemy.isAlive()||enemy.level()!=l||!Vortex.vulnerable(enemy)||!canAttack(enemy)||distanceToSqr(enemy)>4096)){
     setTarget(null);enemy=null;
    }
    if(enemy==null&&tickCount%4==0){
     double nearest=144.01;
     for(Player p:l.players()){
      double dist=distanceToSqr(p);
      if(dist<=144&&dist<nearest&&Vortex.vulnerable(p)&&canAttack(p)&&!isAlliedTo(p)&&hasLineOfSight(p)&&!Habitat.sanctuary(l,p.blockPosition())){
       enemy=p;nearest=dist;
      }
     }
     if(enemy!=null)setTarget(enemy);
    }
    if(enemy!=null)prey=null;
    if(acid.victim!=null){if(acid.hoverAttack()){motion(Vec3.ZERO);return;}}
    if(from!=null){
     if(enemy!=null&&acid.hoverAttack()){motion(Vec3.ZERO);return;}
     fly();return;
    }
    if(burst==0&&!onGround()&&!isInWater())return;
    if(enemy==null&&food.hungry()){
     if(!hidden&&shallow()&&prey==null&&tickCount>=ambushEnd){hide(true);nextScan=0;}
     hunt(l);
    }
    LivingEntity victim=enemy!=null?enemy:prey;
    if(hidden){
     if(victim!=null&&distanceToSqr(victim)<=64){
      burst=8;hide(false);playSound(SoundEvents.GENERIC_SPLASH,1.4f,.65f);
      l.sendParticles(ParticleTypes.SPLASH,getX(),getY()+getScale(),getZ(),36,1,.5,1,.26);
     }else if(enemy!=null||!shallow()||!food.hungry()||!searching()&&tickCount>=ambushEnd){
      hide(false);ambushEnd=tickCount+80;
     }else{motion(Vec3.ZERO);if(!searching()||tickCount<=ambushEnd-(active?80:160))paddle(null,0,true);return;}
    }
    if(victim!=null){
     double dist=distanceTo(victim);
     Vec3 offset=victim.position().subtract(position());
     if(enemy!=null&&tickCount>=nextSweep&&Mire.sweep(l,Dragon.this)){
      nextSweep=tickCount+80;getEntityData().set(NOVA,l.getGameTime());
     }
     face(offset);getLookControl().setLookAt(victim,45,35);
     if(burst>0&&dist>1.5+getScale()){
      motion(offset.normalize().scale(.87).add(0,burst>=7?.23:0,0));burst--;return;
     }
     burst=0;
     if(dist<=1+2.7*getScale()&&hasLineOfSight(victim)){
      if(tickCount>=nextRoll&&!victim.isPassenger()&&!victim.isVehicle()){
       held=victim;rolling=0;nextRoll=tickCount+120;
       getEntityData().set(ROLL_TIME,l.getGameTime());getEntityData().set(BITE,true);roll(l);return;
      }
      if(tickCount>=chew+12){
       chew=tickCount+8;getEntityData().set(BITE,true);
       if(enemy!=null)doHurtTarget(l,enemy);else meal(l,prey);
      }
      motion(Vec3.ZERO);return;
     }
     if(enemy!=null&&acid.hoverAttack()){motion(Vec3.ZERO);return;}
     if(isInWater())paddle(victim.position(),active?.36:.31,false);
     else if(tickCount%8==0||getNavigation().isDone())getNavigation().moveTo(victim,Pursuit.RUN*(active?1.15:1));
     return;
    }
    burst=0;
    if(tickCount>=nextTrip&&takeOff()){fly();return;}
    if(isInWater()){
     if(swim==null||tickCount>=nextWalk||distanceToSqr(swim)<1){
      swim=waterSite(true);nextWalk=tickCount+(active?45:90);
     }
     paddle(swim,active?.25:.16,false);
    }else if(tickCount>=nextWalk){
     nextWalk=tickCount+(active?40:86)+getRandom().nextInt(32);
     shore=waterSite(false);
     if(shore!=null&&(food.hungry()||getRandom().nextBoolean()))getNavigation().moveTo(shore.x,shore.y,shore.z,1.1);
     else{
      var walk=net.minecraft.world.entity.ai.util.DefaultRandomPos.getPos(Dragon.this,12,5);
      if(walk!=null)getNavigation().moveTo(walk.x,walk.y,walk.z,active?1.15:.85);
     }
    }
   }
  }


  boolean venom(){return getType()==VENOM.get();}
  @Override protected float sanitizeScale(float scale){
   return smallSpecies(getType())?Math.min(Tier.SMALL.scale,super.sanitizeScale(scale)):super.sanitizeScale(scale);
  }
  @Override public boolean doHurtTarget(ServerLevel server,Entity target){
   if(gem())return false;
   float health=dread()&&target instanceof LivingEntity e?e.getHealth():0;
   boolean hit=super.doHurtTarget(server,target);
   if(hit&&dread()&&target instanceof LivingEntity e)Nightmare.drain(server,this,health-e.getHealth());
   if(hit&&venom()&&target instanceof LivingEntity m)Venom.poison(this,m,100,1);
   return hit;
  }
  private int stingReady;
  boolean gem(){return getType()==GEM.get();}
  private int alarmUntil,basking;
  private Vec3 danger;
  private void glimmerTick(ServerLevel l){
   if(getTarget()!=null)setTarget(null);
   if(tickCount%16==0){
    double w=getScale();
    l.sendParticles(ParticleTypes.END_ROD,getX(),getY()+2.2*w,getZ(),2,.82*w,.45*w,.8*w,.009);
   }
   if(food.hungry()&&!searching()&&onGround()&&tickCount>alarmUntil&&l.isBrightOutside()&&l.canSeeSky(blockPosition())){
    if(++basking>=160){
     food.eat();basking=0;playSound(SoundEvents.AMETHYST_BLOCK_CHIME,.65f,1.15f);
    }
   }else if(!food.hungry())basking=0;
  }
  private final class EscapeGoal extends Goal {
   int next;
   EscapeGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK));}
   @Override public boolean canUse(){return danger!=null&&tickCount<alarmUntil&&onGround()&&!isLeashed()&&!isPassenger();}
   @Override public boolean canContinueToUse(){return tickCount<alarmUntil&&!isLeashed()&&!isPassenger();}
   @Override public void tick(){
    if(tickCount<next)return;
    next=tickCount+12;
    Vec3 path=net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(Dragon.this,14,5,danger);
    if(path!=null)getNavigation().moveTo(path.x,path.y,path.z,1.48);
   }
   @Override public void stop(){getNavigation().stop();}
  }
  boolean wyrm(){return getType()==WYRM.get();}
  private BlockPos refuge;
  private int nextBlink,pauseFlight;
  private void riftTick(ServerLevel l){
   if(l.dimension()==Level.END&&!isPassenger()){
    if(onGround()&&(refuge==null||tickCount%10==0)&&Rift.safe(this,blockPosition())!=null)refuge=blockPosition();
    if(!onGround()&&getY()<l.getMinY()+10&&getDeltaMovement().y<=0){
     Vec3 p=Rift.rescue(this,refuge);
     pauseFlight=tickCount+8;flightMotion=Vec3.ZERO;setTarget(null);
     getEntityData().set(AIR,false);getEntityData().set(GLIDE,false);
     if(p!=null){Rift.blink(l,this,p);refuge=blockPosition();}
     else {setDeltaMovement(0,.82,0);resetFallDistance();}
     return;
    }
   }
   if(tickCount>=novaReady&&!getEntityData().get(CHARGE)&&Rift.pulse(l,this)){
    novaReady=tickCount+200;getEntityData().set(NOVA,l.getGameTime());
   }
   if(novaAge(0)>=0&&novaAge(0)<16)Rift.pull(l,this);
  }
  @Override public boolean hurtServer(ServerLevel l,DamageSource src,float amount){
   if(ownedBy(src.getEntity()))return false;
   if(src.getEntity() instanceof Dragon source&&Factions.spare(source,this))return false;
   if(wyrm()&&isAlive()&&!isNoAi()&&amount>0&&tickCount>=nextBlink&&onGround()&&!isPassenger()&&!isLeashed()
     &&!getEntityData().get(AIR)&&!getEntityData().get(CHARGE)&&!isInvulnerableTo(l,src)
     &&src.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)&&!src.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)&&!src.is(Sea.WATER)){
    Vec3 p=Rift.dodge(this);
    if(p!=null){
     nextBlink=tickCount+100;Rift.blink(l,this,p);
     if(src.getEntity() instanceof LivingEntity attacker&&Rift.enemy(this,attacker)&&Pursuit.tracks(distanceToSqr(attacker)))setTarget(attacker);
     return false;
    }
   }
   boolean damaged=super.hurtServer(l,src,amount);
   if(damaged&&src.getEntity() instanceof LivingEntity enemy)social.hurt(l,this,enemy);
   if(damaged&&gem()&&isAlive()&&!isNoAi()){
    danger=src.getEntity()!=null?src.getEntity().position():position();
    alarmUntil=tickCount+100;setTarget(null);
    l.sendParticles(ParticleTypes.END_ROD,getX(),getEyeY(),getZ(),18,.45,.48,.45,.1);
   }
   return damaged;
  }


  boolean doom(){return getType()==DOOM.get();}
  boolean reassembled;
  private int eruption;
  boolean grave(){return getType()==GRAVE.get();}
  @Override public boolean killedEntity(ServerLevel l,LivingEntity victim,DamageSource cause){
   boolean result=super.killedEntity(l,victim,cause);
   if(grave())Grave.harvest(l,this,victim);
   return result;
  }
  boolean dread(){return getType()==DREAD.get();}
  boolean ice(){return getType()==RIME.get();}
  @Override public boolean canFreeze(){return !ice()&&super.canFreeze();}
  boolean gale(){return getType()==GALE.get();}
  double cruise(){return Pursuit.CRUISE*(gale()?FlightPath.WIND_SPEED:1);}
  boolean stone(){return getType()==STONE.get();}
  private boolean grazes(){return forest()||stone();}
  public boolean forest(){return getType()==BRIAR.get();}
  private boolean storm(){return getType()==DRAGON.get();}
  @Override public void thunderHit(ServerLevel world,LightningBolt bolt){
   // Vanilla strikes ignite the victim before checking damage immunity.
   if(!storm())super.thunderHit(world,bolt);
  }
  @Override public boolean isInvulnerableTo(ServerLevel world,DamageSource source){
   if(doom()&&(source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)||source.is(net.minecraft.world.damagesource.DamageTypes.LAVA)))return true;
   if(grave()&&Grave.immune(source))return true;
   if(bog()&&Mire.immune(source))return true;
   if(venom()&&Venom.immune(source))return true;
   if(tide()&&Sea.immune(source))return true;
   if(ice()&&Frost.cold(source))return true;
   return Vulnerability.lightningImmune(storm(),
     source.is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT),
     source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING))
     ||super.isInvulnerableTo(world,source);
  }
  static final class Vulnerability {
   static float wind(float amount,boolean lightning,boolean projectile){
    return amount*(lightning?1.5f:projectile?.5f:1f);
   }
   static boolean lightningImmune(boolean storm,boolean bolt,boolean tagged){
    return storm && (bolt || tagged);
   }
   static float adjust(float damage,boolean briarwood,boolean storm,boolean fire,boolean freezing){
    boolean vulnerable=(briarwood && fire) || (storm && freezing);
    return vulnerable ? damage * 1.5F : damage;
   }
  }
  private float adjustDamage(DamageSource source,float damage){
   if(wyrm())return Rift.damage(source,damage);
   if(doom())return Inferno.damage(source,damage);
   if(grave())return Grave.damage(this,source,damage);
   if(dread())return Nightmare.damage(this,source,damage);
   if(bog())return Mire.damage(source,damage);
   if(venom()&&Frost.cold(source))return damage*1.5f;
   if(tide())return Vulnerability.wind(damage,source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)||source.is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT),false);
   if(gale())return Vulnerability.wind(damage,
    source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)||source.is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT),
    source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE));
   if(stone())return Geology.damage(source,damage);
   return Vulnerability.adjust(damage,forest()||ice(),storm(),
     source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE),
     source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING));
  }
  private boolean foodItem(ItemStack stack){
   if(gem())return stack.is(Items.AMETHYST_SHARD);
   if(stone())return Geology.food(stack);
   return stack.is(Items.WHEAT)||stack.is(Items.APPLE)||stack.is(Items.CARROT)||stack.is(Items.BEETROOT)
    ||stack.is(Items.SWEET_BERRIES)||stack.is(Items.SHORT_GRASS)||stack.is(Items.TALL_GRASS)||stack.is(Items.FERN);
  }
  private boolean forageAt(BlockPos at){
   if(stone())return Geology.rock(level().getBlockState(at.below()))&&level().getFluidState(at).isEmpty();
   var block=level().getBlockState(at).getBlock();
   return block==Blocks.SHORT_GRASS||block==Blocks.TALL_GRASS||block==Blocks.FERN||block==Blocks.LARGE_FERN;
  }
  private final class GrazeGoal extends Goal {
   BlockPos patch;
   Vec3 site;
   boolean flying,done;
   int next,age,chew;
   GrazeGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   boolean hungry(){return food.hungry()&&isAlive()&&getTarget()==null&&!isPassenger()&&!isLeashed()&&!isInLiquid();}
   @Override public boolean canUse(){
    if(tickCount<next||searching()||!hungry())return false;
    next=tickCount+40;flying=getEntityData().get(AIR);
    if(!flying&&!onGround())return false;
    int x0=blockPosition().getX(),z0=blockPosition().getZ();
    for(int r=0;r<=12;r++)for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
     if(Math.max(Math.abs(a),Math.abs(b))!=r)continue;
     int x=x0+a,z=z0+b;
     if(!level().hasChunksAt(x,z,x,z))continue;
     int y=level().getHeight(Heightmap.Types.MOTION_BLOCKING,x,z);
     if(Math.abs(y-getY())>(flying?23:5))continue;
     BlockPos pos=new BlockPos(x,y,z);
     if(!forageAt(pos))continue;
     if(flying){
      site=landing(Vec3.atBottomCenterOf(pos),24);
      if(site==null||!clearDescent(site))continue;
     }else if(distanceToSqr(Vec3.atBottomCenterOf(pos))>5){
      var path=getNavigation().createPath(pos,1);
      if(path==null||!path.canReach())continue;
     }
     patch=pos;return true;
    }
    return false;
   }
   @Override public void start(){
    age=chew=0;done=false;getNavigation().stop();
    if(flying){getEntityData().set(AIR,true);getEntityData().set(GLIDE,true);}
   }
   @Override public boolean canContinueToUse(){return !done&&age<220&&hungry()&&forageAt(patch);}
   private void touchDown(){
    flying=false;getEntityData().set(GLIDE,false);getEntityData().set(AIR,false);
    flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);resetFallDistance();
   }
   @Override public void tick(){
    age++;
    if(done||!hungry())return;
    Vec3 pos=Vec3.atBottomCenterOf(patch);
    getLookControl().setLookAt(pos.x,pos.y,pos.z,35,50);
    if(flying){
     Vec3 delta=site.subtract(position());
     if(delta.length()<.12||age>110||(age>2&&(horizontalCollision||verticalCollision))){touchDown();return;}
     flightMotion=delta.normalize().scale(Math.min(.34,delta.length()));
     if(delta.horizontalDistance()>.1)setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
     setYBodyRot(getYRot());return;
    }
    if(!onGround()||distanceToSqr(pos)>5){
     if(age%12==1)getNavigation().moveTo(pos.x,pos.y,pos.z,1);
     return;
    }
    getNavigation().stop();getEntityData().set(BITE,true);
    if(++chew<16||!(level() instanceof ServerLevel server))return;
    done=true;
    if(!forageAt(patch))return;
    if(stone()){
     // Scrape minerals from the exposed surface without excavating terrain.
     finishMeal(server,favoriteBlock(level().getBlockState(patch.below())));
     playSound(SoundEvents.POINTED_DRIPSTONE_LAND,.8f,.7f);
     server.sendParticles(Geology.dust(),pos.x,pos.y+.2,pos.z,18,.36,.18,.36,.09);
     return;
    }
    boolean grief=net.neoforged.neoforge.event.EventHooks.canEntityGrief(server,Dragon.this);
    int eaten=0;boolean fern=false;
    for(int[] v:new int[][]{{0,0},{1,0},{-1,0},{0,1},{0,-1}}){
     BlockPos at=patch.offset(v[0],0,v[1]);
     if(!forageAt(at))continue;
     boolean large=favoriteBlock(server.getBlockState(at));
     if(grief&&(!net.neoforged.neoforge.event.EventHooks.onEntityDestroyBlock(Dragon.this,at,server.getBlockState(at))||!server.destroyBlock(at,false,Dragon.this)))continue;
     server.sendParticles(ParticleTypes.COMPOSTER,at.getX()+.5,at.getY()+.4,at.getZ()+.5,7,.22,.2,.22,.05);
     fern|=large;
     if(++eaten==3)break;
    }
    if(eaten>0){finishMeal(server,fern);playSound(SoundEvents.GENERIC_EAT,1,.8f);}
   }
   @Override public void stop(){
    if(flying)touchDown();
    getEntityData().set(BITE,false);getNavigation().stop();next=tickCount+60;
   }
  }
  private Tier tier=Tier.LARGE;
  void setTier(Tier value){
   tier=grave()?Tier.ANCIENT:value.limited(smallSpecies(getType()),keeper!=null);
   tier.applyDamage(getAttribute(Attributes.ATTACK_DAMAGE));
   var scale=getAttribute(Attributes.SCALE);
   if(scale!=null&&scale.getBaseValue()!=tier.scale){
    scale.setBaseValue(tier.scale);
    refreshDimensions();
   }
  }
  float vineDamage(){return wildDamage(tier.vineDamage());}
  private final Hunger food=new Hunger();
  private static final EntityDataAccessor<Boolean> BITE=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  private float bite,prevBite;
  public float eating(float partial){return prevBite+(bite-prevBite)*partial;}
  @Override protected void addAdditionalSaveData(ValueOutput out){
   if(keeper!=null){out.putLong("DragonHatchedAt",hatchedAt);out.putString("DragonOwner",keeper.getUUID().toString());out.putBoolean("DragonStay",stay);}
   super.addAdditionalSaveData(out);
   if(wyrm()&&refuge!=null&&level().dimension()==Level.END)out.putLong("NullwyrmRefuge",refuge.asLong());
   out.putBoolean("WildStrengthApplied",keeper==null);
   if(gem())out.putLong("NextDonation",nextDonation);
   if(grave())out.putBoolean("Reassembled",reassembled);
   out.putString("DragonVariant",variation().label);
   out.putString(Tier.KEY,tier.label);
   if(food.hungry()&&!tame()&&food.choice!=Hunger.UNDECIDED){
    out.putInt("MealChoice",food.choice);
    if(searching())out.putLong("MealRegion",searchCenter.asLong());
   }
   if(gem())out.putLong("HarmonyUntil",harmonyUntil);
   out.putInt("Satiation",food.amount);out.putInt("HungerTicks",food.elapsed);
  }
  @Override protected void readAdditionalSaveData(ValueInput in){
   super.readAdditionalSaveData(in);
   nextDonation=in.getLongOr("NextDonation",0);
   variation(Variant.parse(in.getStringOr("DragonVariant","Normal")));
   reassembled=in.getBooleanOr("Reassembled",false);
   keeper=null;getEntityData().set(TAMED,false);
   in.getString("DragonOwner").ifPresent(id->bondTo(java.util.UUID.fromString(id)));
   if(keeper==null){
    updateStrength();
    // Preserve health percentage when migrating wild dragons saved before this bonus.
    float hp=in.getFloatOr("Health",getHealth());
    setHealth(grave()||in.getBooleanOr("WildStrengthApplied",false)?hp:wildDamage(hp));
   }
   stay=in.getBooleanOr("DragonStay",false);
   setTier(Tier.parse(in.getStringOr(Tier.KEY,keeper==null?"Large":"Baby")));
   // Older saves have no hatch timestamp. Start their current stage on first load.
   if(keeper!=null)hatchedAt=in.getLongOr("DragonHatchedAt",hatchedAt-(tier==Tier.SMALL?Tier.GROWTH_STEP:0));
   var follow=getAttribute(Attributes.FOLLOW_RANGE);
   if(follow!=null&&follow.getBaseValue()==24)follow.setBaseValue(Pursuit.RANGE);
   long last=in.getLongOr("NullwyrmRefuge",Long.MIN_VALUE);
   refuge=wyrm()&&level().dimension()==Level.END&&last!=Long.MIN_VALUE?BlockPos.of(last):null;
   harmonyUntil=in.getLongOr("HarmonyUntil",0);
   food.restore(in.getIntOr("Satiation",100),in.getIntOr("HungerTicks",0));
   food.choice=in.getIntOr("MealChoice",Hunger.UNDECIDED);
   if(food.choice==Hunger.FAVORITE&&favorite()==null&&!gem()&&!grazes()&&!wyrm())food.choice=Hunger.ORDINARY;
   searchCenter=food.selective()?BlockPos.of(in.getLongOr("MealRegion",blockPosition().asLong())):null;
  }
  @Override protected InteractionResult mobInteract(Player player,InteractionHand hand){
   var offered=player.getItemInHand(hand);
   if(gem()&&hand==InteractionHand.MAIN_HAND){
    var off=player.getOffhandItem();
    if(acceptsFavorite(offered)&&off.is(Items.GLASS_BOTTLE)){Blood.donate(this,player,offered,off);return InteractionResult.SUCCESS;}
    if(acceptsFavorite(off)&&offered.is(Items.GLASS_BOTTLE)){Blood.donate(this,player,off,offered);return InteractionResult.SUCCESS;}
   }
   if(tame()&&offered.isEmpty()&&hand==InteractionHand.MAIN_HAND){
    if(ownedBy(player)){
     if(tier==Tier.MEDIUM&&!player.isShiftKeyDown()){
      if(isLeashed())player.sendOverlayMessage(Component.literal("Remove the lead before riding."));
      else if(!isVehicle()&&!player.isPassenger()){
       var seat=player.getBoundingBox().move(getPassengerRidingPosition(player).subtract(player.position()));
       if(!level().noCollision(player,seat))player.sendOverlayMessage(Component.literal("Make room above your dragon first."));
       else if(player.startRiding(this))player.sendOverlayMessage(Component.literal("WASD to move | Jump to climb | Look down + forward to land | Sneak to dismount"));
      }
      return InteractionResult.SUCCESS;
     }
     stay=!stay;
     player.sendOverlayMessage(Component.literal((variation()==Variant.NORMAL?"":variation().label+" | ")+(stay?"Staying here":"Following you")));
    }
    return InteractionResult.SUCCESS;
   }
   boolean special=acceptsFavorite(offered);
   boolean edibleItem=(gem()||grazes())?foodItem(offered):tame()&&(offered.is(Items.BEEF)||offered.is(Items.CHICKEN)||offered.is(Items.PORKCHOP)||offered.is(Items.COD)||offered.is(Items.SALMON));
   if(edibleItem||special&&(tame()||gem()||grazes()||grave())){
    if(level() instanceof ServerLevel server&&(!tame()||ownedBy(player))&&(food.amount<100||special&&getHealth()<getMaxHealth())){
     finishMeal(server,special);
     if(special&&(ice()||dread())){
      player.setItemInHand(hand,ItemUtils.createFilledResult(offered,player,new ItemStack(ice()?Items.BUCKET:Items.GLASS_BOTTLE)));
     }else offered.consume(1,player);
     playSound(SoundEvents.GENERIC_EAT,1,.85f);
    }
    return InteractionResult.SUCCESS;
   }
   if(hand==InteractionHand.MAIN_HAND&&player.getItemInHand(hand).isEmpty()){
    if(!level().isClientSide())player.sendSystemMessage(Component.literal((variation()==Variant.NORMAL?"":variation().label+" ")+tier.label+" "+(gem()?"Glimmerstone Dragon":wyrm()?"Nullwyrm Dragon":doom()?"Doomscale Dragon":grave()?"Gravecrest Dragon":dread()?"Dreadwing Dragon":bog()?"Bogmaw Dragon":venom()?"Venomquill Dragon":tide()?"Tidebreaker Dragon":ice()?"Rimefang Dragon":gale()?"Galewing Dragon":stone()?"Stonehorn Dragon":forest()?"Briarwood Dragon":cinder()?"Cindermaw Dragon":"Storm Dragon")+"  |  Health "+(int)Math.ceil(getHealth())+"/"+(int)getMaxHealth()+"  |  Satiation "+food.amount+"%"+(searching()?"  |  Seeking "+menu():food.hungry()?"  |  Hungry":"")));
    return InteractionResult.SUCCESS;
   }
   return super.mobInteract(player,hand);
  }
  private boolean edible(Mob m){
   if(tame()||gem()||grazes()||m==null||m==this||!m.isAlive()||m.isRemoved()||m.level()!=level()||m.isInvulnerable()||m.isVehicle()||m.isPassenger())return false;
   if(grave())return food.hungry()&&m.getType().builtInRegistryHolder().is(net.minecraft.tags.EntityTypeTags.SKELETONS)&&!m.hasCustomName()&&!m.isLeashed()&&!isAlliedTo(m)&&canAttack(m);
   if(bog())return food.hungry()&&Mire.preferred(m)&&!m.isLeashed()&&!m.hasCustomName()&&!isAlliedTo(m)&&canAttack(m);
   if(wyrm()&&food.hungry()&&m.getType()==EntityTypes.ENDERMITE)
    return !m.hasCustomName()&&!m.isLeashed()&&!isAlliedTo(m)&&canAttack(m);
   if(doom()&&food.hungry()&&(m.getType()==EntityTypes.HOGLIN||m.getType()==EntityTypes.STRIDER))
    return !m.hasCustomName()&&!m.isLeashed()&&!isAlliedTo(m)&&canAttack(m);
   if(venom()&&food.hungry()&&(m.getType()==EntityTypes.PARROT||m.getType()==EntityTypes.FROG||m.getType()==EntityTypes.OCELOT))
    return !m.isLeashed()&&!m.hasCustomName()&&!(m instanceof TamableAnimal pet&&pet.isTame())&&!isAlliedTo(m)&&canAttack(m);
   return food.accepts(EntityType.getKey(m.getType()).toString(),m.isLeashed()||m.hasCustomName()||
    (m instanceof TamableAnimal pet&&pet.isTame())||isAlliedTo(m),tide())&&canAttack(m);
  }
  private static final EntityDataAccessor<Boolean> CHARGE=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<org.joml.Vector3fc> ARC=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.VECTOR3);
  private static final EntityDataAccessor<Float> DIP=SynchedEntityData.defineId(Dragon.class,EntityDataSerializers.FLOAT);
  public float diveAngle(){return getEntityData().get(DIP);}
  private float breath,previousBreath;
  public float breath(float partial){return previousBreath+(breath-previousBreath)*partial;}
  public Vec3 arc(){return new Vec3(getEntityData().get(ARC));}
  private final class LightningGoal extends Goal {
   private LivingEntity victim;
   private int age,ready;
   private boolean launchOrb,nextOrb;
   private boolean gust,previousGust,hasCast;
   private Vec3 aim;
   private final java.util.Set<java.util.UUID> struck=new java.util.HashSet<>();
   LightningGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   private boolean valid(LivingEntity m){
    if(gem())return false;
    return m!=null&&m.isAlive()&&m.level()==level()&&canAttack(m)&&!isAlliedTo(m)
      &&!(m instanceof Mob mob&&edible(mob));
   }
   private boolean enabled(){return isAlive()&&(bog()||tide()||!isInLiquid())&&!isPassenger();}
   private boolean canCharge(boolean flying){
    LivingEntity m=getTarget();
    if(tickCount<ready||!enabled()||!valid(m))return false;
    double dist=position().add(0,(grave()?2.42:wyrm()?3.55:doom()?2.65:bog()?1.32:Bolt.THROAT)*getScale(),0).distanceToSqr(m.getBoundingBox().getCenter());
    return Bolt.canCharge(flying,onGround(),hasLineOfSight(m),tickCount,ready,dist);
   }
   // The flight goal owns movement while hovering. Only ground attacks
   // are scheduled independently, so starting a burst cannot end the route.
   @Override public boolean canUse(){return !getEntityData().get(AIR)&&onGround()&&canCharge(false);}
   @Override public boolean canContinueToUse(){
    return social.motion==null&&(!(victim instanceof Dragon)||victim==getTarget())&&enabled()&&Bolt.maintain(bog()||tide()||getEntityData().get(AIR),onGround(),age,victim==getTarget()&&valid(victim));
   }
   private boolean hoverAttack(){
    if(victim!=null&&!canContinueToUse()){stop();return false;}
    if(victim==null){
     if(!canCharge(true))return false;
     start();
    }
    getEntityData().set(GLIDE,false);
    flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);
    tick();return true;
   }
   @Override public void start(){
    victim=getTarget();
    launchOrb=doom()&&nextOrb;
    gust=gale()&&(hasCast?!previousGust:distanceToSqr(victim)<121);
    age=0;struck.clear();getNavigation().stop();
    getEntityData().set(CHARGE,true);
    playSound(grave()?SoundEvents.SKELETON_AMBIENT:wyrm()?SoundEvents.SHULKER_SHOOT:doom()?SoundEvents.FIRECHARGE_USE:dread()?SoundEvents.PHANTOM_SWOOP:bog()?SoundEvents.SLIME_SQUISH:venom()?SoundEvents.SPIDER_HURT:tide()?SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE:ice()?SoundEvents.AMETHYST_BLOCK_RESONATE:gale()?SoundEvents.BREEZE_INHALE:stone()?SoundEvents.AMETHYST_BLOCK_RESONATE:forest()?SoundEvents.BONE_MEAL_USE:cinder()?SoundEvents.FIRECHARGE_USE:SoundEvents.WARDEN_SONIC_CHARGE,.65f,1.65f);
   }
   private Vec3 soil(Vec3 origin,double depth){
    var hit=level().clip(new ClipContext(origin,origin.add(0,-depth,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,Dragon.this));
    if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||hit.getDirection()!=Direction.UP)return null;
    return hit.getLocation();
   }
   private void scorch(ServerLevel server,Bolt.Cone cone,int tick){
    int radius=server.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER);
    if(radius==0||!net.neoforged.neoforge.event.EventHooks.canEntityGrief(server,Dragon.this))return;
    int placed=0;
    for(int i=0;i<Bolt.Cone.RAYS&&placed<2;i++){
     Vec3 tip=cone.flameRay(tick,i);
     if(tip.y>=cone.origin.y)continue;
     // Include a surface exactly at the clipped endpoint, including steep dives.
     Vec3 beyond=tip.add(tip.subtract(cone.origin).normalize().scale(.001));
     if(!server.hasChunkAt(BlockPos.containing(beyond)))continue;
     var hit=server.clip(new ClipContext(cone.origin,beyond,ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,Dragon.this));
     if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK||hit.getDirection()!=Direction.UP)continue;
     BlockPos base=hit.getBlockPos(),at=base.above();
     if(!server.getWorldBorder().isWithinBounds(at)||!server.canSpreadFireAround(at)
       ||!server.getBlockState(at).isAir()||!server.getFluidState(base).isEmpty()
       ||!server.getBlockState(base).isFaceSturdy(server,base,Direction.UP))continue;
     var flame=net.minecraft.world.level.block.BaseFireBlock.getState(server,at);
     if(flame.canSurvive(server,at)&&server.setBlockAndUpdate(at,flame))placed++;
    }
   }
   private void groundWave(ServerLevel server,Vec3 throat,Vec3 dir){
    Vec3 end=clip(throat,throat.add(dir.scale(Bolt.RANGE)));
    if(end.distanceTo(throat)<.8)return;
    Vec3 focus=aim.distanceTo(throat)<end.distanceTo(throat)?aim:end;
    if(age==Bolt.CHARGE+1){
     if(stone()){
      spikeHits.clear();
      playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY,1f,.65f);
     }else{
     playSound(SoundEvents.SNIFFER_DIGGING,1f,1.3f);
     playSound(SoundEvents.EVOKER_CAST_SPELL,.7f,.75f);
     }
     for(var seed:Bramble.Fan.pattern(throat,focus,getYRot(),getScale())){
      Vec3 site=seed.point();
      int x=(int)Math.floor(site.x),z=(int)Math.floor(site.z);
      if(!server.hasChunksAt(x,z,x,z)||!server.getWorldBorder().isWithinBounds(site))continue;
      // Sample near the aimed terrain instead of rooting on a cave roof.
      Vec3 probe=new Vec3(site.x,focus.y+2.5,site.z);
      Vec3 bud=soil(probe,8);
      if(bud==null||!server.getFluidState(BlockPos.containing(bud.add(0,.1,0))).isEmpty())continue;
      Vec3 sight=bud.add(0,.5,0);
      if(clip(throat,sight).distanceToSqr(sight)>1e-6)continue;
      wave.addLast(new Root(tickCount+seed.delay(),bud,server));
     }
    }
    Vec3 mouth=throat.add(dir.scale(Math.min(Bolt.MOUTH*getScale(),throat.distanceTo(focus))));
    for(int j=0;j<9;j++){
     Vec3 puff=mouth.lerp(focus,(j+getRandom().nextDouble())/9);
     double w=.045+j*.041;
     server.sendParticles(stone()?Geology.dust():ParticleTypes.COMPOSTER,puff.x,puff.y,puff.z,3,w,w,w,.025);
    }
   }
   private Vec3 clip(Vec3 a,Vec3 b){
    return level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,Dragon.this)).getLocation();
   }
   @Override public void tick(){
    if(!(level() instanceof ServerLevel server)||victim==null)return;
    age++;
    if(age<=Bolt.LOCK)aim=victim.getBoundingBox().getCenter();
    Vec3 throat=position().add(0,(grave()?2.42:wyrm()?3.55:doom()?2.65:bog()?1.32:Bolt.THROAT)*getScale(),0);
    Vec3 dir=aim.subtract(throat).normalize();
    if(grave()||wyrm()||doom()||dread()||bog()||tide()||getEntityData().get(AIR))getEntityData().set(DIP,(float)Math.asin(Math.max(-1,Math.min(1,dir.y))));
    float yaw=dir.horizontalDistance()<.001?getYRot():(float)Math.toDegrees(Math.atan2(-dir.x,dir.z));
    setYRot(yaw);setYHeadRot(yaw);setYBodyRot(yaw);
    getLookControl().setLookAt(aim.x,aim.y,aim.z,45,45);
    Vec3 mouth=clip(throat,throat.add(dir.scale((wyrm()?3.05:doom()?3.3:bog()?3.75:2.16)*getScale())));
    if(grave()){
     Vec3 jaw=throat.add(dir.scale(Math.min(7.3,throat.distanceTo(aim)*.65)));
     if(age<=Bolt.CHARGE)server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,jaw.x,jaw.y,jaw.z,4,.35,.26,.35,.012);
     else if(age==Bolt.CHARGE+1){ready=tickCount+160;Grave.barrage(server,Dragon.this,throat,aim);}
     return;
    }
    if(age<=Bolt.CHARGE){
     server.sendParticles(wyrm()?ParticleTypes.REVERSE_PORTAL:doom()?ParticleTypes.SOUL_FIRE_FLAME:dread()?ParticleTypes.SOUL:bog()?ParticleTypes.ITEM_SLIME:venom()?ParticleTypes.WITCH:tide()?ParticleTypes.SPLASH:ice()?ParticleTypes.SNOWFLAKE:gale()?ParticleTypes.CLOUD:stone()?Geology.dust():forest()?ParticleTypes.COMPOSTER:cinder()?ParticleTypes.FLAME:ParticleTypes.ELECTRIC_SPARK,mouth.x,mouth.y,mouth.z,2+age/5,.15,.15,.15,.045);
     return;
    }
    if(doom()&&age==Bolt.CHARGE+1)nextOrb=!launchOrb;
    if(launchOrb){
     if(age==Bolt.CHARGE+1){
      ready=tickCount+160;
      Vec3 origin=throat.add(dir.scale(Math.min(3.3*getScale(),throat.distanceTo(aim)*.72)));
      if(clip(throat,origin).distanceToSqr(origin)<.00001){
       Vortex.shoot(server,Dragon.this,origin,aim);
       playSound(SoundEvents.GHAST_SHOOT,1.4f,.68f);
      }
     }
     return;
    }
    if(gale()){
     if(age==Bolt.CHARGE+1){
      previousGust=gust;hasCast=true;ready=tickCount+160;
      playSound(gust?SoundEvents.BREEZE_SHOOT:SoundEvents.BREEZE_WHIRL,1.2f,.88f);
      if(!gust){
       Vec3 stop=clip(throat,throat.add(dir.scale(Math.min(Bolt.RANGE,throat.distanceTo(aim)))));
       Vortex.cast(server,Dragon.this,mouth,stop.subtract(dir.scale(.08)));
      }
     }
     if(!gust)return;
    }
    if(grazes()){
     if(age==Bolt.CHARGE+1)ready=tickCount+160;
     groundWave(server,throat,dir);return;
    }
    if(!gale()&&age==Bolt.CHARGE+1){
     ready=tickCount+160;
     if(wyrm())playSound(SoundEvents.ENDERMAN_TELEPORT,1.2f,.6f);
     else if(doom())playSound(SoundEvents.DRAGON_FIREBALL_EXPLODE,1.1f,.65f);
     else if(dread())playSound(SoundEvents.PHANTOM_DEATH,1.3f,.62f);
     else if(bog())playSound(SoundEvents.SLIME_ATTACK,1.2f,.72f);
     else if(venom())playSound(SoundEvents.LLAMA_SPIT,1.2f,.72f);
     else if(tide())playSound(SoundEvents.GENERIC_SPLASH,1.6f,.62f);
     else if(ice())playSound(SoundEvents.APPLY_EFFECT_FREEZING,1.1f,.75f);
     else if(cinder())playSound(SoundEvents.DRAGON_FIREBALL_EXPLODE,.95f,1.18f);
     else{
      playSound(SoundEvents.LIGHTNING_BOLT_IMPACT,1f,1.35f);
      playSound(SoundEvents.TRIDENT_THUNDER,.5f,1.5f);
     }
    }
    Vec3 end=clip(throat,throat.add(dir.scale(Bolt.RANGE)));
    boolean fire=cinder();
    var sparks=wyrm()?ParticleTypes.REVERSE_PORTAL:doom()?ParticleTypes.SOUL_FIRE_FLAME:dread()?ParticleTypes.SOUL:bog()?ParticleTypes.ITEM_SLIME:venom()?ParticleTypes.WITCH:tide()?ParticleTypes.SPLASH:ice()?ParticleTypes.SNOWFLAKE:gale()?ParticleTypes.SMALL_GUST:fire?ParticleTypes.FLAME:ParticleTypes.ELECTRIC_SPARK;
    Bolt.Cone cone=new Bolt.Cone(throat,end,wyrm()||doom()||dread()||bog()||venom()||tide()||ice()||fire||gale(),getScale(),wyrm()?Math.min(3.05,.75*throat.distanceTo(aim)/getScale()):doom()?Math.min(3.3,.75*throat.distanceTo(aim)/getScale()):bog()?Math.min(3.75,.7*throat.distanceTo(aim)/getScale()):Bolt.MOUTH);
    if(cone.length>=.15){
     if(bog()&&age==Bolt.CHARGE+1)Mire.spit(server,Dragon.this,cone,aim);
     if(venom()&&age==Bolt.CHARGE+1){
      Vec3 impact=throat.add(dir.scale(Math.min(throat.distanceTo(aim),throat.distanceTo(end)-.12)));
      Vec3 floor=soil(impact,3);
      Venom.cloud(server,Dragon.this,floor==null?impact:floor.add(0,.06,0));
     }
     if(fire)scorch(server,cone,age-Bolt.CHARGE-1);
     // Preserve elemental damage types and attribute each breath hit to its dragon.
     var element=ice()?damageSources().freeze():fire?damageSources().inFire():damageSources().lightningBolt();
     DamageSource source=wyrm()?Rift.source(Dragon.this):doom()?new DamageSource(damageSources().inFire().typeHolder(),Dragon.this):dread()?Nightmare.source(Dragon.this):bog()?Mire.source(Dragon.this,false):venom()?Venom.spray(Dragon.this):tide()?Sea.pressure(Dragon.this):gale()?damageSources().mobAttack(Dragon.this):new DamageSource(element.typeHolder(),Dragon.this);
     var bounds=new net.minecraft.world.phys.AABB(cone.origin,end).inflate(cone.slope*cone.length+.01);
     for(LivingEntity other:server.getEntitiesOfClass(LivingEntity.class,bounds,
       e->e!=Dragon.this&&!Factions.spare(Dragon.this,e)&&(!wyrm()||Rift.enemy(Dragon.this,e))&&(!doom()||Inferno.enemy(Dragon.this,e))&&(!dread()||Nightmare.enemy(Dragon.this,e))&&(!(venom()||bog())||!isAlliedTo(e))&&(!tide()||(!isAlliedTo(e)&&!(e instanceof Dragon d&&d.tide())))&&e.isAlive()&&!e.isSpectator()&&(ice()?Frost.enemy(Dragon.this,e):!struck.contains(e.getUUID())))){
      if(!cone.exposed(other.getBoundingBox(),point->clip(cone.origin,point).distanceToSqr(point)<1e-8))continue;
      if(ice())Frost.chill(other,Dragon.this,15);
      if(!struck.add(other.getUUID()))continue;
      if(other.hurtServer(server,source,(float)getAttributeValue(Attributes.ATTACK_DAMAGE))){
       if(doom()&&other.isAlive()&&!other.fireImmune())other.igniteForSeconds(6);
       if(dread()&&other.isAlive())Nightmare.haunt(Dragon.this,other);
       if(bog()&&other.isAlive())other.addEffect(new net.minecraft.world.effect.MobEffectInstance(CORROSION,160,0),Dragon.this);
       if(venom())Venom.poison(Dragon.this,other,80,0);
       if(tide()&&Vortex.vulnerable(other))Vortex.blow(other,dir.scale(1.45).add(0,.32,0));
       if(gale()&&Vortex.vulnerable(other))Vortex.blow(other,Vortex.blast(other.position().subtract(position()),dir));
       if(fire&&other.isAlive()&&!other.fireImmune())other.igniteForSeconds(5f);
       Vec3 center=other.getBoundingBox().getCenter();
       server.sendParticles(sparks,center.x,center.y,center.z,7,.22,.28,.22,.09);
      }
     }
    }
    getEntityData().set(ARC,end.subtract(throat).toVector3f());
    server.sendParticles(sparks,end.x,end.y,end.z,6,.12,.12,.12,.12);
   }
   @Override public void stop(){
    if(age<=Bolt.CHARGE)ready=tickCount+40;
    getEntityData().set(CHARGE,false);getEntityData().set(ARC,new org.joml.Vector3f());victim=null;struck.clear();
   }
  }

   private boolean clearDescent(Vec3 end){
    Vec3 d=end.subtract(position());
    var box=getBoundingBox().deflate(.001);
    int count=(int)Math.ceil(d.length())+1;
    for(int i=0;i<count;i++){
     var sweep=box.move(d.scale(i/(double)count)).expandTowards(d.scale(1.0/count));
     if(!level().hasChunksAt((int)Math.floor(sweep.minX),(int)Math.floor(sweep.minZ),(int)Math.ceil(sweep.maxX),(int)Math.ceil(sweep.maxZ)))return false;
     if(!level().getWorldBorder().isWithinBounds(sweep)||!level().noCollision(Dragon.this,sweep)||level().containsAnyLiquid(sweep))return false;
    }
    return true;
   }
  // Choose once per hunger episode. Save ordinary rolls too so unloading never rerolls the choice.
  private long harmonyUntil;
  int harmonyRadius(){return level().getGameTime()<harmonyUntil?48:32;}
  private String menu(){
   if(forest())return "large ferns";
   if(stone())return "iron ore";
   if(gem())return "amethyst clusters";
   if(wyrm())return "chorus fruit";
   return favorite().getDescription().getString();
  }
  private boolean acceptsFavorite(ItemStack s){
   if(grave())return s.is(Items.BONE);
   if(storm())return s.is(Items.BEEF);
   if(cinder())return s.is(Items.RABBIT);
   if(gale())return s.is(Items.MUTTON);
   if(ice())return s.is(Items.MILK_BUCKET);
   if(venom())return s.is(Items.FEATHER);
   if(tide())return s.is(Items.INK_SAC);
   if(bog())return s.is(Items.SLIME_BALL);
   if(doom())return s.is(Items.PORKCHOP);
   if(dread())return s.is(Items.OMINOUS_BOTTLE);
   if(forest())return s.is(Items.LARGE_FERN);
   if(stone())return s.is(Items.RAW_IRON)||s.is(Items.IRON_ORE)||s.is(Items.DEEPSLATE_IRON_ORE);
   if(gem())return s.is(Items.AMETHYST_SHARD)||s.is(Items.AMETHYST_CLUSTER);
   return wyrm()&&s.is(Items.CHORUS_FRUIT);
  }
  void finishMeal(ServerLevel l,boolean special){
   food.eat(special);searchCenter=null;
   if(!special)return;
   heal(4);
   addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION,600,0));
   l.sendParticles(ParticleTypes.HEART,getX(),getEyeY(),getZ(),5,.55,.32,.55,.01);
   if(gem()){
    harmonyUntil=l.getGameTime()+600;
    playSound(SoundEvents.AMETHYST_BLOCK_RESONATE,1.4f,1.1f);
    l.sendParticles(ParticleTypes.END_ROD,getX(),getEyeY(),getZ(),40,1,.5,1,.09);
   }
   if(wyrm()&&!isPassenger()&&!isLeashed()){
    Vec3 spot=Rift.dodge(this);
    if(spot==null&&level().dimension()==Level.END){
     for(int i=0;i<8;i++){
      double a=i*Math.PI/4;
      Vec3 landing=Rift.surface(this,(int)Math.floor(getX()+6*Math.cos(a)),(int)Math.floor(getZ()+6*Math.sin(a)));
      if(landing!=null&&Math.abs(landing.y-getY())<12&&clearDescent(landing)){spot=landing;break;}
     }
    }
    if(spot!=null)Rift.blink(l,this,spot);
   }
  }
  private boolean huntable(Mob m){
   if(grave())return edible(m);
   return (!searching()||m.getType()==favorite()&&regionDistance(m.getX(),m.getZ())<=regionRadius()
      &&(!dread()||Nightmare.night(level())))&&edible(m);
  }
  private boolean favoriteBlock(net.minecraft.world.level.block.state.BlockState state){
   if(stone())return state.is(net.minecraft.tags.BlockTags.IRON_ORES);
   if(forest())return state.is(Blocks.LARGE_FERN);
   if(gem())return state.is(Blocks.AMETHYST_CLUSTER);
   return wyrm()&&state.is(Blocks.CHORUS_FLOWER)&&state.getValue(net.minecraft.world.level.block.ChorusFlowerBlock.AGE)==5;
  }
  // Search only loaded chunks, using palette filtering, then check sight and body clearance.
  private final class HarvestGoal extends Goal {
   BlockPos source;
   Vec3 site;
   int next,age,chew;
   boolean done;
   HarvestGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   boolean ready(){
    return !tame()&&food.hungry()&&isAlive()&&!isLeashed()&&!isPassenger()&&!isInLiquid()
      &&getTarget()==null&&social.motion==null&&(!gem()||tickCount>=alarmUntil);
   }
   boolean visible(BlockPos pos){
    var hit=level().clip(new ClipContext(getEyePosition(),Vec3.atCenterOf(pos).add(0,stone()?.49:0,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,Dragon.this));
    return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||hit.getBlockPos().equals(pos);
   }
   double score(BlockPos pos){
    double cost=pos.distSqr(blockPosition());
    if(forest())for(Direction dir:Direction.Plane.HORIZONTAL){
     BlockPos adj=pos.relative(dir);
     if(level().hasChunkAt(adj)&&forageAt(adj))cost-=12;
    }
    return cost;
   }
   boolean approach(BlockPos pos){
    Vec3 center=Vec3.atCenterOf(pos);
    if(getBoundingBox().getCenter().distanceTo(center)<3.1){site=position();return true;}
    Vec3 outward=position().subtract(center).horizontal().normalize();
    if(outward.lengthSqr()<.1)outward=new Vec3(1,0,0);
    for(int i=0;i<9;i++){
     Vec3 dest=i==0?center.add(0,.65,0):center.add(outward.yRot((float)((i-1)*Math.PI/4)).scale(1+getBbWidth()*.5)).add(0,.45,0);
     if(clearDescent(dest)){site=dest;return true;}
    }
    return false;
   }
   @Override public boolean canUse(){
    if(tickCount<next||!ready()||!(level() instanceof ServerLevel l))return false;
    next=tickCount+(searching()?24:60);
    var choices=new java.util.ArrayList<BlockPos>();
    int cx=blockPosition().getX()>>4,cz=blockPosition().getZ()>>4;
    for(int x=cx-1;x<=cx+1;x++)for(int z=cz-1;z<=cz+1;z++){
     var chunk=l.getChunkSource().getChunkNow(x,z);
     if(chunk==null)continue;
     chunk.findBlocks(Dragon.this::favoriteBlock,(pos,state)->{
      if(pos.distSqr(blockPosition())>24*24||searching()&&regionDistance(pos.getX(),pos.getZ())>regionRadius())return;
      if(forest()&&state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)
        ==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)return;
      choices.add(pos.immutable());
     });
    }
    choices.sort(java.util.Comparator.comparingDouble(this::score));
    int tested=0;
    for(BlockPos pos:choices){
     if(!Sea.loaded(l,getBoundingBox().expandTowards(Vec3.atCenterOf(pos).subtract(position())))||Habitat.sanctuary(l,pos)||!visible(pos))continue;
     if(approach(pos)){source=pos;return true;}
     if(++tested==8)break;
    }
    return false;
   }
   @Override public void start(){
    done=false;age=chew=0;getNavigation().stop();flightMotion=Vec3.ZERO;
    getEntityData().set(AIR,true);
   }
   @Override public boolean canContinueToUse(){
    return !done&&age<140&&ready()&&level().hasChunkAt(source)&&favoriteBlock(level().getBlockState(source));
   }
   @Override public void tick(){
    if(done||!ready())return;
    age++;
    Vec3 delta=site.subtract(position()),focus=Vec3.atCenterOf(source);
    getLookControl().setLookAt(focus.x,focus.y,focus.z,30,30);
    if(delta.length()>.15){
     flightMotion=delta.normalize().scale(Math.min(cruise(),delta.length()));
     if(!clearDescent(position().add(flightMotion))){done=true;flightMotion=Vec3.ZERO;}
     if(delta.horizontalDistance()>.05){
      setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));setYBodyRot(getYRot());
     }
     return;
    }
    flightMotion=Vec3.ZERO;getEntityData().set(BITE,true);
    if(++chew<20||!(level() instanceof ServerLevel l))return;
    done=true;
    if(!visible(source)||!favoriteBlock(l.getBlockState(source)))return;
    if(forest()&&net.neoforged.neoforge.event.EventHooks.canEntityGrief(l,Dragon.this)
       &&(!net.neoforged.neoforge.event.EventHooks.onEntityDestroyBlock(Dragon.this,source,l.getBlockState(source))
          ||!l.destroyBlock(source,false,Dragon.this)))return;
    l.sendParticles(ParticleTypes.HAPPY_VILLAGER,focus.x,focus.y,focus.z,10,.25,.25,.25,.03);
    if(stone())playSound(SoundEvents.POINTED_DRIPSTONE_LAND,.9f,.85f);else playSound(SoundEvents.GENERIC_EAT,.9f,.85f);
    finishMeal(l,true);
   }
   @Override public void stop(){
    getEntityData().set(BITE,false);getEntityData().set(AIR,false);getEntityData().set(GLIDE,false);
    flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);resetFallDistance();next=tickCount+35;
   }
  }
  private BlockPos searchCenter;
  private EntityType<?> favorite(){
   if(tide())return EntityTypes.SQUID;
   if(bog())return EntityTypes.FROG;
   if(grave())return EntityTypes.SKELETON;
   if(dread())return EntityTypes.PILLAGER;
   if(doom())return EntityTypes.HOGLIN;
   if(storm())return EntityTypes.COW;
   if(cinder())return EntityTypes.RABBIT;
   if(gale())return EntityTypes.SHEEP;
   if(ice())return EntityTypes.GOAT;
   if(venom())return EntityTypes.PARROT;
   return null;
  }
  private boolean searching(){return food.selective()&&searchCenter!=null&&!tame();}
  private void decideMeal(){
   if(!food.hungry()||tame()||level().dimension()!=(doom()?Level.NETHER:wyrm()?Level.END:Level.OVERWORLD)){
    food.choice=Hunger.UNDECIDED;searchCenter=null;return;
   }
   if(food.choice==Hunger.UNDECIDED){
    food.choose(food.amount>=10?getRandom().nextInt(4):1);
    }
   if(food.selective()&&searchCenter==null)searchCenter=blockPosition();
   if(!food.selective())searchCenter=null;
  }
  private double regionDistance(double x,double z){
   return Math.hypot(x-searchCenter.getX()-.5,z-searchCenter.getZ()-.5);
  }
  private int regionRadius(){return venom()?56:96;}

  // The usual HuntGoal preempts this patrol once it finds a visible, reachable meal.
  private final class SearchGoal extends Goal {
   Vec3 waypoint;
   int retry,replan,blocked;
   SearchGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   @Override public boolean canUse(){
    if(gem()&&tickCount<alarmUntil||dread()&&!Nightmare.night(level()))return false;
    return tickCount>=retry&&searching()&&isAlive()&&!isLeashed()&&!isPassenger()
       &&!isInLiquid()&&getTarget()==null&&social.motion==null;
   }
   @Override public boolean canContinueToUse(){return canUse();}
   @Override public void start(){
    getNavigation().stop();blocked=replan=0;waypoint=null;flightMotion=Vec3.ZERO;
    getEntityData().set(AIR,true);
   }
   @Override public void stop(){
    getEntityData().set(AIR,false);getEntityData().set(GLIDE,false);
    flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);resetFallDistance();
   }
   private Vec3 pick(){
    Habitat habitat=java.util.Arrays.stream(Habitat.values()).filter(h->h.type()==getType()).findFirst().orElseThrow();
    double distance=regionDistance(getX(),getZ());
    double heading=distance>regionRadius()*.75?Math.atan2(searchCenter.getZ()-getZ(),searchCenter.getX()-getX())
      :Math.toRadians(getYRot()+90);
    double best=-Double.MAX_VALUE;
    Vec3 result=null;
    for(int n=0;n<12;n++){
     double turn=(getRandom().nextDouble()-.5)*(n<7?2.6:6.28);
     double len=18+getRandom().nextDouble()*(venom()?17:34);
     double x=getX()+Math.cos(heading+turn)*len,z=getZ()+Math.sin(heading+turn)*len;
     if(regionDistance(x,z)>Math.max(regionRadius()-6,distance-5))continue;
     BlockPos pos=BlockPos.containing(x,getY(),z);
     if(!level().hasChunkAt(pos)||!level().getWorldBorder().isWithinBounds(pos))continue;
     if(doom()&&level().dimension()==Level.NETHER){
      Vec3 floor=Inferno.landing(Dragon.this,new Vec3(x,getY(),z),12);
      if(floor==null)continue;
      Vec3 dest=floor.add(0,3+getRandom().nextInt(3),0);
      if(dest.y+getBbHeight()>=Inferno.roof(level())||!clearDescent(dest))continue;
      boolean crimson=level().getBiome(BlockPos.containing(floor)).is(net.minecraft.world.level.biome.Biomes.CRIMSON_FOREST);
      double score=(crimson?7:0)-Math.abs(turn)+getRandom().nextDouble();
      if(score>best){best=score;result=dest;}
      continue;
     }
     int ground=level().getHeight(Heightmap.Types.MOTION_BLOCKING,pos.getX(),pos.getZ());
     BlockPos surface=new BlockPos(pos.getX(),ground,pos.getZ());
     if(ground<=level().getMinY()||ground+19>=level().getMaxY()||Habitat.sanctuary(level(),surface))continue;
     int match=habitat.rank(level().getBiome(surface).unwrapKey().orElse(null));
     double score=match*2-Math.abs(turn)+getRandom().nextDouble()*2;
     if(score>best){
      result=new Vec3(x,ground+6+getRandom().nextInt(8),z);best=score;
     }
    }
    return result;
   }
   private boolean clear(Vec3 step){
    var box=getBoundingBox().deflate(.001).expandTowards(step);
    return (!doom()||box.maxY<Inferno.roof(level()))&&Sea.loaded(level(),box)&&level().noCollision(Dragon.this,box)&&!level().containsAnyLiquid(box);
   }
   @Override public void tick(){
    if(!searching()){flightMotion=Vec3.ZERO;return;}
    if(tickCount>=replan||waypoint!=null&&waypoint.subtract(position()).horizontalDistance()<4){
     waypoint=pick();replan=tickCount+(waypoint==null?10:145);
    }
    Vec3 step=Vec3.ZERO;
    if(waypoint!=null){
     Vec3 delta=waypoint.subtract(position());
     double bearing=Math.toDegrees(Math.atan2(-delta.x,delta.z));
     float yaw=getYRot()+(float)Math.max(-11,Math.min(11,Math.IEEEremainder(bearing-getYRot(),360)));
     setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);
     double rise=Math.max(-.19,Math.min(.28,delta.y*.075));
     Vec3 ahead=Vec3.directionFromRotation(0,yaw);
     BlockPos peek=BlockPos.containing(position().add(ahead.scale(6)));
     if(!doom()&&level().hasChunkAt(peek)&&level().getHeight(Heightmap.Types.MOTION_BLOCKING,peek.getX(),peek.getZ())>getY()-4)rise=.28;
     step=ahead.scale(Math.sqrt(cruise()*cruise()-rise*rise)).add(0,rise,0);
     if(regionDistance(getX()+step.x,getZ()+step.z)>Math.max(regionRadius(),regionDistance(getX(),getZ()))){
      step=new Vec3(0,rise,0);
     }
    }
    if(waypoint==null||!clear(step)){
     Vec3 up=new Vec3(0,.3,0);
     step=waypoint!=null&&clear(up)?up:Vec3.ZERO;
     if(++blocked>=20){waypoint=null;replan=0;}
     if(blocked>=60)retry=tickCount+40;
    }else blocked=0;
    flightMotion=step;
    getEntityData().set(GLIDE,step.y<.04&&step.horizontalDistance()>.2&&tickCount%110<54);
   }
  }
  private final class HuntGoal extends Goal {
   Mob prey;
   Vec3 approach;
   int age,scan,windup;
   boolean descending,finished;
   HuntGoal(){setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   private boolean available(){
    return food.hungry()&&isAlive()&&!isPassenger()&&!isLeashed()&&!isInLiquid()
      &&(getTarget()==null||getTarget() instanceof Mob target&&edible(target));
   }
   @Override public boolean canUse(){
    if(tickCount<scan||!available())return false;
    scan=tickCount+20;
    boolean flying=getEntityData().get(AIR);
    if(!flying&&!onGround())return false;
    var nearby=level().getEntitiesOfClass(Mob.class,getBoundingBox().inflate(28,22,28),
      m->huntable(m)&&distanceToSqr(m)<=28*28&&hasLineOfSight(m));
    nearby.sort(java.util.Comparator.comparingDouble(m->distanceToSqr(m)+(venom()&&m.getBbHeight()>1?196:0)));
    for(Mob m:nearby){
     approach=null;
     if(flying){
      double angle=Math.atan2(getZ()-m.getZ(),getX()-m.getX());
      for(int n=0;n<8;n++){
       double a=angle+n*Math.PI/4;
       Vec3 site=landing(m.position().add(2.6*Math.cos(a),0,2.6*Math.sin(a)),24);
       if(site!=null&&Math.abs(site.y-m.getY())<2&&clearDescent(site)){approach=site;break;}
      }
      if(approach==null)continue;
     }else if(!isWithinMeleeAttackRange(m)){
      var path=getNavigation().createPath(m,0);
      if(path==null||!path.canReach())continue;
     }
     prey=m;return true;
    }
    return false;
   }
   @Override public void start(){
    age=windup=0;finished=false;descending=approach!=null;
    getNavigation().stop();
    if(descending){getEntityData().set(AIR,true);getEntityData().set(GLIDE,true);}
   }
   @Override public boolean canContinueToUse(){
    return !finished&&age<320&&available()&&edible(prey)&&distanceToSqr(prey)<40*40;
   }
   private void land(){
    descending=false;getEntityData().set(AIR,false);getEntityData().set(GLIDE,false);
    flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);resetFallDistance();
   }
   @Override public void tick(){
    age++;
    getLookControl().setLookAt(prey,30,30);
    if(descending){
     Vec3 delta=approach.subtract(position());
     if(delta.length()<.12||age>115||(age>2&&(horizontalCollision||verticalCollision))){land();return;}
     flightMotion=delta.normalize().scale(Math.min(.33,delta.length()));
     if(delta.length()<3)getEntityData().set(GLIDE,false);
     float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
     setYRot(getYRot()+(float)Math.max(-10,Math.min(10,Math.IEEEremainder(yaw-getYRot(),360))));
     setYBodyRot(getYRot());return;
    }
    if(!onGround()||!isWithinMeleeAttackRange(prey)||!hasLineOfSight(prey)){
     getEntityData().set(BITE,false);windup=0;
     if(age%8==1)getNavigation().moveTo(prey,Pursuit.RUN);
     return;
    }
    getNavigation().stop();
    if(++windup==1){getEntityData().set(BITE,true);swingForAttack(InteractionHand.MAIN_HAND);}
    if(windup<7)return;
    finished=true;
    if(!(level() instanceof ServerLevel server)||!edible(prey))return;
    // Scope drop suppression to this specific prey during the synchronous kill.
    float mealHealth=prey.getHealth();
    MEAL.set(prey);
    try{prey.kill(server);}finally{MEAL.remove();}
    if(prey.isDeadOrDying()){
     // A pillager meal drains life in addition to the favorite-food bonus.
     boolean special=prey.getType()==favorite();
     if(dread()&&special)Nightmare.drain(server,Dragon.this,mealHealth);
     prey.discard();finishMeal(server,special);playSound(SoundEvents.GENERIC_EAT,1f,.7f);
    }
   }
   @Override public void stop(){
    if(descending)land();
    getEntityData().set(BITE,false);getNavigation().stop();
    if(getTarget()==prey)setTarget(null);
    prey=null;scan=tickCount+40;
   }
  }
  private class RoamGoal extends Goal {
   private int ready=gem()?200:50,elapsed;
   protected Vec3 diveSite;
   protected int diveAge,recheck;
   protected boolean done;
   private Vec3 findApproach(LivingEntity enemy){
    // Favor the near side, then progressively wider approaches if obstructed.
    double angle=Math.atan2(getZ()-enemy.getZ(),getX()-enemy.getX());
    for(double radius:new double[]{2.1,4.5,7}){
     for(int n:new int[]{0,1,-1,2,-2,3,-3,4}){
      double heading=angle+n*Math.PI/4;
      Vec3 site=landing(enemy.position().add(radius*Math.cos(heading),0,radius*Math.sin(heading)),26);
      if(site!=null&&site.y<=getY()+.1&&Math.abs(site.y-enemy.getY())<2.1&&clearDescent(site))return site;
     }
    }
    Vec3 below=landing(position(),26);
    return below!=null&&below.y<=getY()&&clearDescent(below)?below:null;
   }
   protected boolean dive(){
    LivingEntity enemy=getTarget();
    if(diveSite==null){
     if(tickCount<recheck||!Pursuit.shouldDive(attack.valid(enemy),attack.victim!=null,tickCount,attack.ready))return false;
     recheck=tickCount+8;
     diveSite=findApproach(enemy);
     if(diveSite==null)return false;
     diveAge=0;
    }
    // Commit to the checked landing even if the enemy disappears mid-dive.
    Vec3 delta=diveSite.subtract(position());
    if(delta.length()<.12||++diveAge>70||onGround()){
     done=true;flightMotion=Vec3.ZERO;return true;
    }
    flightMotion=Pursuit.step(delta,diveAge);
    getEntityData().set(GLIDE,delta.length()>3.2);
    if(enemy!=null)getLookControl().setLookAt(enemy,40,40);
    if(delta.horizontalDistance()>.15){
     float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
     yaw=getYRot()+(float)Math.max(-16,Math.min(16,Math.IEEEremainder(yaw-getYRot(),360)));
     setYRot(yaw);setYBodyRot(yaw);
    }
    return true;
   }
   private FlightPath route;
   private boolean[] plan;
   protected final LightningGoal attack;
   RoamGoal(LightningGoal attack){this.attack=attack;setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
   @Override public boolean requiresUpdateEveryTick(){return true;}
   protected boolean available(){return tickCount>=pauseFlight&&!isLeashed()&&!isPassenger()&&!isInLiquid()&&isAlive();}
   private boolean clear(FlightPath path){
    // Check the whole swept hitbox at five-tick intervals before committing.
    var box=getBoundingBox().deflate(.001);
    for(int t=0;t<path.duration;t+=5){
     if(Habitat.sanctuary(level(),BlockPos.containing(path.at(t))))return false;
     var sweep=box.move(path.at(t).subtract(path.start));
     for(int k=1;k<=5;k++)sweep=sweep.minmax(box.move(path.at(t+k).subtract(path.start)));
     if(doom()&&level().dimension()==Level.NETHER&&sweep.maxY>=Inferno.roof(level()))return false;
     if(!level().getWorldBorder().isWithinBounds(sweep)||sweep.maxY>level().getMaxY()||!level().hasChunksAt((int)Math.floor(sweep.minX),(int)Math.floor(sweep.minZ),(int)Math.ceil(sweep.maxX),(int)Math.ceil(sweep.maxZ))
        ||!level().noCollision(Dragon.this,sweep)||level().containsAnyLiquid(sweep))return false;

    }
    return true;
   }
   @Override public boolean canUse(){
    if(dread()&&!Nightmare.night(level()))return false;
    if(getTarget()!=null||tickCount<ready||!onGround()||!available())return false;
    ready=tickCount+40;
    Vec3 bias=Habitat.direction(Dragon.this);
    for(int attempt=0;attempt<12;attempt++){
     Vec3 destination=FlightPath.destination(position(),getRandom().nextLong(),venom());
     if(bias!=null&&attempt<5){
      double angle=Math.atan2(bias.z,bias.x)+(getRandom().nextDouble()-.5)*.95;
      double length=destination.distanceTo(position());
      destination=position().add(length*Math.cos(angle),0,length*Math.sin(angle));
     }
     if(wyrm()&&attempt<9)destination=position().add(destination.subtract(position()).scale(1.82));
     Vec3 end=landing(destination,wyrm()?30:venom()||dread()?16:10);
     if(end==null)continue;
     for(int trial=0;trial<3;trial++){
      FlightPath candidate=doom()?new FlightPath(position(),end,getRandom().nextLong(),getScale()):new FlightPath(position(),end,getRandom().nextLong(),gale(),venom());
      if(!doom()&&!candidate.smooth())continue;
      if(clear(candidate)){route=candidate;return true;}
      break;
     }
    }
    return false;
   }
   @Override public void start(){
    diveSite=null;done=false;recheck=0;
    plan=wyrm()?route.endGlide():doom()?route.lowGlide():route.glides(getRandom().nextLong(),stone()||ice(),gale()||dread()||grave());
    getNavigation().stop();elapsed=0;flightMotion=Vec3.ZERO;getEntityData().set(AIR,true);
   }
   @Override public boolean canContinueToUse(){
    return !done&&elapsed<route.duration&&available()&&(elapsed<3||(!horizontalCollision&&!verticalCollision));
   }
   @Override public void tick(){
    if(diveSite!=null){dive();return;}
    if(elapsed>0&&!onGround()){
     if(attack.hoverAttack())return;
     if(attack.valid(getTarget())&&position().add(0,Bolt.THROAT*getScale(),0).distanceToSqr(getTarget().getBoundingBox().getCenter())>Bolt.RANGE*Bolt.RANGE){
      flightMotion=Vec3.ZERO;return;
     }
     if(dive())return;
    }
    Vec3 delta=route.at(++elapsed).subtract(position());
    getEntityData().set(GLIDE,plan[elapsed]);
    flightMotion=delta.length()>cruise()?delta.normalize().scale(cruise()):delta;
    if(flightMotion.horizontalDistance()>.03){
     float yaw=(float)Math.toDegrees(Math.atan2(-flightMotion.x,flightMotion.z));
     yaw=getYRot()+(float)Math.max(venom()?-23:-13,Math.min(venom()?23:13,Math.IEEEremainder(yaw-getYRot(),360)));
     setYRot(yaw);setYHeadRot(yaw);setYBodyRot(yaw);
    }
   }
   @Override public void stop(){
    getEntityData().set(GLIDE,false);getEntityData().set(AIR,false);flightMotion=Vec3.ZERO;
    setDeltaMovement(Vec3.ZERO);resetFallDistance();
    if(attack.victim!=null)attack.stop();
    ready=tickCount+(gem()?200+getRandom().nextInt(121):wyrm()?35+getRandom().nextInt(31):dread()?36+getRandom().nextInt(35):venom()?30+getRandom().nextInt(31):gale()?40+getRandom().nextInt(31):FlightPath.REST_MIN+getRandom().nextInt(FlightPath.REST_MAX-FlightPath.REST_MIN+1));
   }
  }
  private final class ChaseGoal extends RoamGoal {
   private int blocked, retry;
   ChaseGoal(LightningGoal attack){super(attack);}
   private boolean track(LivingEntity m){
    return available()&&attack.valid(m)&&Pursuit.tracks(distanceToSqr(m));
   }
   private double range(LivingEntity m){
    return position().add(0,Bolt.THROAT*getScale(),0).distanceToSqr(m.getBoundingBox().getCenter());
   }
   @Override public boolean canUse(){
    LivingEntity m=getTarget();
    return tickCount>=retry&&attack.victim==null&&track(m)&&range(m)>Bolt.RANGE*Bolt.RANGE
      &&(!onGround()||clearStep(new Vec3(0,.45,0)));
   }
   @Override public void start(){
    blocked=0;diveSite=null;done=false;recheck=0;
    getNavigation().stop();flightMotion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);
    getEntityData().set(AIR,true);getEntityData().set(GLIDE,false);
   }
   @Override public boolean canContinueToUse(){
    return !done&&available()&&(diveSite!=null||attack.victim!=null||track(getTarget()));
   }
   private boolean clearStep(Vec3 motion){
    var sweep=getBoundingBox().deflate(.001).expandTowards(motion);
    if(doom()&&level().dimension()==Level.NETHER&&sweep.maxY>=Inferno.roof(level()))return false;
    return sweep.maxY<=level().getMaxY()&&level().getWorldBorder().isWithinBounds(sweep)
      &&level().hasChunksAt((int)Math.floor(sweep.minX),(int)Math.floor(sweep.minZ),(int)Math.ceil(sweep.maxX),(int)Math.ceil(sweep.maxZ))
      &&level().noCollision(Dragon.this,sweep)&&!level().containsAnyLiquid(sweep);
   }
   @Override public void tick(){
    if(diveSite!=null){dive();return;}
    if(!onGround()&&attack.hoverAttack())return;
    LivingEntity m=getTarget();
    if(!track(m)){done=true;flightMotion=Vec3.ZERO;return;}
    Vec3 offset=m.getBoundingBox().getCenter().subtract(position().add(0,Bolt.THROAT*getScale(),0));
    if(offset.length()<=Bolt.RANGE&&tickCount<attack.ready){
     if(onGround()){done=true;return;}
     if(dive())return;
    }
    getLookControl().setLookAt(m,45,45);
    float yaw=(float)Math.toDegrees(Math.atan2(-offset.x,offset.z));
    yaw=getYRot()+(float)Math.max(venom()?-27:-18,Math.min(venom()?27:18,Math.IEEEremainder(yaw-getYRot(),360)));
    setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);
    Vec3 step=Pursuit.intercept(offset,onGround()).scale(gale()?FlightPath.WIND_SPEED:1);
    if(clearStep(step)){blocked=0;flightMotion=step;return;}
    // Climb over obstructions, or slide around an overhang if there is room.
    if(++blocked<44){
     Vec3 up=new Vec3(0,cruise(),0);
     if(clearStep(up)){flightMotion=up;return;}
     Vec3 side=offset.horizontal().normalize().cross(Vec3.Y_AXIS).scale(cruise());
     if(side.length()>.1&&clearStep(side)){flightMotion=side;return;}
     if(side.length()>.1&&clearStep(side.reverse())){flightMotion=side.reverse();return;}
    }
    flightMotion=Vec3.ZERO;retry=tickCount+40;done=true;
   }
  }
  public Dragon(EntityType<? extends Dragon> type,Level world){super(type,world);
   if(!world.isClientSide()){updateStrength();setHealth(getMaxHealth());}
   if(!world.isClientSide()&&Ecosystem.CONFIG.isLoaded())
    variation(Variant.choose(getRandom().nextInt(10000),Ecosystem.RATE.get()));
   if(bog())setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER,0f);if(grave())setTier(Tier.ANCIENT);else if(smallSpecies(type))setTier(Tier.SMALL);}
  protected void registerGoals(){
   goalSelector.addGoal(0,new Goal(){
    {setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
    public boolean canUse(){return social.motion!=null;}
    public boolean canContinueToUse(){return canUse();}
    public void start(){getNavigation().stop();}
   });
   if(gem()){
    goalSelector.addGoal(0,new FloatGoal(this));
    goalSelector.addGoal(1,new EscapeGoal());
    goalSelector.addGoal(2,new TemptGoal(this,1,stack->foodItem(stack),false){
     @Override public boolean canUse(){return tickCount>=alarmUntil&&onGround()&&super.canUse();}
    });
    goalSelector.addGoal(2,new HarvestGoal());
    goalSelector.addGoal(3,new SearchGoal());
    goalSelector.addGoal(4,new RoamGoal(new LightningGoal()));
    goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.72));
    goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,12));
    goalSelector.addGoal(7,new RandomLookAroundGoal(this));
    return;
   }
   if(bog()){goalSelector.addGoal(1,new MarshGoal());targetSelector.addGoal(1,new HurtByTargetGoal(this));return;}
   if(tide()){
    targetSelector.addGoal(1,new HurtByTargetGoal(this));
    return;
   }
   goalSelector.addGoal(0,new FloatGoal(this));
   if(grazes()||wyrm())goalSelector.addGoal(1,new HarvestGoal());
   goalSelector.addGoal(1,grazes()?new GrazeGoal():new HuntGoal());
   LightningGoal attack=new LightningGoal();
   goalSelector.addGoal(1,attack);
   goalSelector.addGoal(2,new ChaseGoal(attack));
   goalSelector.addGoal(3,new MeleeAttackGoal(this,Pursuit.RUN,true){
    @Override public boolean canUse(){return !getEntityData().get(AIR)&&super.canUse();}
   });
   goalSelector.addGoal(4,new TemptGoal(this,1,stack->grave()?stack.is(Items.BONE):grazes()?foodItem(stack):stack.is(Items.AMETHYST_SHARD),false));
   goalSelector.addGoal(4,new SearchGoal());
   goalSelector.addGoal(5,new RoamGoal(attack));
   goalSelector.addGoal(6,new WaterAvoidingRandomStrollGoal(this,.8));
   goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,10));
   goalSelector.addGoal(8,new RandomLookAroundGoal(this));
   targetSelector.addGoal(1,new HurtByTargetGoal(this));
  }
  public boolean removeWhenFarAway(double d){return false;}
  protected SoundEvent getAmbientSound(){if(grave())return SoundEvents.SKELETON_HORSE_AMBIENT;if(gem())return SoundEvents.AMETHYST_BLOCK_CHIME;return wyrm()?SoundEvents.ENDERMAN_AMBIENT:dread()?null:SoundEvents.ENDER_DRAGON_GROWL;}
  protected SoundEvent getHurtSound(DamageSource d){return gem()?SoundEvents.AMETHYST_BLOCK_RESONATE:SoundEvents.ENDER_DRAGON_HURT;}
  protected SoundEvent getDeathSound(){return SoundEvents.RAVAGER_DEATH;}
  protected float getSoundVolume(){return .5F;}
 }
}
