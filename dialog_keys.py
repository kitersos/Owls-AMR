from pathlib import Path
for num,lr,letter,rgb in [(45,'0708','A',(0.02,0.23,0.11)),(57,'08AC','B',(0.43,0.045,0.04))]:
 p=Path(f'out/fakk2/wonder1_recomp.{num}.cpp')
 s=p.read_text()
 site=f'ctx.lr = 0x8A1D{lr};\n\tsub_8A0F6D50(ctx, base);'
 if f'// Dialog key {letter}' in s:continue
 assert s.count(site)==1
 hook=f"""ctx.lr = 0x8A1D{lr};
 // Dialog key {letter}: preserve the game's own encoded label and input handling.
 {{
  const uint32_t source=ctx.r7.u32;
  const uint32_t frame=ctx.r1.u32;
  ctx.r1.u32=frame-256;
  REX_STORE_U32(ctx.r1.u32,frame);
  const uint32_t dst=ctx.r1.u32+112;
  unsigned n=0;
  if(source)while(n<124 && REX_LOAD_U8(source+n))++n;
  if(n && n<124){{
   const char prefix[]="[{letter}]  ";
   for(unsigned i=0;i<5;i++) REX_STORE_U8(dst+i,prefix[i]);
   for(unsigned i=0;i<=n;i++) REX_STORE_U8(dst+5+i,REX_LOAD_U8(source+i));
   ctx.r7.u64=dst;
   ctx.f1.f64={rgb[0]};ctx.f2.f64={rgb[1]};ctx.f3.f64={rgb[2]};
  }}
  sub_8A0F6D50(ctx, base);
  ctx.r1.u32=frame;
 }}"""
 p.write_text(s.replace(site,hook))