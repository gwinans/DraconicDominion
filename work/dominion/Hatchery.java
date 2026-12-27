package draconic_dominion;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import draconic_dominion.Stormveil.Dragon;

final class Hatchery {
 static final long DAY=24000L, TERM=15*DAY;
 static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,"draconic_dominion");
 static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"draconic_dominion");
 record Kind(Supplier<EntityType<Dragon>> species,Supplier<Shell> block,Supplier<? extends Item> item){}
 static final List<Kind> kinds=new ArrayList<>();
 static final Supplier<BlockEntityType<Nest>> NEST=TYPES.register("incubator",()->{
  Set<Block> blocks=new HashSet<>();
  for(var k:kinds)blocks.add(k.block.get());
  return new BlockEntityType<>(Nest::new,blocks);
 });
 static void register(IEventBus bus){
  for(var type:List.of(Stormveil.DRAGON,Stormveil.BRIAR,Stormveil.CINDER,Stormveil.GALE,Stormveil.RIME,
      Stormveil.TIDE,Stormveil.STONE,Stormveil.BOG,Stormveil.VENOM,Stormveil.DREAD,Stormveil.DOOM,Stormveil.WYRM)){
   String name=type.getId().getPath()+"_egg";
   var key=ResourceKey.create(Registries.BLOCK,Identifier.fromNamespaceAndPath("draconic_dominion",name));
   var shell=BLOCKS.register(name,()->new Shell(BlockBehaviour.Properties.of().setId(key).strength(1,6)
     .noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE),type));
   var item=Stormveil.ITEMS.register(name,id->new BlockItem(shell.get(),new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id))
     .useBlockDescriptionPrefix().stacksTo(1).fireResistant()));
   kinds.add(new Kind(type,shell,item));
  }
  BLOCKS.register(bus);TYPES.register(bus);
 }
 static final class Odds {static boolean drops(boolean tame,boolean gem,boolean smallOnly,Tier tier,int roll){return !tame&&!gem&&tier.adult(smallOnly)&&roll==0;}}
 static void drop(ServerLevel world,Dragon d){
  if(!Odds.drops(d.tame(),d.gem(),Stormveil.smallSpecies(d.getType()),d.sizeTier(),d.getRandom().nextInt(20)))return;
  for(var k:kinds)if(k.species.get()==d.getType()){d.spawnAtLocation(world,k.item.get());return;}
 }
 static final class Shell extends Block implements EntityBlock {
  final Supplier<EntityType<Dragon>> type;
  Shell(Properties props,Supplier<EntityType<Dragon>> type){super(props);this.type=type;}
  @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
   return Block.box(2,0,2,14,15,14);
  }
  @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Nest(p,s);}
  @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState s,BlockEntityType<T> t){
   if(level.isClientSide()||t!=NEST.get())return null;
   return (l,p,state,be)->{if(be instanceof Nest n&&l.getGameTime()%20==0)n.check((ServerLevel)l,p,this);};
  }
  @Override public void setPlacedBy(Level level,BlockPos pos,BlockState s,LivingEntity who,ItemStack stack){
   super.setPlacedBy(level,pos,s,who,stack);
   if(level instanceof ServerLevel l&&who instanceof Player player&&l.getBlockEntity(pos) instanceof Nest n)n.claim(l,player);
  }
  @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos pos,Player player,BlockHitResult hit){
   if(level instanceof ServerLevel l&&l.getBlockEntity(pos) instanceof Nest n)n.claim(l,player);
   return InteractionResult.SUCCESS;
  }
 }
 static final class Nest extends BlockEntity {
  UUID owner;
  long due;
  Nest(BlockPos pos,BlockState s){super(NEST.get(),pos,s);}
  @Override protected void saveAdditional(ValueOutput out){
   super.saveAdditional(out);
   if(owner!=null){out.putString("Keeper",owner.toString());out.putLong("HatchAt",due);}
  }
  @Override protected void loadAdditional(ValueInput in){
   super.loadAdditional(in);
   owner=in.getString("Keeper").map(UUID::fromString).orElse(null);
   due=in.getLongOr("HatchAt",Long.MAX_VALUE);
  }
  void claim(ServerLevel l,Player p){
   if(owner==null){owner=p.getUUID();due=l.getOverworldClockTime()+TERM;setChanged();}
   long left=due-l.getOverworldClockTime();
   if(left>0&&left<17){p.sendOverlayMessage(Component.literal("Hatching in less than a game minute!"));return;}
   p.sendOverlayMessage(Component.literal(left<=0?"Ready to hatch! Leave two clear blocks above the egg."
    :"Hatches in "+(left/DAY)+"d "+(left%DAY/1000)+"h "+(left%1000*60/1000)+"m (game time)"));
  }
  void check(ServerLevel l,BlockPos p,Shell shell){
   if(owner==null||isRemoved()||l.getBlockEntity(p)!=this||l.getBlockState(p).getBlock()!=shell)return;
   long left=due-l.getOverworldClockTime();
   if(left>0){
    if(left<DAY&&l.getGameTime()%100==0)l.sendParticles(ParticleTypes.END_ROD,p.getX()+.5,p.getY()+1,p.getZ()+.5,2,.18,.12,.18,.01);
    return;
   }
   if(!l.isEmptyBlock(p.above())||!l.isEmptyBlock(p.above(2)))return;
   Dragon d=shell.type.get().create(l,EntitySpawnReason.BREEDING);
   if(d==null)return;
   d.setTier(Tier.BABY);d.bondTo(owner);
   d.snapTo(p.getX()+.5,p.getY()+1,p.getZ()+.5,l.getRandom().nextFloat()*360,0);
   if(!l.noCollision(d,d.getBoundingBox())||!l.getWorldBorder().isWithinBounds(d.getBoundingBox())||!l.addFreshEntity(d))return;
   if(!l.removeBlock(p,false)){d.discard();return;}
   l.playSound(null,p,SoundEvents.TURTLE_EGG_HATCH,SoundSource.NEUTRAL,1,1);
   l.sendParticles(ParticleTypes.HEART,d.getX(),d.getEyeY(),d.getZ(),8,.32,.28,.32,.03);
   var player=l.getServer().getPlayerList().getPlayer(owner);
   if(player!=null)player.sendSystemMessage(Component.literal("Your ").append(d.getType().getDescription()).append(" hatched at "+p.toShortString()+"!"));
  }
 }
}

