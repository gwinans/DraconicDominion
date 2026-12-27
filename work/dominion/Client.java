package draconic_dominion;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import draconic_dominion.Stormveil.Dragon;
import java.io.*;
import org.joml.Quaternionf;
import static java.lang.Math.*;

import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.model.geom.ModelPart;

@Mod(value="draconic_dominion",dist=Dist.CLIENT)
public class Client {
 public Client(IEventBus bus){
  bus.addListener(BloodGlow::register);var menus=DependentDeferredRegister.createMenuScreens("draconic_dominion");menus.registerScreen(Blood.MENU,AltarScreen::new);menus.register(bus);
  var renderers=DependentDeferredRegister.createEntityRenderers("draconic_dominion");
  renderers.registerRenderer(Stormveil.DRAGON,Renderer::new);
  renderers.registerRenderer(Stormveil.BRIAR,c->new Renderer(c,"briarwood"));
  renderers.registerRenderer(Stormveil.CINDER,c->new Renderer(c,"cindermaw"));
  renderers.registerRenderer(Stormveil.TIDE,c->new Renderer(c,"tidebreaker"));
  renderers.registerRenderer(Stormveil.ORB,OrbRenderer::new);
  renderers.registerRenderer(Stormveil.ACID_POOL,AcidRenderer::new);
  renderers.registerRenderer(Stormveil.WHIRL,c->new FunnelRenderer(c,true));
  renderers.registerRenderer(Stormveil.VENOM,c->new Renderer(c,"venomquill"));
  renderers.registerRenderer(Stormveil.RIME,c->new Renderer(c,"rimefang"));
  renderers.registerRenderer(Stormveil.GEM,c->new Renderer(c,"glimmerstone"));
  renderers.registerRenderer(Stormveil.WYRM,c->new Renderer(c,"nullwyrm"));
  renderers.registerRenderer(Stormveil.DOOM,c->new Renderer(c,"doomscale"));
  renderers.registerRenderer(Stormveil.GRAVE,c->new Renderer(c,"gravecrest"));
  renderers.registerRenderer(Stormveil.HAND,c->new Relic(c,true));
  renderers.registerRenderer(Stormveil.SHARD,c->new Relic(c,false));
  renderers.registerRenderer(Stormveil.DREAD,c->new Renderer(c,"dreadwing"));
  renderers.registerRenderer(Stormveil.BOG,c->new Renderer(c,"bogmaw"));
  renderers.registerRenderer(Stormveil.GALE,c->new Renderer(c,"galewing"));
  renderers.registerRenderer(Stormveil.VORTEX,FunnelRenderer::new);
  renderers.registerRenderer(Stormveil.STONE,c->new Renderer(c,"stonehorn"));
  renderers.registerRenderer(Stormveil.VINES,c->new VineRenderer(c,false));
  renderers.registerRenderer(Stormveil.SPIKES,c->new VineRenderer(c,true));
  renderers.register(bus);
 }
 static final class Relic extends EntityRenderer<Vortex,EntityRenderState>{
  final boolean hand;
  final Shape model;
  static final Identifier BONE=Identifier.fromNamespaceAndPath("draconic_dominion","textures/entity/gravecrest.png");
  Relic(EntityRendererProvider.Context c,boolean h){super(c);hand=h;model=new Shape(h?"grave_hand":"bone_shard");}
  public EntityRenderState createRenderState(){return new EntityRenderState();}
  public void submit(EntityRenderState state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
   float t=state.ageInTicks;stack.pushPose();
   if(hand){
    float g=max(.015f,min(1f,min(t/6,(37-t)/6)));
    stack.scale(1.2f,g*1.24f,1.2f);stack.rotate(new Quaternionf().rotationX(-.18f*g));
   }else stack.rotate(new Quaternionf().rotationZ(t*.67f).rotateX(t*.44f));
   int light=state.lightCoords;
   collector.submitCustomGeometry(stack,RenderTypes.entityCutout(BONE),(pose,v)->{
    PoseStack local=new PoseStack();local.last().set(pose);
    model.draw(0,local,v,light,655360,-1,new State());
   });
   stack.popPose();
  }
 }
 static class OrbRenderer extends EntityRenderer<Vortex,EntityRenderState>{
  OrbRenderer(EntityRendererProvider.Context c){super(c);}
  @Override public EntityRenderState createRenderState(){return new EntityRenderState();}
  @Override public void submit(EntityRenderState state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
   collector.submitCustomGeometry(stack,RenderTypes.entityCutout(Renderer.FLASH),(pose,v)->Shape.orb(pose,v,state.ageInTicks));
  }
 }
 static class AcidRenderer extends EntityRenderer<Vortex,EntityRenderState>{
  AcidRenderer(EntityRendererProvider.Context c){super(c);}
  @Override public EntityRenderState createRenderState(){return new EntityRenderState();}
  @Override public void submit(EntityRenderState state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
   collector.submitCustomGeometry(stack,RenderTypes.entityCutout(Renderer.FLASH),(pose,v)->Shape.puddle(pose,v,state.ageInTicks));
  }
 }
 static class FunnelRenderer extends EntityRenderer<Vortex,EntityRenderState>{
  final boolean water;
  FunnelRenderer(EntityRendererProvider.Context c){this(c,false);}
  FunnelRenderer(EntityRendererProvider.Context c,boolean water){super(c);this.water=water;}
  @Override public EntityRenderState createRenderState(){return new EntityRenderState();}
  @Override public void submit(EntityRenderState state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
   collector.submitCustomGeometry(stack,RenderTypes.entityCutout(Renderer.FLASH),
    (pose,v)->{if(water)Shape.pool(pose,v,state.ageInTicks);else Shape.funnel(pose,v,state.ageInTicks);});
  }
 }
 static class VineRenderer extends EntityRenderer<Bramble,EntityRenderState>{
  final Shape vines;
  final boolean rock;
  static final Identifier STONE=Identifier.fromNamespaceAndPath("draconic_dominion","textures/entity/stonehorn.png");
  VineRenderer(EntityRendererProvider.Context c,boolean rock){
   super(c);this.rock=rock;vines=new Shape(rock?"spikes":"vines");
  }
  @Override public EntityRenderState createRenderState(){return new EntityRenderState();}
  @Override public void submit(EntityRenderState state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
   float t=state.ageInTicks;
   float growth=max(.01f,min(1f,min(t/6f,(Bramble.LIFE-t)/8f)));
   stack.pushPose();
   stack.scale(1,rock?Geology.growth(t):growth*(1+.045f*(float)sin(t*PI/10)),1);
   stack.rotate(new Quaternionf().rotationY(rock?0:t*.009f));
   int light=state.lightCoords;
   collector.submitCustomGeometry(stack,RenderTypes.entityCutout(rock?STONE:Renderer.LEAF),(pose,v)->{
    PoseStack local=new PoseStack();local.last().set(pose);
    vines.draw(0,local,v,light,655360,-1,new State());
   });
   stack.popPose();
  }
 }
 static class State extends LivingEntityRenderState {Variant variant=Variant.NORMAL;Vec3 arc=Vec3.ZERO;boolean display;float hover;float death=100,wet,sink,nova,dip,breath,eating,bite,air,bank,glide;}
 static class Empty extends EntityModel<State>{
  Empty(){super(new ModelPart(java.util.List.of(),java.util.Map.of()));}
 }
 static class Renderer extends MobRenderer<Dragon,State,Empty>{
  static final Identifier FLASH=Identifier.fromNamespaceAndPath("draconic_dominion","textures/entity/arc.png");
  static final Identifier LEAF=Identifier.fromNamespaceAndPath("draconic_dominion","textures/entity/briarwood.png");
  final Shape shape;
  final Identifier[] looks=new Identifier[Variant.ALL.length];
  final Identifier skin;
  Renderer(EntityRendererProvider.Context c){this(c,"stormveil");}
  Renderer(EntityRendererProvider.Context c,String species){
   super(c,new Empty(),1.1F);skin=Identifier.fromNamespaceAndPath("draconic_dominion","textures/entity/"+species+".png");shape=new Shape(species);
   for(Variant v:Variant.ALL)looks[v.ordinal()]=v==Variant.NORMAL||v==Variant.HORNS?skin:
     Identifier.fromNamespaceAndPath("draconic_dominion","textures/entity/"+species+"_"+v.name().toLowerCase(java.util.Locale.ROOT)+".png");
  }
  public Identifier getTextureLocation(State d){return looks[d.variant.ordinal()];}
  public State createRenderState(){return new State();}
  @Override public void extractRenderState(Dragon d,State r,float pt){
   super.extractRenderState(d,r,pt);r.variant=d.variation();r.hover=d.wyrm()&&d.isAlive()&&!d.isPassenger()&&d.onGround()?1:0;r.death=d.rollAge(pt);r.wet=d.isInWater()?1:0;r.sink=d.bog()&&d.lyingLow()?Math.min(0,(float)((Mire.surface(d.level(),d.blockPosition())-d.getY())/d.getScale()-1.68)):0;
   r.nova=d.novaAge(pt);r.arc=d.arc();r.breath=d.breath(pt);r.dip=d.diveAngle();r.bite=d.getSwingAnimation(pt);r.eating=d.eating(pt);r.display=d.displaying();r.air=d.wingBlend(pt);r.bank=d.bank(pt);r.glide=d.glide(pt);
  }
  @Override public void submit(State r,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
   super.submit(r,stack,collector,camera);
   if(r.isInvisible)return;
   if(shape.wyrm&&r.nova>=0&&r.nova<16)collector.submitCustomGeometry(stack,RenderTypes.entityCutout(FLASH),
     (pose,v)->Shape.gravity(pose,v,r.nova,r.scale));
   if(shape.dread&&r.nova>=0&&r.nova<16)collector.submitCustomGeometry(stack,RenderTypes.entityCutout(FLASH),
     (pose,v)->Shape.scream(pose,v,r.nova,r.scale));
   if(shape.ice&&r.nova>=0&&r.nova<10)collector.submitCustomGeometry(stack,RenderTypes.entityCutout(FLASH),
     (pose,v)->Shape.nova(pose,v,r.nova,r.scale));
   if(r.arc.length()>Bolt.MOUTH*r.scale+.15)collector.submitCustomGeometry(stack,RenderTypes.entityCutout(FLASH),
     (pose,v)->{
       if(shape.wyrm)Shape.voidBreath(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.doom)Shape.soul(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.dread)Shape.nightmare(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.bog)Shape.acid(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.venom)Shape.spray(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.sea)Shape.jet(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.ice)Shape.frost(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.gale)Shape.gust(pose,v,r.arc,r.ageInTicks,r.scale);
       else if(shape.fire)Shape.drawFire(pose,v,r.arc,r.ageInTicks,r.scale);
       else Shape.drawBolt(pose,v,r.arc,r.ageInTicks,r.scale);
     });
   stack.pushPose();
   stack.scale(r.scale,r.scale,r.scale);
   setupRotations(r,stack,r.bodyRot,r.scale);
   int overlay=getOverlayCoords(r,0);
   collector.submitCustomGeometry(stack,RenderTypes.entityCutout(getTextureLocation(r)),(pose,v)->{
    PoseStack local=new PoseStack();local.last().set(pose);
    shape.draw(0,local,v,r.lightCoords,overlay,-1,r);
   });
   stack.popPose();
  }
 }
 static class Shape {
  static void orb(PoseStack.Pose p,VertexConsumer v,float t){
   for(int k=0;k<3;k++)for(int i=0;i<18;i++){
    double a=i*PI/9+t*.21,r=.21+k*.08;
    Vec3 dir=new Vec3(cos(a),sin(a),0),across=new Vec3(-sin(a),cos(a),0);
    if(k==1){dir=new Vec3(0,cos(a),sin(a));across=new Vec3(0,-sin(a),cos(a));}
    if(k==2){dir=new Vec3(sin(a),0,cos(a));across=new Vec3(cos(a),0,-sin(a));}
    strand(p,v,dir.scale(k*.09),dir.scale(r),across,dir.cross(across),.085,k==0?0xffedffff:k==1?0xff49fffa:0xff138adb);
   }
  }
  static void puddle(PoseStack.Pose p,VertexConsumer v,float t){
   for(int j=0;j<4;j++)for(int i=0;i<32;i++){
    int color=j==3?0xffd8f359:sin(t*.17+i*4+j*7)>.7?0xffaac62a:0xff769922;
    for(int k=0;k<4;k++){
     double a=PI*(i+(k<2?1:0))/16;
     int ring=j+(k==1||k==2?1:0);
     double r=ring==4?1.72:ring*.51;
     v.addVertex(p,(float)(cos(a)*r),.01f,(float)(sin(a)*r)).setColor(color).setUv(.5f,.5f).setOverlay(655360).setLight(15728880).setNormal(p,0,1,0);
    }
   }
  }
  static void funnel(PoseStack.Pose pose,VertexConsumer out,float time){
   double size=max(.08,min(1,min(time/5,(Vortex.LIFE-time)/6)));
   for(int band=0;band<13;band++){
    Vec3 prev=null;
    for(int i=0;i<=30;i++){
     double u=i/30.,h=(band+u*1.25)/14.25;
     double angle=band*2.4-time*.34+u*5.2;
     double radius=(.46+2.43*h*h)*size*(.96+.08*sin(3*angle+time*.18));
     Vec3 next=new Vec3(radius*cos(angle)+.33*h*sin(h*5+time*.22),h*5.6-1,
       radius*sin(angle)+.28*h*cos(h*5+time*.22));
     if(prev!=null)strand(pose,out,prev,next,Vec3.Y_AXIS,new Vec3(cos(angle),0,sin(angle)),
       size*(.025+(.12+.08*h)*sin(PI*u)),band%4==0?0xff57cccb:band%2==0?0xffcffcf8:0xfffaffff);
     prev=next;
    }
   }
  }
  static void gravity(PoseStack.Pose p,VertexConsumer v,float age,float scale){
   for(int j=0;j<3;j++){
    double f=(age-2*j)/12.;
    if(f<=0||f>=1)continue;
    double r=12*(1-f);
    Vec3 last=null;
    for(int i=0;i<=64;i++){
     double a=i*PI/32;
     Vec3 point=new Vec3(r*cos(a),scale*(.5+1.1*f)+.15*sin(a*8+age*.6),r*sin(a));
     if(last!=null)strand(p,v,last,point,new Vec3(cos(a),0,sin(a)),Vec3.Y_AXIS,.09*(1-f),j==1?0xffb992ef:0xffd342ff);
     last=point;
    }
   }
  }
  static void scream(PoseStack.Pose p,VertexConsumer v,float age,float scale){
   for(int j=0;j<3;j++){
    double f=(age-2*j)/12.;
    if(f<=0||f>=1)continue;
    double r=8*f;
    Vec3 last=null;
    for(int i=0;i<=64;i++){
     double a=i*PI/32;
     Vec3 point=new Vec3(r*cos(a),scale*(2.95-1.7*f)+.15*sin(a*8+age*.6),r*sin(a));
     if(last!=null)strand(p,v,last,point,new Vec3(cos(a),0,sin(a)),Vec3.Y_AXIS,.09*(1-f),j==1?0xffb992ef:0xff58ffdf);
     last=point;
    }
   }
  }
  static void nova(PoseStack.Pose pose,VertexConsumer out,float age,float scale){
   double f=age/10.,radius=1+5*(1-(1-f)*(1-f));
   Vec3 center=new Vec3(0,1.5*scale,0);
   for(int i=0;i<52;i++){
    double a=i*2*PI/52;
    Vec3 ray=new Vec3(cos(a),.2*sin(a*9),sin(a)).normalize();
    Vec3 right=new Vec3(-sin(a),0,cos(a)),up=right.cross(ray);
    Vec3 tip=center.add(ray.scale(radius));
    double len=(1-f*f)*(.8+.22*(i%4));
    for(int j=0;j<4;j++){
     Vec3 start=tip.subtract(ray.scale(len*(j+1)/4));
     strand(pose,out,start,tip.subtract(ray.scale(len*j/4)),right,up,len*(j+1)*.026,
       j==0?0xfffaffff:j==1?0xffb1f5ff:j==2?0xff68cbff:0xff437add);
    }
   }
  }
  static void jet(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-Bolt.MOUTH*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,Bolt.THROAT*scale,0).add(dir.scale(Bolt.MOUTH*scale));
   for(int i=0;i<62;i++){
    double phase=i*2.39996+time*.21,slope=Bolt.FIRE_SLOPE*sqrt((i%13)/12.);
    Vec3 prev=origin;
    for(int j=1;j<=13;j++){
     double d=reach*j/13.,a=phase-j*.18;
     Vec3 point=origin.add(dir.scale(d)).add(side.scale(d*slope*cos(a))).add(up.scale(d*slope*sin(a)));
     strand(pose,out,prev,point,side,up,.04+.005*d,(i+j-(int)(time*2))%9==0?0xffe0ffff:i%2==0?0xff239bdd:0xff35eddf);
     prev=point;
    }
   }
  }
  static void pool(PoseStack.Pose pose,VertexConsumer out,float time){
   for(int i=0;i<8;i++){
    Vec3 last=null;
    for(int j=0;j<=55;j++){
     double r=.12+j*.106,a=i*PI/4-time*.31+j*.105;
     Vec3 radial=new Vec3(cos(a),0,sin(a));
     Vec3 p=radial.scale(r).add(0,.045+r*r*.019+.1*sin(time*.38+j*.5+i),0);
     if(last!=null)strand(pose,out,last,p,Vec3.Y_AXIS,radial,.06+.014*r,
       (j+i+(int)time)%8==0?0xffdcffff:i%2==0?0xff30ddda:0xff137bc5);
     last=p;
    }
   }
  }
  static void acid(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-3.75*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,1.32*scale,0).add(dir.scale(3.75*scale));
   for(int i=0;i<240;i++){
    double a=i*2.39996,f=(i*.618034+time*.08)%1;
    double slope=Bolt.FIRE_SLOPE*sqrt((i%17)/16.);
    Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
    Vec3 ray=dir.add(normal.scale(slope));
    Vec3 tip=origin.add(ray.scale(f*reach));
    double len=min(f*reach,.28+.18*(i%5));
    strand(pose,out,tip.subtract(ray.scale(len)),tip,side,up,.04+.081*f,i%3==0?0xff72b621:i%3==1?0xffbef332:0xffe7ff78);
   }
  }
  static void soul(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-3.3*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,2.65*scale,0).add(dir.scale(3.3*scale));
   for(int i=0;i<240;i++){
    double a=i*2.39996+time*.13,f=(i*.618034+time*.08)%1;
    double slope=Bolt.FIRE_SLOPE*sqrt((i%17)/16.);
    Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
    Vec3 ray=dir.add(normal.scale(slope));
    Vec3 tip=origin.add(ray.scale(f*reach));
    double len=min(f*reach,.28+.18*(i%5));
    strand(pose,out,tip.subtract(ray.scale(len)),tip,side,up,.073+.13*f,i%3==0?0xff0871bd:i%3==1?0xff23f6fd:0xffdcfffa);
   }
  }
  static void voidBreath(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-3.05*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,3.55*scale,0).add(dir.scale(3.05*scale));
   for(int i=0;i<240;i++){
    double f=(i*.618034+time*.08)%1,a=i*2.39996+time*.21+f*4;
    double slope=Bolt.FIRE_SLOPE*sqrt((i%17)/16.);
    Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
    Vec3 ray=dir.add(normal.scale(slope));
    Vec3 tip=origin.add(ray.scale(f*reach));
    double len=min(f*reach,.28+.18*(i%5));
    strand(pose,out,tip.subtract(ray.scale(len)),tip,side,up,.056+.095*f,i%3==0?0xff311951:i%3==1?0xffb33bfa:0xffffbbff);
   }
  }
  static void nightmare(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-Bolt.MOUTH*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,Bolt.THROAT*scale,0).add(dir.scale(Bolt.MOUTH*scale));
   for(int i=0;i<240;i++){
    double a=i*2.39996+time*.13,f=(i*.618034+time*.08)%1;
    double slope=Bolt.FIRE_SLOPE*sqrt((i%17)/16.);
    Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
    Vec3 ray=dir.add(normal.scale(slope));
    Vec3 tip=origin.add(ray.scale(f*reach));
    double len=min(f*reach,.28+.18*(i%5));
    strand(pose,out,tip.subtract(ray.scale(len)),tip,side,up,.056+.095*f,i%3==0?0xff372059:i%3==1?0xff9059c3:0xff55ffe0);
   }
  }
  static void spray(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-Bolt.MOUTH*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,Bolt.THROAT*scale,0).add(dir.scale(Bolt.MOUTH*scale));
   for(int i=0;i<240;i++){
    double a=i*2.39996,f=(i*.618034+time*.08)%1;
    double slope=Bolt.FIRE_SLOPE*sqrt((i%17)/16.);
    Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
    Vec3 ray=dir.add(normal.scale(slope));
    Vec3 tip=origin.add(ray.scale(f*reach));
    double len=min(f*reach,.28+.18*(i%5));
    strand(pose,out,tip.subtract(ray.scale(len)),tip,side,up,.04+.081*f,i%3==0?0xff72b621:i%3==1?0xffbef332:0xffdc74ea);
   }
  }
  static void frost(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-Bolt.MOUTH*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,Bolt.THROAT*scale,0).add(dir.scale(Bolt.MOUTH*scale));
   for(int i=0;i<240;i++){
    double a=i*2.39996,f=(i*.618034+time*.105)%1;
    double slope=Bolt.FIRE_SLOPE*sqrt((i%17)/16.);
    Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
    Vec3 ray=dir.add(normal.scale(slope));
    Vec3 tip=origin.add(ray.scale(f*reach));
    double len=min(f*reach,.28+.18*(i%5));
    strand(pose,out,tip.subtract(ray.scale(len)),tip,side,up,.023+.052*f,i%3==0?0xff79bcff:i%3==1?0xffb4f6ff:0xfff4ffff);
   }
  }
  static void gust(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-Bolt.MOUTH*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),side=dir.cross(abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=side.cross(dir);
   Vec3 origin=new Vec3(0,Bolt.THROAT*scale,0).add(dir.scale(Bolt.MOUTH*scale));
   for(int band=0;band<11;band++){
    double f=(band+time*.91)%11/11;
    double d=reach*f,radius=.09+d*Bolt.FIRE_SLOPE;
    Vec3 prev=null;
    for(int i=0;i<=32;i++){
     double a=band*2.4+time*.3+i*.172;
     Vec3 normal=side.scale(cos(a)).add(up.scale(sin(a)));
     Vec3 point=origin.add(dir.scale(d)).add(normal.scale(radius));
     if(prev!=null)strand(pose,out,prev,point,dir,normal,.025+.105*sin(PI*i/32),band%3==0?0xff7aeee1:0xffe3ffff);
     prev=point;
    }
   }
  }
  // Crossed luminous ribbons in entity-relative world coordinates.
  static void drawFire(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time){drawFire(pose,out,span,time,1f);}
  static void drawFire(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double reach=span.length()-Bolt.MOUTH*scale;
   if(reach<.15)return;
   Vec3 dir=span.normalize(),right=dir.cross(Math.abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=right.cross(dir);
   Vec3 mouth=new Vec3(0,Bolt.THROAT*scale,0).add(dir.scale(Bolt.MOUTH*scale));
   // Offset overlapping tongues of flame along the same cone used by the server.
   for(int i=0;i<60;i++){
    double theta=i*2.399963,ring=Math.sqrt(i/60.0);
    double phase=time*.85+theta;
    double limit=reach*(i==0?1:.94+.06*Math.sin(phase*.54));
    int steps=Math.max(3,(int)Math.ceil(limit*1.4));
    Vec3 prev=mouth;
    for(int j=1;j<=steps;j++){
     double f=(double)j/steps,d=limit*f;
     double ripple=Math.sin(d*1.6-phase);
     double a=theta+.13*Math.sin(d*.89-phase*.63);
     double radius=d*Bolt.FIRE_SLOPE*ring*(.92+.045*ripple);
     Vec3 next=mouth.add(dir.scale(d)).add(right.scale(radius*Math.cos(a))).add(up.scale(radius*Math.sin(a)));
     double w=(.15+d*.048)*(.94+.22*ripple)*Math.min(1,(1.11-f)*4);
     double heat=ring*.56+f*.41-.16*ripple;
     int color=heat<.31?0xfffff4ad:heat<.48?0xffffd33c:heat<.68?0xffff8914:heat<.87?0xffff4709:0xffd92a0a;
     strand(pose,out,prev,next,right,up,w,color);
     // Bright moving flecks break up the edges of the plume.
     if(ring>.7&&ripple>.77){
      Vec3 ember=next.add(up.scale(.43*w));
      strand(pose,out,ember,ember.add(dir.scale(.42*w)),right,up,w*.17,0xffffde58);
     }
     prev=next;
    }
   }
  }
  static void drawBolt(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time){drawBolt(pose,out,span,time,1f);}
  static void drawBolt(PoseStack.Pose pose,VertexConsumer out,Vec3 span,float time,float scale){
   double length=span.length();
   if(length<Bolt.MOUTH*scale+.15)return;
   Vec3 dir=span.normalize(),right=dir.cross(Math.abs(dir.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize(),up=right.cross(dir);
   Vec3 throat=new Vec3(0,Bolt.THROAT*scale,0),start=throat.add(dir.scale(Bolt.MOUTH*scale));
   java.util.Random jitter=new java.util.Random((long)(time*1.45f));
   double reach=length-Bolt.MOUTH*scale;
   int steps=Math.max(5,(int)Math.ceil(reach*1.85));
   // Two staggered rings of streamers around the direct strike.
   for(int ray=0;ray<16;ray++){
    boolean core=ray==0,outer=ray>5;
    double theta=ray*2.39996+time*.035;
    double extent=core?1:.84+.16*jitter.nextDouble();
    double slope=core?0:(outer?Bolt.SLOPE:.115)*(.9+.1*jitter.nextDouble());
    Vec3 prev=start;
    for(int i=1;i<=steps;i++){
     double t=extent*i/steps,d=reach*t;
     double angle=theta+.19*Math.sin(6*t+ray)+.19*(jitter.nextDouble()-.5);
     double radius=d*slope*(.90+.17*jitter.nextDouble());
     double noise=Math.min(.16,d*.12)*(core?Math.sin(Math.PI*t):1);
     Vec3 next=start.add(dir.scale(d))
       .add(right.scale(radius*Math.cos(angle)+noise*(2*jitter.nextDouble()-1)))
       .add(up.scale(radius*Math.sin(angle)+noise*(2*jitter.nextDouble()-1)));
     double width=core?.061:(outer?.029:.041)*(1-.53*t);
     int hue=core?0xffdfffff:outer?(ray%3==0?0xffa889ff:0xff538bff):0xff4fefff;
     strand(pose,out,prev,next,right,up,width,hue);
     if(!core&&i>steps/3&&i<steps-2&&jitter.nextDouble()<.115){
      Vec3 fork=next;
      double branch=angle+(jitter.nextBoolean()?1.25:-1.25);
      double size=Math.min(.22,d*.072);
      for(int j=0;j<3;j++){
       Vec3 tip=fork.add(dir.scale(size)).add(right.scale(size*Math.cos(branch))).add(up.scale(size*Math.sin(branch)));
       strand(pose,out,fork,tip,right,up,width*(.72-.2*j),outer?0xffac8aff:0xff85edff);
       fork=tip;branch+=1.7*(jitter.nextDouble()-.5);
      }
     }
     prev=next;
    }
   }
  }
  static void strand(PoseStack.Pose p,VertexConsumer v,Vec3 a,Vec3 b,Vec3 right,Vec3 up,double width,int color){
   for(Vec3 axis:new Vec3[]{right,up}){
    Vec3 off=axis.scale(width);
    for(Vec3 point:new Vec3[]{a.subtract(off),b.subtract(off),b.add(off),a.add(off)})
     v.addVertex(p,(float)point.x,(float)point.y,(float)point.z).setColor(color).setUv(.5f,.5f).setOverlay(655360).setLight(15728880).setNormal(p,0,1,0);
   }
  }
  record Bone(String name,int parent,float x,float y,float z,float[] data){}
  // Cube indexes in the positive-X half of each baked head. Match the other side by geometry.
  // Each row specifies a horn range and an eye range, including secondary eyes where present.
  static int[] features(String species){
   return switch(species){
    case "stormveil"->new int[]{30,32,22,22};
    case "glimmerstone"->new int[]{87,94,80,81};
    case "nullwyrm"->new int[]{93,96,70,71};
    case "doomscale"->new int[]{125,129,91,92};
    case "gravecrest"->new int[]{64,70,52,53};
    case "dreadwing"->new int[]{101,107,73,76};
    case "bogmaw"->new int[]{117,121,110,110};
    case "venomquill"->new int[]{52,54,46,46};
    case "tidebreaker"->new int[]{140,151,120,120};
    case "rimefang"->new int[]{78,81,72,74};
    case "galewing"->new int[]{87,92,58,58};
    case "stonehorn"->new int[]{66,70,51,51};
    case "cindermaw"->new int[]{65,72,47,47};
    case "briarwood"->new int[]{63,79,58,58};
    default->null;
   };
  }
  static final int CUBE=24*9;
  float[] bigHorns,oddEyes,leftPattern,rightPattern;
  void prepare(String species,Bone b){
   int[] f=features(species);
   if(f==null)return;
   float[] a=b.data;
   if(b.name.startsWith("wing")){
    float[] pattern=a.clone();
    float minX=100,maxX=0,minY=100,maxY=-100;
    for(int j=0;j<a.length;j+=9){
     minX=min(minX,abs(a[j]));maxX=max(maxX,abs(a[j]));minY=min(minY,a[j+1]);maxY=max(maxY,a[j+1]);
    }
    for(int j=0;j<a.length;j+=9){
     pattern[j+3]=1.01f+.98f*(abs(a[j])-minX)/max(.01f,maxX-minX);
     pattern[j+4]=.01f+.98f*(maxY-a[j+1])/max(.01f,maxY-minY);
    }
    if(b.name.endsWith("left"))leftPattern=pattern;else rightPattern=pattern;
   }
   if(!b.name.equals("head"))return;
   bigHorns=a.clone();oddEyes=a.clone();
   int count=a.length/CUBE;
   float[][] c=new float[count][3];
   for(int i=0;i<count;i++)for(int j=i*CUBE;j<(i+1)*CUBE;j+=9)
    for(int k=0;k<3;k++)c[i][k]+=a[j+k]/24;
   for(int i=f[0];i<=f[1];i++){
    for(int side:new int[]{1,-1}){
     int mirror=side>0?i:opposite(c,i);
     for(int j=mirror*CUBE;j<(mirror+1)*CUBE;j+=9)for(int k=0;k<3;k++){
      float root=c[f[0]][k]*(k==0?side:1);
      bigHorns[j+k]=root+1.48f*(a[j+k]-root);
     }
    }
   }
   for(int i=f[2];i<=f[3];i++)for(int side:new int[]{1,-1}){
    int mirror=side>0?i:opposite(c,i);
    for(int j=mirror*CUBE;j<(mirror+1)*CUBE;j+=9){
     oddEyes[j+3]=1+(side>0?.5f:0)+.5f*a[j+3];oddEyes[j+5]=1;
    }
   }
  }
  static int opposite(float[][] c,int i){
   double best=Double.MAX_VALUE;int result=i;
   for(int j=0;j<c.length;j++){
    double score=abs(c[i][0]+c[j][0])+abs(c[i][1]-c[j][1])+abs(c[i][2]-c[j][2]);
    if(score<best){best=score;result=j;}
   }
   return result;
  }
  Bone[] bones;

  final boolean grave,green,fire,stone,gale,ice,sea,venom,bog,dread,doom,wyrm,gem;
  Shape(){this("stormveil");}
  Shape(String resource){
   grave=resource.equals("gravecrest");gem=resource.equals("glimmerstone");wyrm=resource.equals("nullwyrm");doom=resource.equals("doomscale");dread=resource.equals("dreadwing");bog=resource.equals("bogmaw");venom=resource.equals("venomquill");sea=resource.equals("tidebreaker");ice=resource.equals("rimefang");gale=resource.equals("galewing");stone=resource.equals("stonehorn");green=resource.equals("briarwood");fire=resource.equals("cindermaw");
   try(DataInputStream in=new DataInputStream(new BufferedInputStream(Client.class.getResourceAsStream("/"+resource+".bin")))){
    bones=new Bone[in.readInt()];
    for(int i=0;i<bones.length;i++){
     String name=in.readUTF();int parent=in.readInt();
     float x=in.readFloat(),y=in.readFloat(),z=in.readFloat();
     float[] data=new float[in.readInt()];
     for(int j=0;j<data.length;j++)data[j]=in.readFloat();
     bones[i]=new Bone(name,parent,x,y,z,data);prepare(resource,bones[i]);
    }
   }catch(IOException err){throw new IllegalStateException(err);}
  }
  static Quaternionf wingRotation(int side,float air,float time,float idleYaw,float idleRoll,float glide){
   return wings(side,air,time,idleYaw,idleRoll,glide,false);
  }
  static Quaternionf wings(int side,float air,float time,float idleYaw,float idleRoll,float glide,boolean forest){
   float spread=air*air*(3f-2f*air);
   float phase=time*.32f;
   // Rotate the upright membrane around its swept span, then flap on the body axis.
   float stroke=.34f*(float)sin(phase)+.035f;
   float pitch=-1.39f+.085f*(float)cos(phase);
   float sweep=.34f+.045f*(float)cos(phase);
   // Hold the wings wide with slightly raised tips while banking.
   stroke+=(.095f-stroke)*glide;
   pitch+=(-1.49f-pitch)*glide;
   sweep+=(.26f-sweep)*glide;
   return new Quaternionf()
     .rotateX(.15f*air)
     .rotateY(idleYaw*(1-spread)-side*sweep*spread)
     .rotateZ(idleRoll*(1-spread)+side*stroke*spread)
     .rotateX(pitch*spread)
     .rotateY(side*(float)atan(forest?.64:.36)*spread);
  }
  // Rest vectors from one tail pivot to the next, including the terminal spike.
  static final int[][] CINDER={{0,-4,11},{3,-5,11},{8,-4,9},{12,-3,4},{13,-1,-2},{10,0,-7},{6,1,-10},{1,1,-11},{-3,2,-10},{-3,12,-16}};
  static final int[][] GEM={{0,-4,13},{4,-5,12},{10,-4,10},{14,-1,3},{15,0,-3},{11,1,-9},{7,1,-13},{1,2,-15},{-3,2,-15},{-8,4,-12}};
  static final int[][] WYRM={{0,-4,17},{4,-7,17},{13,-5,14},{19,-3,6},{20,0,-5},{18,2,-14},{11,2,-21},{5,1,-24},{-1,2,-24},{-7,2,-22}};
  static final int[][] DOOM={{0,-5,16},{6,-6,14},{13,-3,10},{17,-1,4},{17,0,-4},{14,1,-10},{8,2,-15},{2,1,-17},{-4,1,-16},{-9,1,-13}};
  static final int[][] GRAVE={{0,-2,10},{4,-4,10},{8,-5,8},{12,-4,4},{13,-2,-1},{11,-1,-6},{7,0,-10},{2,2,-11},{-2,4,-9},{-5,4,-7}};
  static final int[][] DREAD={{0,-3,14},{5,-6,14},{11,-5,10},{15,-2,3},{15,0,-3},{12,1,-9},{6,3,-13},{1,3,-13},{-4,4,-11},{-7,5,-8}};
  static final int[][] BOG={{0,-3,15},{5,-4,14},{12,-2,10},{16,-1,3},{16,0,-3},{12,0,-10},{7,1,-14},{0,1,-16},{-7,2,-14},{-10,4,-11}};
  static final int[][] SEA={{0,-2,14},{6,-5,14},{14,-3,9},{15,-2,0},{16,-1,-4},{15,1,-9},{11,1,-14},{2,2,-16},{-5,2,-15},{-18,0,-15}};
  static Quaternionf swimFrame(int k,float time,int[][] parts){
   int[] d=parts[k];
   float yaw=(float)(sin(time*.19-k*.55)*(.055+k*.037)-atan2(d[0],d[2]));
   return new Quaternionf().rotationY(yaw);
  }
  static Quaternionf seaTail(int k,float air,float time,int[][] parts){
   var q=swimFrame(k,time,parts);
   if(k>0)q=swimFrame(k-1,time,parts).conjugate().mul(q);
   return q.slerp(tail(k,1,time,0,parts),air);
  }
  static final int[][] JUNGLE={{0,-4,13},{6,-5,11},{12,-3,5},{13,-1,-3},{10,1,-10},{4,4,-13},{-1,6,-12},{-5,7,-6},{-7,3,1},{-8,-10,-7}};
  static final int[][] ICE={{0,-4,12},{4,-6,12},{10,-4,9},{13,-2,3},{13,-1,-4},{10,0,-8},{5,1,-12},{-1,2,-12},{-4,3,-10},{-7,12,-20}};
  static final int[][] WIND={{0,-4,13},{4,-6,13},{11,-4,9},{14,-2,3},{13,0,-4},{10,1,-9},{4,2,-12},{-1,2,-12},{-5,2,-10},{-15,6,-20}};
  static final int[][] ROCK={{0,-4,11},{4,-5,12},{9,-4,9},{12,-1,4},{13,-1,-2},{11,0,-7},{6,0,-11},{1,1,-11},{-3,2,-11},{-5,2,-12}};
  Quaternionf wing(int side,float air,float time,float yaw,float roll,float glide){
   Quaternionf q=wings(side,air,venom?time*1.65f:ice?time*.78f:stone?time*.65f:time,yaw,roll,glide,green);
   if(gem){
    var rest=new Quaternionf().rotationZ((float)toRadians(side*18)).rotateY((float)toRadians(-side*42))
       .rotateX((float)toRadians(52+2.5*sin(time*.085))).rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    var flight=wings(side,1,time*1.12f,0,0,glide,false).rotateY(side*(float)(atan(.40)-atan(.36)))
       .rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    return rest.slerp(flight,air*air*(3-2*air));
   }
   if(wyrm){
    var rest=new Quaternionf().rotationZ((float)toRadians(side*25)).rotateY((float)toRadians(-side*42))
       .rotateX((float)toRadians(52)).rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    var flight=wings(side,1,time*.76f,0,0,glide,false).rotateY(side*(float)(atan(.42)-atan(.36)))
       .rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    return rest.slerp(flight,air*air*(3-2*air));
   }
   if(doom){
    var rest=new Quaternionf().rotationZ((float)toRadians(side*16)).rotateY((float)toRadians(-side*42))
       .rotateX((float)toRadians(52)).rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    var flight=wings(side,1,time*.63f,0,0,glide,false).rotateY(side*(float)(atan(.38)-atan(.36)))
       .rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    return rest.slerp(flight,air*air*(3-2*air));
   }
   if(grave||dread){
    var rest=new Quaternionf().rotationZ((float)toRadians(side*16)).rotateY((float)toRadians(-side*42))
       .rotateX((float)toRadians(52)).rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    var flight=wings(side,1,time*(grave?.64f:.79f),0,0,glide,false).rotateY(side*(float)(atan(.41)-atan(.36)))
       .rotateZ((float)toRadians(-side*4)).rotateY((float)toRadians(side*13));
    return rest.slerp(flight,air*air*(3-2*air));
   }
   if(bog){
    var swim=new Quaternionf().rotationY((float)toRadians(-32*side)).rotateX((float)toRadians(78))
     .rotateZ((float)toRadians(-4*side)).rotateY((float)toRadians(13*side));
    var flight=wings(side,1,time,0,0,glide,false).rotateY(side*(float)(atan(.47)-atan(.36)))
     .rotateZ((float)toRadians(-4*side)).rotateY((float)toRadians(13*side));
    return swim.slerp(flight,air*air*(3-2*air));
   }
   if(sea){
    var swim=new Quaternionf().rotationY((float)toRadians(-42*side)).rotateX((float)toRadians(67+4*sin(time*.12)))
     .rotateZ((float)toRadians(-6*side)).rotateY((float)toRadians(9*side));
    var flight=wings(side,1,time,0,0,glide,false).rotateY(side*(float)(atan(.45)-atan(.36)))
     .rotateZ((float)toRadians(-6*side)).rotateY((float)toRadians(9*side));
    return swim.slerp(flight,air*air*(3-2*air));
   }
   if(venom){
    float f=air*air*(3-2*air);
    return q.rotateY(side*(float)(atan(.32)-atan(.36))*f)
     .rotateZ(-side*(float)toRadians(8)*f).rotateY(side*(float)toRadians(11)*f);
   }
   if(gale){
    float f=air*air*(3-2*air);
    return q.rotateY(side*(float)(atan(.39)-atan(.36))*f)
     .rotateZ(-side*(float)toRadians(3)*f).rotateY(side*(float)toRadians(14)*f);
   }
   if(!fire&&!stone&&!ice)return q;
   // Undo the model's raised, swept resting pose as the wing opens.
   float f=air*air*(3-2*air);
   return q.rotateY(side*(float)(atan(ice?.38:stone?.46:.44)-atan(.36))*f)
    .rotateZ(-side*(float)toRadians(ice?9:stone?17:15)*f).rotateY(side*(float)toRadians(ice?13:stone?12:17)*f);
  }
  static final int[][] SEG={{0,-4,12},{5,-6,12},{11,-4,8},{13,-2,0},{12,-1,-6},
    {7,0,-11},{1,1,-12},{-4,2,-10},{-6,3,-6},{-6,3,-5}};
  static final int[][] FOREST={{0,-3,11},{3,-5,11},{7,-4,10},{12,-3,5},{13,-1,-2},{10,0,-7},{6,1,-10},{1,1,-10},{-2,1,-8}};
  static Quaternionf tailFrame(int k,float time){return frame(k,time,SEG);}
  static Quaternionf frame(int k,float time,int[][] segments){
   int[] d=segments[k];
   float heading=(float)atan2(d[0],d[2]);
   float slope=(float)atan2(d[1],hypot(d[0],d[2]));
   float wave=(float)sin(time*.135f-k*.40f)*(.035f+.010f*k);
   // Compensate for body pitch, retaining a slight downward arc at the base.
   float drop=.15f+.135f*(1f-k/9f);
   return new Quaternionf().rotationYXZ(wave,slope+drop,0).rotateY(-heading);
  }
  static Quaternionf tailRotation(int k,float air,float time,float idle){
   return tail(k,air,time,idle,SEG);
  }
  static Quaternionf tail(int k,float air,float time,float idle,int[][] segments){
   Quaternionf local=frame(k,time,segments);
   if(k>0)local=frame(k-1,time,segments).conjugate().mul(local);
   return new Quaternionf().rotationY(k==9?0:idle).slerp(local,air*air*(3-2*air));
  }
  void draw(int i,PoseStack s,VertexConsumer v,int light,int overlay,int color,State r){
   float walk=r.walkAnimationPos,amount=min(r.walkAnimationSpeed,1),time=r.ageInTicks,yaw=max(-45,min(45,r.yRot)),pitch=max(-25,min(25,r.xRot)),bite=r.bite;
   Bone b=bones[i];s.pushPose();
   float x=0,y=0,z=0;String n=b.name;int sign=n.endsWith("left")?-1:1;
   if(wyrm){
    if(n.equals("body"))s.translate(0,r.hover*(1-r.air)*(1-amount)*(1-r.breath)*(1-r.eating)*(.32+.095*sin(time*.095)),0);
    if(n.equals("halo")){
     s.translate(b.x,b.y,b.z);
     s.rotate(new Quaternionf().rotationX(.2f).rotateZ(time*.014f).rotateX(-.2f));
     s.translate(-b.x,-b.y,-b.z);
    }
    if(n.startsWith("pinion")){
     int k=n.charAt(6)-65;
     double wave=time*.083+k*.56;
     s.translate(sign*.067*sin(wave),.083*cos(wave),.057*sin(wave+.9));
     z=sign*.038f*(float)sin(wave);x=.036f*(float)cos(wave);
    }
   }
   if(grave&&n.equals("heart")){
    s.translate(0,.035*sin(time*.16),0);
    float pulse=1+.07f*(float)sin(time*.17)+r.breath*.12f;
    s.translate(b.x,b.y,b.z);s.scale(pulse,pulse,pulse);s.translate(-b.x,-b.y,-b.z);
   }
   if(n.equals("neck"))x=(float)sin(time*.095)*.045F;
   if(n.equals("head")){y=-yaw*.01745F;x=-pitch*.01745F;}
   if(n.equals("jaw"))x=(float)(-.05-.035*sin(time*.13)-.48*sin(bite*PI));
   if(n.startsWith("wing")){z=sign*(float)(.075*sin(time*.09)+.08*amount*sin(time*.32));y=-sign*.32F;}
   if(n.startsWith("fore")||n.startsWith("hind"))x=sign*(n.startsWith("fore")?1:-1)*.46F*amount*(float)cos(walk*.59);
   if(n.startsWith("tail"))y=(float)sin(time*.082-i*.48)*.046F;
   float air=r.air,beat=(float)sin(time*(grave?.2048:gem?.3584:wyrm?.2432:doom?.2016:dread?.2528:venom?.528:ice?.2496:stone?.208:.32));
   if(n.equals("neck"))x-=(stone?.92f:green?1.44f:1.12f)*r.eating;
   if((green||stone)&&n.equals("neck"))s.translate(0,-.48f*r.eating,.1f*r.eating);
   if(n.equals("head"))x+=.5f*r.eating;
   if(dread&&r.nova>=0&&r.nova<16){
    float cry=(float)sin(PI*r.nova/16);
    if(n.equals("head"))x+=.23f*cry;
    if(n.equals("jaw"))x-=.56f*cry;
   }
   if(r.display&&n.equals("jaw"))x-=.52f;
   if(n.equals("jaw"))x-=.56f*r.breath;
   if(n.equals("jaw"))x-=.32f*(float)sin(PI*r.eating);
   if(n.equals("body")){z=air*r.bank;x-=.15f*air;s.translate(0,-.08f*air*beat*(1-r.glide),0);}
   if(stone&&n.equals("neck"))x+=.23f*r.breath;
   if(stone&&n.equals("head"))x-=.23f*r.breath;
   if(bog&&n.equals("body")){
    s.translate(0,r.sink,0);
    if(r.death>=0&&r.death<32)z+=(float)(2*PI*r.death/32);
   }
   float firing=(grave||sea||bog||dread||doom||wyrm?1:air)*r.breath;
   if(n.equals("body")){
    z*=1-firing;
    s.translate(0,grave?2.42:wyrm?3.55:doom?2.65:bog?1.32:2.96,0);
    s.rotate(new Quaternionf().rotationX(r.dip*firing));
    s.translate(0,grave?-2.42:wyrm?-3.55:doom?-2.65:bog?-1.32:-2.96,0);
    x*=1-firing;
   }
   if(n.equals("neck"))x-=.20f*air*(1-firing);
   if(n.equals("head")){x=(x+.35f*air)*(1-firing);y*=1-firing;}
   if(n.startsWith("fore")||n.startsWith("hind"))x=x*(1-air)-air*(n.startsWith("hind")?.94f:.62f);

   if((sea||bog&&r.wet>0)&&(n.startsWith("fore")||n.startsWith("hind"))){
    x=(float)(.18*sin(time*.18+(n.startsWith("fore")?0:2))*(1-air)-.28*air);
    y=sign*(float)(.15*sin(time*.18)*(1-air)-.25*air);
   }
   s.translate(b.x,b.y,b.z);s.rotate(n.startsWith("tail")&&(sea||bog&&r.wet>0)?seaTail(n.charAt(4)-48,air,time,bog?BOG:SEA):n.startsWith("tail")?tail(n.charAt(4)-48,air,time,y,grave?GRAVE:gem?GEM:wyrm?WYRM:doom?DOOM:dread?DREAD:bog?BOG:venom?JUNGLE:ice?ICE:gale?WIND:stone?ROCK:green?FOREST:fire?CINDER:SEG):n.startsWith("wing")?(r.display?new Quaternionf().rotationZ(.13f*sign):wing(sign,air,time,y,z,r.glide)):new Quaternionf().rotationYXZ(y,x,z));s.translate(-b.x,-b.y,-b.z);
   if((doom||bog||venom)&&r.nova>=0&&r.nova<12&&n.startsWith("tail")){
    int k=n.charAt(4)-48;
    float lash=(float)sin(PI*r.nova/12);
    s.translate(b.x,b.y,b.z);s.rotate(new Quaternionf().rotationYXZ((k<6?.28f:-.18f)*lash,(k<4?-.09f:.08f)*lash,0));s.translate(-b.x,-b.y,-b.z);
   }
   var pose=s.last();float[] a=b.data;
   Variant form=r.variant;
   if(n.equals("head")){
    if(form==Variant.HORNS&&bigHorns!=null)a=bigHorns;
    if(form==Variant.HETEROCHROMIA&&oddEyes!=null)a=oddEyes;
   }
   if(form==Variant.STARWING&&n.startsWith("wing")&&leftPattern!=null&&rightPattern!=null)
    a=n.endsWith("left")?leftPattern:rightPattern;
   float uScale=form==Variant.STARWING||form==Variant.HETEROCHROMIA?.5f:1;
   int shade=color;

   for(int j=0;j<a.length;j+=9){
    if(j%36==0&&form==Variant.IRIDESCENT){
     double phase=time*.055+a[j+2]*1.3+abs(a[j])*.85+a[j+1]*.68;
     shade=0xff000000|((int)(191+63*sin(phase))<<16)|((int)(196+58*sin(phase+2.094))<<8)|(int)(215+39*sin(phase+4.189));
    }
    v.addVertex(pose,a[j],a[j+1],a[j+2]).setColor(shade).setUv(a[j+3]*uScale,a[j+4]).setOverlay(overlay).setLight(a[j+5]>0?15728880:light).setNormal(pose,a[j+6],a[j+7],a[j+8]);
   }
   for(int k=i+1;k<bones.length;k++)if(bones[k].parent==i)draw(k,s,v,light,overlay,color,r);
   s.popPose();
  }
 }
}

