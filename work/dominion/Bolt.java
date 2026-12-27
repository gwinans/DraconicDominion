package draconic_dominion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.function.Predicate;
final class Bolt {
 static final int CHARGE=20,LOCK=14,DURATION=12,RANGE=22;
 static final double THROAT=2.96,MOUTH=1.95,SLOPE=.221,FIRE_SLOPE=.40;
 static boolean inRange(double squared){return squared>=36&&squared<=RANGE*RANGE;}
 static boolean canCharge(boolean flying, boolean grounded, boolean visible, int tick,int ready,double distanceSq){
  return (flying||grounded)&&visible&&tick>=ready&&inRange(distanceSq);
 }
 static boolean maintain(boolean flying,boolean grounded,int age,boolean targetValid){
  return (flying||grounded)&&age<CHARGE+DURATION&&(age>CHARGE||targetValid);
 }
 static final class Cone {
  final Vec3 origin,axis,end;
  final double length,slope;
  Cone(Vec3 throat,Vec3 stop){this(throat,stop,false);}
  Cone(Vec3 throat,Vec3 stop,boolean fire){this(throat,stop,fire,1f);}
  Cone(Vec3 throat,Vec3 stop,boolean fire,float scale){this(throat,stop,fire,scale,MOUTH);}
  Cone(Vec3 throat,Vec3 stop,boolean fire,float scale,double mouth){
   slope=fire?FIRE_SLOPE:SLOPE;
   axis=stop.subtract(throat).normalize();
   origin=throat.add(axis.scale(mouth*scale));end=stop;
   length=stop.distanceTo(throat)-mouth*scale;
  }
  // Distribute rays over the disk, interleaving the center and rim each tick.
  static final int RAYS=12;
  Vec3 flameRay(int tick,int ray){
   Vec3 side=axis.cross(Math.abs(axis.y)>.96?Vec3.X_AXIS:Vec3.Y_AXIS).normalize();
   Vec3 up=side.cross(axis);
   double a=(tick*RAYS+ray)*2.39996322973;
   double r=length*slope*Math.sqrt((ray+tick/(double)DURATION)/RAYS);
   return end.add(side.scale(r*Math.cos(a))).add(up.scale(r*Math.sin(a)));
  }
  boolean inside(Vec3 p){
   Vec3 offset=p.subtract(origin);
   double d=offset.dot(axis);
   return d>=0&&d<=length+1e-7&&offset.dot(offset)<=d*d*(1+slope*slope)+1e-8;
  }
  boolean exposed(AABB box,Predicate<Vec3> clear){
   if(length<.15)return false;
   Vec3 mid=box.getCenter();
   if(inside(mid)&&clear.test(mid))return true;
   if(box.contains(origin)&&clear.test(origin))return true;
   Vec3 entry=box.clip(origin,end).orElse(null);
   if(entry!=null&&clear.test(entry))return true;
   // Test the closest part of the hitbox at successive depths, then check
   // corners and face centers so exposed limbs can be hit around cover.
   double depth=mid.subtract(origin).dot(axis);
   double half=(Math.abs(axis.x)*(box.maxX-box.minX)+Math.abs(axis.y)*(box.maxY-box.minY)+Math.abs(axis.z)*(box.maxZ-box.minZ))*.5;
   double near=Math.max(0,depth-half),far=Math.min(length,depth+half);
   if(near>far)return false;
   for(int i=0;i<=8;i++){
    Vec3 a=origin.add(axis.scale(near+(far-near)*i/8));
    Vec3 p=new Vec3(clamp(a.x,box.minX,box.maxX),clamp(a.y,box.minY,box.maxY),clamp(a.z,box.minZ,box.maxZ));
    if(inside(p)&&clear.test(p))return true;
   }
   for(int i=0;i<27;i++){
    Vec3 p=new Vec3(box.minX+(box.maxX-box.minX)*(i%3)*.5,
      box.minY+(box.maxY-box.minY)*(i/3%3)*.5,box.minZ+(box.maxZ-box.minZ)*(i/9)*.5);
    if(inside(p)&&clear.test(p))return true;
   }
   return false;
  }
  private static double clamp(double a,double lo,double hi){return Math.max(lo,Math.min(hi,a));}
 }
}
