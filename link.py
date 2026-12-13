from pathlib import Path
import subprocess,sys
cc="clang++ --target=aarch64-linux-android28 -std=c++23 -Isdk10/win-amd64/include -fPIC -fvisibility=hidden -w -ferror-limit=3 -O1 -DSPDLOG_FMT_EXTERNAL -DNDEBUG -DREX_PLATFORM_LINUX=1 -include compat.h".split()
for mod in sys.argv[1:]:
 d=Path('out')/mod
 assert len(list(d.glob('*.o')))==len(list(d.glob('*.cpp')))
 cmd=cc+['-I'+str(d),'-DMOD="'+mod+'"']+(['-DCLASSIC','imports.o'] if mod=='fakk2' else [])+['bridge.cpp','-shared','-Wl,-z,max-page-size=16384','-Wl,-Bsymbolic','-Wl,--no-undefined','-Wl,--error-limit=10','-Wl,-soname,libwonder1_'+mod+'.so','-ldl',*map(str,d.glob('*.o')),'-L.','-lrexruntime','-llog','-o','libwonder1_'+mod+'.so']
 with open(mod+'.link','w') as f: print(mod,subprocess.call(cmd,stdout=f,stderr=subprocess.STDOUT))
