import numpy as np, math, random, io, base64,json,uuid,zipfile
from PIL import Image, ImageDraw,ImageFilter
from math import *
random.seed(8)
pal=[
'080d1e 10162e 192445 263864 465880',
'0d1124 1c2541 303e61 455986 809fc3',
'100b26 1d133d 301e57 4a2e78 6e48a1',
'06091a 121332 22204a 362769 554381',
'083477 0679cf 14caff 85faff f2ffff',
'282165 5233a4 7944dc ae76ff eddeff',
'516189 879eca bfd8ef edffff ffffff',
'030412 07081b 101027 171735 251f48']
tex=Image.new('RGBA',(128,128))
for t in range(16):
 p=['#'+v for v in pal[t%8].split()]
 im=Image.new('RGB',(32,32))
 for y in range(32):
  for x in range(32):
   v=(x+4*(y//6%2))%8
   r=y%6-abs(3.5-v)*-.5
   c=1+int(r<3)+int(r<1.7)-int(r>5)
   if t%8 in (2,3):c=1+int((x-y//3)%11<4)+int(x<3)
   if t%8 in (4,5,6):c=2+int(x<18)+int(x<8)-int(x>27)
   if x==0 or y==0:c+=1
   if random.random()<.12:c+=random.choice([-1,1])
   im.putpixel((x,y),tuple(bytes.fromhex(p[max(0,min(4,c))][1:])))
 if t>=8:
  d=ImageDraw.Draw(im)
  for w,col in [(5,'#21316a'),(3,'#1667b3'),(1,'#8effff')]:
   d.line([(18,0),(13,9),(17,8),(11,19),(16,17),(10,31)],col,w)
   d.line([(14,14),(21,11),(23,6),(31,3)],col,max(1,w-2))
 tex.paste(im,(t%4*32,t//4*32))
buf=io.BytesIO()
tex.save(buf,'PNG')
uid=lambda:str(uuid.uuid4())
bones={}; cubes=[]
def bone(name,pos,parent=None):
 global b
 b=name
 bones[b]=(pos,parent,uid())
def box(pos,size,t=0,rot=(0,0,0),pivot=None):
 cubes.append((b,np.array(pos),np.array(size),t,rot,pivot or list(pos),uid()))
def beam(a,z,w,d,t=0):
 x,y,l=np.subtract(z,a)
 h=hypot(y,l)
 box((np.array(a)+z)/2,(w,hypot(x,h)+.25,d),t,(degrees(atan2(l,y)),0,-degrees(atan2(x,h))))

bone('body',[0,22,0])
box([0,21,4],[16,15,25],0,(-9,0,0))
box([0,24,-6],[19,18,16],0)
box([0,22,-12],[13,14,7],8,(-15,0,0))
for y in [18,22,26]:
 for s in [-1,1]:
  beam([0,y,-16],[s*6,y+4,-15.5],1,.8,4)
for i in range(7):
 z=-8+i*4
 beam([0,32-i*1.1,z],[0,38-i*1.4,z+4],2,3,1)
bone('neck',[0,28,-9],'body')
for i,(y,z,w) in enumerate([(32,-12,13),(38,-15,11),(44,-16,10),(49,-18,9)]):
 box([0,y,z],[w,9,w],8 if i==1 else 0,(-17,0,0))
 box([0,y,z-w*.48],[w*.67,7,2],1,(-17,0,0))
 beam([0,y,z+w/2-1],[0,y+6,z+w/2+6],2.4,3,1)
 for s in [-1,1]:
  beam([s*w*.51,y-3,z-3],[s*w*.51,y+3,z+1],.6,.55,4)
bone('head',[0,49,-18],'neck')
box([0,51,-21],[13,10,13],0)
box([0,50,-30],[10,5,9],1)
box([0,50,-34],[9,4,3],0)
box([0,47,-29],[8,1,11],7)
for s in [-1,1]:
 box([s*3,52.6,-33],[1.7,.45,2],7)
 box([s*5.8,52,-26.3],[2,2.1,4],4,(-18,0,0))
 box([s*6,53.7,-25],[2.6,1.8,8],1,(-21,0,0))
 for i in range(3):
  x=s*(4+i*.7)
  beam([x,53-i*2,-21],[s*(10-i),59-i*4,-11],3,3,1)
  beam([s*(10-i),59-i*4,-11],[s*(12-i),62-i*4,-6],1.4,1.4,0)
 beam([s*4,55,-21],[s*7,61,-12],3.5,4,8)
 beam([s*7,61,-12],[s*9,67,-8],2,2,1)
 beam([s*9,67,-8],[s*10,71,-7],.85,.9,6)
 for i in range(5):box([s*4,47.1,-27-i*1.6],[.8,2 if i!=3 else 3,.9],6)
beam([0,55,-26],[0,60,-18],2,3,1)
bone('jaw',[0,46,-23],'head')
box([0,45,-29],[9,2.5,12],0,(-5,0,0))
for s in [-1,1]:
 for i in range(4): box([s*3.6,46,-27-i*2],[.8,1.6,.8],6)
for s,side in [(-1,'left'),(1,'right')]:
 for rear in [0,1]:
  x=s*(9+rear)
  z=12 if rear else -9
  bone(('hind_' if rear else 'fore_')+side,[x,23,z],'body')
  k=z+(-4 if rear else 4)
  beam([x,24,z],[x,13,k],8 if rear else 6,9 if rear else 6,0)
  beam([x,14,k],[x,5,z],5,5,8)
  box([x,3,z-2],[6,5,8],1)
  for i in [-2,0,2]:
   beam([x+i,3,z-5],[x+i,1,z-9],1.45,1.6,6)
  beam([x,12,k+2],[x,16,k+6],1.6,2,1)
 bone('wing_'+side,[s*7,29,-4],'body')
 def pt(x,y):return [s*x,y,round((x-8)*.36-4,2)]
 def spar(x,y,u,v,w,t=0):beam(pt(x,y),pt(u,v),w,w,t)
 spar(7,29,28,39,5,8)
 spar(28,39,44,66,4,1)
 spar(44,66,50,70,3,0)
 spar(50,70,53,66,1.6,6)
 # stepped membranes between radiating spars
 nodes=[(15,23),(28,18),(41,13),(53,22),(65,17),(73,28),(81,24)]
 for i in range(33):
  x=16+i*2
  u,v=next(((a,c) for a,c in zip(nodes,nodes[1:]) if a[0]<=x<=c[0]),(nodes[-2],nodes[-1]))
  low=u[1]+(v[1]-u[1])*(x-u[0])/(v[0]-u[0])
  top=29+(x-7)*.47 if x<28 else 39+(x-28)*1.69 if x<44 else 66-(x-44)*1.14
  box(pt(x,(low+top)/2),[2.08,top-low,1.15],2 if i%7 else 3,(0,-s*20,0))
 for x,y in [(27,18),(41,12),(65,16),(81,23)]:
  beam(np.add(pt(44,66),[0,0,-1]),np.add(pt(x,y),[0,0,-1]),2,2,1)
  spar(x,y,x+1,y-4,1,0)
 spar(44,66,81,24,3,0)
 for x,y,u,v in [(28,39,37,47),(37,47,35,46),(35,46,42,59),(37,47,45,44),(45,44,49,37)]:
  beam(np.add(pt(x,y),[0,0,-2.3]),np.add(pt(u,v),[0,0,-2.3]),.75,.8,5)
tail=[[0,22,14],[0,18,26],[5,12,38],[16,8,46],[29,6,46],[41,5,40],[48,5,29],[49,6,17],[45,8,7],[39,11,1]]
for i,(a,c) in enumerate(zip(tail,tail[1:])):
 bone('tail'+str(i),a,'body' if not i else 'tail'+str(i-1))
 r=10-i
 beam(a,c,r,r,8 if i in (2,6) else 0)
 m=np.mean([a,c],0)
 beam(m,m+[2,5+r*.55,1],1.8,3,1)
bone('tail9',tail[-1],'tail8')
beam(tail[-1],[33,14,-4],1,1,6)
print(len(cubes))
def rotmat(rot):
 a,b,c=np.radians(rot)
 X=np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]])
 Y=np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])
 Z=np.array([[cos(c),-sin(c),0],[sin(c),cos(c),0],[0,0,1]])
 return X@Y@Z
faces={'north':[0,2,3,1],'south':[5,7,6,4],'east':[1,3,7,5],'west':[4,6,2,0],'up':[2,6,7,3],'down':[4,0,1,5]}
els=[]; polys=[]
def group(n):
 p,parent,id=bones[n]
 return dict(name=n,origin=p,rotation=[0]*3,uuid=id,export=True,isOpen=False,children=[g[-1] for g in cubes if g[0]==n]+[group(k) for k,v in bones.items() if v[1]==n])
for n,p,size,t,r,o,id in cubes:
 R=rotmat(r)
 # Euler ZYX
 e=np.degrees([atan2(R[2,1],R[2,2]),asin(np.clip(-R[2,0],-1,1)),atan2(R[1,0],R[0,0])])
 vs=np.array([p+R@((np.array([i%2,i//2%2,i//4])-.5)*size) for i in range(8)])
 u,v=t%4*32,t//4*32
 uv=[u,v,u+32,v+32]
 els.append({'name':n,'type':'cube','from':list(p-size/2),'to':list(p+size/2),'origin':o,'rotation':list(e),'uuid':id,'faces':{f:dict(uv=uv,texture=0) for f in faces}})
 for f,idx in faces.items():
  a=vs[idx]
  norm=np.cross(a[1]-a[0],a[2]-a[0]);norm/=np.linalg.norm(norm)
  polys.append((n,a,norm,t))
from pathlib import Path
out=Path('outputs')
bb=dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),name='Stormveil',resolution=dict(width=128,height=128),elements=els,outliner=[group('body')],textures=[dict(name='stormveil.png',id='0',uuid=uid(),width=128,height=128,uv_width=128,uv_height=128,internal=True,source='data:image/png;base64,'+base64.b64encode(buf.getvalue()).decode())])
(Path('work/dominion/Stormveil.bbmodel')).write_text(json.dumps(bb,default=float))
def render(angle):
 R=rotmat([-12,angle,0])
 W,H=1700,980
 img=np.zeros((H,W,3))
 y,x=np.mgrid[:H,:W]
 img[:]=[12,14,34]+np.exp(-((x-850)**2+(y-480)**2)/520000)[:,:,None]*[97,106,136]
 depth=np.full((H,W),1e8)
 atlas=np.array(tex)[:,:,:3]
 for n,a,norm,t in polys:
  pts=(a-[0,34,10])@R.T*[10,-10,10]+[850,500,0]
  if (R@norm)[2]>=-1e-6:continue
  l,k=np.maximum(np.floor(pts[:,:2].min(0)).astype(int),0)
  h,j=np.minimum(np.ceil(pts[:,:2].max(0)).astype(int)+1,[W,H])
  if h<=l or j<=k:continue
  d1,d2=pts[1]-pts[0],pts[3]-pts[0]
  yy,xx=np.mgrid[k:j,l:h]
  v,u=np.linalg.inv(np.array([d1[:2],d2[:2]]).T)@np.array([xx.ravel()-pts[0,0],yy.ravel()-pts[0,1]])
  z=pts[0,2]+v*d1[2]+u*d2[2]
  mask=(u>=0)&(v>=0)&(u<1)&(v<1)&(z<depth[yy,xx].ravel())
  a1,a2=yy.ravel()[mask],xx.ravel()[mask]
  depth[a1,a2]=z[mask]
  img[a1,a2]=atlas[t//4*32+(v[mask]*32).astype(int),t%4*32+(u[mask]*32).astype(int)]*(1.25 if t in (4,5) else .76+.52*max(0,norm@[-.4,.8,-.5]))
 return Image.fromarray(np.clip(img,0,255).astype('uint8'))
render(31).resize((850,490)).save('work/dominion/check.png')
import struct
binary=io.BytesIO()
def pack(fmt,*v):binary.write(struct.pack('>'+fmt,*v))
pack('i',len(bones))
for name,(pos,parent,id) in bones.items():
 data=[]
 for n,a,norm,t in polys:
  if n!=name:continue
  for vert,(u,v) in zip(a,[(0,1),(0,0),(1,0),(1,1)]):
   data.extend([*(vert/16),(t%4*32+.25+31.5*u)/128,(t//4*32+.25+31.5*v)/128,int(t in (4,5)),*norm])
 pack('H',len(name));binary.write(name.encode())
 pack('i3fi',list(bones).index(parent) if parent else -1,*(np.array(pos)/16),len(data))
 pack(str(len(data))+'f',*data)
from forest import greenModel,vineModel,buf as leafTexture
version=Path('VERSION').read_text(encoding='ascii').strip()
mod=out/f'Draconic-Dominion-26.4.1-NeoForge-{version}.jar'
with zipfile.ZipFile(mod,'w',zipfile.ZIP_DEFLATED) as z:
 z.write('logo.png')
 z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\r\n\r\n')
 z.writestr('META-INF/neoforge.mods.toml',f'''modLoader="javafml"
loaderVersion="[4,)"
license="All Rights Reserved"
[[mods]]
modId="draconic_dominion"
version="{version}"
displayName="Draconic Dominion"
iconFile="logo.png"
bannerFile="logo.png"
iconBlur=true
description="Fourteen dragon species hunt, defend territory and clash across the Overworld, Nether and End. Hatch and ride your own dragon, discover rare variants and infuse weapons and armor with dragon blood."
[[dependencies.draconic_dominion]]
modId="neoforge"
type="required"
versionRange="[26.4.1.7-beta,26.4.2)"
ordering="NONE"
side="BOTH"
[[dependencies.draconic_dominion]]
modId="minecraft"
type="required"
versionRange="[26.4.1]"
ordering="NONE"
side="BOTH"
''')
 z.writestr('stormveil.bin',binary.getvalue())
 z.writestr('assets/draconic_dominion/textures/entity/stormveil.png',buf.getvalue())
 import grave_mesh;grave_mesh.add(z)
 from magma import model,texture
 from granite import model as earthModel,texture as earthTexture,spikes
 from gemmesh import model as gemModel,texture as gemTexture
 z.writestr('glimmerstone.bin',gemModel)
 z.writestr('assets/draconic_dominion/textures/entity/glimmerstone.png',gemTexture)
 from wyrmmesh import model as wyrmModel,texture as wyrmTexture
 z.writestr('nullwyrm.bin',wyrmModel)
 z.writestr('assets/draconic_dominion/textures/entity/nullwyrm.png',wyrmTexture)
 z.writestr('data/draconic_dominion/damage_type/void_breath.json',json.dumps(dict(message_id="draconic_dominion.void_breath",scaling="never",exhaustion=.1)))
 from doommesh import model as doomModel,texture as doomTexture
 z.writestr('doomscale.bin',doomModel)
 z.writestr('assets/draconic_dominion/textures/entity/doomscale.png',doomTexture)
 from dreadmesh import model as dreadModel,texture as dreadTexture
 z.writestr('dreadwing.bin',dreadModel)
 z.writestr('assets/draconic_dominion/textures/entity/dreadwing.png',dreadTexture)
 z.writestr('data/draconic_dominion/damage_type/nightmare.json',json.dumps(dict(message_id="draconic_dominion.nightmare",scaling="never",exhaustion=.1)))
 z.writestr('data/c/tags/damage_type/is_magic.json',json.dumps(dict(replace=False,values=['draconic_dominion:nightmare','draconic_dominion:void_breath'])))
 from bogmesh import model as bogModel,texture as bogTexture
 z.writestr('bogmaw.bin',bogModel)
 z.writestr('assets/draconic_dominion/textures/entity/bogmaw.png',bogTexture)
 for key in ['acid','acid_pool']:
  z.writestr('data/draconic_dominion/damage_type/'+key+'.json',json.dumps(dict(message_id=key,scaling="never",exhaustion=.1)))
 z.writestr('data/c/tags/damage_type/is_acid.json',json.dumps(dict(replace=False,values=['draconic_dominion:acid','draconic_dominion:acid_pool'])))
 z.writestr('data/minecraft/tags/damage_type/bypasses_armor.json',json.dumps(dict(replace=False,values=['draconic_dominion:acid_pool','draconic_dominion:voidrend'])))
 icon=Image.new('RGBA',(18,18))
 pen=ImageDraw.Draw(icon)
 pen.polygon([(9,0),(15,10),(15,14),(12,17),(6,17),(3,14),(3,10)],'#37421c')
 pen.polygon([(9,3),(14,11),(14,13),(11,16),(7,16),(4,13),(4,11)],'#a7cf28')
 pen.line([(9,7),(6,11),(6,13)],'#faffac',2)
 data=io.BytesIO()
 icon.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/mob_effect/corrosion.png',data.getvalue())
 from jungle import model as venomModel,texture as venomTexture
 z.writestr('venomquill.bin',venomModel)
 z.writestr('assets/draconic_dominion/textures/entity/venomquill.png',venomTexture)
 z.writestr('data/minecraft/tags/entity_type/immune_to_poison.json',json.dumps(dict(replace=False,values=['draconic_dominion:venomquill','draconic_dominion:bogmaw'])))
 z.writestr('data/draconic_dominion/damage_type/venom.json',json.dumps(dict(message_id="venom",scaling="when_caused_by_living_non_player",exhaustion=.1)))
 z.writestr('data/c/tags/damage_type/is_poison.json',json.dumps(dict(replace=False,values=['draconic_dominion:venom'])))
 from ocean import model as tideModel,texture as tideTexture
 z.writestr('tidebreaker.bin',tideModel)
 z.writestr('assets/draconic_dominion/textures/entity/tidebreaker.png',tideTexture)
 z.writestr('data/draconic_dominion/damage_type/tidal.json',json.dumps(dict(message_id="tidal",scaling="when_caused_by_living_non_player",exhaustion=.1)))
 z.writestr('data/c/tags/damage_type/is_water.json',json.dumps(dict(replace=False,values=['draconic_dominion:tidal'])))
 from frozen import model as iceModel,texture as iceTexture
 z.writestr('rimefang.bin',iceModel)
 z.writestr('assets/draconic_dominion/textures/entity/rimefang.png',iceTexture)
 z.writestr('data/minecraft/tags/entity_type/immune_to_freezing.json',json.dumps(dict(replace=False,values=['draconic_dominion:rimefang'])))
 from sky import model as skyModel,texture as skyTexture
 z.writestr('galewing.bin',skyModel)
 z.writestr('assets/draconic_dominion/textures/entity/galewing.png',skyTexture)
 z.writestr('stonehorn.bin',earthModel)
 z.writestr('spikes.bin',spikes)
 z.writestr('assets/draconic_dominion/textures/entity/stonehorn.png',earthTexture)
 z.writestr('cindermaw.bin',model)
 z.writestr('assets/draconic_dominion/textures/entity/cindermaw.png',texture)
 z.writestr('briarwood.bin',greenModel)
 z.writestr('vines.bin',vineModel)
 z.writestr('assets/draconic_dominion/textures/entity/briarwood.png',leafTexture.getvalue())
 egg_names={}
 for species,lo,mid,hi,vein in [
  ('storm_dragon','10132f','26396a','5353a4','55eaff'),('briarwood','27321c','446228','86ae37','d6f68e'),
  ('galewing','596787','83bcd0','ceedef','ffffff'),('rimefang','254577','5088be','a2e6ff','f0ffff'),
  ('cindermaw','2d171d','773322','c45d24','ffd248'),('stonehorn','392b26','705040','ac8660','f1c97e'),
  ('tidebreaker','0b294c','005f84','14a9b8','82fff2'),('venomquill','223627','528312','8fb526','ec50ae'),
  ('bogmaw','332822','62502c','85943a','d9ef55'),('dreadwing','100e20','31264e','604377','d496ee'),
  ('doomscale','240e17','5a141d','be2531','59ffe3'),('nullwyrm','160f2a','391e60','6c3c93','fb91ff')]:
  name=species+'_egg'
  egg_names['block.draconic_dominion.'+name]=('Stormveil' if species=='storm_dragon' else species.title())+' Dragon Egg'
  tex=Image.new('RGB',(16,16))
  rng=random.Random(name)
  for y in range(16):
   for x in range(16):
    k=((x+2*(y//2))%8)
    col=vein if k==1 and y%4==1 or (x,y) in [(7,2),(8,2),(8,3),(8,4),(9,4)] else [hi,mid,mid,lo][max(0,min(3,int(y/6+rng.random()+(.8 if k==0 else -.3))))]
    tex.putpixel((x,y),tuple(bytes.fromhex(col)))
  buf=io.BytesIO();tex.save(buf,'PNG')
  z.writestr('assets/draconic_dominion/textures/block/'+name+'.png',buf.getvalue())
  model='draconic_dominion:block/'+name
  def write_json(path,obj):z.writestr(path+'.json',json.dumps(obj))
  write_json('assets/draconic_dominion/blockstates/'+name,{'variants':{'':{'model':model}}})
  parts=[{'from':[a,b,a],'to':[16-a,c,16-a],'faces':{face:{'texture':'#shell'} for face in ['up','down','north','south','west','east']}} for a,b,c in [(4,0,1),(3,1,3),(2,3,8),(3,8,11),(4,11,13),(5,13,15),(6,15,16)]]
  write_json('assets/draconic_dominion/models/block/'+name,{'parent':'minecraft:block/block','textures':{'shell':model,'particle':model},'elements':parts})
  write_json('assets/draconic_dominion/items/'+name,{'model':{'type':'minecraft:model','model':model}})
  write_json('data/draconic_dominion/loot_table/blocks/'+name,{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'draconic_dominion:'+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
 z.writestr('assets/draconic_dominion/lang/en_us.json',json.dumps({**egg_names,'entity.draconic_dominion.glimmerstone':'Glimmerstone Dragon','item.draconic_dominion.glimmerstone_spawn_egg':'Large Glimmerstone Dragon Spawn Egg','entity.draconic_dominion.nullwyrm':'Nullwyrm Dragon','item.draconic_dominion.nullwyrm_spawn_egg':'Large Nullwyrm Dragon Spawn Egg','death.attack.draconic_dominion.void_breath':'%1$s was swallowed by the void breath of %2$s','entity.draconic_dominion.doomscale':'Doomscale Dragon','item.draconic_dominion.doomscale_spawn_egg':'Large Doomscale Dragon Spawn Egg','entity.draconic_dominion.soul_fireball':'Soul Fireball','entity.draconic_dominion.dreadwing':'Dreadwing Dragon','item.draconic_dominion.dreadwing_spawn_egg':'Large Dreadwing Dragon Spawn Egg','death.attack.draconic_dominion.nightmare':'%1$s was lost in a nightmare woven by %2$s','entity.draconic_dominion.bogmaw':'Bogmaw Dragon','item.draconic_dominion.bogmaw_spawn_egg':'Small Bogmaw Dragon Spawn Egg','effect.draconic_dominion.corrosion':'Corrosion','entity.draconic_dominion.acid_pool':'Acid Puddle','death.attack.acid':'%1$s was dissolved by %2$s','death.attack.acid_pool':'%1$s stepped in acid from %2$s','entity.draconic_dominion.venomquill':'Venomquill Dragon','death.attack.venom':'%1$s was poisoned by %2$s','item.draconic_dominion.venomquill_spawn_egg':'Small Venomquill Dragon Spawn Egg','entity.draconic_dominion.tidebreaker':'Tidebreaker Dragon','entity.draconic_dominion.whirlpool':'Whirlpool','death.attack.tidal':'%1$s was swept away by %2$s','item.draconic_dominion.tidebreaker_spawn_egg':'Large Tidebreaker Dragon Spawn Egg','entity.draconic_dominion.rimefang':'Rimefang Dragon','item.draconic_dominion.rimefang_spawn_egg':'Large Rimefang Dragon Spawn Egg','entity.draconic_dominion.galewing':'Galewing Dragon','entity.draconic_dominion.tornado':'Galewing Tornado','item.draconic_dominion.galewing_spawn_egg':'Large Galewing Dragon Spawn Egg','entity.draconic_dominion.stonehorn':'Stonehorn Dragon','entity.draconic_dominion.stone_spikes':'Stone Spikes','item.draconic_dominion.stonehorn_spawn_egg':'Large Stonehorn Dragon Spawn Egg','item.draconic_dominion.tier_egg':'%s %s Spawn Egg','entity.draconic_dominion.cindermaw':'Cindermaw Dragon','item.draconic_dominion.cindermaw_spawn_egg':'Large Cindermaw Dragon Spawn Egg','entity.draconic_dominion.briarwood':'Briarwood Dragon','entity.draconic_dominion.spiked_vines':'Spiked Vines','item.draconic_dominion.briarwood_spawn_egg':'Large Briarwood Dragon Spawn Egg','entity.draconic_dominion.storm_dragon':'Storm Dragon','item.draconic_dominion.storm_dragon_spawn_egg':'Large Storm Dragon Spawn Egg'}))
 flash=io.BytesIO()
 Image.new('RGBA',(4,4),'white').save(flash,'PNG')
 z.writestr('assets/draconic_dominion/textures/entity/arc.png',flash.getvalue())
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#08091c')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#35295c')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#7960a2')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#40eaff')
 d.line([(7,10),(10,9),(12,6)],'#3aafff')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/storm_dragon_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/storm_dragon_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/storm_dragon_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/storm_dragon_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/storm_dragon_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#281d14')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#37623d')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#85b444')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#ffcc52')
 d.line([(7,10),(10,9),(12,6)],'#aecf4a')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/briarwood_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/briarwood_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/briarwood_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/briarwood_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/briarwood_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#20121d')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#9e1c28')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#e44928')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#ff9811')
 d.line([(7,10),(10,9),(12,6)],'#fff582')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/cindermaw_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/cindermaw_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/cindermaw_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/cindermaw_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/cindermaw_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#232327')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#815531')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#d4a064')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#18c4a5')
 d.line([(7,10),(10,9),(12,6)],'#62fbdb')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/stonehorn_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/stonehorn_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/stonehorn_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/stonehorn_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/stonehorn_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#164665')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#58c6bb')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#e7fff9')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#fffaf1')
 d.line([(7,10),(10,9),(12,6)],'#ffcf65')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/galewing_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/galewing_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/galewing_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/galewing_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/galewing_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#141d42')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#365ca9')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#87cfff')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#fffaf1')
 d.line([(7,10),(10,9),(12,6)],'#4deaff')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/rimefang_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/rimefang_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/rimefang_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/rimefang_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/rimefang_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#06233d')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#026990')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#40eac6')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#ffc459')
 d.line([(7,10),(10,9),(12,6)],'#89fff2')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/tidebreaker_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/tidebreaker_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/tidebreaker_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/tidebreaker_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/tidebreaker_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#191835')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#55a628')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#c5ff21')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#77249f')
 d.line([(7,10),(10,9),(12,6)],'#ff9025')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/venomquill_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/venomquill_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/venomquill_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/venomquill_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/venomquill_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#191f15')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#525a32')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#98a557')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#332a22')
 d.line([(7,10),(10,9),(12,6)],'#d7ec58')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/bogmaw_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/bogmaw_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/bogmaw_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/bogmaw_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/bogmaw_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#0e0b17')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#392450')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#827398')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#dfd3c2')
 d.line([(7,10),(10,9),(12,6)],'#44ffda')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/dreadwing_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/dreadwing_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/dreadwing_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/dreadwing_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/dreadwing_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#090916')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#242433')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#a31f36')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#e7ad34')
 d.line([(7,10),(10,9),(12,6)],'#25edff')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/doomscale_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/doomscale_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/doomscale_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/doomscale_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/doomscale_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#100920')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#382158')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#917acc')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#f0e8cb')
 d.line([(7,10),(10,9),(12,6)],'#ea65ff')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/nullwyrm_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/nullwyrm_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/nullwyrm_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/nullwyrm_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/nullwyrm_spawn_egg"}}')
 egg=Image.new('RGBA',(16,16))
 d=ImageDraw.Draw(egg)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#214b65')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(5,13),(3,11),(4,6)],'#56b8aa')
 d.polygon([(6,2),(8,2),(6,7),(4,9),(4,6)],'#bcf8d6')
 d.line([(9,2),(6,8),(9,7),(6,13)],'#fdd49e')
 d.line([(7,10),(10,9),(12,6)],'#e58bed')
 data=io.BytesIO()
 egg.save(data,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/glimmerstone_spawn_egg.png',data.getvalue())
 z.writestr('assets/draconic_dominion/items/glimmerstone_spawn_egg.json','{"model":{"type":"minecraft:model","model":"draconic_dominion:item/glimmerstone_spawn_egg"}}')
 z.writestr('assets/draconic_dominion/models/item/glimmerstone_spawn_egg.json','{"parent":"minecraft:item/generated","textures":{"layer0":"draconic_dominion:item/glimmerstone_spawn_egg"}}')
 for path in Path('work/dominion/classes').rglob('*.class'):z.write(path,path.relative_to('work/dominion/classes'))

# Bake material palettes from each species' authored color atlas.
with zipfile.ZipFile(mod,'a',zipfile.ZIP_DEFLATED) as skins:
 for species in 'stormveil gravecrest glimmerstone briarwood stonehorn cindermaw galewing rimefang tidebreaker venomquill bogmaw dreadwing doomscale nullwyrm'.split():
  path='assets/draconic_dominion/textures/entity/'+species
  base=np.array(Image.open(io.BytesIO(skins.read(path+'.png'))).convert('RGBA'))
  h,w,_=base.shape
  rgb=base[:,:,:3].astype(float)
  lum=rgb@np.array([.26,.61,.13])/255
  y,x=np.mgrid[0:h,0:w]
  def write_skin(label,pixels):
   data=io.BytesIO()
   Image.fromarray(np.clip(pixels,0,255).astype('uint8')).save(data,'PNG')
   skins.writestr(path+'_'+label+'.png',data.getvalue())
  for name,stops in {
   'albino':['865972','d69fa6','f5daca','fff6ec','ffffff'],
   'melanistic':['04050b','10101d','242439','454561','9894b9'],
   'metallic':['42211d','a15a24','e29b39','ffeda3','fffbe6'],
   'iridescent':['201540','444590','43b7bd','badfec','ffe2fa']}.items():
   tone=lum
   if name=='metallic':tone=np.clip(lum+.18*np.maximum(0,np.cos((x+y*.5)*.51))**6,0,1)
   if name=='iridescent':tone=np.clip(lum+.12*np.sin(.28*x+.18*y),0,1)
   colors=np.array([list(bytes.fromhex(s)) for s in stops])
   vals=np.stack([np.interp(tone,[0,.16,.35,.63,1],col) for col in colors.T],axis=2)
   if name=='albino':vals[(lum>.59)&(rgb.max(2)-rgb.min(2)>75)]=[255,80,110]
   if name=='melanistic':vals[lum>.72]=rgb[lum>.72]*.83
   write_skin(name,np.dstack([vals,base[:,:,3]]))
  # Extra half of each atlas is reserved for the local-space wing design or contrasting irises.
  detail=base.copy();detail[:,:,:3]=[34,202,255];detail[:,w//2:,:3]=[255,130,22];detail[:,:,3]=255
  detail[:,:,:3]=np.clip(detail[:,:,:3].astype(float)*(.82+.38*lum[:,:,None]),0,255)
  write_skin('heterochromia',np.concatenate([base,detail],axis=1))
  u=x/w;v=y/h
  phase=np.sin(u*8+v*3)*.04
  rim=np.abs(v-(.54-.24*u+phase))
  wing=detail.copy()
  wing[:,:,:3]=np.array([22,27,65])+np.sin(u*24+v*12)[:,:,None]*8+np.array([45,48,87])*v[:,:,None]
  wing[rim<.055,:3]=[66,158,192]
  wing[(rim<.018)|((rim>.087)&(rim<.102)),:3]=[251,204,109]
  for a,b,r in [(.31,.53,.085),(.55,.37,.123),(.79,.28,.078)]:
   dist=np.abs((u-a)/r)**.7+np.abs((v-b)/r)**.7
   for edge,col in [(1.24,[14,13,47]),(1,[255,211,120]),(.76,[66,155,202]),(.5,[20,24,60]),(.22,[241,255,254])]:
    wing[dist<edge,:3]=col
  rng=np.random.default_rng(293)
  wing[rng.random((h,w))<.014,:3]=[233,251,255]
  write_skin('starwing',np.concatenate([base,wing],axis=1))
import blood_assets;blood_assets.add(mod)
assert zipfile.ZipFile(mod).testzip()==None
with zipfile.ZipFile(out/f'Draconic-Dominion-26.4.1-{version}-source.zip','w',zipfile.ZIP_DEFLATED) as z:
 z.write('VERSION')
 z.write('logo.png')
 for f in list(Path('work/dominion').glob('*.java'))+[Path('work/dominion/forest.py'),Path('work/dominion/gemmesh.py'),Path('work/dominion/Glimmerstone.bbmodel'),Path('work/dominion/wyrmmesh.py'),Path('work/dominion/Nullwyrm.bbmodel'),Path('work/dominion/doommesh.py'),Path('work/dominion/Doomscale.bbmodel'),Path('work/dominion/dreadmesh.py'),Path('work/dominion/Dreadwing.bbmodel'),Path('work/dominion/bogmesh.py'),Path('work/dominion/Bogmaw.bbmodel'),Path('work/dominion/jungle.py'),Path('work/dominion/Venomquill.bbmodel'),Path('work/dominion/ocean.py'),Path('work/dominion/Tidebreaker.bbmodel'),Path('work/dominion/frozen.py'),Path('work/dominion/Rimefang.bbmodel'),Path('work/dominion/sky.py'),Path('work/dominion/Galewing.bbmodel'),Path('work/dominion/granite.py'),Path('work/dominion/Stonehorn-Wide.bbmodel'),Path('work/dominion/magma.py'),Path('work/dominion/Cindermaw.bbmodel'),Path('work/dominion/grave_mesh.py'),Path('work/dominion/Gravecrest-V2.bbmodel'),Path('work/dominion/weapon_assets.py'),Path('work/dominion/blood_assets.py'),Path('work/dominion/build.py')]:z.write(f)
 z.writestr('README.txt',f'Draconic Dominion {version}. Compile the Java files except Test.java, BiomeTest.java and Routes.java in work/dominion against NeoForge 26.4.1.7-beta for Minecraft 26.4.1 using JDK 25 with -proc:none -d work/dominion/classes. Create outputs/ and run python work/dominion/build.py with Pillow and numpy. Tests require the assembled JAR and Minecraft dependencies on the classpath.')
