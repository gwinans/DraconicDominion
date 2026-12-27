package draconic_dominion;
import net.minecraft.world.phys.Vec3;
final class Pursuit {
 static final double BASE=.22;
 // Mob.setSpeed supplies both movement speed and forward input.
 static final double RUN=Math.sqrt(.10*1.30*1.20)/BASE;
 static final double CRUISE=1.25*Math.pow(BASE*RUN,2)*.98/(1-.546);
 static final double RANGE=64;
 static boolean tracks(double squared){return squared<=RANGE*RANGE;}
 static Vec3 intercept(Vec3 offset,boolean grounded){
  // Aim above the target while closing laterally and descend for steep shots.
  double lift=Math.min(8,offset.horizontalDistance()*.34);
  Vec3 delta=offset.add(0,lift,0);
  if(grounded)delta=new Vec3(delta.x,Math.max(delta.y,delta.horizontalDistance()*.65+.5),delta.z);
  if(offset.length()<6&&!grounded)delta=new Vec3(0,1,0);
  return delta.normalize().scale(CRUISE);
 }
 static boolean shouldDive(boolean hostile,boolean attacking,int now,int ready){
  return hostile&&!attacking&&now<ready;
 }
 static Vec3 step(Vec3 delta,int ticks){
  double distance=delta.length();
  double speed=Math.min(.88,Math.min(.26+.105*ticks,.20+distance*.22));
  return distance<=speed?delta:delta.scale(speed/distance);
 }
}
