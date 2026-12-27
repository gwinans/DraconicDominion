from pathlib import Path
import base64,json,numpy as np,struct,io
from math import sin,cos
bb=json.loads(Path(__file__).with_name('Stonehorn-Wide.bbmodel').read_text())
texture=base64.b64decode(bb['textures'][0]['source'].split(',')[1])
cubes={e['uuid']:e for e in bb['elements']}
bones=[]
def visit(group,parent):
 index=len(bones)
 bones.append((group,parent))
 for child in group['children']:
  if isinstance(child,dict):visit(child,index)
visit(bb['outliner'][0],-1)
binary=io.BytesIO()
def pack(fmt,*values):binary.write(struct.pack('>'+fmt,*values))
pack('i',len(bones))
for group,parent in bones:
 data=[]
 for key in group['children']:
  if isinstance(key,dict):continue
  e=cubes.pop(key)
  a,b,c=np.radians(e['rotation'])
  R=np.array([[cos(c),-sin(c),0],[sin(c),cos(c),0],[0,0,1]])@np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])@np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]])
  p=np.array(e['origin'])
  vs=np.array([p+R@(np.where([i&1,i&2,i&4],e['to'],e['from'])-p) for i in range(8)])
  for face,idx in dict(north=[0,2,3,1],south=[5,7,6,4],east=[1,3,7,5],west=[4,6,2,0],up=[2,6,7,3],down=[4,0,1,5]).items():
   pts=vs[idx]
   normal=np.cross(pts[1]-pts[0],pts[2]-pts[0])
   normal/=np.linalg.norm(normal)
   x,y,x2,y2=e['faces'][face]['uv']
   glow=int((y//32*4+x//32) in (4,5,15))
   for vert,(u,v) in zip(pts,[(0,1),(0,0),(1,0),(1,1)]):
    data.extend([*(vert/16),(x+.25+(x2-x-.5)*u)/128,(y+.25+(y2-y-.5)*v)/128,glow,*normal])
 name=group['name'].encode()
 pack('H',len(name));binary.write(name)
 pack('i3fi',parent,*(np.array(group['origin'])/16),len(data))
 pack(str(len(data))+'f',*data)
assert not cubes
model=binary.getvalue()

# A one-bone cluster of basalt columns with a turquoise seam and sandstone points.
parts=[]
for x,z,h,w,tilt in [(0,0,41,12,0),(8,4,26,6,-11),(-8,3,29,7,13),(2,-8,19,6,-6)]:
 for lo,hi,k,mat in [(0,.24,1,1),(.24,.51,.82,3),(.51,.57,.76,4),(.57,.78,.66,1),(.78,.92,.44,3),(.92,1,.22,6)]:
  r=w*k/2
  parts.append(dict(uuid=str(len(parts)),origin=[x,0,z],rotation=[-4,0,tilt],**{'from':[x-r,lo*h,z-r],'to':[x+r,hi*h,z+r]},faces={f:dict(uv=[mat%4*32,mat//4*32,mat%4*32+32,mat//4*32+32]) for f in ['north','south','east','west','up','down']}))
bb=dict(elements=parts,outliner=[dict(name='rocks',origin=[0,0,0],children=[e['uuid'] for e in parts])])
cubes={e['uuid']:e for e in bb['elements']}
bones=[]
def visit(group,parent):
 index=len(bones)
 bones.append((group,parent))
 for child in group['children']:
  if isinstance(child,dict):visit(child,index)
visit(bb['outliner'][0],-1)
binary=io.BytesIO()
def pack(fmt,*values):binary.write(struct.pack('>'+fmt,*values))
pack('i',len(bones))
for group,parent in bones:
 data=[]
 for key in group['children']:
  if isinstance(key,dict):continue
  e=cubes.pop(key)
  a,b,c=np.radians(e['rotation'])
  R=np.array([[cos(c),-sin(c),0],[sin(c),cos(c),0],[0,0,1]])@np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])@np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]])
  p=np.array(e['origin'])
  vs=np.array([p+R@(np.where([i&1,i&2,i&4],e['to'],e['from'])-p) for i in range(8)])
  for face,idx in dict(north=[0,2,3,1],south=[5,7,6,4],east=[1,3,7,5],west=[4,6,2,0],up=[2,6,7,3],down=[4,0,1,5]).items():
   pts=vs[idx]
   normal=np.cross(pts[1]-pts[0],pts[2]-pts[0])
   normal/=np.linalg.norm(normal)
   x,y,x2,y2=e['faces'][face]['uv']
   glow=int((y//32*4+x//32) in (4,5,15))
   for vert,(u,v) in zip(pts,[(0,1),(0,0),(1,0),(1,1)]):
    data.extend([*(vert/16),(x+.25+(x2-x-.5)*u)/128,(y+.25+(y2-y-.5)*v)/128,glow,*normal])
 name=group['name'].encode()
 pack('H',len(name));binary.write(name)
 pack('i3fi',parent,*(np.array(group['origin'])/16),len(data))
 pack(str(len(data))+'f',*data)
assert not cubes
spikes=binary.getvalue()
