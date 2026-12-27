package draconic_dominion;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
enum Tier {
 BABY("Baby",.25f), SMALL("Small",.5f), MEDIUM("Medium",.75f), LARGE("Large",1f), HUGE("Huge",1.5f), ANCIENT("Ancient",2f);
 static final String KEY="DragonTier";
 final String label;
 final float scale;
 Tier(String label,float scale){this.label=label;this.scale=scale;}
 private static final Identifier POWER=Identifier.fromNamespaceAndPath("draconic_dominion","tier_damage");
 static final double WILD_BONUS=.20;
 private static final Identifier WILD=Identifier.fromNamespaceAndPath("draconic_dominion","wild_strength");
 static void wildStrength(AttributeInstance stat,boolean wild){
  if(wild)stat.addOrUpdateTransientModifier(new AttributeModifier(WILD,WILD_BONUS,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
  else stat.removeModifier(WILD);
 }
 // Both vanilla melee and direct breath hits read the attack attribute.
 void applyDamage(AttributeInstance attack){
  if(this==LARGE)attack.removeModifier(POWER);
  else attack.addOrUpdateTransientModifier(new AttributeModifier(POWER,scale-1.0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
 }
 Tier capped(boolean smallOnly){return smallOnly&&scale>SMALL.scale?SMALL:this;}
 // Medium is a companion stage. Keep the original five intimidation ranks.
 int rank(){return switch(this){case BABY->0;case SMALL,MEDIUM->1;case LARGE->2;case HUGE->3;case ANCIENT->4;};}
 Tier limited(boolean smallOnly,boolean tame){
  if(smallOnly)return capped(true);
  return tame&&scale>MEDIUM.scale?MEDIUM:this;
 }
 boolean adult(boolean smallOnly){return smallOnly?this==SMALL:scale>=LARGE.scale;}
 static final long GROWTH_STEP=15L*24000L;
 static Tier grown(long age,boolean smallOnly){
  if(age<GROWTH_STEP)return BABY;
  return smallOnly||age<2*GROWTH_STEP?SMALL:MEDIUM;
 }
 float vineDamage(){return Bramble.DAMAGE*scale;}
 static Tier parse(String value){
  for(Tier t:values())if(t.label.equalsIgnoreCase(value))return t;
  return LARGE;
 }
}
