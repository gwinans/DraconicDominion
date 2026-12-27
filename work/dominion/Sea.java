package draconic_dominion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import static java.lang.Math.*;

final class Sea {
 static final ResourceKey<DamageType> TIDAL=ResourceKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("draconic_dominion","tidal"));
 static final TagKey<DamageType> WATER=TagKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath("c","is_water"));
 static boolean immune(DamageSource s){
  return s.is(DamageTypes.DROWN)||s.is(DamageTypeTags.IS_DROWNING)||s.is(TIDAL)||s.is(WATER);
 }
 static DamageSource pressure(Stormveil.Dragon d){
  return new DamageSource(d.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(TIDAL),d);
 }
 static int depth(double height){return max(3,(int)ceil(height*.72)+1);}
 static boolean loaded(Level l,AABB b){
  return b.maxY<l.getMaxY()&&b.minY>l.getMinY()&&l.getWorldBorder().isWithinBounds(b)
   &&l.hasChunksAt((int)floor(b.minX),(int)floor(b.minZ),(int)floor(b.maxX),(int)floor(b.maxZ));
 }
 static boolean water(Level l,int x,int y,int z){
  BlockPos at=new BlockPos(x,y,z);
  var fluid=l.getFluidState(at);
  return fluid.is(FluidTags.WATER)&&fluid.isSource()&&l.getBlockState(at).getCollisionShape(l,at).isEmpty();
 }
 // Require continuous source water under the whole footprint, not a single wet corner.
 static boolean basin(Level l,AABB b,int surface){
  if(!loaded(l,b))return false;
  int depth=depth(b.getYsize());
  for(int x=(int)floor(b.minX);x<=floor(b.maxX);x++)for(int z=(int)floor(b.minZ);z<=floor(b.maxZ);z++)
   for(int k=1;k<=depth;k++)if(!water(l,x,surface-k,z))return false;
  return true;
 }
 static boolean afloat(Level l,AABB b){
  if(!loaded(l,b))return false;
  int bottom=(int)floor(b.minY);
  for(int x=(int)floor(b.minX);x<=floor(b.maxX);x++)for(int z=(int)floor(b.minZ);z<=floor(b.maxZ);z++){
   if(!water(l,x,bottom,z)||!water(l,x,bottom-1,z))return false;
   int count=2;
   for(int j=1;count<depth(b.getYsize())&&water(l,x,bottom+j,z);j++)count++;
   for(int j=2;count<depth(b.getYsize())&&water(l,x,bottom-j,z);j++)count++;
   if(count<depth(b.getYsize()))return false;
  }
  return true;
 }
 static Vec3 pool(Stormveil.Dragon d,double x,double z){
  Level l=d.level();
  int bx=(int)floor(x),bz=(int)floor(z);
  if(!l.hasChunkAt(new BlockPos(bx,0,bz)))return null;
  int surface=l.getHeight(Heightmap.Types.MOTION_BLOCKING,bx,bz);
  Vec3 at=new Vec3(bx+.5,surface-d.getBbHeight()*.58,bz+.5);
  if(Habitat.sanctuary(l,BlockPos.containing(at)))return null;
  var box=d.getBoundingBox().move(at.subtract(d.position())).deflate(.001);
  return basin(l,box,surface)&&l.noCollision(d,box)?at:null;
 }
}
