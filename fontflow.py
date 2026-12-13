from pathlib import Path
import re
d=Path('out/fakk2')
def body(i,a):return (d/f'wonder1_recomp.{i}.cpp').read_text().split('DEFINE_REX_FUNC(sub_'+a+') {')[1].split('\n}')[0]
hook=body(24,'8BC601FC').split('REX_FUNC_PROLOGUE();')[1].split('// b 0x8a344378')[0]
guard=body(32,'8A344328').split('// cmpwi cr6,r5,-1')[1].split('loc_8A344374:')[0]
for p in d.glob('*recomp*.cpp'):
 s=p.read_text()
 def repair(m):
  b=m[0]
  if 'Unresolved branch' not in b:return b
  if 'sub_8A344378)' in b and 'loc_8A344364:' not in b:
   b=b.replace('// cmplwi cr6,r11,9','goto next_symbol;\nloc_8A344364:\n'+guard+'loc_8A344374:\n{'+hook+'}\nnext_symbol:\n// cmplwi cr6,r11,9',1).replace('// lis r11,-30208','loc_8A3443FC:\n// lis r11,-30208',1)
  return re.sub(r'REX_FATAL\("Unresolved branch from 0x\w+ to 0x(\w+)"\);',lambda n:('goto loc_'+n[1]+';' if 'loc_'+n[1]+':' in b else n[0]),b)
 if 'Unresolved branch' in s:
  t=re.sub(r'DEFINE_REX_FUNC\(.*?\n\}',repair,s,flags=re.S)
  if s!=t:print(p,s.count('Unresolved branch'),t.count('Unresolved branch'));p.write_text(t)

p=d/'wonder1_recomp.54.cpp'
s=p.read_text()
if 'Unresolved branch from 0x8A2FCBAC' in s:
 hook=body(35,'8BC601B0').split('REX_FUNC_PROLOGUE();')[1].split('// b 0x8a2fcb58')[0]
 t=body(54,'8A2FCB58')
 u=t.replace('// cmplwi cr6,r11,9','goto decoded;\nloc_8A2FCB54:\n{'+hook+'}\ndecoded:\n// cmplwi cr6,r11,9',1).replace('REX_FATAL("Unresolved branch from 0x8A2FCBAC to 0x8A2FCB54");','goto loc_8A2FCB54;')
 p.write_text(s.replace(t,u))
for j in [33,54]:
 p=d/f'wonder1_funcs.{j}.h'
 if 'sub_8BC60064' not in p.read_text():p.write_text(p.read_text()+'\nDECLARE_REX_FUNC(sub_8BC60064);\n')
