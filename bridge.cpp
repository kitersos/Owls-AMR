#include "wonder1_init.h"
#include <rex/system/kernel_state.h>
#include <android/log.h>
#include <jni.h>
#include <dlfcn.h>
namespace rex::system {
void RegisterStaticModule(const char*,void(*)(rex::runtime::IModuleRegistrar*),const rex::PPCImageInfo*(*)());
}
#define LOG(...) __android_log_print(ANDROID_LOG_INFO,"AliceBridge",__VA_ARGS__)
#ifdef CLASSIC
#include <signal.h>
#include <ucontext.h>
#include <sys/time.h>
#include <dlfcn.h>
#include <thread>
#include <chrono>
static unsigned long origin;
static volatile unsigned long pcs[256];
static volatile unsigned long callers[256];
static volatile int tick;
static void sample(int,siginfo_t*,void* data){
 auto c=(ucontext_t*)data;
 int i=tick&255;pcs[i]=c->uc_mcontext.pc;callers[i]=c->uc_mcontext.regs[30];tick++;
}
void monitor(){
 std::thread([](){
  std::this_thread::sleep_for(std::chrono::seconds(1));
  struct sigaction old={},sa={};
  sa.sa_sigaction=sample;sa.sa_flags=SA_RESTART|SA_SIGINFO;
  sigaction(SIGPROF,&sa,&old);
  struct itimerval timer={{0,17003},{0,17003}};
  struct itimerval prev={};
  setitimer(ITIMER_PROF,&timer,&prev);
  std::this_thread::sleep_for(std::chrono::seconds(3));
  setitimer(ITIMER_PROF,&prev,nullptr);sigaction(SIGPROF,&old,nullptr);
  for(int i=0;i<tick&&i<256;i++){
    Dl_info m={},n={};if(!dladdr((void*)pcs[i],&m))continue;
    dladdr((void*)callers[i],&n);
    LOG("pc %s %lx lr %s %lx",strrchr(m.dli_fname,'/')+1,pcs[i]-(unsigned long)m.dli_fbase,n.dli_fname?strrchr(n.dli_fname,'/')+1:"?",callers[i]-(unsigned long)n.dli_fbase);
  }
 }).detach();
}
#endif
#ifdef CLASSIC
#include <atomic>
static std::atomic<bool> requested{false};
void requestAliceReturn(){
 LOG("classic requested default.xex");
 requested.store(true);
 // Keep the render state alive until the Android handoff finishes.
 for(int i=0;i<100 && requested.load();i++) std::this_thread::sleep_for(std::chrono::milliseconds(50));
 if(!requested.load())std::this_thread::sleep_for(std::chrono::seconds(3));
}
extern std::atomic<unsigned> classic_frames;
extern "C" JNIEXPORT jint JNICALL Java_kr_almr_DevicePanel_classicFrames(JNIEnv*,jclass){
 return classic_frames.load(std::memory_order_relaxed);
}
extern "C" JNIEXPORT jboolean JNICALL Java_kr_almr_DevicePanel_takeReturn(JNIEnv*,jclass){
 return requested.exchange(false);
}
void wonder1_RegisterFunctions(rex::runtime::IModuleRegistrar*);
static void reg(rex::runtime::IModuleRegistrar* r){ LOG("fakk2 register");wonder1_RegisterFunctions(r);LOG("registered fakk2"); }
static const rex::PPCImageInfo* meta(){ return &PPCImageConfig; }
extern "C" JNIEXPORT jboolean JNICALL Java_kr_almr_DevicePanel_registerFirst(JNIEnv*,jclass){
 auto k=rex::system::KernelState::shared();
 if(!k)return false;
 for(auto s:{"fakk2","fgame","cgame"}){
 std::string file=std::string(s)+".xex",lib=std::string("wonder1_")+s;
 k->RegisterRecompiledModule(file.c_str(),file.c_str(),lib.c_str());
 }
 LOG("kernel registered");
 return true;
}
#else
extern "C" void ReXModule_Register(rex::runtime::IModuleRegistrar*);
static void reg(rex::runtime::IModuleRegistrar* r){LOG("register " MOD); ReXModule_Register(r);}
static const rex::PPCImageInfo* meta(){return &PPCImageConfig;}
#endif
extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM*,void*){
 rex::system::RegisterStaticModule("wonder1_" MOD,reg,meta);
 rex::system::RegisterStaticModule(MOD ".xex",reg,meta);
 Dl_info info{};dladdr((void*)reg,&info);LOG("static " MOD " %p",info.dli_fbase);
 return JNI_VERSION_1_6;
}

#include "classic_boot.inc"
