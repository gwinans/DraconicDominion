package draconic_dominion;

enum Variant {
 NORMAL("Normal"), ALBINO("Albino"), MELANISTIC("Melanistic"), METALLIC("Metallic"),
 IRIDESCENT("Iridescent"), HORNS("OversizedHorns"), STARWING("Starwing"), HETEROCHROMIA("Heterochromia");
 final String label;
 Variant(String label){this.label=label;}
 static final Variant[] ALL=values();
 static Variant parse(String text){
  for(Variant v:ALL)if(v.label.equalsIgnoreCase(text))return v;
  return NORMAL;
 }
 static Variant choose(int roll,int rate){return roll<rate?ALL[1+roll%(ALL.length-1)]:NORMAL;}
}
