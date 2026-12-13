from pathlib import Path
from concurrent.futures import ThreadPoolExecutor
import subprocess,os
cc="clang++ --target=aarch64-linux-android28 -std=c++23 -Isdk10/win-amd64/include -fPIC -fvisibility=hidden -w -ferror-limit=3 -O1 -DSPDLOG_FMT_EXTERNAL -DNDEBUG -DREX_PLATFORM_LINUX=1".split()
def run(cmd,log):
 with open(log,'w') as f:return subprocess.call(cmd,stdout=f,stderr=subprocess.STDOUT)
def compileone(p):
 obj=p.with_suffix('.o')
 if obj.exists() and obj.stat().st_mtime>p.stat().st_mtime:return 0
 return run(cc+['-include-pch',str(p.parent/'pre.pch'),'-c',str(p),'-o',str(obj)],p.with_suffix('.err'))
for mod in ['cgame','fgame','fakk2']:
 d=Path('out')/mod
 pre=d/'pre.pch'
 if not pre.exists():
  assert not run(cc+['-include','compat.h','-x','c++-header',str(d/'wonder1_pch.h'),'-o',str(pre)],d/'pre.err')
 files=list(d.glob('*.cpp'))
 with ThreadPoolExecutor(max_workers=8) as pool:
  print(mod,len(files),sum(pool.map(compileone,files)),flush=True)
