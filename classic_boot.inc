#ifdef CLASSIC
#include <rex/filesystem/vfs.h>
extern "C" PPCFunc __imp__XexGetModuleHandle;
static PPCFunc* entry1;
static void boot1(PPCContext& ctx,uint8_t* base){
 auto k=rex::system::KernelState::shared();
 auto fs=k->file_system();
 std::string path;
 if(!fs->FindSymbolicLink("game:",path))path="\\Device\\Harddisk0\\Partition1";
 LOG("standalone classic mount %s",path.c_str());
 fs->RegisterSymbolicLink("alice2mnt:",path);
 for(auto s:{"fgame","cgame"}){
  std::string file=std::string(s)+".xex",lib=std::string("wonder1_")+s;
  k->RegisterRecompiledModule(file.c_str(),file.c_str(),lib.c_str());
 }
 LOG("starting classic");
 auto saved=ctx;
 ctx.r3.u64=0;ctx.r4.u64=ctx.r1.u32-64;
 __imp__XexGetModuleHandle(ctx,base);
 auto h=REX_LOAD_U32(ctx.r1.u32-64);
 LOG("game handle %x status %x",h,ctx.r3.u32);
 ctx=saved;ctx.r3.u64=h;ctx.r4.u64=1;ctx.r5.u64=0;
 entry1(ctx,base);
 LOG("dll attach %x",ctx.r3.u32);
 ctx=saved;
 ctx.r3.u64=0;
 sub_8A0FE010(ctx,base);
}
extern "C" JNIEXPORT jboolean JNICALL Java_kr_almr_DevicePanel_prepareClassic(JNIEnv*,jclass){
 if(entry1)return true;
 auto handle=dlopen("libclassic.so",RTLD_NOW);
 if(!handle){LOG("classic library: %s",dlerror());return false;}
 auto table=(PPCFuncMapping*)dlsym(handle,"PPCFuncMappings");
 auto config=(const rex::PPCImageInfo*)dlsym(handle,"PPCImageConfig");
 if(!table||!config||config->image_base!=REX_IMAGE_BASE||config->func_mappings!=table)return false;
 size_t n=0; for(;PPCFuncMappings[n].guest;n++)if(n>=0xdfd60/sizeof(PPCFuncMapping)-1)return false;
 for(size_t i=0;i<=n;i++){
  table[i]=PPCFuncMappings[i];
  if(table[i].guest==0x8A11D240){entry1=table[i].host;table[i].host=boot1;}
 }
 LOG("classic prepared %zu functions",n);
 return entry1!=nullptr;
}
#endif
