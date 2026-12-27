package draconic_dominion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
final class BloodGlow extends RenderLayer<AvatarRenderState,PlayerModel>{
 final ArmorModelSet<PlayerModel> models;
 BloodGlow(RenderLayerParent<AvatarRenderState,PlayerModel> parent,ArmorModelSet<PlayerModel> models){super(parent);this.models=models;}
 static void register(EntityRenderersEvent.AddLayers e){
  // NeoForge exposes addLayer via its standard access transformer at runtime.
  try{
   var add=LivingEntityRenderer.class.getMethod("addLayer",RenderLayer.class);
   for(var skin:e.getSkins()){
    var renderer=e.getPlayerRenderer(skin);if(renderer==null)continue;
    boolean slim=skin==PlayerModelType.SLIM;
    var set=ArmorModelSet.bake(slim?ModelLayers.PLAYER_SLIM_ARMOR:ModelLayers.PLAYER_ARMOR,e.getEntityModels(),part->new PlayerModel(part,slim));
    add.invoke(renderer,new BloodGlow(renderer,set));
   }
  }catch(ReflectiveOperationException ex){org.slf4j.LoggerFactory.getLogger("Draconic Dominion").warn("Armor glow layer unavailable",ex);}
 }
 public void submit(PoseStack pose,SubmitNodeCollector out,int light,AvatarRenderState state,float yaw,float pitch){
  if(state.isInvisible)return;
  glow(pose,out,state,EquipmentSlot.HEAD,state.headEquipment);
  glow(pose,out,state,EquipmentSlot.CHEST,state.chestEquipment);
  glow(pose,out,state,EquipmentSlot.LEGS,state.legsEquipment);
  glow(pose,out,state,EquipmentSlot.FEET,state.feetEquipment);
 }
 void glow(PoseStack pose,SubmitNodeCollector out,AvatarRenderState state,EquipmentSlot slot,ItemStack s){
  if(s==null||s.isEmpty())return;
  Blood b=Blood.of(s);if(b==null)return;
  var texture=Blood.key("textures/entity/equipment/"+(slot==EquipmentSlot.LEGS?"humanoid_leggings":"humanoid")+"/"+b.id+".png");
  out.order(6).submitModel(models.get(slot),state,pose,RenderTypes.entityTranslucentEmissive(texture),15728880,OverlayTexture.NO_OVERLAY,0);
 }
}
