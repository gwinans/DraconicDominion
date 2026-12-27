package draconic_dominion;
import com.mojang.blaze3d.vertex.*;
import java.lang.reflect.*;
import net.minecraft.world.entity.ai.attributes.*;
class Test{
 public static void main(String[] args)throws Exception{
 net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
 var marker=WildDragons.Marker.CODEC.codec();
 var ops=com.mojang.serialization.JsonOps.INSTANCE;
 var encoded=marker.encodeStart(ops,true).getOrThrow();
 if(!marker.parse(ops,encoded).getOrThrow())throw new AssertionError("spawn marker");
 System.out.println("Spawn marker round trip "+encoded);
 var briarSite=WildSite.pick(-9081025934357324843L,-1,0,256);
 if(briarSite.cx()!=-14||briarSite.cz()!=2||!briarSite.near(-31.6,31.86)||!briarSite.near(-62,21)
    ||!briarSite.near(0,0)||briarSite.tier()!=Tier.SMALL)
  throw new AssertionError("Briarwood site outside active search");
 System.out.println("Saved position, login and origin pass the site range check");
 BiomeTest.run();
 Class.forName("draconic_dominion.WildDragons",false,Test.class.getClassLoader()).getDeclaredMethods();
 var attackStat=new AttributeInstance(net.minecraft.core.Holder.direct(new RangedAttribute("test.attack",9,0,2048)),a->{});
 float[] expectedAttack={2.25f,4.5f,6.75f,9f,13.5f,18f};
 float[] expectedVines={.5f,1,1.5f,2,3,4};
 for(Tier size:Tier.values()){
  size.applyDamage(attackStat);
  size.applyDamage(attackStat);
  if(attackStat.getValue()!=expectedAttack[size.ordinal()]||attackStat.getBaseValue()!=9
    ||size.vineDamage()!=expectedVines[size.ordinal()])throw new AssertionError(size);
  System.out.println(size+" attack "+attackStat.getValue()+" vines "+size.vineDamage());
 }
 Tier.LARGE.applyDamage(attackStat);
 if(attackStat.getValue()!=9)throw new AssertionError("reset");
 // Columns: ordinary, direct lightning, tag only, both.
 boolean[][] protectedHits={{false,true,true,true},{false,false,false,false},{false,false,false,false}};
 for(int species=0;species<3;species++)for(int flags=0;flags<4;flags++){
  boolean immune=Stormveil.Dragon.Vulnerability.lightningImmune(species==0,(flags&1)!=0,(flags&2)!=0);
  if(immune!=protectedHits[species][flags])throw new AssertionError("lightning immunity");
 }
 System.out.println("12 lightning immunity checks passed");
 // Columns: ordinary, fire, freezing, both. Rows: Briarwood, Stormveil, unrelated.
 float[][] multipliers={{1,1.5F,1,1.5F},{1,1,1.5F,1.5F},{1,1,1,1}};
 for(int type=0;type<3;type++)for(int flags=0;flags<4;flags++)
  for(float damage:new float[]{0,.5F,1,4,12}){
   float actual=Stormveil.Dragon.Vulnerability.adjust(damage,type==0,type==1,(flags&1)!=0,(flags&2)!=0);
   if(actual!=damage*multipliers[type][flags])throw new AssertionError("damage type "+type+" flags "+flags);
  }
  System.out.println("60 fire and freezing vulnerability checks passed");
 for(String n:new String[]{"Stormveil","Stormveil$Dragon","Stormveil$Dragon$LightningGoal","Bramble","Client$VineRenderer","Stormveil$Dragon$GrazeGoal","Stormveil$Dragon$HuntGoal","Stormveil$Dragon$ChaseGoal","Stormveil$Dragon$RoamGoal","Client","Client$Renderer","Client$Shape"})Class.forName("draconic_dominion."+n,false,Test.class.getClassLoader()).getDeclaredMethods();
  if(!Bolt.canCharge(true,false,true,100,100,144)||!Bolt.canCharge(false,true,true,100,100,144)||
     Bolt.canCharge(false,false,true,100,100,144)||Bolt.canCharge(true,false,false,100,100,144)||
     Bolt.canCharge(true,false,true,99,100,144)||Bolt.canCharge(true,false,true,100,100,529))throw new AssertionError("charge");
  for(int i=0;i<32;i++)if(!Bolt.maintain(true,false,i,true))throw new AssertionError("air interrupted");
  if(Bolt.maintain(true,false,32,true)||Bolt.maintain(true,false,8,false)||!Bolt.maintain(true,false,23,false))throw new AssertionError("end");
  var sky=new net.minecraft.world.phys.Vec3(0,15,0);
  for(int x=0;x<=16;x++){
   var aim=new net.minecraft.world.phys.Vec3(x,1,0);
   var box=new net.minecraft.world.phys.AABB(x-.3,0,-.3,x+.3,1.8,.3);
   if(!new Bolt.Cone(sky,sky.add(aim.subtract(sky).normalize().scale(22))).exposed(box,v->true))throw new AssertionError("downward");
  }
  System.out.println("Air and ground charge, cooldown, interrupt, complete burst, 17 downward attack angles passed");
  if(!Pursuit.shouldDive(true,false,100,101)||Pursuit.shouldDive(true,true,100,101)||
     Pursuit.shouldDive(false,false,100,101)||Pursuit.shouldDive(true,false,101,101))throw new AssertionError();
  double run=0,sprint=0;
  for(int t=0;t<200;t++){
   run=run*.546+Math.pow(Pursuit.BASE*Pursuit.RUN,2)*.98;
   sprint=sprint*.546+.13*.98;
  }
  if(Math.abs(run/sprint-1.2)>.001)throw new AssertionError();
  if(Math.abs(Pursuit.CRUISE/run-1.25)>.0001)throw new AssertionError();
  System.out.println("Cruise blocks per second: "+20*Pursuit.CRUISE);
  int maxTicks=0;
  for(int h=1;h<=26;h++)for(int x=0;x<=30;x++){
   var delta=new net.minecraft.world.phys.Vec3(x,-h,0);
   int t=0;
   while(delta.length()>=.12){
    var step=Pursuit.step(delta,++t);
    if(step.length()>.881||step.y>0||step.length()>delta.length()+1e-5||t>70)throw new AssertionError("dive");
    delta=delta.subtract(step);
   }
   maxTicks=Math.max(maxTicks,t);
  }
  System.out.println("806 dive vectors, max ticks "+maxTicks+", flat sprint vs chase: "+20*sprint+" "+20*run);
  if(!Pursuit.tracks(64*64)||Pursuit.tracks(64.01*64.01))throw new AssertionError("range");
  int approaches=0;
  for(int radius=23;radius<=64;radius++)for(int angle=-85;angle<=85;angle+=5){
   double rad=Math.toRadians(angle);
   var offset=new net.minecraft.world.phys.Vec3(radius*Math.cos(rad),radius*Math.sin(rad)-2.06,0);
   int t=0;
   while(!Bolt.inRange(offset.lengthSqr())){
    var step=Pursuit.intercept(offset,t==0&&angle==0);
    if(step.length()>Pursuit.CRUISE+.00001||++t>150)throw new AssertionError("intercept "+radius+" "+angle);
    offset=offset.subtract(step);
   }
   approaches++;
  }
  var flee=new net.minecraft.world.phys.Vec3(60,-2.06,0);
  int pursuitTime=0;
  while(!Bolt.inRange(flee.lengthSqr())){
   flee=flee.subtract(Pursuit.intercept(flee,pursuitTime==0)).add(.28,0,0);
   if(++pursuitTime>400)throw new AssertionError("moving target");
  }
  System.out.println("Range and "+approaches+" interceptions passed, moving target ticks "+pursuitTime);
  Hunger h=new Hunger();
  for(int t=0;t<6000;t++)h.tick();
  if(h.hungry()||h.amount!=50||h.accepts("minecraft:cow",false))throw new AssertionError();
  for(int t=0;t<119;t++)h.tick();
  Hunger saved=new Hunger();saved.restore(h.amount,h.elapsed);saved.tick();
  if(saved.amount!=49||!saved.hungry())throw new AssertionError();
  for(String id:new String[]{"cow","sheep","pig","wolf","goat","rabbit","mooshroom","chicken","evoker","vindicator","illusioner","pillager"}){
   if(!saved.accepts("minecraft:"+id,false)||saved.accepts("minecraft:"+id,true))throw new AssertionError(id);
  }
  for(String id:new String[]{"player","villager","zombie","skeleton","creeper","zombie_villager","drowned","witch","ender_dragon","cat","horse"}){
   if(saved.accepts("minecraft:"+id,false))throw new AssertionError(id);
  }
  saved.eat();if(saved.amount!=99||saved.hungry())throw new AssertionError();
  for(int t=0;t<20000;t++)saved.tick();
  if(saved.amount!=0)throw new AssertionError();
  saved.eat();if(saved.amount!=50||saved.hungry())throw new AssertionError();
  System.out.println("Hunger timing, restore, prey rules, exclusions and meals passed");
  for(var a:Factions.Clan.values())for(var b:Factions.Clan.values()){
   if(Factions.bond(a,b)!=Factions.bond(b,a)||(a==b)!=(Factions.bond(a,b)==Factions.Bond.ALLIED))throw new AssertionError();
  }
  int calm=0;
  for(int i=0;i<100;i++){
   if(!Factions.calm(Factions.Bond.RIVAL,i))throw new AssertionError();
   if(Factions.calm(Factions.Bond.HOSTILE,i))calm++;
  }
  if(calm!=75)throw new AssertionError();
  if(Hatchery.TERM!=360000||Tier.GROWTH_STEP!=360000||Tier.LARGE.rank()-Tier.SMALL.rank()!=1)throw new AssertionError();
  for(boolean little:new boolean[]{true,false}){
   if(Tier.grown(359999,little)!=Tier.BABY||Tier.grown(360000,little)!=Tier.SMALL
     ||Tier.grown(719999,little)!=Tier.SMALL||Tier.grown(720000,little)!=(little?Tier.SMALL:Tier.MEDIUM)
     ||Tier.grown(9000000,little)!=(little?Tier.SMALL:Tier.MEDIUM))throw new AssertionError();
   for(Tier t:Tier.values()){
    int drops=0;
    for(int i=0;i<20;i++){
     if(Hatchery.Odds.drops(true,false,little,t,i)||Hatchery.Odds.drops(true,true,little,t,i)||Hatchery.Odds.drops(false,true,little,t,i))throw new AssertionError();
     if(Hatchery.Odds.drops(false,false,little,t,i))drops++;
    }
    boolean adult=little?t==Tier.SMALL:t==Tier.LARGE||t==Tier.HUGE||t==Tier.ANCIENT;
    if(drops!=(adult?1:0)||t.limited(little,true).scale!=Math.min(t.scale,little?.5f:.75f))throw new AssertionError(t);
   }
  }
  for(int roll=0;roll<4;roll++){
   Hunger meal=new Hunger();meal.restore(50,0);meal.choose(roll);
   if(meal.choice!=Hunger.UNDECIDED)throw new AssertionError();
   meal.restore(49,0);meal.choose(roll);meal.choose((roll+1)%4);
   if(meal.selective()!=(roll==0))throw new AssertionError();
   meal.amount=10;if(meal.selective()!=(roll==0))throw new AssertionError();
   meal.amount=9;if(meal.selective()||!meal.hungry())throw new AssertionError();
   meal.eat();if(meal.choice!=Hunger.UNDECIDED||meal.hungry())throw new AssertionError();
  }
  Hunger bonus=new Hunger();bonus.restore(10,110);bonus.choose(0);bonus.eat(true);
  if(bonus.amount!=85||bonus.elapsed!=0||bonus.choice!=Hunger.UNDECIDED)throw new AssertionError();
  bonus.eat(true);if(bonus.amount!=100)throw new AssertionError();
  bonus.restore(10,0);bonus.eat();if(bonus.amount!=60)throw new AssertionError();
  int[] frequencies=new int[Variant.ALL.length];
  for(int i=0;i<10000;i++)frequencies[Variant.choose(i,350).ordinal()]++;
  for(Variant v:Variant.ALL)if(Variant.parse(v.label)!=v||frequencies[v.ordinal()]!=(v==Variant.NORMAL?9650:50))throw new AssertionError(v);
  for(Tier t:Tier.values()){
   t.applyDamage(attackStat);
   for(int n=0;n<3;n++)Tier.wildStrength(attackStat,true);
   if(Math.abs(attackStat.getValue()-9*t.scale*1.2)>.0001)throw new AssertionError("wild "+t);
   Tier.wildStrength(attackStat,false);
   if(attackStat.getValue()!=9*t.scale)throw new AssertionError("companion "+t);
  }
  Routes.main(args);
 for(int rest=FlightPath.REST_MIN;rest<=FlightPath.REST_MAX;rest++){
  double share=FlightPath.END/(double)(FlightPath.END+rest);
  if(share<.74||share>.84)throw new AssertionError("airtime");
 }
 System.out.println("Flight ticks "+FlightPath.END+" rest ticks "+FlightPath.REST_MIN+"-"+FlightPath.REST_MAX);
 double min=90,max=-90,tilt=0;
 for(int i=0;i<1000;i++){
  float t=i*.02f;
  float prev=0;
  for(int side:new int[]{-1,1}){
   var coast=Client.Shape.wingRotation(side,1,t,-side*.32f,side*.08f,1);
   if(!coast.equals(Client.Shape.wingRotation(side,1,0,-side*.32f,0,1),.00001f))throw new AssertionError("glide flapping");
   var q=Client.Shape.wingRotation(side,1,t,-side*.32f,side*.08f,0);
   var span=q.transform(new org.joml.Vector3f(side,0,.36f)).rotateX(-.15f).normalize();
   var chord=q.transform(new org.joml.Vector3f(0,1,0)).rotateX(-.15f);
   if(side==1&&Math.abs(prev-span.y)>.00001)throw new AssertionError("asymmetry");
   prev=span.y;
   double angle=Math.toDegrees(Math.asin(span.y));
   min=Math.min(min,angle);max=Math.max(max,angle);
   tilt=Math.max(tilt,Math.toDegrees(Math.acos(Math.abs(span.cross(chord).y))));
   for(int k=0;k<=10;k++){
    float air=k*.1f;
    var prior=Client.Shape.wingRotation(side,air,t,-side*.13f,side*.08f,0);
    var adjusted=Client.Shape.wingRotation(side,air,t,-side*.32f,side*.08f,0);
    if(k==10&&!prior.equals(adjusted,.00001f))throw new AssertionError("flight changed");
    var a=prior.transform(new org.joml.Vector3f(side*74,-5,26.64f));
    var b=adjusted.transform(new org.joml.Vector3f(side*74,-5,26.64f));
    if(k<10&&(b.z<=a.z||Math.abs(b.x)>=Math.abs(a.x)))throw new AssertionError("fold direction");
    if(k==0&&side==1&&i==0)System.out.println("Rearward shift in blocks "+(b.z-a.z)/16);
   }
   var idle=Client.Shape.wingRotation(side,0,t,-side*.32f,side*.08f,0);
   if(!idle.equals(new org.joml.Quaternionf().rotationYXZ(-side*.32f,0,side*.08f),.00001f))throw new AssertionError("ground");
  }
 }
 System.out.println("Span min/max and maximum membrane tilt in degrees: "+min+" "+max+" "+tilt);
 if(tilt>29||min> -15||max<18)throw new AssertionError();
 float lo=0,hi=0,back=999;
 for(int frame=0;frame<500;frame++){
  float t=frame*.2f;
  var chain=new org.joml.Quaternionf().rotationX(-.15f);
  var tip=new org.joml.Vector3f();
  for(int k=0;k<10;k++){
   var rest=Client.Shape.tailRotation(k,0,t,.03f);
   if(!rest.equals(new org.joml.Quaternionf().rotationY(k==9?0:.03f),.00001f))throw new AssertionError("idle");
   chain.mul(Client.Shape.tailRotation(k,1,t,.03f));
   int[] d=Client.Shape.SEG[k];
   var segment=chain.transform(new org.joml.Vector3f(d[0],d[1],d[2]));
   if(segment.z<.98*segment.length())throw new AssertionError("tail angle");
   tip.add(segment);
  }
  lo=Math.min(lo,tip.x/16);hi=Math.max(hi,tip.x/16);back=Math.min(back,tip.z/16);
 }
 System.out.println("Tip swing and rearward reach (blocks): "+lo+" "+hi+" "+back);
 if(lo>-.1||hi<.1||hi>.5||lo<-.5)throw new AssertionError();
 var m=new Client.Shape();
 int[] count={0};
 var v=(VertexConsumer)Proxy.newProxyInstance(Test.class.getClassLoader(),new Class[]{VertexConsumer.class},(obj,method,a)->{
 if(method.isDefault())return InvocationHandler.invokeDefault(obj,method,a);
 if(method.getName().equals("addVertex")) count[0]++;
 for(Object o:a)if(o instanceof Float f&&!Float.isFinite(f))throw new Error();
 return obj;});
 var origin=new net.minecraft.world.phys.Vec3(0,3,0);
 var end=new net.minecraft.world.phys.Vec3(0,3,22);
 var target=new net.minecraft.world.phys.AABB(-.3,2,11,.3,4,12);
 var cone=new Bolt.Cone(origin,end);
 var visible=(java.util.function.Predicate<net.minecraft.world.phys.Vec3>)pt->true;
 if(!cone.exposed(target,visible)||!cone.exposed(target.move(1.9,0,0),visible)||
    !cone.exposed(target.move(-2.35,0,0),visible)||cone.exposed(target.move(2.7,0,0),visible)||
    !cone.exposed(target.move(0,2.5,0),visible)||cone.exposed(target.move(0,0,-13),visible)||
    cone.exposed(target.move(0,0,12),visible)||cone.exposed(target,pt->false)||
    !cone.exposed(target,pt->pt.y>3.7)||new Bolt.Cone(origin,origin.lerp(end,.45)).exposed(target,visible))
    throw new AssertionError("cone edges/cover");
 for(int i=0;i<360;i++){
  double angle=Math.toRadians(i);
  var axis=new net.minecraft.world.phys.Vec3(Math.sin(angle),Math.cos(angle),.42).normalize();
  var beam=new Bolt.Cone(origin,origin.add(axis.scale(22)));
  var cross=axis.cross(net.minecraft.world.phys.Vec3.Z_AXIS).normalize();
  for(int dist=1;dist<=20;dist++){
   var point=beam.origin.add(axis.scale(dist));
   if(!beam.inside(point.add(cross.scale(.22*dist)))||beam.inside(point.add(cross.scale(.23*dist))))throw new AssertionError("rotated cone");
  }
 }
 var blaze=new Bolt.Cone(origin,end,true);
 if(!blaze.exposed(target.move(3.6,0,0),visible)||blaze.exposed(target.move(4.8,0,0),visible)
   ||blaze.exposed(target.move(3.6,0,0),p->false)||cone.exposed(target.move(3.6,0,0),visible))
   throw new AssertionError("flame spread or cover");
 for(var stop:new net.minecraft.world.phys.Vec3[]{end,new net.minecraft.world.phys.Vec3(0,0,12),new net.minecraft.world.phys.Vec3(0,0,0),new net.minecraft.world.phys.Vec3(0,23,0)}){
  var spray=new Bolt.Cone(origin,stop,true);
  int floor=0;double minX=0,maxX=0;
  for(int t=0;t<Bolt.DURATION;t++)for(int j=0;j<Bolt.Cone.RAYS;j++){
   var ray=spray.flameRay(t,j);
   if(!spray.inside(ray))throw new AssertionError("escaped fire cone");
   if(ray.y<=0&&spray.origin.y>0){
    var point=spray.origin.lerp(ray,spray.origin.y/(spray.origin.y-ray.y));
    if(!spray.inside(point))throw new AssertionError("outside ground footprint");
    minX=Math.min(minX,point.x);maxX=Math.max(maxX,point.x);floor++;
   }
  }
  if(stop.y<=3?(floor==0||minX>=0||maxX<=0):floor!=0)throw new AssertionError("floor coverage");
  System.out.println("Ground intersections "+floor+" for "+stop);
 }
 float[] sizes={.25f,.5f,.75f,1,1.5f,2};
 if(Tier.parse("")!=Tier.LARGE||Tier.parse("invalid")!=Tier.LARGE)throw new AssertionError("legacy tier");
 for(Tier tier:Tier.values()){
  float scale=tier.scale;
  if(scale!=sizes[tier.ordinal()]||Tier.parse(tier.label)!=tier||Tier.parse(tier.name())!=tier)throw new AssertionError("tier");
  var throat=new net.minecraft.world.phys.Vec3(0,Bolt.THROAT*scale,0);
  for(boolean flame:new boolean[]{false,true}){
   var stop=throat.add(0,0,22);
   var attack=new Bolt.Cone(throat,stop,flame,scale);
   if(Math.abs(attack.origin.z-1.95*scale)>1e-6||!attack.inside(stop)||attack.inside(throat))throw new AssertionError("scaled breath");
  }
     if(tier==Tier.LARGE){
    for(String id:"stormveil gravecrest glimmerstone briarwood stonehorn cindermaw galewing rimefang tidebreaker venomquill bogmaw dreadwing doomscale nullwyrm".split(" ")){
     var model=new Client.Shape(id);
     if(model.leftPattern==null||model.rightPattern==null||model.oddEyes==null||model.bigHorns==null)throw new AssertionError(id);
     for(var form:Variant.ALL){
      var data=new Client.State();data.variant=form;data.air=.7f;data.ageInTicks=34;
      model.draw(0,new PoseStack(),v,0,0,-1,data);
     }
    }
    System.out.println("All 112 dragon appearances rendered");
   }
var state=new Client.State();state.scale=scale;state.air=1;state.breath=1;
  for(String skin:new String[]{"stormveil","briarwood","cindermaw","stonehorn","galewing","rimefang","tidebreaker"}){
   var poses=new PoseStack();poses.scale(scale,scale,scale);
   new Client.Shape(skin).draw(0,poses,v,0,0,-1,state);
  }
  Client.Shape.drawFire(new PoseStack().last(),v,end.subtract(origin),3,scale);
  Client.Shape.drawBolt(new PoseStack().last(),v,end.subtract(origin),3,scale);
  var seeds=Bramble.Fan.pattern(throat,throat.add(0,0,18),0,scale);
  if(Math.abs(seeds.get(0).point().z-2*scale)>1e-5)throw new AssertionError("vine start");
 }
 System.out.println("5 tiers, 35 scaled models, breath origins and legacy default passed");
 count[0]=0;
 var victims=new java.util.HashSet<Integer>();
 var group=java.util.List.of(target,target.move(1,0,0),target.move(-2,0,6),target.move(4,0,0));
 int hits=0;
 for(int tick=0;tick<Bolt.DURATION;tick++)for(int id=0;id<group.size();id++){
  if(!victims.contains(id)&&cone.exposed(group.get(id),visible)){victims.add(id);hits++;}
 }
 if(hits!=3)throw new AssertionError("group hit count");
 System.out.println("3 targets, 12 ticks, 3 total hits. Cover and 7200 rotated cone checks passed.");
 if(!Bolt.inRange(36)||!Bolt.inRange(484)||Bolt.inRange(35)||Bolt.inRange(485))throw new Error("range");
 for(int t=0;t<12;t++){
  for(var direction:new net.minecraft.world.phys.Vec3[]{net.minecraft.world.phys.Vec3.Y_AXIS,net.minecraft.world.phys.Vec3.X_AXIS,new net.minecraft.world.phys.Vec3(.4,-.5,.6)})
   Client.Shape.drawBolt(new PoseStack().last(),v,direction.scale(22),t);
 }
 if(count[0]==0||count[0]%4!=0)throw new AssertionError();
 System.out.println("Hit, cover, dodge, distance and beam rendering passed: "+count[0]+" vertices");count[0]=0;
 for(int i=0;i<420;i++){
 var r=new Client.State();r.ageInTicks=i;r.breath=i<30||i>=120&&i<155?1:0;r.dip=-1.35f;r.eating=i<10?(float)Math.sin(Math.PI*i/10):0;r.glide=Math.max(0,Math.min(1f,Math.min(i-80,140-i)/8f));r.bank=.38f*(float)Math.sin(i*.05);r.air=Math.min(1f,Math.min(i,420-i)/10f);r.walkAnimationPos=i;r.walkAnimationSpeed=.8f;r.bite=(i%40)/40f;
 m.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 System.out.println(count[0]+" vertices "+m.bones.length+" bones");
 if(count[0]!=233*24*420)throw new Error();
 var patch=new net.minecraft.world.phys.AABB(-.9,0,-.9,.9,2.6,.9);
 var body=new net.minecraft.world.phys.AABB(-.3,0,-.3,.3,1.8,.3);
 for(int exit:new int[]{0,10,30,50,80}){
  Integer previous=null;int damage=0;
  for(int t=1;t<=81;t++){
   var at=t<=exit?body:body.move(2,0,0);
   boolean inside=Bramble.Timing.inside(patch,at)&&t<=80;
   double move=inside?1-Bramble.Timing.SLOWDOWN:1;
   if(move!=(t<=exit?.8:1))throw new AssertionError("speed");
   if(inside)for(int age:new int[]{t,t,t-5}){
    if(Bramble.Timing.hit(age,t,previous)){previous=t;damage+=Bramble.DAMAGE;}
   }
  }
  if(damage!=((exit+19)/20)*2)throw new AssertionError("escape");
  System.out.println("Ticks inside "+exit+" HP "+damage);
 }
 if(Bramble.Timing.inside(patch,body.move(0,3,0))||!Bramble.Timing.inside(patch,body.move(1,0,0)))throw new AssertionError("edge");
 int checks=0;
 for(int yaw=0;yaw<360;yaw+=15)for(int range=0;range<=22;range++){
  double a=Math.toRadians(yaw);
  var forward=new net.minecraft.world.phys.Vec3(-Math.sin(a),0,Math.cos(a));
  var side=new net.minecraft.world.phys.Vec3(forward.z,0,-forward.x);
  var start=net.minecraft.world.phys.Vec3.ZERO;
  var focus=start.add(forward.scale(range));
  var sites=Bramble.Fan.pattern(start,focus,yaw);
  if(sites.size()>65)throw new AssertionError("too many patches");
  double lastDepth=-1;int prevDelay=-2;
   for(var bud:sites){
    double depth=bud.point().dot(forward);
    if(depth<lastDepth-1e-6||depth<-.0001)throw new AssertionError("backward propagation");
    if(bud.delay()!=prevDelay+(depth>lastDepth+1e-6?2:0))throw new AssertionError("wave timing");
    lastDepth=depth;prevDelay=bud.delay();
   }
   double before=1.8+2*Math.min(5.0,2.85+.17*(Math.min(22,range+3.2)-9));
   double after=1.8+2*sites.get(sites.size()-1).point().dot(side);
   if(Math.abs(after/before-.75)>1e-5)throw new AssertionError("spread");
   for(double shift:new double[]{-.8,0,.8}){
   var at=focus.add(side.scale(shift));
   boolean covered=false;
   for(var center:sites)if(Bramble.Timing.inside(patch.move(center.point()),body.move(at)))covered=true;
   if(!covered)throw new AssertionError("gap yaw="+yaw+" range="+range+" side="+shift);
   checks++;
  }
  if(yaw==0&&(range==0||range==12||range==22))System.out.println("Distance "+range+", final row tick "+prevDelay+", clusters "+sites.size()+", width "+(1.8+2*sites.get(sites.size()-1).point().x));
 }
 System.out.println("Fan coverage passed "+checks+" checks");
 int pulses=0;
 for(int t=0;t<=100;t++)if(Bramble.Timing.pulse(t)){
  if(t!=1+pulses*20)throw new AssertionError("wrong damage interval");
  pulses++;
 }
 if(pulses!=4||Bramble.DAMAGE*pulses!=8)throw new AssertionError("vine damage");
 var fireModel=new Client.Shape("cindermaw");
 if(fireModel.bones.length!=20||!fireModel.fire||fireModel.green)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>140&&i<210?1:0;r.walkAnimationPos=i;r.walkAnimationSpeed=.8f;
  r.eating=i<16?(float)Math.sin(Math.PI*i/16):0;r.breath=i>220&&i<245?1:0;r.dip=-.8f;
  fireModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=727*420*24)throw new AssertionError("Cindermaw mesh");
 count[0]=0;
 for(int t=0;t<12;t++)
  for(var direction:new net.minecraft.world.phys.Vec3[]{net.minecraft.world.phys.Vec3.Y_AXIS,net.minecraft.world.phys.Vec3.X_AXIS,new net.minecraft.world.phys.Vec3(.4,-.5,.6)})
   Client.Shape.drawFire(new PoseStack().last(),v,direction.scale(22),t);
 if(count[0]==0||count[0]%4!=0)throw new AssertionError("fire cone");
 System.out.println("Cindermaw 420 animation frames, fire cone "+count[0]+" vertices passed");
 var stoneModel=new Client.Shape("stonehorn");var spikes=new Client.Shape("spikes");
 if(stoneModel.bones.length!=20||!stoneModel.stone||spikes.bones.length!=1)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>140&&i<240?1:0;r.walkAnimationPos=i;r.walkAnimationSpeed=.8f;
  r.eating=i<16?(float)Math.sin(Math.PI*i/16):0;r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  stoneModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=934*420*24)throw new AssertionError("stone mesh");
 for(int i=0;i<20;i++){
  var poses=new PoseStack();poses.scale(1,Geology.growth(i),1);
  spikes.draw(0,poses,v,0,0,-1,new Client.State());
 }
 if(Geology.adjusted(8,true,false)!=4||Geology.adjusted(8,true,true)!=12||Geology.adjusted(8,false,false)!=8)throw new AssertionError("stone armor");
 System.out.println("Stonehorn armor, 420 frames and spike mesh passed");
 var gemModel=new Client.Shape("glimmerstone");
 if(gemModel.bones.length!=20||!gemModel.gem)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.hover=1;r.death=i%42;r.wet=i%2;r.nova=i%32;r.scale=i%2==0?.25f:2f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  gemModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1994*420*24)throw new AssertionError("gem mesh");
 System.out.println("Glimmerstone 420 frames passed");
 var wyrmModel=new Client.Shape("nullwyrm");
 if(wyrmModel.bones.length!=55||!wyrmModel.wyrm)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.hover=1;r.death=i%42;r.wet=i%2;r.nova=i%32;r.scale=i%2==0?.25f:2f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  wyrmModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1367*420*24)throw new AssertionError("wyrm mesh");
 for(int i=0;i<48;i++)Client.Shape.voidBreath(new PoseStack().last(),v,end.subtract(origin),i,.5f);
 for(int t=0;t<16;t++)Client.Shape.gravity(new PoseStack().last(),v,t,1);
 System.out.println("Nullwyrm 420 frames passed");
 var doomModel=new Client.Shape("doomscale");
 if(doomModel.bones.length!=20||!doomModel.doom)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.death=i%42;r.wet=i%2;r.nova=i%32;r.scale=i%2==0?.25f:2f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  doomModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=2716*420*24)throw new AssertionError("doom mesh");
 for(int i=0;i<48;i++)Client.Shape.soul(new PoseStack().last(),v,end.subtract(origin),i,.5f);
 for(int t=0;t<16;t++)Client.Shape.orb(new PoseStack().last(),v,t);
 System.out.println("Doomscale 420 frames passed");
 var graveModel=new Client.Shape("gravecrest");
 if(graveModel.bones.length!=21||!graveModel.grave)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.death=i%42;r.wet=i%2;r.nova=i%32;r.scale=i%2==0?.25f:2f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  graveModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=507*420*24)throw new AssertionError("grave mesh");
 System.out.println("Gravecrest V2 420 frames passed");
 var dreadModel=new Client.Shape("dreadwing");
 if(dreadModel.bones.length!=20||!dreadModel.dread)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.death=i%42;r.wet=i%2;r.nova=i%32;r.scale=i%2==0?.25f:2f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  dreadModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1412*420*24)throw new AssertionError("dread mesh");
 for(int i=0;i<48;i++)Client.Shape.nightmare(new PoseStack().last(),v,end.subtract(origin),i,.5f);
 for(int t=0;t<16;t++)Client.Shape.scream(new PoseStack().last(),v,t,1);
 System.out.println("Dreadwing 420 frames passed");
 var bogModel=new Client.Shape("bogmaw");
 if(bogModel.bones.length!=20||!bogModel.bog)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.death=i%42;r.wet=i%2;r.nova=i%32;r.scale=i%2==0?.25f:.5f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  bogModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1586*420*24)throw new AssertionError("bog mesh");
 for(int i=0;i<48;i++)Client.Shape.acid(new PoseStack().last(),v,end.subtract(origin),i,.5f);
 System.out.println("Bogmaw 420 frames passed");
 var jungleModel=new Client.Shape("venomquill");
 if(jungleModel.bones.length!=20||!jungleModel.venom)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.nova=i%32;r.scale=i%2==0?.25f:.5f;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  jungleModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1191*420*24)throw new AssertionError("venom mesh");
 for(int i=0;i<48;i++)Client.Shape.spray(new PoseStack().last(),v,end.subtract(origin),i,.5f);
 int babies=0,flights=0;
 for(int i=-50000;i<50000;i++){
  var jungle=WildSite.pick(42,i,-i,128);
  if(jungle.cx()>>3!=i||jungle.cz()>>3!=-i||jungle.grid()!=128||jungle.tier().scale>.5)throw new AssertionError("jungle site");
  if(jungle.tier()==Tier.BABY)babies++;
  if(i>=0&&i<1000){
   var path=new FlightPath(origin,FlightPath.destination(origin,457123L*i,true),54138L*i,false,true);
   if(path.duration!=140)throw new AssertionError("duration");
   if(path.smooth())flights++;
  }
 }
 System.out.println("Venomquill 420 frames, 100000 sites babies="+babies+" valid flights="+flights);
 if(babies<29000||babies>31000||flights<150)throw new AssertionError("jungle");
 var seaModel=new Client.Shape("tidebreaker");
 if(seaModel.bones.length!=20||!seaModel.sea)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  seaModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1461*420*24)throw new AssertionError("sea mesh");
 for(int i=0;i<48;i++){Client.Shape.pool(new PoseStack().last(),v,i);Client.Shape.jet(new PoseStack().last(),v,end.subtract(origin),i,1);}
 var diet=new Hunger();diet.restore(49,0);
 for(String fish:Hunger.SEAFOOD)if(!diet.accepts(fish,false,true)||diet.accepts(fish,true,true)||diet.accepts(fish,false,false))throw new AssertionError("seafood");
 if(Sea.depth(3.55)!=4||Sea.depth(7.1)!=7||Sea.depth(.9)!=3)throw new AssertionError("basin");
 System.out.println("Tidebreaker 420 frames, whirlpool and water cone passed");
 var iceModel=new Client.Shape("rimefang");
 if(iceModel.bones.length!=20||!iceModel.ice)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  iceModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=1243*420*24)throw new AssertionError("ice mesh");
 for(int i=0;i<10;i++)Client.Shape.nova(new PoseStack().last(),v,i,1);
 for(int i=0;i<48;i++)Client.Shape.frost(new PoseStack().last(),v,end.subtract(origin),i,1);
 System.out.println("Rimefang 420 frames and frost cone passed");
 var windModel=new Client.Shape("galewing");
 if(windModel.bones.length!=20||!windModel.gale)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>110&&i<245?1:0;
  r.bank=.5f*(float)Math.sin(i*.05);r.breath=i>260&&i<285?1:0;r.dip=-.8f;
  windModel.draw(0,new PoseStack(),v,0,0,-1,r);
 }
 if(count[0]!=989*420*24)throw new AssertionError("wind mesh");
 for(int i=0;i<48;i++){
  Client.Shape.funnel(new PoseStack().last(),v,i);
  Client.Shape.gust(new PoseStack().last(),v,end.subtract(origin),i,1);
 }
 if(Stormveil.Dragon.Vulnerability.wind(8,true,true)!=12||Stormveil.Dragon.Vulnerability.wind(8,false,true)!=4||
    Stormveil.Dragon.Vulnerability.wind(8,false,false)!=8)throw new AssertionError("wind defense");
 System.out.println("Galewing 420 frames and both wind effects passed");
 var green=new Client.Shape("briarwood");var roots=new Client.Shape("vines");
 if(green.bones.length!=25||!green.green)throw new AssertionError();
 count[0]=0;
 for(int i=0;i<420;i++){
  var r=new Client.State();r.ageInTicks=i;r.air=Math.max(0,Math.min(1f,Math.min(i-32,420-i)/10f));r.glide=i>140&&i<210?1:0;r.walkAnimationPos=i;r.walkAnimationSpeed=.8f;
  r.eating=i<16?(float)Math.sin(Math.PI*i/16):0;r.breath=i>220&&i<245?1:0;r.dip=-.8f;
  green.draw(0,new PoseStack(),v,0,0,-1,r);
  if(i<80)roots.draw(0,new PoseStack(),v,0,0,-1,new Client.State());
 }
 if(count[0]!=(593*420+60*80)*24)throw new AssertionError("model");
 System.out.println("Briarwood + vine mesh: "+count[0]+" vertices; "+pulses+" pulses, "+pulses*Bramble.DAMAGE+" HP");

 }
}



