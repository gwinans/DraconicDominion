from pathlib import Path
import numpy as np,math,json,io,struct,base64
from PIL import Image,ImageDraw
from math import *
def add(z):
 root=Path(__file__).parent
 bb=json.loads((root/'Gravecrest-V2.bbmodel').read_text())
 z.writestr('assets/draconic_dominion/textures/entity/gravecrest.png',base64.b64decode(bb['textures'][0]['source'].split(',')[1]))
 pieces={e['uuid']:e for e in bb['elements']}
 def parse(group,parent=-1):
  index=len(records)
  records.append((group['name'],parent,group['origin'],[pieces[c] for c in group['children'] if isinstance(c,str)]))
  for c in group['children']:
   if isinstance(c,dict):parse(c,index)
 def export(name):
  stream=io.BytesIO()
  def pack(fmt,*values):stream.write(struct.pack('>'+fmt,*values))
  pack('i',len(records))
  for n,parent,pos,parts in records:
   data=[]
   for part in parts:
    low,hi,pivot=[np.array(part[key]) for key in ['from','to','origin']]
    a,b,c=np.radians(part['rotation'])
    X=np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]])
    Y=np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])
    Z=np.array([[cos(c),-sin(c),0],[sin(c),cos(c),0],[0,0,1]])
    R=Z@Y@X
    vs=np.array([pivot+R@(low-pivot+np.array([i%2,i//2%2,i//4])*(hi-low)) for i in range(8)])
    x,y=part['faces']['up']['uv'][:2]
    for idx in [[0,2,3,1],[5,7,6,4],[1,3,7,5],[4,6,2,0],[2,6,7,3],[4,0,1,5]]:
     face=vs[idx]
     normal=np.cross(face[1]-face[0],face[2]-face[0]);normal/=np.linalg.norm(normal)
     for vert,(u,v) in zip(face,[(0,1),(0,0),(1,0),(1,1)]):
      data.extend([*(vert/16),(x+.25+31.5*u)/128,(y+.25+31.5*v)/128,int(y==32 and x<64),*normal])
   pack('H',len(n));stream.write(n.encode());pack('i3fi',parent,*(np.array(pos)/16),len(data));pack(str(len(data))+'f',*data)
  z.writestr(name+'.bin',stream.getvalue())
 records=[]
 parse(bb['outliner'][0])
 export('gravecrest')
 def part(pos,size,t=0,rot=(0,0,0)):
  parts.append({'from':np.array(pos)-np.array(size)/2,'to':np.array(pos)+np.array(size)/2,'origin':pos,'rotation':rot,'faces':{'up':{'uv':[t%4*32,t//4*32]}}})
 parts=[];records=[('palm',-1,[0,0,0],parts)]
 for s in (-1,1):
  part([s*1.8,4,0],[2.6,10,3],8,(0,0,-s*6))
 part([0,10,0],[8,6,3]);part([0,10,-1.6],[2,2,.6],4,(0,0,45))
 for i in range(4):
  x=(i-1.5)*2.5;h=5.7-abs(i-1.4)
  part([x,13+h/2,0],[1.6,h,1.9],0,(0,0,-x*2))
  part([x*1.2,13+h+.95,-1.1],[1.4,3.5,1.5],9,(-42,0,0))
  part([x*1.2,13+h+2,-3],[1.1,1.1,2.4],1)
 part([-5,11,-1],[2,5,2],0,(-28,0,45));part([-6,13,-3],[1.6,4,1.6],8,(-60,0,0))
 export('grave_hand')
 parts=[];records=[('fragment',-1,[0,0,0],parts)]
 part([0,0,0],[2.8,13,2.8]);part([0,6,0],[3.6,2.2,3.6],8)
 for s in [-1,1]:part([s*1.5,-6,0],[2.7,3.6,3.6],9)
 part([0,0,0],[3,1.6,3],4)
 export('bone_shard')
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 d.polygon([(6,1),(9,1),(12,5),(13,9),(13,12),(10,14),(5,14),(2,12),(2,9),(3,5)],'#4c433a')
 d.polygon([(6,2),(9,2),(12,7),(12,12),(9,13),(4,12),(3,8)],'#c2ab89')
 d.polygon([(6,2),(8,2),(6,8),(4,10),(4,6)],'#f5e8c3')
 d.rectangle((5,7,11,10),'#342f31');d.rectangle((6,8,7,8),'#45ecd7');d.rectangle((9,8,10,8),'#45ecd7')
 d.line((8,7,8,10),'#efddbd')
 buf=io.BytesIO();im.save(buf,'PNG')
 z.writestr('assets/draconic_dominion/textures/item/gravecrest_spawn_egg.png',buf.getvalue())
 z.writestr('assets/draconic_dominion/items/gravecrest_spawn_egg.json',json.dumps({'model':{'type':'minecraft:model','model':'draconic_dominion:item/gravecrest_spawn_egg'}}))
 z.writestr('assets/draconic_dominion/models/item/gravecrest_spawn_egg.json',json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'draconic_dominion:item/gravecrest_spawn_egg'}}))
