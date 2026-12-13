#include <mutex>
std::recursive_mutex alice_submit;
#include "wonder1_init.h"
#include <android/log.h>
#include <atomic>
#include <unistd.h>
#include <rex/system/kernel_state.h>
#include <rex/system/xmemory.h>
#include <strings.h>
std::atomic<unsigned> classic_frames{0};
static std::atomic<bool> during_init{false};
static std::atomic<int> owner_tid{0};
static std::atomic<uint32_t> rptr{0};
#define RLOG(...) __android_log_print(ANDROID_LOG_INFO,"AliceRing",__VA_ARGS__)
void alice_wait_ring(uint8_t* base,uint32_t target){
 static std::atomic<unsigned> sent{0};
 unsigned ix=++sent;
 if(gettid()!=owner_tid.load())usleep(2500);else if(ix<3600)usleep(3000);
 
 uint32_t addr=rptr.load();
 if(!addr)return;
 auto phys=rex::system::KernelState::shared()->memory()->TranslatePhysical<volatile uint32_t*>(addr);
 uint32_t prev=*phys,cur=prev;
 int i=0;
 for(;i<500&&cur!=target&&__builtin_bswap32(cur)!=target;++i){
 usleep(60);cur=*phys;
 }
 __atomic_thread_fence(__ATOMIC_SEQ_CST);
 if(ix<12||ix%120==0)RLOG("kick #%u write=%x read=%x now=%x loops=%d",ix,target,prev,cur,i);
}
extern "C" PPCFunc __imp__XNotifyGetNext;
extern "C" void sub_8A1485D0(PPCContext& c, uint8_t* b){ __imp__XNotifyGetNext(c,b); }
extern "C" PPCFunc __imp__XGetGameRegion;
extern "C" void sub_8A1485E4(PPCContext& c, uint8_t* b){ __imp__XGetGameRegion(c,b); }
extern "C" PPCFunc __imp__XMsgStartIORequest;
extern "C" void sub_8A1485F8(PPCContext& c, uint8_t* b){ __imp__XMsgStartIORequest(c,b); }
extern "C" PPCFunc __imp__XamUserGetName;
extern "C" void sub_8A14860C(PPCContext& c, uint8_t* b){ __imp__XamUserGetName(c,b); }
extern "C" PPCFunc __imp__XamUserGetSigninState;
extern "C" void sub_8A148620(PPCContext& c, uint8_t* b){ __imp__XamUserGetSigninState(c,b); }
extern "C" PPCFunc __imp__XamUserAreUsersFriends;
extern "C" void sub_8A148634(PPCContext& c, uint8_t* b){ __imp__XamUserAreUsersFriends(c,b); }
extern "C" PPCFunc __imp__XamUserCheckPrivilege;
extern "C" void sub_8A148648(PPCContext& c, uint8_t* b){ __imp__XamUserCheckPrivilege(c,b); }
extern "C" PPCFunc __imp__XamGetSystemVersion;
extern "C" void sub_8A14865C(PPCContext& c, uint8_t* b){ __imp__XamGetSystemVersion(c,b); }
extern "C" PPCFunc __imp__XamUserCreateStatsEnumerator;
extern "C" void sub_8A148670(PPCContext& c, uint8_t* b){ __imp__XamUserCreateStatsEnumerator(c,b); }
extern "C" PPCFunc __imp__XamReadTileToTexture;
extern "C" void sub_8A148684(PPCContext& c, uint8_t* b){ __imp__XamReadTileToTexture(c,b); }
extern "C" PPCFunc __imp__XamParseGamerTileKey;
extern "C" void sub_8A148698(PPCContext& c, uint8_t* b){ __imp__XamParseGamerTileKey(c,b); }
extern "C" PPCFunc __imp__XamWriteGamerTile;
extern "C" void sub_8A1486AC(PPCContext& c, uint8_t* b){ __imp__XamWriteGamerTile(c,b); }
extern "C" PPCFunc __imp__XamReadString;
extern "C" void sub_8A1486C0(PPCContext& c, uint8_t* b){ __imp__XamReadString(c,b); }
extern "C" PPCFunc __imp__XamUserCreateAchievementEnumerator;
extern "C" void sub_8A1486D4(PPCContext& c, uint8_t* b){ __imp__XamUserCreateAchievementEnumerator(c,b); }
extern "C" PPCFunc __imp__XamUserGetXUID;
extern "C" void sub_8A1486E8(PPCContext& c, uint8_t* b){ __imp__XamUserGetXUID(c,b); }
extern "C" PPCFunc __imp__XamUserGetSigninInfo;
extern "C" void sub_8A1486FC(PPCContext& c, uint8_t* b){ __imp__XamUserGetSigninInfo(c,b); }
extern "C" PPCFunc __imp__XamContentCreateEx;
extern "C" void sub_8A148710(PPCContext& c, uint8_t* b){ __imp__XamContentCreateEx(c,b); }
extern "C" PPCFunc __imp__XamContentDelete;
extern "C" void sub_8A148724(PPCContext& c, uint8_t* b){ __imp__XamContentDelete(c,b); }
extern "C" PPCFunc __imp__XamContentInstall;
extern "C" void sub_8A148738(PPCContext& c, uint8_t* b){ __imp__XamContentInstall(c,b); }
extern "C" PPCFunc __imp__XamContentClose;
extern "C" void sub_8A14874C(PPCContext& c, uint8_t* b){ __imp__XamContentClose(c,b); }
extern "C" PPCFunc __imp__XamContentFlush;
extern "C" void sub_8A148760(PPCContext& c, uint8_t* b){ __imp__XamContentFlush(c,b); }
extern "C" PPCFunc __imp__XamContentSetThumbnail;
extern "C" void sub_8A148774(PPCContext& c, uint8_t* b){ __imp__XamContentSetThumbnail(c,b); }
extern "C" PPCFunc __imp__XamContentGetThumbnail;
extern "C" void sub_8A148788(PPCContext& c, uint8_t* b){ __imp__XamContentGetThumbnail(c,b); }
extern "C" PPCFunc __imp__XamContentGetCreator;
extern "C" void sub_8A14879C(PPCContext& c, uint8_t* b){ __imp__XamContentGetCreator(c,b); }
extern "C" PPCFunc __imp__XamContentGetLicenseMask;
extern "C" void sub_8A1487B0(PPCContext& c, uint8_t* b){ __imp__XamContentGetLicenseMask(c,b); }
extern "C" PPCFunc __imp__XamContentCreateEnumerator;
extern "C" void sub_8A1487C4(PPCContext& c, uint8_t* b){ __imp__XamContentCreateEnumerator(c,b); }
extern "C" PPCFunc __imp__XamContentCreateDeviceEnumerator;
extern "C" void sub_8A1487D8(PPCContext& c, uint8_t* b){ __imp__XamContentCreateDeviceEnumerator(c,b); }
extern "C" PPCFunc __imp__XamContentGetDeviceState;
extern "C" void sub_8A1487EC(PPCContext& c, uint8_t* b){ __imp__XamContentGetDeviceState(c,b); }
extern "C" PPCFunc __imp__XamContentGetDeviceData;
extern "C" void sub_8A148800(PPCContext& c, uint8_t* b){ __imp__XamContentGetDeviceData(c,b); }
extern "C" PPCFunc __imp__XamContentGetDeviceName;
extern "C" void sub_8A148814(PPCContext& c, uint8_t* b){ __imp__XamContentGetDeviceName(c,b); }
extern "C" PPCFunc __imp__XamContentLaunchImage;
extern "C" void sub_8A148828(PPCContext& c, uint8_t* b){ __imp__XamContentLaunchImage(c,b); }
extern "C" PPCFunc __imp__XamContentResolve;
extern "C" void sub_8A14883C(PPCContext& c, uint8_t* b){ __imp__XamContentResolve(c,b); }
extern "C" PPCFunc __imp__XamNotifyCreateListener;
extern "C" void sub_8A148850(PPCContext& c, uint8_t* b){ __imp__XamNotifyCreateListener(c,b); }
extern "C" PPCFunc __imp__XamInputGetCapabilities;
extern "C" void sub_8A148864(PPCContext& c, uint8_t* b){ __imp__XamInputGetCapabilities(c,b); }
extern "C" PPCFunc __imp__XamInputGetState;
extern "C" void sub_8A148878(PPCContext& c, uint8_t* b){ __imp__XamInputGetState(c,b); }
extern "C" PPCFunc __imp__XamInputSetState;
extern "C" void sub_8A14888C(PPCContext& c, uint8_t* b){ __imp__XamInputSetState(c,b); }
extern "C" PPCFunc __imp__XamInputGetKeystrokeEx;
extern "C" void sub_8A1488A0(PPCContext& c, uint8_t* b){ __imp__XamInputGetKeystrokeEx(c,b); }
extern "C" PPCFunc __imp__XamEnumerate;
extern "C" void sub_8A1488B4(PPCContext& c, uint8_t* b){ __imp__XamEnumerate(c,b); }
extern "C" PPCFunc __imp__XamShowSigninUI;
extern "C" void sub_8A1488C8(PPCContext& c, uint8_t* b){ __imp__XamShowSigninUI(c,b); }
extern "C" PPCFunc __imp__XamShowSigninUIp;
extern "C" void sub_8A1488DC(PPCContext& c, uint8_t* b){ __imp__XamShowSigninUIp(c,b); }
extern "C" PPCFunc __imp__XamShowFriendsUI;
extern "C" void sub_8A1488F0(PPCContext& c, uint8_t* b){ __imp__XamShowFriendsUI(c,b); }
extern "C" PPCFunc __imp__XamShowPlayersUI;
extern "C" void sub_8A148904(PPCContext& c, uint8_t* b){ __imp__XamShowPlayersUI(c,b); }
extern "C" PPCFunc __imp__XamShowMessagesUI;
extern "C" void sub_8A148918(PPCContext& c, uint8_t* b){ __imp__XamShowMessagesUI(c,b); }
extern "C" PPCFunc __imp__XamShowKeyboardUI;
extern "C" void sub_8A14892C(PPCContext& c, uint8_t* b){ __imp__XamShowKeyboardUI(c,b); }
extern "C" PPCFunc __imp__XamShowQuickChatUI;
extern "C" void sub_8A148940(PPCContext& c, uint8_t* b){ __imp__XamShowQuickChatUI(c,b); }
extern "C" PPCFunc __imp__XamShowVoiceMailUI;
extern "C" void sub_8A148954(PPCContext& c, uint8_t* b){ __imp__XamShowVoiceMailUI(c,b); }
extern "C" PPCFunc __imp__XamShowGamerCardUIForXUID;
extern "C" void sub_8A148968(PPCContext& c, uint8_t* b){ __imp__XamShowGamerCardUIForXUID(c,b); }
extern "C" PPCFunc __imp__XamShowAchievementsUI;
extern "C" void sub_8A14897C(PPCContext& c, uint8_t* b){ __imp__XamShowAchievementsUI(c,b); }
extern "C" PPCFunc __imp__XamShowPlayerReviewUI;
extern "C" void sub_8A148990(PPCContext& c, uint8_t* b){ __imp__XamShowPlayerReviewUI(c,b); }
extern "C" PPCFunc __imp__XamShowMarketplaceUI;
extern "C" void sub_8A1489A4(PPCContext& c, uint8_t* b){ __imp__XamShowMarketplaceUI(c,b); }
extern "C" PPCFunc __imp__XamShowDeviceSelectorUI;
extern "C" void sub_8A1489B8(PPCContext& c, uint8_t* b){ __imp__XamShowDeviceSelectorUI(c,b); }
extern "C" PPCFunc __imp__XamShowMessageBoxUI;
extern "C" void sub_8A1489CC(PPCContext& c, uint8_t* b){ __imp__XamShowMessageBoxUI(c,b); }
extern "C" PPCFunc __imp__XamShowMessageComposeUI;
extern "C" void sub_8A1489E0(PPCContext& c, uint8_t* b){ __imp__XamShowMessageComposeUI(c,b); }
extern "C" PPCFunc __imp__XamShowGameInviteUI;
extern "C" void sub_8A1489F4(PPCContext& c, uint8_t* b){ __imp__XamShowGameInviteUI(c,b); }
extern "C" PPCFunc __imp__XamShowFriendRequestUI;
extern "C" void sub_8A148A08(PPCContext& c, uint8_t* b){ __imp__XamShowFriendRequestUI(c,b); }
extern "C" PPCFunc __imp__XamShowDirtyDiscErrorUI;
extern "C" void sub_8A148A1C(PPCContext& c, uint8_t* b){ RLOG("disc pc %x",unsigned(c.lr)); __imp__XamShowDirtyDiscErrorUI(c,b); }
extern "C" PPCFunc __imp__XamLoaderLaunchTitle;
extern "C" void sub_8A148A30(PPCContext& c, uint8_t* b){ __imp__XamLoaderLaunchTitle(c,b); }
extern "C" PPCFunc __imp__XamGetExecutionId;
extern "C" void sub_8A148A44(PPCContext& c, uint8_t* b){ __imp__XamGetExecutionId(c,b); }
extern "C" PPCFunc __imp__XMsgStartIORequestEx;
extern "C" void sub_8A149390(PPCContext& c, uint8_t* b){ __imp__XMsgStartIORequestEx(c,b); }
extern "C" PPCFunc __imp__XamGetPrivateEnumStructureFromHandle;
extern "C" void sub_8A14937C(PPCContext& c, uint8_t* b){ __imp__XamGetPrivateEnumStructureFromHandle(c,b); }
extern "C" PPCFunc __imp__XMsgInProcessCall;
extern "C" void sub_8A149368(PPCContext& c, uint8_t* b){ __imp__XMsgInProcessCall(c,b); }
extern "C" PPCFunc __imp__XamCreateEnumeratorHandle;
extern "C" void sub_8A149354(PPCContext& c, uint8_t* b){ __imp__XamCreateEnumeratorHandle(c,b); }
extern "C" PPCFunc __imp__XamFree;
extern "C" void sub_8A149340(PPCContext& c, uint8_t* b){ __imp__XamFree(c,b); }
extern "C" PPCFunc __imp__XamUserWriteProfileSettings;
extern "C" void sub_8A14932C(PPCContext& c, uint8_t* b){ __imp__XamUserWriteProfileSettings(c,b); }
extern "C" PPCFunc __imp__XamUserReadProfileSettings;
extern "C" void sub_8A149318(PPCContext& c, uint8_t* b){ __imp__XamUserReadProfileSettings(c,b); }
extern "C" PPCFunc __imp__XGetVideoMode;
extern "C" void sub_8A1493A4(PPCContext& c, uint8_t* b){ __imp__XGetVideoMode(c,b); }
extern "C" PPCFunc __imp__RtlLeaveCriticalSection;
extern "C" void sub_8A148ABC(PPCContext& c, uint8_t* b){ __imp__RtlLeaveCriticalSection(c,b); }
extern "C" PPCFunc __imp__RtlEnterCriticalSection;
extern "C" void sub_8A148AD0(PPCContext& c, uint8_t* b){ __imp__RtlEnterCriticalSection(c,b); }
extern "C" PPCFunc __imp__KeReleaseSpinLockFromRaisedIrql;
extern "C" void sub_8A148AE4(PPCContext& c, uint8_t* b){ __imp__KeReleaseSpinLockFromRaisedIrql(c,b); }
extern "C" PPCFunc __imp__KeAcquireSpinLockAtRaisedIrql;
extern "C" void sub_8A148AF8(PPCContext& c, uint8_t* b){ __imp__KeAcquireSpinLockAtRaisedIrql(c,b); }
extern "C" PPCFunc __imp__KfReleaseSpinLock;
extern "C" void sub_8A148B0C(PPCContext& c, uint8_t* b){ __imp__KfReleaseSpinLock(c,b); }
extern "C" PPCFunc __imp__KfAcquireSpinLock;
extern "C" void sub_8A148B20(PPCContext& c, uint8_t* b){ __imp__KfAcquireSpinLock(c,b); }
extern "C" PPCFunc __imp__KiApcNormalRoutineNop;
extern "C" void sub_8A148B34(PPCContext& c, uint8_t* b){ __imp__KiApcNormalRoutineNop(c,b); }
extern "C" PPCFunc __imp__VdEnableRingBufferRPtrWriteBack;
extern "C" void sub_8A148B48(PPCContext& c, uint8_t* b){ RLOG("writeback %x %x",c.r3.u32,c.r4.u32);owner_tid.store(gettid());rptr.store(c.r3.u32); __imp__VdEnableRingBufferRPtrWriteBack(c,b); }
extern "C" PPCFunc __imp__VdInitializeRingBuffer;
extern "C" void sub_8A148B5C(PPCContext& c, uint8_t* b){ RLOG("ring %x %x",c.r3.u32,c.r4.u32); __imp__VdInitializeRingBuffer(c,b); }
extern "C" PPCFunc __imp__MmGetPhysicalAddress;
extern "C" void sub_8A148B70(PPCContext& c, uint8_t* b){ __imp__MmGetPhysicalAddress(c,b); }
extern "C" PPCFunc __imp__VdSetSystemCommandBufferGpuIdentifierAddress;
extern "C" void sub_8A148B84(PPCContext& c, uint8_t* b){ __imp__VdSetSystemCommandBufferGpuIdentifierAddress(c,b); }
extern "C" PPCFunc __imp__DbgPrint;
extern "C" void sub_8A148B98(PPCContext& c, uint8_t* b){ __imp__DbgPrint(c,b); }
extern "C" PPCFunc __imp___vsnprintf;
extern "C" void sub_8A148BAC(PPCContext& c, uint8_t* b){ __imp___vsnprintf(c,b); }
extern "C" PPCFunc __imp__sprintf;
extern "C" void sub_8A148BC0(PPCContext& c, uint8_t* b){ __imp__sprintf(c,b); }
extern "C" PPCFunc __imp__ExRegisterTitleTerminateNotification;
extern "C" void sub_8A148BD4(PPCContext& c, uint8_t* b){ __imp__ExRegisterTitleTerminateNotification(c,b); }
extern "C" PPCFunc __imp__VdShutdownEngines;
extern "C" void sub_8A148BE8(PPCContext& c, uint8_t* b){ __imp__VdShutdownEngines(c,b); }
extern "C" PPCFunc __imp__ExGetXConfigSetting;
extern "C" void sub_8A148BFC(PPCContext& c, uint8_t* b){ __imp__ExGetXConfigSetting(c,b); }
extern "C" PPCFunc __imp__VdQueryVideoMode;
extern "C" void sub_8A148C10(PPCContext& c, uint8_t* b){ __imp__VdQueryVideoMode(c,b); }
extern "C" PPCFunc __imp__VdGetCurrentDisplayInformation;
extern "C" void sub_8A148C24(PPCContext& c, uint8_t* b){ __imp__VdGetCurrentDisplayInformation(c,b); }
extern "C" PPCFunc __imp__VdSetDisplayMode;
extern "C" void sub_8A148C38(PPCContext& c, uint8_t* b){ __imp__VdSetDisplayMode(c,b); }
extern "C" PPCFunc __imp__VdSetGraphicsInterruptCallback;
extern "C" void sub_8A148C4C(PPCContext& c, uint8_t* b){ __imp__VdSetGraphicsInterruptCallback(c,b); }
extern "C" PPCFunc __imp__VdInitializeEngines;
extern "C" void sub_8A148C60(PPCContext& c, uint8_t* b){ __imp__VdInitializeEngines(c,b); }
extern "C" PPCFunc __imp__VdIsHSIOTrainingSucceeded;
extern "C" void sub_8A148C74(PPCContext& c, uint8_t* b){ __imp__VdIsHSIOTrainingSucceeded(c,b); }
extern "C" PPCFunc __imp__RtlInitializeCriticalSection;
extern "C" void sub_8A148C88(PPCContext& c, uint8_t* b){ __imp__RtlInitializeCriticalSection(c,b); }
extern "C" PPCFunc __imp__VdQuerySystemCommandBuffer;
extern "C" void sub_8A148C9C(PPCContext& c, uint8_t* b){ __imp__VdQuerySystemCommandBuffer(c,b); }
extern "C" PPCFunc __imp__MmQueryAddressProtect;
extern "C" void sub_8A148CB0(PPCContext& c, uint8_t* b){ __imp__MmQueryAddressProtect(c,b); }
extern "C" PPCFunc __imp__VdSetSystemCommandBuffer;
extern "C" void sub_8A148CC4(PPCContext& c, uint8_t* b){ __imp__VdSetSystemCommandBuffer(c,b); }
extern "C" PPCFunc __imp__VdEnableDisableClockGating;
extern "C" void sub_8A148CEC(PPCContext& c, uint8_t* b){ __imp__VdEnableDisableClockGating(c,b); }
extern "C" PPCFunc __imp__KeQueryPerformanceFrequency;
extern "C" void sub_8A148D00(PPCContext& c, uint8_t* b){ __imp__KeQueryPerformanceFrequency(c,b); }
extern "C" PPCFunc __imp__MmFreePhysicalMemory;
extern "C" void sub_8A148D14(PPCContext& c, uint8_t* b){ __imp__MmFreePhysicalMemory(c,b); }
extern "C" PPCFunc __imp__VdPersistDisplay;
extern "C" void sub_8A148D28(PPCContext& c, uint8_t* b){ __imp__VdPersistDisplay(c,b); }
#include <thread>
#include <chrono>
extern "C" PPCFunc __imp__VdSwap;
extern "C" void sub_8A148D3C(PPCContext& c, uint8_t* b){
 __imp__VdSwap(c,b);
 classic_frames.fetch_add(1,std::memory_order_relaxed);
 if(gettid()!=owner_tid.load()&&during_init.load()){
  static int samples=0;
  if(++samples<=3) RLOG("loading swap %x",unsigned(c.lr));
  usleep(80000);
 }
}
extern "C" PPCFunc __imp__VdGetSystemCommandBuffer;
extern "C" void sub_8A148D50(PPCContext& c, uint8_t* b){ __imp__VdGetSystemCommandBuffer(c,b); }
extern "C" PPCFunc __imp__KeLockL2;
extern "C" void sub_8A148D64(PPCContext& c, uint8_t* b){ __imp__KeLockL2(c,b); }
extern "C" PPCFunc __imp__KeUnlockL2;
extern "C" void sub_8A148D78(PPCContext& c, uint8_t* b){ __imp__KeUnlockL2(c,b); }
extern "C" PPCFunc __imp__KeSetEvent;
extern "C" void sub_8A148D8C(PPCContext& c, uint8_t* b){ __imp__KeSetEvent(c,b); }
extern "C" PPCFunc __imp__KeResetEvent;
extern "C" void sub_8A148DA0(PPCContext& c, uint8_t* b){ __imp__KeResetEvent(c,b); }
extern "C" PPCFunc __imp__KeWaitForSingleObject;
extern "C" void sub_8A148DB4(PPCContext& c, uint8_t* b){ __imp__KeWaitForSingleObject(c,b); }
extern "C" PPCFunc __imp__KeInsertQueueDpc;
extern "C" void sub_8A148DC8(PPCContext& c, uint8_t* b){ __imp__KeInsertQueueDpc(c,b); }
extern "C" PPCFunc __imp__ObDereferenceObject;
extern "C" void sub_8A148DDC(PPCContext& c, uint8_t* b){ __imp__ObDereferenceObject(c,b); }
extern "C" PPCFunc __imp__KeSetBasePriorityThread;
extern "C" void sub_8A148DF0(PPCContext& c, uint8_t* b){ __imp__KeSetBasePriorityThread(c,b); }
extern "C" PPCFunc __imp__ObReferenceObjectByHandle;
extern "C" void sub_8A148E04(PPCContext& c, uint8_t* b){ __imp__ObReferenceObjectByHandle(c,b); }
extern "C" PPCFunc __imp__KeInitializeDpc;
extern "C" void sub_8A148E18(PPCContext& c, uint8_t* b){ __imp__KeInitializeDpc(c,b); }
extern "C" PPCFunc __imp__VdQueryVideoFlags;
extern "C" void sub_8A148E2C(PPCContext& c, uint8_t* b){ __imp__VdQueryVideoFlags(c,b); }
extern "C" PPCFunc __imp__VdCallGraphicsNotificationRoutines;
extern "C" void sub_8A148E40(PPCContext& c, uint8_t* b){ __imp__VdCallGraphicsNotificationRoutines(c,b); }
extern "C" PPCFunc __imp__VdInitializeScalerCommandBuffer;
extern "C" void sub_8A148E54(PPCContext& c, uint8_t* b){ __imp__VdInitializeScalerCommandBuffer(c,b); }
extern "C" PPCFunc __imp__RtlFillMemoryUlong;
extern "C" void sub_8A148E68(PPCContext& c, uint8_t* b){ __imp__RtlFillMemoryUlong(c,b); }
extern "C" PPCFunc __imp__MmAllocatePhysicalMemoryEx;
extern "C" void sub_8A148E7C(PPCContext& c, uint8_t* b){ __imp__MmAllocatePhysicalMemoryEx(c,b); }
extern "C" PPCFunc __imp__ObDeleteSymbolicLink;
extern "C" void sub_8A148E90(PPCContext& c, uint8_t* b){ __imp__ObDeleteSymbolicLink(c,b); }
extern "C" PPCFunc __imp__ObCreateSymbolicLink;
extern "C" void sub_8A148EA4(PPCContext& c, uint8_t* b){ __imp__ObCreateSymbolicLink(c,b); }
extern "C" PPCFunc __imp__RtlInitAnsiString;
extern "C" void sub_8A148EB8(PPCContext& c, uint8_t* b){ __imp__RtlInitAnsiString(c,b); }
extern "C" PPCFunc __imp__KeLeaveCriticalRegion;
extern "C" void sub_8A148ECC(PPCContext& c, uint8_t* b){ __imp__KeLeaveCriticalRegion(c,b); }
extern "C" PPCFunc __imp__VdRetrainEDRAM;
extern "C" void sub_8A148EE0(PPCContext& c, uint8_t* b){ __imp__VdRetrainEDRAM(c,b); }
extern "C" PPCFunc __imp__VdRetrainEDRAMWorker;
extern "C" void sub_8A148EF4(PPCContext& c, uint8_t* b){ __imp__VdRetrainEDRAMWorker(c,b); }
extern "C" PPCFunc __imp__KeEnterCriticalRegion;
extern "C" void sub_8A148F08(PPCContext& c, uint8_t* b){ __imp__KeEnterCriticalRegion(c,b); }
extern "C" PPCFunc __imp__KeBugCheck;
extern "C" void sub_8A148F1C(PPCContext& c, uint8_t* b){ __imp__KeBugCheck(c,b); }
extern "C" PPCFunc __imp__KeSetCurrentProcessType;
extern "C" void sub_8A148F30(PPCContext& c, uint8_t* b){ __imp__KeSetCurrentProcessType(c,b); }
extern "C" PPCFunc __imp__XexCheckExecutablePrivilege;
extern "C" void sub_8A148F44(PPCContext& c, uint8_t* b){ __imp__XexCheckExecutablePrivilege(c,b); }
extern "C" PPCFunc __imp__NtOpenFile;
extern "C" void sub_8A148F58(PPCContext& c, uint8_t* b){ __imp__NtOpenFile(c,b); }
extern "C" PPCFunc __imp__NtCreateFile;
extern "C" void sub_8A148F6C(PPCContext& c, uint8_t* b){ __imp__NtCreateFile(c,b); }
static std::atomic<uint32_t> game_handles[2]{};
static void entry(PPCContext& c,uint8_t* base,uint32_t handle,unsigned why){
 auto ctx=c;
 ctx.r3.u64=handle;ctx.r4.u64=why;ctx.r5.u64=0;
 REX_CALL_INDIRECT_FUNC((handle==game_handles[0].load()?0x881676D0u:0x8904B680u));
 RLOG("entry reason %u ret %x",why,ctx.r3.u32);
}

