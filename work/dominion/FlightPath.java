package draconic_dominion;
import net.minecraft.world.phys.Vec3;
import java.util.Random;
import static java.lang.Math.*;

final class FlightPath {
 static final int END=400,REST_MIN=80,REST_MAX=140;
 static final double WIND_SPEED=1.35;
 final int duration;
 final double cruise;
 final Vec3 start;
 private final Vec3[] positions=new Vec3[END+1];
 // Short low arc with a lateral bend and smooth takeoff and landing.
 FlightPath(Vec3 start,Vec3 end,long seed,float scale){
  this.start=start;
  Random r=new Random(seed);
  Vec3 delta=end.subtract(start);
  double height=3.4+1.25*scale+r.nextDouble()*1.7;
  Vec3 side=delta.horizontal().normalize().cross(Vec3.Y_AXIS).scale((r.nextBoolean()?1:-1)*(2+r.nextDouble()*4));
  cruise=Pursuit.CRUISE*.82;
  duration=Math.min(END,5*(int)Math.ceil((1.5*delta.length()+Math.PI*(height+side.length()))/(5*cruise)));
  for(int i=0;i<=duration;i++){
   double t=i/(double)duration,u=t*t*(3-2*t);
   positions[i]=start.lerp(end,u).add(side.scale(Math.sin(Math.PI*u))).add(0,height*Math.sin(t*Math.PI),0);
  }
 }
 boolean[] endGlide(){
  boolean[] plan=new boolean[duration+1];
  for(int i=35;i<duration-22;i++){
   Vec3 drift=positions[i].subtract(positions[i-1]);
   plan[i]=drift.y<.19&&drift.horizontalDistance()>.12&&i%155>20;
  }
  return plan;
 }
 boolean[] lowGlide(){
  boolean[] result=new boolean[duration+1];
  java.util.Arrays.fill(result,duration/3,duration-14,true);
  return result;
 }
 static Vec3 destination(Vec3 from,long seed){return destination(from,seed,false);}
 static Vec3 destination(Vec3 from,long seed,boolean dart){
  Random r=new Random(seed);
  double angle=r.nextDouble()*2*PI, radius=dart?7+r.nextDouble()*14:19+r.nextDouble()*26;
  return new Vec3(floor(from.x+radius*cos(angle))+.5,from.y,floor(from.z+radius*sin(angle))+.5);
 }
 FlightPath(Vec3 start,Vec3 end,long seed){this(start,end,seed,false);}
 FlightPath(Vec3 start,Vec3 end,long seed,boolean gale){this(start,end,seed,gale,false);}
 FlightPath(Vec3 start,Vec3 end,long seed,boolean gale,boolean dart){
  duration=dart?140:END;
  cruise=Pursuit.CRUISE*(gale?WIND_SPEED:1);
  this.start=start;
  Random rng=new Random(seed);
  Vec3 delta=end.subtract(start);
  double width=delta.horizontalDistance();
  Vec3 side=new Vec3(delta.z/width,0,-delta.x/width);
  int bends=dart?4:10+rng.nextInt(3);
  Vec3[] p=new Vec3[bends+8];
  p[0]=p[1]=p[2]=start;
  p[p.length-3]=p[p.length-1]=p[p.length-2]=end;
  p[3]=start.add(0,dart?4:9,0);
  p[p.length-4]=end.add(0,dart?4:9,0);
  double phase=rng.nextDouble()*2*PI,rate=.66+rng.nextDouble()*.6;
  double wave=rng.nextDouble()*2*PI,turnRate=(rng.nextBoolean()?1:-1)*(.81+rng.nextDouble()*.19);
  Vec3 forward=delta.horizontal().normalize();
  double[] lateral=new double[bends],along=new double[bends],high=new double[bends];
  for(int k=0;k<bends;k++){
   high[k]=(dart?5:gale?15:11)+(dart?1.9:4.6)*sin(phase+rate*k)+rng.nextDouble()*2;
   double theta=wave+turnRate*k;
   lateral[k]=sin(theta)*(.89+.21*rng.nextDouble());
   along[k]=cos(theta)*(.86+.25*rng.nextDouble());
  }
  // Fit the curved distance to the cruise speed without moving either landing site.
  int n=(p.length-3)*32;
  Vec3[] samples=new Vec3[n+1];double[] dist=new double[n+1];
  samples[0]=start;
  double amplitude=dart?7:16,goal=cruise*(duration-16);
  for(int pass=0;pass<7;pass++){
   for(int k=0;k<bends;k++){
    double progress=(k+1.)/(bends+1);
    p[k+4]=start.lerp(end,progress).add(side.scale(amplitude*lateral[k])).add(forward.scale(amplitude*along[k])).add(0,high[k],0);
   }
   for(int i=1;i<=n;i++){
    int k=(i-1)/32;double u=(i-32*k)/32.,v=1-u;
    samples[i]=p[k].scale(v*v*v/6).add(p[k+1].scale((4-6*u*u+3*u*u*u)/6))
     .add(p[k+2].scale((4-6*v*v+3*v*v*v)/6)).add(p[k+3].scale(u*u*u/6));
    dist[i]=dist[i-1]+samples[i].subtract(samples[i-1]).length();
   }
   if(abs(dist[n]-goal)<.035)break;
   amplitude*=goal/dist[n];
  }

  int j=1;
  positions[0]=start;positions[duration]=end;
  for(int t=1;t<duration;t++){
   double edge=min(t,duration-t);
   double d=dist[n]*(edge<16?edge*edge/32.:edge-8)/(duration-16);
   if(t>duration/2)d=dist[n]-d;
   while(j<n&&dist[j]<d)j++;
   positions[t]=samples[j-1].lerp(samples[j],(d-dist[j-1])/(dist[j]-dist[j-1]));
  }
 }
 // Reject abrupt bends and paths that would outpace the movement controller.
 boolean smooth(){
  Vec3 prior=Vec3.ZERO;
  for(int t=1;t<=duration;t++){
   Vec3 v=positions[t].subtract(positions[t-1]);
   if(v.length()>cruise+.0002||v.subtract(prior).length()>(duration<END?.17:.095)*cruise/Pursuit.CRUISE||(t>=17&&t<=duration-16&&v.length()<cruise-.004))return false;
   if(v.horizontalDistance()>.03&&prior.horizontalDistance()>.03&&
      v.x*prior.x+v.z*prior.z<(duration<END?.93:.976)*v.horizontalDistance()*prior.horizontalDistance())return false;
   prior=v;
  }
  return true;
 }
 // Plan short coasts only where the path has enough forward motion.
 boolean[] glides(long seed){return glides(seed,false);}
 boolean[] glides(long seed,boolean heavy){return glides(seed,heavy,false);}
 boolean[] glides(long seed,boolean heavy,boolean gale){
  Random r=new Random(seed);
  boolean[] plan=new boolean[duration+1];
  int t=48+r.nextInt(27);
  while(t<duration-78){
   int end=t,limit=min(duration-40,t+(gale?114+r.nextInt(34):heavy?86+r.nextInt(34):46+r.nextInt(24)));
   while(end<limit){
    Vec3 v=positions[end].subtract(positions[end-1]);
    if(v.y>(gale?.105:.035)||v.horizontalDistance()<.07)break;
    end++;
   }
   if(end-t>=(gale?54:heavy?54:40)){
    java.util.Arrays.fill(plan,t,end-8,true);
    t=end+(gale?18+r.nextInt(18):38+r.nextInt(40));
   }else t=end+1;
  }
  return plan;
 }
 Vec3 at(int tick){return positions[min(duration,max(0,tick))];}
}


