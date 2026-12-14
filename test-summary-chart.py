from pathlib import Path
import json
r=Path('fabric/src/main/resources/data')
d={f.stem:{k.lower():v for k,v in json.loads(f.read_text('utf8'))['damageTaken'].items()} for f in (r/'rocomon/mega_showdown/showdown/typecharts').glob('*.js')}
for mode in ['rocomon','cobblemon']:
 roco=mode=='rocomon'
 for f in (r/mode/'species_modes').glob('*.json'):
  t=json.loads(f.read_text('utf8'))['types']; w={}
  for a in d:
   if a.startswith('roco')!=roco and a!='rocolight':continue
   v=1
   for b in t:v*=[1,2,.5,0][d[b].get(a,0)]
   if v>=2:w[a]=min(3 if roco else 4,v)
  if f.stem=='dimo':assert w==({'rocoghost':2,'rocograss':2} if roco else {'ghost':2,'grass':2})
  if f.stem=='xueyingwawa':assert w['rocomachine' if roco else 'steel']==(3 if roco else 4)
 print('PASS',mode)
