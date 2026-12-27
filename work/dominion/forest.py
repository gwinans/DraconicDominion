import numpy as np, math, random, io, base64,json,uuid,zipfile
from PIL import Image, ImageDraw,ImageFilter
from math import *
random.seed(8)
from pathlib import Path
from PIL import ImageFont
out=Path('work/dominion')
pal=['153a30 24553a 387345 548a43 79a34a','285232 407238 638e38 89ae40 abc94f','60622c 858732 a4aa39 c5c951 e2db70','33231e 4d3022 69432c 885c38 a67845','5c3a27 815132 a16b40 c18c51 e4b873','866137 a27a42 c99d56 e3c479 f9de97','0e2620 122e27 173b2d 235239 31633b','121912 151e17 1b2117 1f2519 23341e','b14e10 f88715 ffb722 ffe050 fff9b1','633519 93461e bc6325 df9233 fcc556','285a3c 367344 50964c 76b652 9ccc60','223e2c 325d36 45773d 5e9246 83ac45','344415 506121 717e26 96a038 bec749','254230 32563a 49673b 6a874b 89a65c','68412e 916441 b28253 cfab71 e5c993','87682c af8f42 d7be6b f7df93 fff6c5']
tex=Image.new('RGB',(128,128))
for t,colors in enumerate(pal):
 p=colors.split()
 im=Image.new('RGB',(16,16))
 for x in range(16):
  for y in range(16):
   c=2
   if t in [3,4,14]:
    c=[1,3,3,2,0,1,2,3,2,1,1,0,2,2,3,2][(x+(y//7 if x in [4,5,9,10] else 0))%16]+random.choice([-1,0,0,0,1])
   elif t in [0,6,13,5]:
    k=(x+(y//4%2)*2)%5;c=[3,2,2,0][(y-(1 if k in (1,2,3) else 0))%4]
   elif t in [1,2,10,11,12]:
    c=1+int(x<8)+int((y+abs(x-8))%6==0)+int(x in [7,8])
    if random.random()<.12:c+=1
   else:c=2+int(y<6)-int(y>12)
   if x==0 or y==0:c+=1
   if x==15 or y==15:c-=1
   im.putpixel((x,y),tuple(bytes.fromhex(p[min(4,max(0,c))])))
 tex.paste(im.resize((32,32),Image.Resampling.NEAREST),(t%4*32,t//4*32))
tex.save(out/'Briarwood.png')
buf=io.BytesIO();tex.save(buf,'PNG')
def uid():return str(uuid.UUID(int=random.getrandbits(128),version=4))
bones={};cubes=[]
def bone(name,pos,parent=None):
 global b
 b=name;bones[b]=(pos,parent,uid())
def rotmat(rot):
 a,b,c=np.radians(rot)
 X=np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]])
 Y=np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])
 Z=np.array([[cos(c),-sin(c),0],[sin(c),cos(c),0],[0,0,1]])
 return X@Y@Z
def box(p,size,t=0,r=(0,0,0)):
 cubes.append((b,np.array(p),np.array(size),t,rotmat(r) if np.shape(r)!=(3,3) else r,list(p),uid()))
def norm(v):return np.array(v)/np.linalg.norm(v)
def frame(a,z,face):
 v=norm(np.subtract(z,a));w=norm(np.cross(v,face))
 return np.array([w,v,np.cross(w,v)]).T
def beam(a,z,w,d,t=3):
 v=norm(np.subtract(z,a))
 box(np.mean([a,z],0),(w,math.dist(a,z)+.22,d),t,frame(a,z,[0,0,1] if abs(v[2])<.95 else [0,1,0]))
def leaf(a,z,w,t,face=(0,0,-1),th=.85):
 R=frame(a,z,face)
 l=math.dist(a,z)
 steps=[(.0,.21,.48),(.21,.68,1),(.68,.86,.65),(.86,1,.28)] if w>=7 else [(0,.74,1),(.74,1,.48)]
 for lo,hi,k in steps:
  box(a+R[:,1]*l*(lo+hi)/2,(w*k,l*(hi-lo)+.06,th),t,R)
 if w>=6:box(a+R[:,1]*l*.42+R[:,2]*th*.51,(w*.084,l*.84,.19),2 if t!=2 else 5,R)
def tuft(a,dirs,face=(0,0,-1)):
 for i,v in enumerate(dirs):
  leaf(a,np.add(a,v),math.dist((0,0,0),v)*.47,[11,1,2,10][i%4],face)
bone('body',[0,23,0])
box([0,21,4],[20,17,32],0,(-6,0,0))
box([0,23,-8],[22,20,17],0)
box([0,21,16],[19,17,15],13)
box([0,15,0],[15,7,24],5,(-7,0,0))
for j in range(4):
 box([0,16+j*4,-16.4-j*.35],[13-j,4.5,3.2],5,(-14,0,0))
for j in range(7):
 z=-6+j*4
 beam([0,31-j*.6,z],[0,37-j*.9,z+4],2.7,3,4)
bone('neck',[0,29,-11],'body')
for i,(y,z,w) in enumerate([(31,-13,15),(37,-16,13),(42,-19,12)]):
 box([0,y,z],[w,9,w],0,(-24,0,0))
 box([0,y-1,z-w*.5],[w*.72,5,2.6],5,(-22,0,0))
 for s in [-1,1]:
  leaf([s*w*.4,y+3,z-3],[s*(w*.65+1),y-5,z+5],5.6,[11,10,1][i],(s,.2,-.5))
bone('head',[0,44,-20],'neck')
box([0,46,-24],[16,12,15],0)
box([0,44.6,-34],[12,6,10],13,(-5,0,0))
box([0,44,-39],[11.6,5.5,3],6)
box([0,41,-33],[11,1.6,13],7)
box([0,48,-32],[7,3,7],1,(-15,0,0))
for s in [-1,1]:
 box([s*3.5,45.35,-40.57],[2.1,1.55,.45],7)
 box([s*7.2,47.45,-33.42],[.7,2.1,.28],7)
 box([s*8.7,48,-32.1],[.2,.68,.66],15)
 box([s*3.5,46.9,-38.6],[2,.6,2.7],7)
 box([s*7,47,-30],[2.6,3.6,5.6],6,(-12,0,0))
 box([s*7.12,47.1,-31.1],[2.85,2.9,4.55],8,(-12,0,0))
 box([s*8.58,47.2,-31.35],[.24,2.6,1.15],7)
 box([s*7.3,49.4,-29.7],[3.9,2,9],1,(-17,0,0))
 for j in range(2):box([s*5.95,40.4,-33.6-j*3],[1.15,3.1-j*.75,1.45],15)
 # forked crown
 def pt(x,y,z):return [s*x,y,z]
 for a,c,w,t in [((5,50,-22),(10,56,-16),4.2,3),((10,56,-16),(13,62,-9),3.25,4),((13,62,-9),(14,67,-6),1.7,5),((10,56,-16),(10,63,-18),2.35,4),((10,63,-18),(9,66,-19),1.25,5),((12,60,-11),(18,62,-12),2.2,4),((18,62,-12),(20,66,-14),1.25,5)]:
  beam(pt(*a),pt(*c),w,w,t)
 tuft(pt(13,61,-10),[(s*6,0,4),(s*4,5,3),(-s*3,3,3)])
 tuft(pt(10,59,-17),[(s*5,2,-2),(-s*4,2,-1)])
 for j in range(4):
  leaf(pt(6,49-j*1.8,-25),pt(13+j,55-j*5,-12-j*1.8),6.6,[1,11,10,12][j],(s,.3,-.8),1.45)
 for j in range(3):
  box(pt(8.45,44.8-j*.4,-28+j*2),[.65,.8,.95],2)
 tuft(pt(4,51,-24),[(s*4,3,6),(s*1,5,6),(-s*3,3,5)])
bone('jaw',[0,41,-25],'head')
box([0,39.9,-32.4],[11.3,2.6,14.5],5)
for s in [-1,1]:
 beam([s*4,40,-37],[s*6,38,-30],1.4,1.4,4)

for s,side in [(-1,'left'),(1,'right')]:
 for rear in [False,True]:
  x=s*10;z=15 if rear else -10
  bone(('haunch_' if rear else 'shoulder_')+side,[x,23,z],'body')
  k=z+(-5 if rear else 4)
  beam([x,24,z],[x+s,13,k],10 if rear else 8,11 if rear else 9,3)
  box([x+s,23,z],[10.8,8,12],11,(-8,0,0))
  for j in range(3):
   leaf([x+s*4.3,26,z-4+j*4],[x+s*6,17+j%2*2,z-2+j*4],4,[1,2,10][j],(s,.25,0))
  bone(('ankle_' if rear else 'wrist_')+side,[x+s,13,k],('haunch_' if rear else 'shoulder_')+side)
  beam([x+s,15,k],[x+s*2,4,z],6.8,7,3)
  beam([x+s*4,15,k-1],[x+s*5.5,4,z-1],2.3,3,4)
  box([x+s*2,3.6,z-1],[8,5,8],3)
  for i in [-1,0,1]:
   a=[x+s*2+i*2.7,5,z-3];c=[a[0]+i*1.35,2,z-8+abs(i)]
   beam(a,c,2.45,2.7,4)
   beam(c,[c[0]+i*.55,1,z-10+abs(i)],1.6,1.4,14)
  beam([x+s*4,9,z],[x+s*7.1,1,z+4],2,2,4)
  tuft([x+s*4,13,k-2],[(s*4,1,5),(s*3,4,2),(s*3,1,-3)],(s,.1,-.5))
 bone('canopy_'+side,[s*7,29,-4],'body')
 def wing(x,y,off=0):return [s*x,y,(x-7)*.64-4+off]
 face=[s*.64,0,-1]
 for a,c,w in [((7,29),(26,41),5),((26,41),(37,60),4),((37,60),(48,59),3.5),((48,59),(65,46),2.5),((65,46),(76,34),1.6)]:
  beam(wing(*a),wing(*c),w,w,3)
 for j,(x,y) in enumerate([(23,19),(31,17),(41,16),(52,20),(62,21),(71,21),(79,29)]):
  u=[25,31,37,40,46,52,58][j]
  v=[41,49,57,58,57,53,49][j]
  leaf(wing(u,v,1.7+.6*(j%2)),wing(x,y,1.7+.6*(j%2)),13.8,[11,0,11,10,11,1,10][j],face,1.3)
 for j,(x,y) in enumerate([(26,29),(35,26),(44,25),(54,27),(64,31),(73,34)]):
  u=[24,30,36,41,48,55][j];v=[39,49,57,59,57,52][j]
  leaf(wing(u,v,-.65*(j%2)),wing(x,y,-.65*(j%2)),12,[1,10,1,11,10,1][j],face,1.3)
 for j in range(6):
  x=30+5*j;y=58-abs(39-x)*.75
  leaf(wing(x,y,-1.6),wing(x+7,y-13,-1.6),7.2,[12,1,2,1,12,1][j],face)
 beam(wing(37,59),wing(41,65),2.8,2.8,4)
 beam(wing(41,65),wing(46,68),1.45,1.45,5)
 tuft(wing(41,64),[(s*7,1,4),(s*1,6,1),(-s*4,2,-2)],face)
 for j in range(3):
  leaf(wing(17+j*4,36+j*2,-2),wing(21+j*4,26+j*2,-3),6,[1,12,2][j],face)
 # shoulder rosette
 bone('mantle_'+side,[s*9,30,-9],'body')
 for j in range(6):
  a=[s*8,31,-13+j*2]
  leaf(a,[s*(17+sin(j)*2),22+j*1.45,-14+j*3],7,[10,1,11,2,1,10][j],(s,.8,-.4),1.5)
 for j in range(3):
  a=[s*11,32,-10+j*4]
  beam(a,np.add(a,[0,2,0]),.9,.9,5)
  box(np.add(a,[0,2+j*.25,0]),[3.8-j*.4,1.6,3.7-j*.4],9)
tail=[[0,21,20],[0,18,31],[3,13,42],[10,9,52],[22,6,57],[35,5,55],[45,5,48],[51,6,38],[52,7,28],[50,8,20]]
for j,(a,c) in enumerate(zip(tail,tail[1:])):
 bone('tail'+str(j),a,'body' if j==0 else 'tail'+str(j-1))
 w=12-j*1.09
 beam(a,c,w,w,0 if j<4 else 3)
 mid=np.mean([a,c],0)+[0,w*.42,0]
 for sign in [-1,1]:
  leaf(mid,mid+norm(np.subtract(c,a))*6+[sign*(5-j*.22),3,0],4.5,[1,10,12][j%3],(0,1,0))
tuft(tail[-1],[(6,1,-8),(0,4,-13),(-6,1,-8),(3,6,-5)],(0,1,.5))

import struct
def writeModel():
 binary=io.BytesIO()
 def pack(fmt,*v):binary.write(struct.pack('>'+fmt,*v))
 pack('i',len(bones))
 for name,(pos,parent,id) in bones.items():
  data=[]
  for n,p,size,t,R,o,id in cubes:
   if n!=name:continue
   vs=np.array([p+R@((np.array([i%2,i//2%2,i//4])-.5)*size) for i in range(8)])
   for idx in [[0,2,3,1],[5,7,6,4],[1,3,7,5],[4,6,2,0],[2,6,7,3],[4,0,1,5]]:
    a=vs[idx]
    normal=norm(np.cross(a[1]-a[0],a[2]-a[0]))
    for vert,(u,v) in zip(a,[(0,1),(0,0),(1,0),(1,1)]):
     data.extend([*(vert/16),(t%4*32+.25+31.5*u)/128,(t//4*32+.25+31.5*v)/128,int(t==8),*normal])
  anim=name.replace('canopy_','wing_').replace('shoulder_','fore_').replace('haunch_','hind_')
  pack('H',len(anim));binary.write(anim.encode())
  pack('i3fi',list(bones).index(parent) if parent else -1,*(np.array(pos)/16),len(data))
  pack(str(len(data))+'f',*data)
 print(len(bones),len(cubes))
 return binary.getvalue()
greenModel=writeModel()
bones={};cubes=[]
bone('roots',[0,0,0])
for j in range(5):
 a=2*pi*j/5
 def radial(angle,r,h):return np.array([cos(angle)*r,h,sin(angle)*r])
 high=[28,34,23,30,25][j]
 pts=[radial(a,7,-.3),radial(a+.22,11,high*.38),radial(a+.64,9,high*.76),radial(a+.87,6,high)]
 for i in range(3):
  beam(pts[i],pts[i+1],3-i*.6,3-i*.6,[0,11,1][i])
  mid=(pts[i]+pts[i+1])*.5
  tip=mid+radial(a+.35+i*.18,(-1 if i%2 else 1)*4.5,3.8)
  beam(mid,tip,1.6,1.6,5)
  beam(tip,tip+(tip-mid)*.47,.75,.75,15)
 beam(pts[3],pts[3]+radial(a+.87,-3,5),1,1,15)
 leaf(pts[1],pts[1]+radial(a+.87,5,6),4,2,(0,1,0))
vineModel=writeModel()
