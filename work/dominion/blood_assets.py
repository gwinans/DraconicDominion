from PIL import Image,ImageDraw
from pathlib import Path
import os,io,re,json,zipfile,random
def add(mod):
 root=Path(__file__).parent
 types=[(s.lower(),bytes.fromhex(c)) for s,c in re.findall(r' ([A-Z]+)\(0x([0-9a-f]{6}),', (root/'Blood.java').read_text(encoding='utf8'))]
 assert len(types)==14
 path=Path(os.environ.get('MC_INSTALL',Path.home()/'curseforge/minecraft/Install'))/'versions/26.4.1/26.4.1.jar'
 vanilla=zipfile.ZipFile(path)
 prefix='assets/draconic_dominion/'
 lang=prefix+'lang/en_us.json'
 temp=mod.with_suffix('.tmp')
 with zipfile.ZipFile(mod) as src,zipfile.ZipFile(temp,'w',zipfile.ZIP_DEFLATED) as z:
  names=json.loads(src.read(lang))
  names.update({'entity.draconic_dominion.gravecrest':'Gravecrest Dragon','entity.draconic_dominion.grave_hand':'Skeletal Hand','entity.draconic_dominion.bone_shard':'Bone Shard','effect.draconic_dominion.grave_grasp':'Grave Grasp','item.draconic_dominion.gravecrest_spawn_egg':'Ancient Gravecrest Dragon Spawn Egg'})
  for n in src.namelist():
   if n!=lang:z.writestr(n,src.read(n))
  def data(n,d):z.writestr(n+'.json',json.dumps(d))
  def asset(n,d):data(prefix+n,d)
  def png(n,im):
   stream=io.BytesIO();im.save(stream,'PNG');z.writestr(prefix+'textures/'+n+'.png',stream.getvalue())
  board=Image.new('RGB',(14*20,20),'#211c31')
  for i,(b,c) in enumerate(types):
   name='necrotic_marrow' if b=='gravecrest' else b+'_blood';label='Prismatic' if b=='glimmerstone' else b.title()
   names['item.draconic_dominion.'+name]='Vial of Necrotic Marrow' if b=='gravecrest' else 'Vial of '+label+' Blood'
   im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
   def tone(t):return tuple(min(255,int(x*t)) for x in c)
   d.polygon([(5,1),(10,1),(10,5),(13,8),(13,13),(11,15),(4,15),(2,13),(2,8),(5,5)],'#231629')
   d.polygon([(6,3),(9,3),(9,6),(12,9),(12,13),(11,14),(4,14),(3,13),(3,9),(6,6)],'#88b7c6')
   d.rectangle((5,0,10,2),'#683c33');d.rectangle((6,0,9,1),'#efb264')
   d.rectangle((4,3,11,4),'#58343d');d.line((5,3,10,3),'#ffdb8a')
   d.rectangle((4,9,11,13),tone(.62));d.rectangle((4,9,10,11),tuple(c));d.line((5,8,9,8),tone(1.28))
   d.point((7,6),tuple(c));d.point((8,12),tone(1.24));d.line((4,8,6,6),'white');d.line((3,10,3,11),'white')
   d.point((11,13),'#ffffff');board.paste(im,(i*20+2,2),im)
   png('item/'+name,im)
   asset('models/item/'+name,{'parent':'minecraft:item/generated','textures':{'layer0':'draconic_dominion:item/'+name}})
   asset('items/'+name,{'model':{'type':'minecraft:model','model':'draconic_dominion:item/'+name}})
   for layer in ['humanoid','humanoid_leggings','humanoid_baby']:
    im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im)
    def line(points):
     d.line(points,tone(.64),2);d.line(points,tuple(c),1);d.point(points[-1],tuple((x+255)//2 for x in c))
    motifs=[[(0,0),(3,2),(1,3),(3,5)],[(0,0),(1,3),(3,2),(2,4)],[(0,0),(0,4),(2,2),(3,5)],[(0,1),(2,1),(2,3),(3,3)],[(0,0),(3,2),(1,2),(3,4)],[(0,0),(2,4),(2,1),(3,2)],[(0,2),(2,1),(3,2),(2,4)],[(0,1),(1,4),(2,1),(3,3)],[(0,1),(1,2),(1,4),(3,4)],[(0,0),(1,3),(3,4),(3,1)],[(0,0),(2,2),(1,3),(3,5)],[(0,0),(0,3),(3,3),(3,1)],[(0,0),(2,2),(2,4),(3,5)]]
    motifs.insert(12,[(0,0),(1,1),(1,4),(3,3),(3,1)])
    if layer=='humanoid_leggings':
     for x in (0,4,8,12):line([(x,20),(x+2,22),(x+3,21)]);d.point((x+2,25),tuple(c))
     line([(16,28),(22,28),(23,29),(25,29),(26,28),(39,28)])
    else:
     for x in (20,32):
      for sign in [-1,1]:line([(x+(u if sign==1 else 7-u),22+v) for u,v in motifs[i]])
     for x in (0,16,24):line([(x,9),(x+3,10),(x+7,9)])
     line([(8,9),(10,9),(11,10),(12,10),(13,9),(15,9)])
     for x in range(0,16,4):
      line([(x,27),(x+2,28),(x+3,27)])
      line([(40+x,21),(42+x,22),(43+x,21)])
    png('entity/equipment/'+layer+'/'+b,im)
   for mat in 'leather copper iron gold diamond chainmail netherite turtle_scute'.split():
    base=json.loads(vanilla.read('assets/minecraft/equipment/'+mat+'.json'))
    base['layers']={k:v+[{'texture':'draconic_dominion:'+b}] for k,v in base['layers'].items() if k.startswith('humanoid')}
    asset('equipment/'+b+'/'+mat,base)
  board.resize((1120,80),0).save(f"outputs/Blood-vials-{mod.stem.split('-NeoForge-')[-1]}.png")
  a='draconic_infusion_altar';mid='draconic_dominion:block/'+a;names['block.draconic_dominion.'+a]='Draconic Infusion Altar'
  textures={'particle':'draconic_dominion:block/basalt'}
  for n,colors in [('basalt','181629 282438 302b43 443a56'),('bronze','733a31 9e5639 d78751 f4bd76'),('crystal','653d9c 925bde c78aff f4cfff'),('channel','207b82 3ad4c1 8fffe5 cbfff9')]:
   im=Image.new('RGB',(16,16));rng=random.Random(n)
   for y in range(16):
    for x in range(16):
     k=rng.choice([0,1,1,2,2,2,3]) if n!='crystal' else (x//3+y//6)%4
     im.putpixel((x,y),tuple(bytes.fromhex(colors.split()[k])))
   png('block/'+n,im);textures[n]='draconic_dominion:block/'+n
  parts=[]
  def box(x,y,w,u,v,r,n='basalt'):
   parts.append({'from':[x,y,w],'to':[u,v,r],'faces':{k:{'texture':'#'+n} for k in ['up','down','north','south','west','east']}})
  box(0,0,0,16,2,16);box(1,2,1,15,3,15,'bronze');box(2,3,2,14,10,14)
  box(0,10,0,16,11,16,'bronze');box(0,11,0,16,13,16)
  for x in [1,12]:
   for w in [1,12]:
    box(x,3,w,x+3,10,w+3,'bronze');box(x+.5,13,w+.5,x+2.5,14,w+2.5,'bronze')
  for t in [1.7,13.7]:
   box(7,4,t,9,9,t+.6,'channel');box(t,4,7,t+.6,9,9,'channel')
  box(2,13,7.5,14,13.2,8.5,'channel');box(7.5,13,2,8.5,13.2,14,'channel')
  box(5,13,5,11,13.6,11,'bronze');box(6,13.6,6,10,15,10,'crystal');box(7,15,7,9,16,9,'crystal')
  asset('models/block/'+a,{'parent':'minecraft:block/block','textures':textures,'elements':parts})
  asset('blockstates/'+a,{'variants':{'':{'model':mid}}})
  asset('items/'+a,{'model':{'type':'minecraft:model','model':mid}})
  data('data/draconic_dominion/recipe/'+a,{'type':'minecraft:crafting_shaped','pattern':[' A ','CDC','OOO'],'key':dict(A='minecraft:amethyst_shard',C='minecraft:copper_ingot',D='minecraft:diamond',O='minecraft:obsidian'),'result':{'id':'draconic_dominion:'+a}})
  data('data/draconic_dominion/loot_table/blocks/'+a,{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'draconic_dominion:'+a}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
  data('data/minecraft/tags/block/mineable/pickaxe',{'values':['draconic_dominion:'+a]})
  import weapon_assets;weapon_assets.add(vanilla,asset,png,data,names)
  z.writestr(lang,json.dumps(names))
 temp.replace(mod)
