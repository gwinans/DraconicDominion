package draconic_dominion;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
final class AltarScreen extends AbstractContainerScreen<Blood.Menu>{
 Button infuse,recover;
 AltarScreen(Blood.Menu menu,Inventory inventory,Component title){super(menu,inventory,title,176,192);}
 Button button(int x,int w,String text,int action){
  return addRenderableWidget(Button.builder(Component.literal(text),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action)).bounds(leftPos+x,topPos+70,w,18).build());
 }
 protected void init(){super.init();infuse=button(8,100,"Infuse • 5 levels",0);recover=button(111,57,"Extract",1);}
 void well(GuiGraphicsExtractor g,int x,int y,int c){
  x+=leftPos;y+=topPos;g.fill(x-1,y-1,x+17,y+17,c);g.fill(x,y,x+16,y+16,0xff141323);
 }
 @Override public void extractContents(GuiGraphicsExtractor g){
  infuse.active=menu.ready(minecraft.player,0);recover.active=menu.ready(minecraft.player,1);
  var b=Blood.vial(menu.input.getItem(1));int color=b==null?0xffbe805e:0xff000000|b.rgb;
  int x=leftPos,y=topPos;
  g.fill(x-1,y-1,x+177,y+193,0xff120e1b);g.fill(x,y,x+176,y+192,0xffbb815b);g.fill(x+2,y+2,x+174,y+190,0xff242238);
  g.fill(x+5,y+5,x+171,y+68,0xff191629);
  g.fill(x+44,y+38,x+132,y+40,color);
  for(int i=-5;i<=5;i++){int w=6-Math.abs(i);g.fill(x+88-w,y+39+i,x+88+w,y+40+i,color);}
  well(g,36,31,0xffefbd89);well(g,124,31,color);
  for(int i=2;i<38;i++){var slot=menu.getSlot(i);well(g,slot.x,slot.y,0xff494660);}
  super.extractContents(g);
 }
 @Override protected void extractLabels(GuiGraphicsExtractor g){
  g.centeredText(font,title,88,8,0xffffd29c);
  g.centeredText(font,"Gear",44,20,0xffd8c7fd);g.centeredText(font,"Blood ×5",132,20,0xffd8c7fd);
  Blood old=Blood.applied(menu.input.getItem(0)),b=Blood.vial(menu.input.getItem(1));
  String line=b==Blood.GLIMMERSTONE&&old!=null&&(old!=b||Arms.weapon(menu.input.getItem(0)))?"Extract returns 5 "+old.label:b==null?"Insert 5 matching vials":old==b?"Already infused":Arms.weapon(menu.input.getItem(0))?Arms.name(b):b.passive;
  g.centeredText(font,line,88,54,b==null?0xffb7accd:0xff000000|b.rgb);
  g.text(font,"Inventory",8,96,0xffefbd89,false);
 }
}