extern "C" PPCFunc __imp__XexUnloadImage;
extern "C" void sub_8A148F80(PPCContext& c, uint8_t* b){
 auto handle=c.r3.u32;
 if(handle&&(handle==game_handles[0].load()||handle==game_handles[1].load())){
 entry(c,b,handle,0);RLOG("retain module %x",handle); c.r3.u64=0; return;
 }
 __imp__XexUnloadImage(c,b);
}
extern "C" PPCFunc __imp__XexUnloadImageAndExitThread;
extern "C" void sub_8A148F94(PPCContext& c, uint8_t* b){ __imp__XexUnloadImageAndExitThread(c,b); }
extern "C" PPCFunc __imp__XexGetProcedureAddress;
extern "C" void sub_8A148FA8(PPCContext& c, uint8_t* b){ __imp__XexGetProcedureAddress(c,b); }
extern "C" PPCFunc __imp__XexLoadImage;
extern "C" void sub_8A148FBC(PPCContext& c, uint8_t* b){
 auto base=b;
 auto n=(const char*)REX_RAW_ADDR(c.r3.u32);
 auto dst=c.r6.u32;
 auto leaf=n;
 for(auto t=n;*t;t++)if(*t=='/'||*t==92||*t==':')leaf=t+1;
 int id=!strcasecmp(leaf,"fgame.xex")?0:!strcasecmp(leaf,"cgame.xex")?1:-1;
 if(id>=0 && dst){
 auto previous=game_handles[id].load();
 if(previous){
 RLOG("reuse %s handle %x",leaf,previous);
 entry(c,b,previous,1);
 REX_STORE_U32(dst,previous);c.r3.u64=0;return;
 }
 }
 if(id==0){RLOG("waiting for startup display");usleep(11000000);during_init.store(true);}
 __imp__XexLoadImage(c,b);
 if(id>=0 && dst && c.r3.u32==0)game_handles[id].store(REX_LOAD_U32(dst));
 
 RLOG("load %s status=%x handle=%x",n,c.r3.u32,dst?REX_LOAD_U32(dst):0);
}
extern "C" PPCFunc __imp__XexGetModuleSection;
extern "C" void sub_8A148FD0(PPCContext& c, uint8_t* b){ __imp__XexGetModuleSection(c,b); }
extern "C" PPCFunc __imp__ObOpenObjectByName;
extern "C" void sub_8A148FE4(PPCContext& c, uint8_t* b){ __imp__ObOpenObjectByName(c,b); }
extern "C" PPCFunc __imp__NtPulseEvent;
extern "C" void sub_8A148FF8(PPCContext& c, uint8_t* b){ __imp__NtPulseEvent(c,b); }
extern "C" PPCFunc __imp__NtCreateSemaphore;
extern "C" void sub_8A14900C(PPCContext& c, uint8_t* b){ __imp__NtCreateSemaphore(c,b); }
extern "C" PPCFunc __imp__NtReleaseSemaphore;
extern "C" void sub_8A149020(PPCContext& c, uint8_t* b){ __imp__NtReleaseSemaphore(c,b); }
extern "C" PPCFunc __imp__NtSignalAndWaitForSingleObjectEx;
extern "C" void sub_8A149034(PPCContext& c, uint8_t* b){ __imp__NtSignalAndWaitForSingleObjectEx(c,b); }
extern "C" PPCFunc __imp__NtWaitForMultipleObjectsEx;
extern "C" void sub_8A149048(PPCContext& c, uint8_t* b){ __imp__NtWaitForMultipleObjectsEx(c,b); }
extern "C" PPCFunc __imp__ObOpenObjectByPointer;
extern "C" void sub_8A14905C(PPCContext& c, uint8_t* b){ __imp__ObOpenObjectByPointer(c,b); }
extern "C" PPCFunc __imp__ObLookupThreadByThreadId;
extern "C" void sub_8A149070(PPCContext& c, uint8_t* b){ __imp__ObLookupThreadByThreadId(c,b); }
extern "C" PPCFunc __imp__KeQueryBasePriorityThread;
extern "C" void sub_8A149084(PPCContext& c, uint8_t* b){ __imp__KeQueryBasePriorityThread(c,b); }
extern "C" PPCFunc __imp__KeSetDisableBoostThread;
extern "C" void sub_8A149098(PPCContext& c, uint8_t* b){ __imp__KeSetDisableBoostThread(c,b); }
extern "C" PPCFunc __imp__NtSuspendThread;
extern "C" void sub_8A1490AC(PPCContext& c, uint8_t* b){ __imp__NtSuspendThread(c,b); }
extern "C" PPCFunc __imp__NtQueueApcThread;
extern "C" void sub_8A1490C0(PPCContext& c, uint8_t* b){ __imp__NtQueueApcThread(c,b); }
extern "C" PPCFunc __imp__KeSetAffinityThread;
extern "C" void sub_8A1490D4(PPCContext& c, uint8_t* b){ __imp__KeSetAffinityThread(c,b); }
extern "C" PPCFunc __imp__NtWaitForSingleObjectEx;
extern "C" void sub_8A1490E8(PPCContext& c, uint8_t* b){ __imp__NtWaitForSingleObjectEx(c,b); }
extern "C" PPCFunc __imp__NtWriteFile;
extern "C" void sub_8A1490FC(PPCContext& c, uint8_t* b){ __imp__NtWriteFile(c,b); }
extern "C" PPCFunc __imp__NtCreateEvent;
extern "C" void sub_8A149110(PPCContext& c, uint8_t* b){ __imp__NtCreateEvent(c,b); }
extern "C" PPCFunc __imp__vsprintf;
extern "C" void sub_8A149124(PPCContext& c, uint8_t* b){ __imp__vsprintf(c,b); }
extern "C" PPCFunc __imp__NtClose;
extern "C" void sub_8A149138(PPCContext& c, uint8_t* b){ __imp__NtClose(c,b); }
extern "C" PPCFunc __imp__NtQueryVolumeInformationFile;
extern "C" void sub_8A14914C(PPCContext& c, uint8_t* b){ __imp__NtQueryVolumeInformationFile(c,b); }
extern "C" PPCFunc __imp__NtSetInformationFile;
extern "C" void sub_8A149160(PPCContext& c, uint8_t* b){ __imp__NtSetInformationFile(c,b); }
extern "C" PPCFunc __imp__NtQueryInformationFile;
extern "C" void sub_8A149174(PPCContext& c, uint8_t* b){ __imp__NtQueryInformationFile(c,b); }
extern "C" PPCFunc __imp__RtlNtStatusToDosError;
extern "C" void sub_8A149188(PPCContext& c, uint8_t* b){ __imp__RtlNtStatusToDosError(c,b); }
extern "C" PPCFunc __imp__NtQueryFullAttributesFile;
extern "C" void sub_8A14919C(PPCContext& c, uint8_t* b){ __imp__NtQueryFullAttributesFile(c,b); }
extern "C" PPCFunc __imp__NtQueryDirectoryFile;
extern "C" void sub_8A1491B0(PPCContext& c, uint8_t* b){ __imp__NtQueryDirectoryFile(c,b); }
extern "C" PPCFunc __imp__NtReadFileScatter;
extern "C" void sub_8A1491C4(PPCContext& c, uint8_t* b){ __imp__NtReadFileScatter(c,b); }
extern "C" PPCFunc __imp__NtReadFile;
extern "C" void sub_8A1491D8(PPCContext& c, uint8_t* b){ __imp__NtReadFile(c,b); }
extern "C" PPCFunc __imp__NtDuplicateObject;
extern "C" void sub_8A1491EC(PPCContext& c, uint8_t* b){ __imp__NtDuplicateObject(c,b); }
extern "C" PPCFunc __imp__RtlUnicodeToMultiByteN;
extern "C" void sub_8A149200(PPCContext& c, uint8_t* b){ __imp__RtlUnicodeToMultiByteN(c,b); }
extern "C" PPCFunc __imp__KeDelayExecutionThread;
extern "C" void sub_8A149214(PPCContext& c, uint8_t* b){ __imp__KeDelayExecutionThread(c,b); }
extern "C" PPCFunc __imp__ExCreateThread;
extern "C" void sub_8A149228(PPCContext& c, uint8_t* b){ __imp__ExCreateThread(c,b); }
extern "C" PPCFunc __imp__MmQueryAllocationSize;
extern "C" void sub_8A14923C(PPCContext& c, uint8_t* b){ __imp__MmQueryAllocationSize(c,b); }
extern "C" PPCFunc __imp__MmSetAddressProtect;
extern "C" void sub_8A149250(PPCContext& c, uint8_t* b){ __imp__MmSetAddressProtect(c,b); }
extern "C" PPCFunc __imp__ExTerminateThread;
extern "C" void sub_8A149264(PPCContext& c, uint8_t* b){ __imp__ExTerminateThread(c,b); }
extern "C" PPCFunc __imp____C_specific_handler;
extern "C" void sub_8A149278(PPCContext& c, uint8_t* b){ __imp____C_specific_handler(c,b); }
extern "C" PPCFunc __imp__NtAllocateVirtualMemory;
extern "C" void sub_8A14928C(PPCContext& c, uint8_t* b){ __imp__NtAllocateVirtualMemory(c,b); }
extern "C" PPCFunc __imp__KeBugCheckEx;
extern "C" void sub_8A1492A0(PPCContext& c, uint8_t* b){ __imp__KeBugCheckEx(c,b); }
extern "C" PPCFunc __imp__NtFreeVirtualMemory;
extern "C" void sub_8A1492B4(PPCContext& c, uint8_t* b){ __imp__NtFreeVirtualMemory(c,b); }
extern "C" PPCFunc __imp__RtlCompareMemoryUlong;
extern "C" void sub_8A1492C8(PPCContext& c, uint8_t* b){ __imp__RtlCompareMemoryUlong(c,b); }
extern "C" PPCFunc __imp__RtlCompareMemory;
extern "C" void sub_8A1492DC(PPCContext& c, uint8_t* b){ __imp__RtlCompareMemory(c,b); }
extern "C" PPCFunc __imp__NtQueryVirtualMemory;
extern "C" void sub_8A1492F0(PPCContext& c, uint8_t* b){ __imp__NtQueryVirtualMemory(c,b); }
extern "C" PPCFunc __imp__RtlRaiseException;
extern "C" void sub_8A149304(PPCContext& c, uint8_t* b){ __imp__RtlRaiseException(c,b); }
extern "C" PPCFunc __imp__KeGetCurrentProcessType;
extern "C" void sub_8A148AA8(PPCContext& c, uint8_t* b){ __imp__KeGetCurrentProcessType(c,b); }
extern "C" PPCFunc __imp__KeTlsAlloc;
extern "C" void sub_8A148A94(PPCContext& c, uint8_t* b){ __imp__KeTlsAlloc(c,b); }
extern "C" PPCFunc __imp__KeTlsGetValue;
extern "C" void sub_8A148A80(PPCContext& c, uint8_t* b){ __imp__KeTlsGetValue(c,b); }
extern "C" PPCFunc __imp__KeTlsSetValue;
extern "C" void sub_8A148A6C(PPCContext& c, uint8_t* b){ __imp__KeTlsSetValue(c,b); }
extern "C" PPCFunc __imp__KeTlsFree;
extern "C" void sub_8A148A58(PPCContext& c, uint8_t* b){ __imp__KeTlsFree(c,b); }
extern "C" PPCFunc __imp__VdGetCurrentDisplayGamma;
extern "C" void sub_8A148CD8(PPCContext& c, uint8_t* b){ __imp__VdGetCurrentDisplayGamma(c,b); }
extern "C" PPCFunc __imp__RtlUnwind;
extern "C" void sub_8A1493B8(PPCContext& c, uint8_t* b){ __imp__RtlUnwind(c,b); }
extern "C" PPCFunc __imp__RtlInitializeCriticalSectionAndSpinCount;
extern "C" void sub_8A1493CC(PPCContext& c, uint8_t* b){ __imp__RtlInitializeCriticalSectionAndSpinCount(c,b); }
extern "C" PPCFunc __imp__KeEnableFpuExceptions;
extern "C" void sub_8A1493E0(PPCContext& c, uint8_t* b){ __imp__KeEnableFpuExceptions(c,b); }
extern "C" PPCFunc __imp__RtlImageXexHeaderField;
extern "C" void sub_8A1493F4(PPCContext& c, uint8_t* b){ __imp__RtlImageXexHeaderField(c,b); }
extern "C" PPCFunc __imp__HalReturnToFirmware;
extern "C" void sub_8A149408(PPCContext& c, uint8_t* b){ __imp__HalReturnToFirmware(c,b); }
extern "C" PPCFunc __imp__KeQuerySystemTime;
extern "C" void sub_8A14941C(PPCContext& c, uint8_t* b){ __imp__KeQuerySystemTime(c,b); }
extern "C" PPCFunc __imp__RtlMultiByteToUnicodeN;
extern "C" void sub_8A149430(PPCContext& c, uint8_t* b){ __imp__RtlMultiByteToUnicodeN(c,b); }
extern "C" PPCFunc __imp__RtlFreeAnsiString;
extern "C" void sub_8A149444(PPCContext& c, uint8_t* b){ __imp__RtlFreeAnsiString(c,b); }
extern "C" PPCFunc __imp__RtlUnicodeStringToAnsiString;
extern "C" void sub_8A149458(PPCContext& c, uint8_t* b){ __imp__RtlUnicodeStringToAnsiString(c,b); }
extern "C" PPCFunc __imp__RtlInitUnicodeString;
extern "C" void sub_8A14946C(PPCContext& c, uint8_t* b){ __imp__RtlInitUnicodeString(c,b); }
extern "C" PPCFunc __imp__NtFlushBuffersFile;
extern "C" void sub_8A149480(PPCContext& c, uint8_t* b){ __imp__NtFlushBuffersFile(c,b); }
extern "C" PPCFunc __imp__NtResumeThread;
extern "C" void sub_8A149494(PPCContext& c, uint8_t* b){ __imp__NtResumeThread(c,b); }
extern "C" PPCFunc __imp__NtSetEvent;
extern "C" void sub_8A1494A8(PPCContext& c, uint8_t* b){ __imp__NtSetEvent(c,b); }
extern "C" PPCFunc __imp__NtCreateMutant;
extern "C" void sub_8A1494BC(PPCContext& c, uint8_t* b){ __imp__NtCreateMutant(c,b); }
extern "C" PPCFunc __imp__NtReleaseMutant;
extern "C" void sub_8A1494D0(PPCContext& c, uint8_t* b){ __imp__NtReleaseMutant(c,b); }
extern "C" PPCFunc __imp__DbgBreakPoint;
extern "C" void sub_8A1494E4(PPCContext& c, uint8_t* b){ __imp__DbgBreakPoint(c,b); }
extern "C" PPCFunc __imp__RtlTimeToTimeFields;
extern "C" void sub_8A1494F8(PPCContext& c, uint8_t* b){ __imp__RtlTimeToTimeFields(c,b); }
extern "C" PPCFunc __imp__RtlTimeFieldsToTime;
extern "C" void sub_8A14950C(PPCContext& c, uint8_t* b){ __imp__RtlTimeFieldsToTime(c,b); }
extern "C" PPCFunc __imp__RtlTryEnterCriticalSection;
extern "C" void sub_8A149520(PPCContext& c, uint8_t* b){ __imp__RtlTryEnterCriticalSection(c,b); }
extern "C" PPCFunc __imp__XAudioGetVoiceCategoryVolume;
extern "C" void sub_8A149534(PPCContext& c, uint8_t* b){ __imp__XAudioGetVoiceCategoryVolume(c,b); }
extern "C" PPCFunc __imp__MmMapIoSpace;
extern "C" void sub_8A149548(PPCContext& c, uint8_t* b){ __imp__MmMapIoSpace(c,b); }
extern "C" PPCFunc __imp__XMACreateContext;
extern "C" void sub_8A14955C(PPCContext& c, uint8_t* b){ __imp__XMACreateContext(c,b); }
extern "C" PPCFunc __imp__XMAReleaseContext;
extern "C" void sub_8A149570(PPCContext& c, uint8_t* b){ __imp__XMAReleaseContext(c,b); }
extern "C" PPCFunc __imp__KeWaitForMultipleObjects;
extern "C" void sub_8A149584(PPCContext& c, uint8_t* b){ __imp__KeWaitForMultipleObjects(c,b); }
extern "C" PPCFunc __imp__XAudioSubmitRenderDriverFrame;
extern "C" void sub_8A149598(PPCContext& c, uint8_t* b){ __imp__XAudioSubmitRenderDriverFrame(c,b); }
extern "C" PPCFunc __imp__XAudioUnregisterRenderDriverClient;
extern "C" void sub_8A1495AC(PPCContext& c, uint8_t* b){ __imp__XAudioUnregisterRenderDriverClient(c,b); }
extern "C" PPCFunc __imp__XAudioRegisterRenderDriverClient;
extern "C" void sub_8A1495C0(PPCContext& c, uint8_t* b){ __imp__XAudioRegisterRenderDriverClient(c,b); }
extern "C" PPCFunc __imp__XAudioGetSpeakerConfig;
extern "C" void sub_8A1495D4(PPCContext& c, uint8_t* b){ __imp__XAudioGetSpeakerConfig(c,b); }
extern "C" PPCFunc __imp__NtClearEvent;
extern "C" void sub_8A1495E8(PPCContext& c, uint8_t* b){ __imp__NtClearEvent(c,b); }