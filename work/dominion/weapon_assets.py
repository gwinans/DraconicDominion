from pathlib import Path
from PIL import Image
import re,io,json
def add(vanilla,asset,png,data,names):
 types=[(s.lower(),bytes.fromhex(c)) for s,c in re.findall(r' ([A-Z]+)\(0x([0-9a-f]{6}),',(Path(__file__).parent/'Blood.java').read_text(encoding='utf8'))]
 assert len(types)==14,types
 kinds=['voidrend','hellburst','earthshatter','thunderstrike','inferno_blast']
 for k in kinds:
  data('data/draconic_dominion/damage_type/'+k,dict(message_id='draconic_dominion.'+k,scaling='never',exhaustion=.1))
  names['death.attack.draconic_dominion.'+k]="%1$s fell to %2$s's "+k.replace('_',' ').title()
 for tag,keys in [('bypasses_cooldown',kinds),('is_lightning',['thunderstrike']),('is_explosion',['hellburst','inferno_blast']),('is_fire',['inferno_blast'])]:
  data('data/minecraft/tags/damage_type/'+tag,dict(replace=False,values=['draconic_dominion:'+k for k in keys]))
 def read(path):return json.loads(vanilla.read('assets/minecraft/'+path+'.json'))
 def overlay(model,c,i):
  tex={}
  while model:
   m=read('models/'+model.split(':')[-1])
   tex={**m.get('textures',{}),**tex}
   if 'layer0' in tex:break
   model=m.get('parent')
  base=Image.open(io.BytesIO(vanilla.read('assets/minecraft/textures/'+tex['layer0'].split(':')[-1]+'.png'))).convert('RGBA')
  w,h=base.size;out=Image.new('RGBA',base.size)
  for x in range(w):
   for y in range(h):
    if not base.getpixel((x,y))[3]:continue
    u=(x+y-w+1);v=(x-y+w)%8
    if abs(u)<=1 and v in (0,2,6) or (u+i)%5==0 and v in (2,4) or abs(u)==2 and v==4:
     out.putpixel((x,y),tuple((k+255)//2 if u==0 and v==0 else k for k in c)+(255,))
  return out
 for i,(id,c) in enumerate(types):
  seen=set()
  def visit(node):
   if isinstance(node,list):
    for n in node:visit(n)
   if not isinstance(node,dict):return
   if node.get('type')=='minecraft:model':
    orig=node['model'];leaf=orig.split('/')[-1];path='item/arms/'+id+'/'+leaf
    node['model']='draconic_dominion:'+path
    if leaf not in seen:
     seen.add(leaf)
     png(path,overlay(orig,c,i))
     asset('models/'+path,dict(parent=orig,textures=dict(layer1='draconic_dominion:'+path)))
   for n in node.values():visit(n)
  for item in [m+'_'+w for m in 'wooden stone copper iron golden diamond netherite'.split() for w in ('sword','axe','spear')]+['bow','crossbow','mace','trident']:
   obj=read('items/'+item);visit(obj)
   asset('items/arms/'+id+'/'+item,obj)
