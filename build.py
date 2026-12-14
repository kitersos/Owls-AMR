"""Build a local Korean UI variant. Run from any directory with JDK 21 on PATH."""
import hashlib,os,secrets,subprocess,sys,tempfile,zipfile
from pathlib import Path
base=Path(__file__).resolve().parent
apk,sdk,out,key=map(lambda p:Path(p).resolve(),sys.argv[1:5])
iso_fix=os.getenv('ALMR_ISO_FD_FIX','1')=='1'
if out.exists():raise FileExistsError(out)
if hashlib.sha256(apk.read_bytes()).hexdigest()!='ec28838070da7a8084ceba1532f3248c607732b19c20de5076f0a95ada2a6abf':raise ValueError('Unsupported APK build')
bt=sdk/'build-tools/36.0.0'
cp=os.pathsep.join([str(p) for p in (sdk/'cmdline-tools/19.0/lib').rglob('*.jar') if p.name.startswith(('smali-','guava-','jsr305-','failureaccess-'))]+['.'])
def run(*args):subprocess.run(args,cwd=wd,check=True)
def sign(*args):run('java','-jar',bt/'lib/apksigner.jar',*args)
with tempfile.TemporaryDirectory(dir=out.parent) as wd:
 w=Path(wd)
 if iso_fix:
  host='windows-x86_64' if os.name=='nt' else 'darwin-x86_64' if sys.platform=='darwin' else 'linux-x86_64'
  ndk=Path(os.getenv('ANDROID_NDK_HOME',sdk.parent/'android-ndk-r29'))
  compiler=ndk/'toolchains/llvm/prebuilt'/host/'bin'/('clang++.exe' if os.name=='nt' else 'clang++')
  run(compiler,'--target=aarch64-linux-android26','-std=c++17','-O2','-fPIC','-shared','-fvisibility=hidden','-Wl,-z,max-page-size=16384','-Wl,-soname,libiso.so',base/'iso_fd.cpp','-llog','-o',w/'libiso.so')
 with zipfile.ZipFile(apk) as z:
  (w/'original.dex').write_bytes(z.read('classes.dex'))
  (w/'ko.txt').write_bytes((base/'ko.txt').read_bytes())
  run('javac','-encoding','UTF-8','-cp',cp,'-d',wd,base/'Localize.java')
  android=sdk/'platforms/android-35/android.jar'
  icons=w/'res/drawable'
  icons.mkdir(parents=True)
  (w/'AndroidManifest.xml').write_text('<manifest package="kr.owl.amr"><application/></manifest>')
  (icons/'art.png').write_bytes((base/'owl-amr.png').read_bytes())
  (icons/'owl.xml').write_text('<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android"><background><shape android:shape="rectangle"><solid android:color="#071719"/></shape></background><foreground><inset android:inset="17%"><bitmap android:src="@drawable/art" android:gravity="fill"/></inset></foreground></adaptive-icon>')
  run(bt/'aapt2.exe','compile','--dir','res','-o','icons.zip')
  run(bt/'aapt2.exe','link','-I',android,'--manifest','AndroidManifest.xml','--min-sdk-version','26','-o','icons.apk','icons.zip')
  with zipfile.ZipFile(w/'icons.apk') as archive:
   xml=archive.read('res/drawable/owl.xml')
  ref=bytes.fromhex('0000017f')
  assert xml.count(ref)==1
  xml=xml.replace(ref,bytes.fromhex('0100027f'))
  paths=['res/'+i+'.png' for i in ('9w','yn','FS','RJ','o-')]
  (w/'extra').mkdir()
  (w/'panel').mkdir()
  run('javac','-encoding','UTF-8','--release','8','-cp',android,'-d','panel',base/'DevicePanel.java')
  run('java','-cp',bt/'lib/d8.jar','com.android.tools.r8.D8','--min-api','26','--lib',android,'--output','extra',*(w/'panel').rglob('*.class'))
  run('java','-cp',cp,'Localize')
  with zipfile.ZipFile(w/'new.apk','w') as a:
   for entry in z.infolist():
    n=entry.filename
    b=z.read(n)
    if n=='lib/arm64-v8a/librexruntime.so' and iso_fix:
     from iso_runtime import patch_runtime
     b=patch_runtime(b)
    if n=='lib/arm64-v8a/libmain.so':
     import struct
     classic=bytearray(b)
     off=0x59752d8
     assert struct.unpack_from('<IIII',classic,off)==(0x82250000,0xe1cba8,0x82000000,0x1460000)
     struct.pack_into('<IIII',classic,off,0x8A0F0000,0x1B80000,0x8A000000,0x1C70000)
     classic[off+40:off+48]=bytes(8)
     a.writestr("lib/arm64-v8a/libclassic.so",classic,compress_type=zipfile.ZIP_STORED)
    if n=='classes.dex':b=(w/'classes.dex').read_bytes()
    if n in ('resources.arsc','AndroidManifest.xml'):
     def enc(v):return v.encode('utf-16le')
     # Keep fully qualified Java/JNI names unchanged.
     old=enc('com.alice.android')
     new=enc(os.getenv('ALMR_PACKAGE','com.alice.krtrial'))
     assert len(old)==len(new)
     b=b.replace(old+b'\0\0',new+b'\0\0').replace(old+enc('.reports'),new+enc('.reports'))
     if n=='AndroidManifest.xml':
      before=bytes([12,0])+enc('ALMR-Liddell')+bytes(2)
      after=bytes([9,0])+enc("Owl's AMR")+bytes(8)
      assert len(before)==len(after) and b.count(before)==1
      b=b.replace(before,after)
    if n in {f'res/{i}.png' for i in ('9w','yn','FS','RJ','o-','zR','8c','wb','fO','Gc')}:
     b=(base/'owl-amr.png').read_bytes()
     assert b.startswith(bytes.fromhex('89504e470d0a1a0a'))
    if n=="AndroidManifest.xml":
     from return_manifest import with_return_activity,with_ui21_version
     b=with_ui21_version(with_return_activity(b))
    if n in paths:
     n=n[:-3]+'xml'
     b=xml
    elif n=='resources.arsc':
     for path in paths:
      assert b.count(path.encode())==1
      b=b.replace(path.encode(),(path[:-3]+'xml').encode())
    elif n=='AndroidManifest.xml':
     assert b.count(bytes.fromhex('0100027f'))==1
     b=b.replace(bytes.fromhex('0100027f'),bytes.fromhex('0000027f'))
    a.writestr(n,b,compress_type=entry.compress_type)
   if iso_fix:
    a.write(w/'libiso.so','lib/arm64-v8a/libiso.so',compress_type=zipfile.ZIP_STORED)
   for part in ('cgame','fgame','fakk2'):
    lib='libwonder1_'+part+'.so'
    a.write(base/lib,'lib/arm64-v8a/'+lib,compress_type=zipfile.ZIP_STORED)
   for filename,expected in {'Mesa-PanVK-Android-v26.3.1-795ca7ff-adrenotools.zip': '7e2e9987bbebefb06f52b2570e61e6208503d4d3a10a395b97aea9b6e1fad9e4', 'panvk_faux123_universal_v2.0.0.adpkg.zip': '8f22191c20683d75e83bcd975a9263e1d24467a8ae8cc29df7d6b946ef425f1b', 'BonesDriver-Stable-1.3.zip': '47448dfd28476699abe26207f7087db1aa6827e97c5fe0d60b116b3c0951a027', 'panvk_faux123_v1.1.7.adpkg.zip': 'd7af0ccfbe22ccae41bf733e5c4f669ab67f64b5e89a7b712a977fcf7beafeed', 'v863.1.zip': '60a47c3c82c852a6beea3e0b039cca9957539fff31858ee9c798c923fce372dd', 'Turnip_v27.0.0-R3.zip': '3a3da776b614550fe8822363bfe7bacca8bc22a5e743d221c196333a54a07add', 'TurnipZ-0.5.0.zip': 'fc60f2012aae6dfafcb6f122641f86e24224d347b37ec00962b81729a8cbeed7'}.items():
    driver=Path(filename)
    if hashlib.sha256(driver.read_bytes()).hexdigest()!=expected:raise ValueError(filename)
    a.write(driver,'assets/kr/'+filename,compress_type=zipfile.ZIP_STORED)
 run(bt/('zipalign.exe' if os.name=='nt' else 'zipalign'),'-P','16','4','new.apk','aligned.apk')
 if not key.exists():
  if not os.getenv('ALMR_PASS'):raise ValueError('ALMR_PASS required')
  run('keytool','-genkeypair','-alias','almrko','-keyalg','RSA','-keysize','3072','-validity','10000','-keystore',key,'-storepass:env','ALMR_PASS','-dname','CN=ALMR Korean UI local test')
  print('Keep your original signing password to install future updates.')
 sign('sign','--ks',key,'--ks-pass','env:ALMR_PASS','--out','signed.apk','aligned.apk')
 sign('verify','--verbose','signed.apk')
 with zipfile.ZipFile(apk) as a,zipfile.ZipFile(w/'signed.apk') as b:
  assert not b.testzip()
  for n in a.namelist():
   if n.startswith('lib/'):
    expected=a.read(n)
    if n=='lib/arm64-v8a/librexruntime.so' and iso_fix:
     from iso_runtime import patch_runtime
     expected=patch_runtime(expected)
    assert expected==b.read(n)
 (w/'signed.apk').rename(out)
print(out)
