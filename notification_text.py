from pathlib import Path
p=Path('out/fakk2/wonder1_recomp.35.cpp')
s=p.read_text()
for lr in ['062C','06D0','07D0','0874']:
 site='ctx.lr = 0x8A1D'+lr+';\n\tREX_CALL_INDIRECT_FUNC(ctx.ctr.u32);'
 if site not in s and ('ctx.lr = 0x8A1D'+lr+';\n\t// Use text directly') in s:continue
 if s.count(site)!=1:raise RuntimeError('unexpected notification handler: '+lr)
 s=s.replace(site,'ctx.lr = 0x8A1D'+lr+';\n\t// Use text directly on the full-size notification. Skip the minified quad.')
p.write_text(s)
p=Path('out/fakk2/wonder1_recomp.45.cpp')
s=p.read_text()
for lr in ['07D0','0874']:
 site='ctx.lr = 0x8A1D'+lr+';\n\tREX_CALL_INDIRECT_FUNC(ctx.ctr.u32);'
 if site not in s and ('ctx.lr = 0x8A1D'+lr+';\n\t// Use text directly') in s:continue
 if s.count(site)!=1:raise RuntimeError('unexpected notification handler: '+lr)
 s=s.replace(site,'ctx.lr = 0x8A1D'+lr+';\n\t// Use text directly on the full-size notification. Skip the minified quad.')
p.write_text(s)