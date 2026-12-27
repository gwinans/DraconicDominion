package draconic_dominion;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.NeoForge;
import draconic_dominion.Stormveil.Dragon;

enum Blood {
 STORMVEIL(0x54ddff,"+5% attack speed","Chain Lightning • Melee hits can arc to nearby enemies"),
 BRIARWOOD(0x8eda45,"+5% healing","Regrowth • Heal on natural ground"),
 CINDERMAW(0xff7135,"15% fire resistance","Infernal Skin • Immune to fire and lava"),
 STONEHORN(0xd7ae84,"5% physical resistance","Unbreakable • Resistance at low health"),
 GALEWING(0xa4fff5,"+5% movement speed","Windstep • Double jump and half fall damage"),
 RIMEFANG(0x75bcff,"15% freeze resistance","Frost Armor • Slow melee attackers"),
 TIDEBREAKER(0x209cef,"+10% swim speed","Oceanborn • Breathe and see underwater"),
 VENOMQUILL(0xa8ef22,"15% poison resistance","Venomous Strikes • Melee hits can poison"),
 BOGMAW(0x87ac55,"10% less Slowness","Ambush • Sneak 1s for a stronger first hit"),
 DREADWING(0xc481ff,"+5% night damage","Vampirism • Drain life on melee hits"),
 DOOMSCALE(0x31ead3,"10% blast resistance","Hellfire • Melee hits can kindle soul fire"),
 NULLWYRM(0x985eff,"10% magic resistance","Void Shift • Sneak and jump to blink"),
 GRAVECREST(0xf3dfb3,"5% undead resistance","Death's Defiance • Survive with 2 hearts every 10 min"),
 GLIMMERSTONE(0xffa7eb,"+5% maximum health","Prismatic Harmony • Calms wild dragons");
 final String id,label,passive,set;
 final int rgb;
 Supplier<Item> vial;
 Blood(int c,String p,String s){id=name().toLowerCase(Locale.ROOT);label=name().substring(0,1)+id.substring(1);rgb=c;passive=p;set=s;}
 static final Blood[] ALL=values();
 static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 static final Set<String> MATERIALS=Set.of("leather","chainmail","copper","iron","gold","diamond","netherite","turtle_scute");
 static final String ALTAR="draconic_infusion_altar";
 static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,"draconic_dominion");
 static final DeferredHolder<MenuType<?>,MenuType<Menu>> MENU=MENUS.register(ALTAR,()->IMenuTypeExtension.create((id,inv,buf)->new Menu(id,inv,ContainerLevelAccess.NULL)));
 static final Supplier<Altar> BLOCK=Hatchery.BLOCKS.register(ALTAR,()->new Altar(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,key(ALTAR))).strength(4,12).noOcclusion().lightLevel(s->8)));
 static final Supplier<BlockItem> ITEM=Stormveil.ITEMS.register(ALTAR,id->new BlockItem(BLOCK.get(),props(id).useBlockDescriptionPrefix()));
 static Identifier key(String name){return Identifier.fromNamespaceAndPath("draconic_dominion",name);}
 static Item.Properties props(Identifier id){return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id));}
 static void register(IEventBus bus){
  for(Blood b:ALL)b.vial=Stormveil.ITEMS.register(b==GRAVECREST?"necrotic_marrow":b.id+"_blood",id->new Item(props(id).stacksTo(16)));
  MENUS.register(bus);
  var events=NeoForge.EVENT_BUS;
  events.addListener(Blood::tooltip);events.addListener(Powers::tick);events.addListener(Powers::heal);
  events.addListener(Powers::incoming);events.addListener(Powers::after);events.addListener(Powers::soul);
 }
 static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e){
  var infused=Arms.element(e.getItemStack());
  if(infused!=null){Arms.tip(e.getToolTip(),infused,true);return;}
  Blood b=of(e.getItemStack());boolean armor=b!=null;
  if(!armor)b=vial(e.getItemStack());
  if(b==null)return;
  var t=e.getToolTip();
  t.add(Component.literal((armor?b.label+" • ":"Per piece • ")+b.passive).withColor(b.rgb));
  t.add(Component.literal("4 pieces • "+b.set).withColor(0xd8c7fd));
  if(!armor)Arms.tip(t,b,false);
  if(!armor)t.add(Component.literal("Altar • 5 vials + 5 levels").withColor(0xb1ada4));
 }
 static Blood vial(ItemStack s){if(!s.isEmpty())for(Blood b:ALL)if(s.is(b.vial.get()))return b;return null;}
 static Blood species(Dragon d){
  String path=EntityType.getKey(d.getType()).getPath();
  if(path.equals("storm_dragon"))return STORMVEIL;
  for(Blood b:ALL)if(b.id.equals(path))return b;
  return null;
 }
 static void drop(ServerLevel l,Dragon d,DamageSource source){
  if(d.tame()||d.gem()||d.sizeTier()==Tier.BABY)return;
  Blood b=species(d);if(b==null)return;
  if(b==GRAVECREST){d.spawnAtLocation(l,new ItemStack(b.vial.get(),5));return;}
  int n=switch(d.sizeTier()){case SMALL->1;case MEDIUM->1+d.getRandom().nextInt(2);case LARGE->2+d.getRandom().nextInt(2);case HUGE->3+d.getRandom().nextInt(2);case ANCIENT->5+d.getRandom().nextInt(2);default->0;};
  if(source.getEntity() instanceof Player p){
   var loot=l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
   if(d.getRandom().nextFloat()<.15f*EnchantmentHelper.getItemEnchantmentLevel(loot,p.getMainHandItem()))n++;
  }
  d.spawnAtLocation(l,new ItemStack(b.vial.get(),n));
 }
 static void give(Player p,ItemStack s){p.getInventory().add(s);if(!s.isEmpty())p.spawnAtLocation((ServerLevel)p.level(),s);}
 static void donate(Dragon d,Player p,ItemStack food,ItemStack bottle){
  if(!(d.level() instanceof ServerLevel l))return;
  long now=l.getOverworldClockTime();
  if(d.nextDonation>now){p.sendOverlayMessage(Component.literal("Donation ready in "+((d.nextDonation-now+999)/1000)+" game hours"));return;}
  d.nextDonation=now+5*Hatchery.DAY;d.setPersistenceRequired();
  food.consume(1,p);bottle.consume(1,p);give(p,new ItemStack(GLIMMERSTONE.vial.get()));
  d.finishMeal(l,true);
  d.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1,1.4f);
  l.sendParticles(ParticleTypes.END_ROD,d.getX(),d.getEyeY(),d.getZ(),18,.6,.4,.6,.035);
 }
 static Identifier asset(ItemStack s){
  var eq=s.get(DataComponents.EQUIPPABLE);
  return eq==null?null:eq.assetId().map(ResourceKey::identifier).orElse(null);
 }
 static Blood of(ItemStack s){
  Identifier a=asset(s);if(a==null||!a.getNamespace().equals("draconic_dominion"))return null;
  String path=a.getPath();int i=path.indexOf('/');
  if(i>0)for(Blood b:ALL)if(b.id.equals(path.substring(0,i)))return b;
  return null;
 }
 static String material(ItemStack s){
  var a=asset(s);
  if(a==null||!s.isDamageableItem()||!Arrays.asList(SLOTS).contains(s.get(DataComponents.EQUIPPABLE).slot()))return null;
  String m=a.getNamespace().equals("minecraft")?a.getPath():of(s)!=null?a.getPath().substring(a.getPath().indexOf('/')+1):"";
  return MATERIALS.contains(m)?m:null;
 }
 static boolean eligible(ItemStack s){return Arms.weapon(s)||material(s)!=null;}
 static Blood applied(ItemStack s){return Arms.weapon(s)?Arms.element(s):of(s);}
 static ItemStack change(ItemStack s,Blood b){
  if(Arms.weapon(s))return Arms.infuse(s,b);
  String mat=Objects.requireNonNull(material(s));
  var copy=s.copy();var e=s.get(DataComponents.EQUIPPABLE);
  var id=b==null?Identifier.withDefaultNamespace(mat):key(b.id+"/"+mat);
  copy.set(DataComponents.EQUIPPABLE,new Equippable(e.slot(),e.equipSound(),Optional.of(ResourceKey.create(EquipmentAssets.ROOT_ID,id)),e.cameraOverlay(),e.allowedEntities(),e.dispensable(),e.swappable(),e.damageOnHurt(),e.equipOnInteract(),e.canBeSheared(),e.shearingSound()));
  return copy;
 }
 static final class Altar extends Block{
  Altar(Properties p){super(p);}
  @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){
   if(!l.isClientSide())p.openMenu(new SimpleMenuProvider((id,inv,user)->new Menu(id,inv,ContainerLevelAccess.create(l,pos)),Component.literal("Draconic Infusion Altar")));
   return InteractionResult.SUCCESS;
  }
 }
 static final class Menu extends AbstractContainerMenu{
  final SimpleContainer input=new SimpleContainer(2);
  final ContainerLevelAccess access;
  Menu(int id,Inventory inv,ContainerLevelAccess at){
   super(MENU.get(),id);access=at;
   addSlot(new Slot(input,0,36,31,Slot.Section.INPUT){
    public boolean mayPlace(ItemStack s){return eligible(s);}
    public int getMaxStackSize(){return 1;}
   });
   addSlot(new Slot(input,1,124,31,Slot.Section.SECOND_INPUT){
    public boolean mayPlace(ItemStack s){return vial(s)!=null;}
   });
   addStandardInventorySlots(inv,8,110);
  }
  long lastPulse=-1;
  @Override public void broadcastChanges(){
   super.broadcastChanges();
   Blood current=vial(input.getItem(1));if(current==null)return;
   access.execute((world,at)->{
    if(!(world instanceof ServerLevel l)||l.getGameTime()==lastPulse||l.getGameTime()%5!=0)return;
    lastPulse=l.getGameTime();
    var tint=new DustParticleOptions(current.rgb,.85f);
    for(int i=0;i<4;i++){
     double angle=i*Math.PI/2+Math.PI/4;
     double r=.49-((lastPulse/5)%5)*.09;
     l.sendParticles(tint,at.getX()+.5+Math.cos(angle)*r,at.getY()+.88,at.getZ()+.5+Math.sin(angle)*r,1,.008,.005,.008,0);
    }
   });
  }
  public boolean stillValid(Player p){return stillValid(access,p,BLOCK.get());}
  public void removed(Player p){super.removed(p);if(!p.level().isClientSide())clearContainer(p,input);}
  public ItemStack quickMoveStack(Player p,int i){
   Slot slot=getSlot(i);ItemStack s=slot.getItem(),old=s.copy();
   int j=eligible(s)?0:vial(s)!=null?1:-1;
   if(s.isEmpty()||!(i<2?moveItemStackTo(s,2,38,true):j>=0&&moveItemStackTo(s,j,j+1,false)))return ItemStack.EMPTY;
   if(s.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
   slot.onTake(p,s);return old;
  }
  boolean ready(Player p,int action){
   ItemStack s=input.getItem(0),v=input.getItem(1);
   Blood b=vial(v),old=applied(s);
   if(s.getCount()!=1||!eligible(s)||b==null||v.getCount()<5||(b==old&&(action!=1||!Arms.weapon(s))))return false;
   return action==0?(p.hasInfiniteMaterials()||p.experienceLevel>=5):action==1&&b==GLIMMERSTONE&&old!=null;
  }
  public boolean clickMenuButton(Player p,int action){
   if(p.level().isClientSide()||p.isSpectator()||!stillValid(p)||!ready(p,action))return false;
   ItemStack s=input.getItem(0);Blood b=vial(input.getItem(1)),old=applied(s);
   input.setItem(0,change(s,action==0?b:null));input.removeItem(1,5);
   if(action==1)give(p,new ItemStack(old.vial.get(),5));
   else if(!p.hasInfiniteMaterials())p.giveExperienceLevels(-5);
   access.execute((level,pos)->{
    level.playSound(null,pos,SoundEvents.ENCHANTMENT_TABLE_USE,SoundSource.BLOCKS,1,1.15f);
    if(level instanceof ServerLevel l)l.sendParticles(new DustParticleOptions(b.rgb,1.4f),pos.getX()+.5,pos.getY()+1.15,pos.getZ()+.5,38,.32,.22,.32,.03);
   });
   broadcastChanges();return true;
  }
 }
}
