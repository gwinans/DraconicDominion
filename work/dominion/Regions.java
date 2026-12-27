package draconic_dominion;
import com.mojang.serialization.Codec;
import java.util.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.*;

// Positions of successful rolls, independent of loaded entities and later migration.
final class Regions extends SavedData {
 static final Codec<Regions> CODEC=Codec.STRING.listOf().xmap(Regions::new,r->List.copyOf(r.used));
 static final SavedDataType<Regions> TYPE=new SavedDataType<>(Identifier.fromNamespaceAndPath("draconic_dominion","dragon_regions"),Regions::new,CODEC,null);
 private final Set<String> used=new HashSet<>();
 Regions(){}
 Regions(List<String> entries){used.addAll(entries);}
 static Regions get(ServerLevel l){return l.getDataStorage().computeIfAbsent(TYPE);}
 static String key(int size,int cx,int cz){return size+"/"+Math.floorDiv(cx,size/16)+"/"+Math.floorDiv(cz,size/16);}
 boolean taken(int size,int x,int z){return used.contains(key(size,x,z));}
 void record(int size,int x,int z){
  if(used.add(key(size,x,z)))setDirty();
  if(size==384||size==1024)record(256,x,z);
 }
}
