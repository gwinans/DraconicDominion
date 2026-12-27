package draconic_dominion;
import java.util.Set;

final class Hunger {
 static final int INTERVAL=120;
 static final Set<String> FOOD=Set.of("minecraft:cow","minecraft:mooshroom","minecraft:sheep",
   "minecraft:pig","minecraft:chicken","minecraft:rabbit","minecraft:goat","minecraft:wolf",
   "minecraft:pillager","minecraft:vindicator","minecraft:evoker","minecraft:illusioner");
 static final int UNDECIDED=0,ORDINARY=1,FAVORITE=2;
 int choice=UNDECIDED;
 void choose(int roll){
  if(choice==UNDECIDED&&hungry())choice=amount>=10&&roll==0?FAVORITE:ORDINARY;
 }
 boolean selective(){return choice==FAVORITE&&hungry()&&amount>=10;}
 int amount=100,elapsed;
 void restore(int value,int ticks){
  amount=Math.max(0,Math.min(value,100));
  elapsed=Math.max(0,Math.min(ticks,INTERVAL-1));
 }
 void tick(){if(++elapsed>=INTERVAL){elapsed=0;if(amount>0)amount--;}}
 boolean hungry(){return amount<50;}
 void eat(){eat(false);}
 void eat(boolean special){choice=UNDECIDED;amount=Math.min(100,amount+(special?75:50));elapsed=0;}
 static final Set<String> SEAFOOD=Set.of("minecraft:cod","minecraft:salmon","minecraft:tropical_fish","minecraft:pufferfish","minecraft:squid","minecraft:glow_squid");
 boolean accepts(String id,boolean protectedMob){return accepts(id,protectedMob,false);}
 boolean accepts(String id,boolean protectedMob,boolean tide){return hungry()&&!protectedMob&&(FOOD.contains(id)||tide&&SEAFOOD.contains(id));}
}

