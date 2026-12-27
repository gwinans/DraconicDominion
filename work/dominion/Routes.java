package draconic_dominion;
import net.minecraft.world.phys.Vec3;
import java.util.Random;
import static java.lang.Math.*;
class Routes{
 public static void main(String[] args){
  Random random=new Random(37);
  int windFlights=0,windGlides=0,windTicks=0;double distanceFlown=0;
  Random air=new Random(91);
  for(int n=0;n<2000;n++){
   var origin=Vec3.ZERO;
   var destination=FlightPath.destination(origin,air.nextLong());
   var route=new FlightPath(origin,destination,air.nextLong(),true);
   if(!route.smooth())continue;
   windFlights++;
   var plan=route.glides(n,false,true);
   for(int i=1;i<=400;i++){
    if(plan[i]){windTicks++;if(!plan[i-1])windGlides++;}
    if(i>16&&i<=384)distanceFlown+=route.at(i).distanceTo(route.at(i-1));
   }
  }
  double speedWind=distanceFlown/(windFlights*368);
  System.out.println("Galewing valid paths "+windFlights+" cruise "+speedWind*20+" mean glide "+windTicks/(double)windGlides);
  if(windFlights<400||Math.abs(speedWind-1.35*Pursuit.CRUISE)>.001||windTicks<60*windGlides||windGlides==0)throw new AssertionError("Galewing flight");
  int heavyTicks=0,heavyGlides=0;int glides=0,ticks=0,flights=0;int ok=0,tries=0,failed=0;
  int[] sectors=new int[8];
  double nearest=100,farthest=0,speed=0,change=0,total=0;
  Vec3 start=new Vec3(-8.02,68,9.46);
  for(int n=0;n<2000;n++){
   boolean found=false;
   for(int candidate=0;candidate<12&&!found;candidate++){
    var end=FlightPath.destination(start,random.nextLong()).add(0,random.nextInt(21)-10,0);
    for(int trial=0;trial<3;trial++){
     var path=new FlightPath(start,end,random.nextLong());tries++;
     if(!path.smooth())continue;
     if(!path.at(400).equals(end)||!path.at(0).equals(start))throw new AssertionError();
     var displacement=end.subtract(start);double distance=displacement.horizontalDistance();
     sectors[(int)floor((atan2(displacement.z,displacement.x)+PI)*4/PI)%8]++;
     total+=distance;nearest=min(nearest,distance);farthest=max(farthest,distance);
     var plan=path.glides(n);
     var heavy=path.glides(n,true);
     for(int t=1;t<=400;t++)if(heavy[t]){
      if(t<48||t>360||path.at(t).y-path.at(t-1).y>.035)throw new AssertionError();
      heavyTicks++;if(!heavy[t-1])heavyGlides++;
     }
     int held=0;boolean used=false;
     for(int t=1;t<=400;t++){
      if(plan[t]){
       if(t<48||t>360||path.at(t).y-path.at(t-1).y>.035)throw new AssertionError();
       held++;ticks++;used=true;
      }else if(held>0){
       if(held<32||held>61)throw new AssertionError();
       glides++;held=0;
      }
     }
     if(used)flights++;
     double cruiseDist=0;
     Vec3 last=Vec3.ZERO;
     for(int i=1;i<=400;i++){
      var a=path.at(i);var v=a.subtract(path.at(i-1));
      if(!Double.isFinite(v.length())||a.y<min(start.y,end.y)-.0001)throw new AssertionError();
      speed=max(speed,v.length());change=max(change,v.subtract(last).length());
      if(i>16&&i<=384)cruiseDist+=v.length();
      last=v;
     }
     if(abs(cruiseDist/368-Pursuit.CRUISE)>.0005)throw new AssertionError("cruise");
     found=true;ok++;start=end;break;
    }
   }
   if(!found)failed++;
  }
  if(heavyGlides==0||heavyTicks/(double)heavyGlides<=ticks/(double)glides)throw new AssertionError("heavy glides");
  System.out.println("Glide mean ticks regular "+ticks/(double)glides+" Stonehorn "+heavyTicks/(double)heavyGlides);
  System.out.println("gliding flights "+flights+" glides "+glides+" share "+ticks/(400.0*ok));
  System.out.println("flights "+ok+" candidates "+tries+" retries exhausted "+failed+" range "+nearest+" to "+farthest+" mean "+total/ok+" sectors "+java.util.Arrays.toString(sectors)+" speed "+speed+" acceleration "+change);
  if(nearest<18||farthest>46||failed>0||speed>Pursuit.CRUISE+.0002||change>.095)throw new AssertionError();
  for(int count:sectors)if(count<150)throw new AssertionError();
 }
}
