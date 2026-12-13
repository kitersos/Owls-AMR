from pathlib import Path
import re
p=Path("out/fakk2/wonder1_recomp.57.cpp")
s=p.read_text()
Path('loop57.orig').write_text(s)
for fn,hook,to in [('8A1DB7CC','8BC61AF4','8A1DB790'),('8A1DB924','8BC61B08','8A1DB8D8')]:
 end=s.index('// b 0x'+hook.lower())
 start=s.rindex('// cmpwi cr6,r30,1' if fn.endswith('CC') else 'loc_8A1DB8D8:',0,end)
 block=s[start:end]
 if fn.endswith('CC'):block='loc_8A1DB790:\n'+block.replace('goto loc_8A1DB988;', 'goto end_first;')
 second=fn.endswith('24')
 marker='DEFINE_REX_FUNC(sub_'+fn+') {'
 orig=s.split(marker)[1].split('\n}')[0]
 code=orig.replace('REX_FUNC_PROLOGUE();','''REX_FUNC_PROLOGUE();
 PPCRegister temp{};
 goto resume_draw;
 '''+block+'''
 ctx.r12.u64=0x8BC61AF0u;
 ctx.fpscr.disableFlushMode();
 temp.u32=REX_LOAD_U32(ctx.r12.u32);
 ctx.f0.f64=double(temp.f32);
 ctx.f2.f64=double(float(ctx.f30.f64+ctx.f0.f64));
 resume_draw:
 ''')
 code=re.sub(r'REX_FATAL\("Unresolved branch from .*?"\);','goto loc_'+to+';',code)
 if second:code=code.replace('// addi r30,r30,1','loc_8A1DB930:\n // addi r30,r30,1')
 else:code=code.replace('// addi r1,r1,224','end_first:\n // addi r1,r1,224')
 s=s.replace(marker+orig,marker+code)
p.write_text(s)
