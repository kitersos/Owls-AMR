package kr.almr;
import android.app.*;
import java.io.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
public final class DevicePanel {
 private static final String[] high={"720p","1080p","1440p","4K"};
 private static final String[] pixels={"1280×720","1920×1080","2560×1440","3840×2160"};
 public static void windowFlags(Window w,int flags){
  android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());
  if(android.os.Looper.myLooper()==main.getLooper())w.addFlags(flags);
  else main.post(()->{if(w.getDecorView().isAttachedToWindow())w.addFlags(flags);});
 }
 private static int level;
 public static String join(String prefix,String suffix){
  android.util.Log.i("AliceKR","request="+level+" base="+suffix+" flag="+prefix);
  if("--renut_resolution=".equals(prefix)&&"720p".equals(suffix)&&level>0)return prefix+high[level];
  return prefix.concat(suffix);
 }
 private void syncResolution(int n){
  level=n>=0&&n<high.length?n:0;
  try{
   String[] names=(String[])field("RES_L").get(null);
   names[5]=pixels[level]+" · "+(level==0?"기본":high[level]+" 시험");
  }catch(Exception e){level=0;error(e);}
 }
 private static volatile boolean classic;
 private static native boolean prepareClassic();
 public static String[] libraries(Activity game){
  classic=game.getIntent().getBooleanExtra("krClassic",false);
  return new String[]{"rexruntime",classic?"classic":"main"};
 }
 public static Object[] gameArgs(List<String> original,Object[] dest){
  ArrayList<String> args=new ArrayList<>(original);
  if(classic){
   System.loadLibrary("wonder1_cgame");System.loadLibrary("wonder1_fgame");System.loadLibrary("wonder1_fakk2");
   if(!prepareClassic())throw new IllegalStateException("1편 모듈 준비 실패");
   if(!Collections.replaceAll(args,"--sa2_renderer=renut","--sa2_renderer=xenos"))throw new IllegalStateException("renderer");
   Collections.replaceAll(args,"--sa2_renut_chain_reuse=false","--gpu_plugin=xenos");
  }else{
   int cap=hostApp==null?30:hostApp.getSharedPreferences("kr_ui",0).getInt("frame_rate",30);
   cap=cap==60?60:30;
   args.add("--alice_frame_rate="+cap);
   android.util.Log.i("AliceKR","main frame limit="+cap);
  }
  android.util.Log.i("AliceKR",classic?"American McGee / Xenos":"Madness Returns / ReNUT");
  return args.toArray(dest);
 }
 // Draw the standalone menu labels in the engine's bottom-up BGRA format.
 private static void loadScreen(File dir)throws Exception{
  File file=new File(dir,"loadsave_xbox.urc");
  if(!file.isFile())return;
  byte[] src=java.nio.file.Files.readAllBytes(file.toPath());
  String sha=String.format(Locale.ROOT,"%064x",new java.math.BigInteger(1,java.security.MessageDigest.getInstance("SHA-256").digest(src)));
  if(!sha.equals("728af0081a108bd0e1cac5bebd11783e88e63f63b195e956991d170f822e78c6"))return;
  String[] parts=new String(src,"UTF-8").split("resource");
  if(parts.length!=45||!parts[43].contains("저장 장치 변경"))return;
  StringBuilder result=new StringBuilder(parts[0]);
  for(int i=1;i<=42;i++){
   String part=parts[i];
   if(i==29||i==31||i==33||i==41){
    String pos=i==29?"20 8":"35 8";
    part=part.replace("35 9.33333333",pos);
    if(i==41)part=part.replace("fontpos","fontscale 0.8\r\n fontpos");
   }
   if(i==36)part=part.replace("375 313.66666667","388 309");
   result.append("resource").append(part);
  }
  result.append("\r\nend.\r\n");
  File tmp=File.createTempFile("owl-load",".tmp",dir);
  try{java.nio.file.Files.write(tmp.toPath(),result.toString().getBytes("UTF-8"));
   java.nio.file.Files.move(tmp.toPath(),file.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
  finally{tmp.delete();}
 }
 private static void exitLabels(File game)throws Exception{
  File dir=new File(game,"base/INT");
  loadScreen(dir);
  String[] keys={"quit","quit_on","return"};
  String[] originals={"f0183d0929b4f26ba94e183a90caae2d8d26bfd2a221bbcd5053b2b1c968afb6","893cad2defe1e17ed5a1088814a66b90eb60e420010f8d2406eb929bd0c8111c","bf6159856c810535a26886aa06a31a044f9d6c5888ab7d29aec09891a2cabc98"};
  for(int i=0;i<3;i++){
   File file=new File(dir,"kr_"+keys[i]+".tga");
   if(!file.isFile())continue;
   try(InputStream in=new FileInputStream(file)){
    if(!originals[i].equals(String.format(Locale.ROOT,"%064x",new java.math.BigInteger(1,digest(in,null)))))continue;
   }
   boolean ask=i==2,on=i==1;
   int w=ask?512:328,h=ask?112:124;
   Bitmap surface=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
   Canvas c=new Canvas(surface);Paint t=new Paint(Paint.ANTI_ALIAS_FLAG);
   c.drawColor(ask?0xff121013:on?0xff681d28:0xff191318);
   if(!ask){
    t.setStyle(Paint.Style.STROKE);t.setStrokeWidth(2);
    t.setColor(on?0xffeac587:0xff927452);c.drawRect(3,3,w-3,h-3,t);
    t.setColor(0xff4f3831);c.drawRect(8,8,w-8,h-8,t);
   }
   t.setStyle(Paint.Style.FILL);t.setTypeface(Typeface.DEFAULT_BOLD);
   t.setColor(ask?0xffffdfac:on?0xfffff7ce:0xffe8d7b1);
   t.setTextAlign(Paint.Align.CENTER);t.setTextSize(ask?36:62);
   String msg=ask?"게임 선택으로 돌아갈까요?":"종료";
   while(t.measureText(msg)>w-24)t.setTextSize(t.getTextSize()-1);
   c.drawText(msg,w/2f,(h-t.ascent()-t.descent())/2,t);
   java.nio.ByteBuffer data=java.nio.ByteBuffer.allocate(18+w*h*4).order(java.nio.ByteOrder.LITTLE_ENDIAN);
   data.put(2,(byte)2);data.position(12);data.putShort((short)w).putShort((short)h).put((byte)32).put((byte)8);
   int[] row=new int[w];
   for(int y=h-1;y>=0;y--){surface.getPixels(row,0,w,0,y,w,1);for(int pixel:row)data.putInt(pixel);}
   surface.recycle();
   File tmp=File.createTempFile("owl-label",".tmp",dir);
   try{java.nio.file.Files.write(tmp.toPath(),data.array());
    java.nio.file.Files.move(tmp.toPath(),file.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
   finally{tmp.delete();}
  }
 }
 private void startClassic(){
  try{
   File root=packRoot(a);
   if(!hasFirst(root)){pickClassic();return;}
   File game=firstDir(root),src=new File(game,"fakk2.xex"),boot=new File(game,"Default.xex");
   exitLabels(game);
   byte[] original=java.nio.file.Files.readAllBytes(src.toPath());
   byte[] image=original.clone();
   java.nio.ByteBuffer header=java.nio.ByteBuffer.wrap(image);
   if(header.getInt(0)!=0x58455832||header.getInt(4)!=9||header.getInt(20)!=10||header.getInt(16)<144)throw new IOException("지원하지 않는 DLC 헤더");
   for(int k=104;k<144;k++)if(image[k]!=0)throw new IOException("헤더 공간 부족");
   // Give the standalone copy the title TLS slots and stack used by the host.
   System.arraycopy(image,88,image,104,16);
   header.putInt(4,1).putInt(20,12);
   header.putInt(88,0x20104).putInt(92,128).putInt(128,64);
   header.putInt(96,0x20200).putInt(100,0x40000);
   byte[] prev=boot.exists()?java.nio.file.Files.readAllBytes(boot.toPath()):null;
   if(!Arrays.equals(prev,image)){
    if(prev!=null&&!Arrays.equals(prev,original))throw new IOException("기존 Default.xex 보존");
    File temp=File.createTempFile("boot-",".tmp",game);
    try{java.nio.file.Files.write(temp.toPath(),image);
     java.nio.file.Files.move(temp.toPath(),boot.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
    finally{if(temp.exists())temp.delete();}
   }
   int driver=field("driverMode").getInt(a);
   Intent i=new Intent().setClassName(a,"com.alice.android.AliceActivity");
   i.putExtra("krClassic",true).putExtra("game_folder_path",game.getAbsolutePath())
    .putExtra("driver_mode",driver==1?"custom":driver==0?"bundled":"system")
    .putExtra("custom_driver_name",(String)field("customDriverName").get(a)).putExtra("user_language",1);
   a.startActivity(i);
  }catch(Exception e){android.util.Log.e("AliceKR","classic",e);error(e);}
 }
 private void pickClassic()throws Exception{
  FragmentManager fm=a.getFragmentManager();
  PackPicker picker=(PackPicker)fm.findFragmentByTag("kr-pack");
  if(picker==null){picker=new PackPicker();fm.beginTransaction().add(picker,"kr-pack").commitNow();}
  picker.label=classicZip;
  picker.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip"),73);
 }
 private TextView classicZip;
 private void classicFileRow(){
  try{
   View folder=(View)field("valGameFolder").get(a);
   ViewGroup folderRow=(ViewGroup)folder.getParent();
   LinearLayout files=(LinearLayout)folderRow.getParent();
   int position=files.indexOfChild(folderRow)+2;
   LinearLayout temporary=new LinearLayout(a);
   temporary.setOrientation(LinearLayout.VERTICAL);
   Method pill=a.getClass().getDeclaredMethod("addPill",LinearLayout.class,String.class,View.OnClickListener.class);
   pill.setAccessible(true);
   classicZip=(TextView)pill.invoke(a,temporary,"1편 DLC ZIP",(View.OnClickListener)v->{try{pickClassic();}catch(Exception ex){error(ex);}});
   classicZip.setText((hasFirst(packRoot(a))?"설치됨 · ":"")+"ZIP 선택 ›");
   classicZip.setTextSize(12.5f);
   while(temporary.getChildCount()>0){
    View child=temporary.getChildAt(0);temporary.removeViewAt(0);files.addView(child,position++);
   }
  }catch(Exception ex){android.util.Log.e("AliceKR","DLC file row",ex);error(ex);}
 }
 private void classicRow(LinearLayout column){
  TextView cache=null;
  for(int i=0;i<column.getChildCount();i++){
   View child=column.getChildAt(i);
   if(child instanceof TextView && ((TextView)child).getText().toString().equals("파이프라인 캐시 지우기"))cache=(TextView)child;
  }
  if(cache==null)throw new IllegalStateException("캐시 버튼을 찾을 수 없습니다.");
  int position=column.indexOfChild(cache);
  column.removeView(cache);
  if(position>0 && column.getChildAt(position-1).getClass()==View.class){column.removeViewAt(--position);}
  LinearLayout row=new LinearLayout(a);
  for(int j=0;j<2;j++){
   TextView v=j==0?text("1편 실행",14,0xffffe4ad):cache;
   if(j==1){v.setText("파이프라인 캐시\n지우기");v.setTextSize(12.5f);v.setTextColor(0xfff3e8dc);}
   v.setGravity(Gravity.CENTER);v.setTypeface(Typeface.DEFAULT_BOLD);
   v.setMaxLines(2);v.setIncludeFontPadding(true);v.setPadding(dp(5),dp(4),dp(5),dp(4));
   v.setMinimumHeight(dp(48));
   v.setFocusable(true);v.setBackground(box(0xff292122,0xff946c41));
   v.setOnFocusChangeListener((item,on)->item.setBackground(box(on?0xff624234:0xff292122,on?0xffffdfa1:0xff946c41)));
   if(j==0)v.setOnClickListener(view->startClassic());
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,j==0?1:1.25f);if(j==1)lp.leftMargin=dp(6);row.addView(v,lp);
  }
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.topMargin=dp(6);
  column.addView(row,position,lp);
 }
 private void fitLaunchColumn(LinearLayout column){
  int launch=-1;
  for(int i=0;i<column.getChildCount();i++){
   View child=column.getChildAt(i);
   if(child instanceof TextView && ((TextView)child).getText().toString().equals("매드니스 리턴즈 실행")){launch=i;break;}
  }
  if(launch<=0)return;
  LinearLayout information=new LinearLayout(a);information.setOrientation(LinearLayout.VERTICAL);
  for(int i=0;i<launch;i++){
   View child=column.getChildAt(0);column.removeViewAt(0);information.addView(child);
  }
  ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);
  scroll.addView(information,new ScrollView.LayoutParams(-1,-2));
  column.setGravity(Gravity.TOP);
  column.addView(scroll,0,new LinearLayout.LayoutParams(-1,0,1));
 }
 private static native boolean takeReturn();
 private static native int classicFrames();
 private static TextView statsLabel(View v){
  if(v instanceof TextView && ((TextView)v).getText().toString().contains(" FPS |"))return (TextView)v;
  if(v instanceof ViewGroup){
   ViewGroup group=(ViewGroup)v;
   for(int i=0;i<group.getChildCount();i++){
    TextView label=statsLabel(group.getChildAt(i));
    if(label!=null)return label;
   }
  }
  return null;
 }
 private static void classicStats(Activity a){
  View root=a.getWindow().getDecorView();
  root.postDelayed(new Runnable(){
   long last=android.os.SystemClock.elapsedRealtime();
   int frames=classicFrames(),fps;
   TextView label;
   public void run(){
    if(a.isDestroyed()||a.isFinishing())return;
    long now=android.os.SystemClock.elapsedRealtime();
    int count=classicFrames();
    fps=Math.round((count-frames)*1000f/Math.max(1,now-last));
    frames=count;last=now;
    if(label==null||!label.isAttachedToWindow()){
     label=statsLabel(root);
     if(label!=null){
      android.text.InputFilter[] old=label.getFilters();
      android.text.InputFilter[] filters=java.util.Arrays.copyOf(old,old.length+1);
      filters[old.length]=(src,start,end,dst,dstart,dend)->{
       String x=src.subSequence(start,end).toString();
       int k=x.indexOf(" FPS |");
       return k>0?fps+x.substring(k):null;
      };
      label.setFilters(filters);
     }
    }
    if(label!=null)label.setText(label.getText().toString());
    root.postDelayed(this,1000);
   }
  },1000);
 }
 private static void watchReturn(Activity a){
  View v=a.getWindow().getDecorView();
  v.postDelayed(new Runnable(){
   public void run(){
    if(a.isDestroyed()||a.isFinishing())return;
    if(!a.hasWindowFocus()||!takeReturn()){v.postDelayed(this,150);return;}
    leaveGame(a);
   }
  },150);
 }
 private static boolean leaving;
 public static void leaveGame(Activity a){
  if(leaving||a.isFinishing()||a.isDestroyed())return;
  leaving=true;
    android.os.ResultReceiver ready=new android.os.ResultReceiver(new android.os.Handler(a.getMainLooper())){
     protected void onReceiveResult(int code,android.os.Bundle data){
      new File(a.getFilesDir(),"boot_in_progress.flag").delete();
      android.os.Process.killProcess(android.os.Process.myPid());
     }
    };
    try{a.startActivity(new Intent(a,ReturnActivity.class).putExtra("ready",ready));}
    catch(Exception e){leaving=false;android.util.Log.e("AliceBridge","handoff",e);}
 }
 public static final class ReturnActivity extends Activity {
  protected void onCreate(android.os.Bundle state){
   super.onCreate(state);
   TextView status=new TextView(this);
   status.setGravity(Gravity.CENTER);status.setBackgroundColor(0xff161116);
   status.setTextColor(0xffefd5a1);status.setTextSize(22);
   status.setText("게임 선택으로 돌아가는 중…");setContentView(status);
   android.os.ResultReceiver ready=getIntent().getParcelableExtra("ready");
   if(ready==null){finish();return;}
   ready.send(1,null);
   status.postDelayed(()->{
    if(isFinishing()||isDestroyed())return;
    Intent home=new Intent().setClassName(this,"com.alice.android.LauncherActivity");
    home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(home);finish();
   },850);
  }
 }
 private static native boolean registerFirst();
 private static boolean registered;
 private static final class Idle implements View.OnTouchListener,Runnable {
  final View controls,exit;
  boolean hidden,swallow;
  float alpha;
  int oldExit;
  static Object get(Object target,String key)throws Exception{
   Field f=target.getClass().getDeclaredField(key);f.setAccessible(true);return f.get(target);
  }
  Idle(Activity game)throws Exception{
   controls=(View)get(game,"controls");exit=(View)get(game,"exitButton");
   if(controls==null||exit==null)throw new IllegalStateException();
   controls.setOnTouchListener(this);controls.postDelayed(this,4000);
  }
  public void run(){
   if(!controls.isAttachedToWindow()||hidden)return;
   try{if((Boolean)get(controls,"editing")){controls.postDelayed(this,4000);return;}}catch(Exception e){return;}
   alpha=controls.getAlpha();oldExit=exit.getVisibility();
   controls.setAlpha(0f);exit.setVisibility(View.INVISIBLE);hidden=true;
  }
  public boolean onTouch(View v,MotionEvent e){
   int what=e.getActionMasked();
   controls.removeCallbacks(this);
   if(what==MotionEvent.ACTION_DOWN){
    swallow=hidden;
    // Let the native touch handler consume the first tap when both timers hid the pad.
    try{if(hidden&&(Boolean)get(controls,"hiddenByGamepad"))swallow=false;}catch(Exception ignored){}
    if(hidden){
     controls.setAlpha(alpha);exit.setVisibility(oldExit);hidden=false;
    }
   }
   if(what==MotionEvent.ACTION_UP||what==MotionEvent.ACTION_CANCEL)controls.postDelayed(this,4000);
   return swallow;
  }
 }
 private static void register(Activity host){
  if(registered)return;
  registered=true;
  host.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
   public void onActivityCreated(Activity activity,android.os.Bundle b){
    if(!activity.getClass().getName().equals("com.alice.android.AliceActivity"))return;
    if(activity.getIntent().getBooleanExtra("krClassic",false))activity.getWindow().getDecorView().postDelayed(new Runnable(){
     int tries;
     public void run(){
      if(activity.isDestroyed()||activity.isFinishing())return;
      try{
       System.loadLibrary("wonder1_cgame");System.loadLibrary("wonder1_fgame");System.loadLibrary("wonder1_fakk2");
       watchReturn(activity);classicStats(activity);
      }catch(Throwable t){android.util.Log.e("AliceBridge","init",t);}
     }
    },3500);
    if(!activity.getSharedPreferences("kr_ui",0).getBoolean("idle",Build.MODEL.toLowerCase(Locale.ROOT).contains("retroid")))return;
    activity.getWindow().getDecorView().postDelayed(new Runnable(){
     int attempts;
     public void run(){
      if(activity.isDestroyed()||activity.isFinishing())return;
      try{new Idle(activity);}catch(Exception ex){if(++attempts<12)activity.getWindow().getDecorView().postDelayed(this,350);}
     }
    },700);
   }
   public void onActivityStarted(Activity a){}
   public void onActivityResumed(Activity a){}
   public void onActivityPaused(Activity a){}
   public void onActivityStopped(Activity a){}
   public void onActivityDestroyed(Activity a){}
   public void onActivitySaveInstanceState(Activity a,android.os.Bundle b){}
  });
 }
 private final Activity a;
 private final int accent=0xff67dfac;
 private DevicePanel(Activity activity){a=activity;}
 private int dp(int x){return Math.round(a.getResources().getDisplayMetrics().density*x);}
 private Field field(String s)throws Exception{
  Field f=a.getClass().getDeclaredField(s);f.setAccessible(true);return f;
 }
 private Object call(String s)throws Exception{
  Method m=a.getClass().getDeclaredMethod(s);m.setAccessible(true);return m.invoke(a);
 }
 private GradientDrawable box(int fill,int edge){
  GradientDrawable b=new GradientDrawable();b.setColor(fill);b.setStroke(dp(1),edge);b.setCornerRadius(dp(12));return b;
 }
 private TextView text(String s,int size,int color){
  TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  t.setPadding(dp(10),dp(6),dp(10),dp(6));return t;
 }
 private void error(Exception e){Toast.makeText(a,"기기 설정을 적용하지 못했습니다. "+e.getClass().getSimpleName(),Toast.LENGTH_LONG).show();}
 public static void attach(Activity a,FrameLayout root,LinearLayout column){
  hostApp=a.getApplicationContext();register(a);
  if(a.getIntent().getBooleanExtra("krReturn",false)){
   a.getIntent().removeExtra("krReturn");
   root.postDelayed(()->{
    if(a.isFinishing()||a.isDestroyed())return;
    try{Method m=a.getClass().getDeclaredMethod("launchGame");m.setAccessible(true);m.invoke(a);}
    catch(Exception e){android.util.Log.e("AliceBridge","relaunch",e);}
   },650);
  }
  final DevicePanel panel=new DevicePanel(a);
  SharedPreferences ui=a.getSharedPreferences("kr_ui",0);
  if(!ui.getBoolean("dump_notice",false))root.post(()->{
   if(a.isFinishing()||a.isDestroyed())return;
   new AlertDialog.Builder(a,android.R.style.Theme_Material_Dialog_Alert)
    .setTitle("Xbox 360 게임 준비")
    .setMessage("이 APK에는 게임 ISO나 추출한 게임 폴더가 포함되어 있지 않습니다. 본인이 보유한 Xbox 360판 앨리스 매드니스 리턴즈를 직접 덤프한 뒤 ISO 또는 Default.xex가 있는 폴더를 선택하세요.\n\n런처는 한국어로 표시됩니다. 게임 내 한국어는 별도 한글 패치가 필요합니다.\n\n원 포트  ·  Wonderland123-pts / ALMR-Liddell\n비공식 한국어 수정판")
    .setPositiveButton("확인",(dlg,which)->ui.edit().putBoolean("dump_notice",true).apply()).show();
  });
  panel.classicRow(column);
  root.post(panel::classicFileRow);
  panel.syncResolution(a.getSharedPreferences("kr_ui",0).getInt("high",0));
  TextView b=panel.text("기기 설정 · 백업 · DLC",13,panel.accent);
  b.setGravity(Gravity.CENTER);b.setTypeface(Typeface.DEFAULT_BOLD);
  b.setBackground(panel.box(0xee14262b,0xff398c7a));b.setFocusable(true);
  b.setOnFocusChangeListener((v,f)->v.setBackground(panel.box(f?0xff226055:0xee14262b,f?panel.accent:0xff398c7a)));
  b.setOnClickListener(v->{try{panel.open();}catch(Exception e){panel.error(e);}});
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,panel.dp(44));p.topMargin=panel.dp(8);
  p.height=panel.dp(56);column.addView(b,p);
  panel.fitLaunchColumn(column);
  b.post(new Runnable(){
   public void run(){
    if(!b.isAttachedToWindow())return;
    String label="기기 설정 · 백업 · DLC\n"+panel.summary();
    if(!label.contentEquals(b.getText()))b.setText(label);
    b.postDelayed(this,800);
   }
  });
 }
 private RadioGroup group(String[] names,int selected){
  RadioGroup g=new RadioGroup(a);g.setOrientation(LinearLayout.VERTICAL);
  for(int i=0;i<names.length;i++){
   RadioButton b=new RadioButton(a);b.setId(View.generateViewId());b.setText(names[i]);b.setTextColor(Color.WHITE);
   b.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));b.setTextSize(13);b.setMinHeight(dp(40));
   g.addView(b,new RadioGroup.LayoutParams(-1,-2));b.setChecked(i==selected);
  }return g;
 }
 private int index(RadioGroup g){return g.indexOfChild(g.findViewById(g.getCheckedRadioButtonId()));}
 private static final String[] files={"libvulkan_kr_bones13.so","libvulkan_kr_kbase2631.so","libvulkan_kr_faux200.so","libvulkan_kr_faux117.so","vulkan.ad0863.so","libvulkan_kr_turnip27.so","libvulkan_kr_turnipz.so"};
 private static final String[] archives={"BonesDriver-Stable-1.3.zip","Mesa-PanVK-Android-v26.3.1-795ca7ff-adrenotools.zip","panvk_faux123_universal_v2.0.0.adpkg.zip","panvk_faux123_v1.1.7.adpkg.zip","v863.1.zip","Turnip_v27.0.0-R3.zip","TurnipZ-0.5.0.zip"};
 private java.io.File folder(){return new java.io.File(a.getFilesDir(),"custom_gpu_driver");}
 private String extract(int idx)throws Exception{
  java.io.File dir=folder();dir.mkdirs();
  String main=idx==0?"vulkan.cemu.so":idx==4?"vulkan.ad0863.so":idx>=5?"libvulkan_freedreno.so":"libvulkan_panfrost.so";
  int count=0;boolean found=false;
  try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(a.getAssets().open("kr/"+archives[idx]))){
   for(java.util.zip.ZipEntry e;(e=zip.getNextEntry())!=null;){
    String n=e.getName();
    if(!n.equals(main)&&(idx!=4||!n.matches("[a-zA-Z0-9_.-]+[.]so")))continue;
    java.io.File tmp=java.io.File.createTempFile("driver",".part",dir);
    try{
     try(java.io.FileOutputStream out=new java.io.FileOutputStream(tmp)){
      byte[] buf=new byte[65536];int len;
      while((len=zip.read(buf))!=-1)out.write(buf,0,len);
      out.getFD().sync();
     }
     if(tmp.length()==0||!tmp.renameTo(new java.io.File(dir,n.equals(main)?files[idx]:n)))throw new java.io.IOException("driver");
     count++;found|=n.equals(main);
    }finally{tmp.delete();}
   }
  }
  if(!found||count!=(idx==4?8:1))throw new java.io.IOException("missing driver");
  return files[idx];
 }
 private LinearLayout page(String heading){
  LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);
  l.addView(text(heading,15,0xffffbc72));return l;
 }
 private void option(LinearLayout list,CheckBox box,String title,String detail){
  LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setFocusable(true);
  LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);
  body.addView(text(title,14,Color.WHITE));body.addView(text(detail,12,0xffb4c6ce));
  row.addView(body,new LinearLayout.LayoutParams(0,-2,1));
  box.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
  box.setClickable(false);box.setFocusable(false);box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  row.addView(box);row.setOnClickListener(v->box.toggle());
  row.setOnFocusChangeListener((v,on)->v.setBackgroundColor(on?0xff254951:0));
  row.setContentDescription(title+(box.isChecked()?" 켜짐":" 꺼짐"));
  box.setOnCheckedChangeListener((b,on)->row.setContentDescription(title+(on?" 켜짐":" 꺼짐")));
  list.addView(row);
 }
 private static final String[] driverNames={"Bones 1.3","PanVK 26.3.1","faux123 2.0.0","faux123 1.1.7","Qualcomm 863.1","Turnip 27 R3","TurnipZ 0.5.0"};
 private String summary(){
  try{
   int mode=field("driverMode").getInt(a);
   String name=String.valueOf(field("customDriverName").get(a));
   int n=Arrays.asList(files).indexOf(name);
   String driver=mode==2?"시스템":mode==0?"내장 Turnip":n<0?"가져온 드라이버":driverNames[n];
   String res=((String[])field("RES_L").get(null))[field("resIdx").getInt(a)].split(" ")[0];
   return driver+" · "+res+(ready(a,(String)field("isoUri").get(a))&&a.getSharedPreferences("kr_ui",0).getBoolean("hp_zero",false)?" · 치트":"");
  }catch(Exception e){return "드라이버 · 해상도 · 패드";}
 }
 private static final java.util.concurrent.atomic.AtomicBoolean writing=new java.util.concurrent.atomic.AtomicBoolean();
 private static final String titlePath="B13EBABEBABEBABE/45410916/";
 private static final String[] savePaths={"00000001/Alice2Checkpoint.sav/Alice2Checkpoint.sav","Headers/00000001/Alice2Checkpoint.sav.header","00000001/GameConfig.CFG/GameConfig.CFG","Headers/00000001/GameConfig.CFG.header"};
 private File saved(String path)throws IOException{
  File dir=a.getExternalFilesDir(null);
  if(dir==null)throw new IOException("저장소에 접근할 수 없습니다.");
  return new File(dir,"user/"+titlePath+path);
 }
 private static byte[] digest(InputStream in,OutputStream out)throws Exception{
  java.security.MessageDigest hash=java.security.MessageDigest.getInstance("SHA-256");
  byte[] buf=new byte[32768];int n;
  while((n=in.read(buf))!=-1){hash.update(buf,0,n);if(out!=null)out.write(buf,0,n);}
  return hash.digest();
 }
 private String backup()throws Exception{
  Map<String,byte[]> hashes=new LinkedHashMap<>();
  String filename="Alice360-"+new java.text.SimpleDateFormat("yyyyMMdd-HHmmss-SSS",Locale.US).format(new Date())+".zip";
  ContentResolver resolver=a.getContentResolver();
  ContentValues v=new ContentValues();
  v.put("_display_name",filename);v.put("mime_type","application/zip");
  v.put("relative_path","Download/Alice360/");v.put("is_pending",1);
  android.net.Uri uri=resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
  if(uri==null)throw new IOException("다운로드 폴더를 확인하세요.");
  boolean ok=false;
  try{
   try(java.util.zip.ZipOutputStream zip=new java.util.zip.ZipOutputStream(new BufferedOutputStream(resolver.openOutputStream(uri)))){
    for(String path:savePaths){
     File f=saved(path);
     if(!f.isFile()||f.length()==0)throw new IOException("저장 파일이 불완전합니다.");
     java.util.zip.ZipEntry e=new java.util.zip.ZipEntry(titlePath+path);
     e.setTime(f.lastModified());zip.putNextEntry(e);
     try(InputStream in=new FileInputStream(f)){hashes.put(e.getName(),digest(in,zip));}
     zip.closeEntry();
    }
   }
   try(java.util.zip.ZipInputStream in=new java.util.zip.ZipInputStream(new BufferedInputStream(resolver.openInputStream(uri)))){
    for(String path:savePaths){
     java.util.zip.ZipEntry e=in.getNextEntry();
     if(e==null||!e.getName().equals(titlePath+path)||!Arrays.equals(hashes.get(e.getName()),digest(in,null)))throw new IOException("백업 검증 실패");
     try(InputStream src=new FileInputStream(saved(path))){
      if(!Arrays.equals(hashes.get(e.getName()),digest(src,null)))throw new IOException("저장 파일이 바뀌었습니다. 다시 시도하세요.");
     }
    }
    if(in.getNextEntry()!=null)throw new IOException("백업 구성 오류");
   }
   v.clear();v.put("is_pending",0);
   if(resolver.update(uri,v,null,null)!=1)throw new IOException("저장 실패");
   ok=true;return filename;
  }finally{if(!ok)resolver.delete(uri,null,null);}
 }
 private LinearLayout saves(){
  LinearLayout list=page("세이브 백업");
  boolean ready=Build.VERSION.SDK_INT>=29;
  String stamp="저장된 체크포인트가 없습니다.";
  try{
   File f=saved(savePaths[0]);
   if(f.isFile())stamp="체크포인트 수정   ·   "+new java.text.SimpleDateFormat("yyyy.MM.dd  HH:mm",Locale.KOREA).format(new Date(f.lastModified()));
   for(String path:savePaths)if(saved(path).length()==0)ready=false;
  }catch(Exception ex){ready=false;}
  list.addView(text(stamp,14,Color.WHITE));
  list.addView(text("체크포인트와 게임 설정을 ZIP으로 저장합니다.\n저장 위치   Download/Alice360",13,0xffc6d4dc));
  Button button=new Button(a);button.setText("새 백업 저장");button.setTextColor(Color.WHITE);
  button.setBackground(box(0xff19504c,accent));button.setEnabled(ready);button.setAlpha(ready?1f:.4f);
  list.addView(button,new LinearLayout.LayoutParams(-1,dp(44)));
  SharedPreferences prefs=a.getSharedPreferences("kr_ui",0);
  TextView result=text(!ready?"Android 10 이상과 저장 파일 4개가 필요합니다.":prefs.getString("last_backup","기존 백업과 세이브는 그대로 유지됩니다."),12,accent);
  list.addView(result);
  button.setOnClickListener(v->{
   if(!writing.compareAndSet(false,true))return;
   button.setEnabled(false);result.setText("저장 및 검증 중…");
   new Thread(()->{
    String msg;
    try{
     msg="파일 4개 검증 완료\n"+backup();
     prefs.edit().putString("last_backup",msg).apply();
    }catch(Exception ex){msg="백업 실패 · 저장 공간과 파일을 확인하세요.";android.util.Log.w("AliceKR","Save export",ex);}
    finally{writing.set(false);}
    final String done=msg;
    a.runOnUiThread(()->{button.setEnabled(true);result.setText(done);});
   },"AliceSaveExport").start();
  });
  return list;
 }
 private static Context hostApp;
 private static final long INI=51675136L,LENGTH=4813225984L;
 private static File copyFile(Context c){return new File(c.getCacheDir(),"kr13-damage0-v1.iso");}
 private static boolean ready(Context c,String uri){
  return uri!=null&&uri.equals(c.getSharedPreferences("kr_ui",0).getString("hp_source",null))&&copyFile(c).length()==LENGTH;
 }
 public static android.os.ParcelFileDescriptor openISO(ContentResolver cr,android.net.Uri uri,String mode)throws FileNotFoundException{
  if(hostApp!=null&&"r".equals(mode)&&hostApp.getSharedPreferences("kr_ui",0).getBoolean("hp_zero",false)){
   if(ready(hostApp,uri.toString())){
    android.util.Log.i("AliceKR","KR13 damage multiplier 0 selected");
    return android.os.ParcelFileDescriptor.open(copyFile(hostApp),android.os.ParcelFileDescriptor.MODE_READ_ONLY);
   }
   new android.os.Handler(android.os.Looper.getMainLooper()).post(()->Toast.makeText(hostApp,"피해 배율 0 미적용 · 복사본을 다시 준비하세요.",Toast.LENGTH_LONG).show());
  }
  return cr.openFileDescriptor(uri,mode);
 }
 private static final java.util.concurrent.atomic.AtomicBoolean preparing=new java.util.concurrent.atomic.AtomicBoolean();
 private void prepare(String source,TextView status,Button start,CheckBox hp){
  if(source==null||source.isEmpty()){status.setText("먼저 KR13 ISO를 선택하세요.");return;}
  if(!preparing.compareAndSet(false,true))return;
  start.setEnabled(false);
  new Thread(()->{
   File tmp=new File(a.getCacheDir(),"kr13-damage0.part");
   String result;
   try{
    if(saved(savePaths[0]).isFile()||saved(savePaths[1]).isFile()){
     a.runOnUiThread(()->status.setText("기존 세이브 백업 중…"));
     String savedAs=backup();
     a.getSharedPreferences("kr_ui",0).edit().putString("last_backup","치트 준비 전 백업 · "+savedAs).apply();
    }
    if(tmp.exists()&&!tmp.delete())throw new IOException();
    if(a.getCacheDir().getUsableSpace()<LENGTH+300000000L)throw new IOException("저장 공간이 5.2GB 이상 필요합니다.");
    java.security.MessageDigest sha=java.security.MessageDigest.getInstance("SHA-256");
    try(InputStream in=a.getContentResolver().openInputStream(android.net.Uri.parse(source));FileOutputStream out=new FileOutputStream(tmp)){
     long sum=0;int n,progress=-1;
     byte[] buf=new byte[1048576];
     while((n=in.read(buf))!=-1){
      sum+=n;if(sum>LENGTH)throw new IOException("KR13 ISO를 선택하세요.");
      sha.update(buf,0,n);out.write(buf,0,n);
      int pct=(int)(sum*100/LENGTH);
      if(progress!=pct){progress=pct;a.runOnUiThread(()->status.setText("복사와 원본 검증 중  "+pct+"%"));}
     }
     out.getFD().sync();
    }
    String hex=String.format(Locale.ROOT,"%064x",new java.math.BigInteger(1,sha.digest()));
    if(!hex.equals("e05a4023545b728008fe434218ab25a6ef9534a1d7eea32a43fd2829f4594751") )throw new IOException("지원하는 KR13 ISO와 일치하지 않습니다.");
    try(RandomAccessFile f=new RandomAccessFile(tmp,"rw")){
     for(int i:new int[]{112980,112982,113044,113110,113114,113176}){f.seek(INI+i);f.write(48);f.seek(INI+i);if(f.read()!=48)throw new IOException("변경 확인 실패");}
     f.getFD().sync();
    }
    if(!tmp.renameTo(copyFile(a)))throw new IOException();
    a.getSharedPreferences("kr_ui",0).edit().putString("hp_source",source).apply();
    result="준비 완료 · 피해 배율 0을 체크하고 적용하세요.";
   }catch(Exception ex){result=ex.getMessage()==null?"복사 실패 · 저장 공간과 ISO를 확인하세요.":ex.getMessage();}
   finally{tmp.delete();preparing.set(false);}
   String done=result;
   a.runOnUiThread(()->{status.setText(done);start.setEnabled(true);});
  },"AliceDamageCopy").start();
 }
 private static final String PACK="D9A4B72B89A521542CD1AA6261B4A5D920915D8145";
 private static File packRoot(Context c)throws IOException{
  File dir=c.getExternalFilesDir(null);
  if(dir==null)throw new IOException("저장 공간을 확인하세요.");
  return new File(dir,"user/0000000000000000/45410916");
 }
 private static File dataFile(File root){return new File(root,"00000002/"+PACK+"/ITEMS2_UNLOCK.EDAT");}
 private static File headFile(File root){return new File(root,"Headers/00000002/"+PACK+".header");}
 private static void writePart(File f,byte[] data)throws IOException{
  File dir=f.getParentFile();
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("폴더 준비 실패");
  if(f.exists()){
   try(DataInputStream in=new DataInputStream(new FileInputStream(f))){
    byte[] old=new byte[data.length];
    if(f.length()==data.length){in.readFully(old);if(Arrays.equals(data,old))return;}
   }
   throw new IOException("기존 파일이 달라 설치를 중단했습니다.");
  }
  File temp=File.createTempFile("dlc",".part",dir);
  try{
   try(FileOutputStream out=new FileOutputStream(temp)){out.write(data);out.getFD().sync();}
   if(f.exists()||!temp.renameTo(f))throw new IOException("설치 실패");
  }finally{temp.delete();}
 }
 private static final String FIRST="AA9DA5D4074AF56204D8A2C92719E0062FBCAE7545";
 private static final String A5="c96ddceafb0a870d0cd39c20bc5751e8ee7d434959bf0051ef11fdcfa30fd3ca",B5="f2c8d419f3983e5a1d02dd0f7188aa39079c9aa3db30ccaa1ad4324415e40917";
 private static final String A1="506650e0fd68e2c3511eaf3fb4dc75bdd18bcda2a84911b174bfabba65ab7971",DRESS="c6701ef3eef4b795721a3d00990cc84c97056ab0ef7a48d3c06d93a307c540c7",BOTH="f3d5d8cc297cba23179b28fc4ef0780745075844b2b3105758c58952d458725e";
 private static File firstDir(File r){return new File(r,"00000002/"+FIRST);}
 private static File firstHeader(File r){return new File(r,"Headers/00000002/"+FIRST+".header");}
 private static boolean hasFirst(File r){return firstHeader(r).length()==328&&new File(firstDir(r),"fakk2.xex").length()==3168256L&&(hasR4Data(r)||new File(firstDir(r),"base/pak4_english.pk3").length()==81034L&&new File(firstDir(r),"base/pak0.pk3").length()==376275571L);}
 private static boolean hasR4Data(File r){
  return new File(firstDir(r),"base/pak4_english.pk3").length()==80484L&&new File(firstDir(r),"base/pak0.pk3").length()==376662232L;
 }
 private static String packStatus(Context c){
  try{
   File r=packRoot(c);
   boolean dress=dataFile(r).length()==336&&headFile(r).length()==328;
   return "의상·무기 팩    "+(dress?"설치됨":"미설치")+"\n앨리스 1편    "+(hasFirst(r)?"설치됨":"미설치");
  }catch(IOException ex){return ex.getMessage();}
 }
 private static byte[] small(java.util.zip.ZipFile z,String n,int len)throws IOException{
  java.util.zip.ZipEntry e=z.getEntry("45410916/"+n);
  if(e==null||e.getSize()!=len)throw new IOException();
  byte[] out=new byte[len];
  try(DataInputStream in=new DataInputStream(z.getInputStream(e))){in.readFully(out);}
  return out;
 }
 private static void cleanStage(File dir){
  File[] files=dir.listFiles();
  if(files!=null)for(File f:files){if(f.isDirectory())cleanStage(f);else f.delete();}
  dir.delete();
 }
 private static void installFirst(java.util.zip.ZipFile zip,File root,boolean r5)throws Exception{
  boolean upgrade=hasFirst(root);
  if(upgrade&&(!r5||hasR4Data(root)&&new File(firstDir(root),"base/INT/kr_return.tga").isFile()))return;
  File dest=firstDir(root);
  if(!upgrade&&(dest.exists()||firstHeader(root).exists()))throw new IOException("기존 1편 설치를 확인하세요.");
  if(!root.isDirectory()&&!root.mkdirs())throw new IOException();
  if(root.getUsableSpace()<1200000000L)throw new IOException("저장 공간이 부족합니다.");
  File stage=new File(root,".alice-install-"+UUID.randomUUID());
  if(!stage.mkdirs())throw new IOException();
  try{
   String prefix="45410916/00000002/"+FIRST+"/";
   Enumeration<? extends java.util.zip.ZipEntry> it=zip.entries();
   byte[] buf=new byte[1048576];int count=0;
   while(it.hasMoreElements()){
    java.util.zip.ZipEntry e=it.nextElement();
    if(!e.getName().startsWith(prefix)||e.isDirectory())continue;
    File output=new File(stage,e.getName().substring(prefix.length()));
    if(!output.getCanonicalPath().startsWith(stage.getCanonicalPath()+"/"))throw new IOException();
    File parent=output.getParentFile();
    if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException();
    java.util.zip.CRC32 crc=new java.util.zip.CRC32();
    try(InputStream in=zip.getInputStream(e);FileOutputStream out=new FileOutputStream(output)){
     int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);crc.update(buf,0,n);}
    }
    if(output.length()!=e.getSize()||crc.getValue()!=e.getCrc())throw new IOException();
    count++;
   }
   if(count!=(r5?105:79))throw new IOException();
   File parent=dest.getParentFile();
   if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException();
   byte[] header=small(zip,"Headers/00000002/"+FIRST+".header",328);
   if(upgrade){
    if(!Arrays.equals(header,java.nio.file.Files.readAllBytes(firstHeader(root).toPath())))throw new IOException("기존 DLC 헤더가 다릅니다.");
    File backup=new File(root,".alice-backup-"+UUID.randomUUID());
    if(!dest.renameTo(backup))throw new IOException();
    if(!stage.renameTo(dest)){
     if(!backup.renameTo(dest))throw new IOException("백업 위치 "+backup.getPath());
     throw new IOException();
    }
   }else{
    writePart(firstHeader(root),header);
    if(!stage.renameTo(dest)){firstHeader(root).delete();throw new IOException();}
   }
  }finally{if(stage.exists())cleanStage(stage);}
 }
 private static synchronized void installPack(Context c,android.net.Uri uri,boolean onlyClassic)throws Exception{
  File tmp=File.createTempFile("alice-dlc",".tmp",c.getCacheDir());
  try{
   java.security.MessageDigest hash=java.security.MessageDigest.getInstance("SHA-256");
   try(InputStream in=c.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(tmp)){
    byte[] buf=new byte[1048576];long total=0;int n;
    while((n=in.read(buf))!=-1){
     total+=n;if(total>1084109217L)throw new IOException("지원하는 한글 DLC ZIP을 선택하세요.");
     hash.update(buf,0,n);out.write(buf,0,n);
    }
   }
   String h=String.format(Locale.ROOT,"%064x",new java.math.BigInteger(1,hash.digest()));
   if(onlyClassic&&!h.equals(A1)&&!h.equals(A5)&&!h.equals(BOTH)&&!h.equals(B5))throw new IOException("지원하는 1편 한글 ZIP을 선택하세요.");
   if(h.equals("2b6f635a65a08fcd6b9b9a4741004708721809797a2096a26b1ec1c517a1b1a9")){
    try(DataInputStream in=new DataInputStream(new FileInputStream(tmp))){
     byte[] raw=new byte[57344];in.readFully(raw);installRaw(c,raw);
    }return;
   }
   boolean r5=h.equals(A5)||h.equals(B5);
   if(!r5&&!h.equals(A1)&&!h.equals(DRESS)&&!h.equals(BOTH))throw new IOException("지원하는 한글 DLC ZIP을 선택하세요.");
   File root=packRoot(c);
   try(java.util.zip.ZipFile zip=new java.util.zip.ZipFile(tmp)){
    if(!h.equals(A1)&&!h.equals(A5)){
     writePart(dataFile(root),small(zip,"00000002/"+PACK+"/ITEMS2_UNLOCK.EDAT",336));
     writePart(headFile(root),small(zip,"Headers/00000002/"+PACK+".header",328));
    }
    if(!h.equals(DRESS))installFirst(zip,root,r5);
   }
  }finally{tmp.delete();}
 }
 private static void installRaw(Context c,byte[] p)throws Exception{
  byte[] h=new byte[328];h[3]=1;
  System.arraycopy(p,0x344,h,4,4);
  System.arraycopy(p,0x411,h,8,256);
  System.arraycopy(PACK.getBytes("US-ASCII"),0,h,264,PACK.length());
  System.arraycopy(p,0x360,h,320,4);
  File root=packRoot(c);
  writePart(dataFile(root),Arrays.copyOfRange(p,0xd000,0xd150));
  writePart(headFile(root),h);
 }
 public static final class PackPicker extends android.app.Fragment{
  TextView label;
  public PackPicker(){}
  public void onActivityResult(int request,int result,Intent data){
   if((request!=72&&request!=73)||result!=Activity.RESULT_OK||data==null||data.getData()==null||getActivity()==null)return;
   Context c=getActivity().getApplicationContext();
   android.net.Uri uri=data.getData();
   if(label!=null)label.setText(request==73?"설치 중…":"파일 확인 및 설치 중… 완료될 때까지 기다려 주세요.");
   new Thread(()->{
    String message;
    try{installPack(c,uri,request==73);message=packStatus(c);}
    catch(Exception e){message=e.getMessage()!=null&&(e.getMessage().startsWith("기존")||e.getMessage().startsWith("지원")||e.getMessage().startsWith("저장"))?e.getMessage():"설치 실패 · DLC 파일과 저장 공간을 확인하세요.";}
    final String done=message;
    new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{
     if(label!=null&&label.isAttachedToWindow()){
      if(request==73){
       boolean installed=false;
       try{installed=hasFirst(packRoot(c));}catch(IOException ignored){}
       label.setText(installed?"설치됨 · ZIP 변경 ›":"ZIP 선택 ›");
      }else label.setText(done);
     }
     Toast.makeText(c,done,Toast.LENGTH_LONG).show();
    });
   },"AliceDlc").start();
  }
 }
 private LinearLayout dlc(){
  LinearLayout list=page("추가 콘텐츠   ·   DLC");
  list.addView(text("앨리스 1편 · 의상과 무기",17,Color.WHITE));
  TextView state=text(packStatus(a),13,accent);list.addView(state);
  Button choose=new Button(a);choose.setText("DLC ZIP 또는 의상 팩 파일 선택");
  choose.setOnClickListener(v->{
   try{
    FragmentManager fm=a.getFragmentManager();
    PackPicker picker=(PackPicker)fm.findFragmentByTag("kr-pack");
    if(picker==null){picker=new PackPicker();fm.beginTransaction().add(picker,"kr-pack").commitNow();}
    picker.label=state;
    picker.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),72);
   }catch(Exception e){state.setText("파일 선택기를 열 수 없습니다.");}
  });
  list.addView(choose);
  list.addView(text("통합본 Alice360-DLC-KR.zip 또는 개별 한글 ZIP을 그대로 선택하세요. 의상 팩 원본(D9A4)도 지원합니다.",13,0xffc9dbe7));
  list.addView(text("1편 실행 시험판입니다. 설치 중 약 2.3 GB 여유 공간이 필요합니다.",12,0xffa8bac9));
  return list;
 }
 private void open()throws Exception{
  Object gpu=field("gpuInfo").get(a);
  String renderer=gpu==null?"GPU 확인 불가":String.valueOf(gpu.getClass().getField("renderer").get(gpu));
  String id=(Build.MODEL+" "+renderer).toLowerCase(Locale.ROOT);
  boolean rp=id.contains("pocket 4 pro")||id.contains("pocket_4_pro");
  boolean mali=rp||id.contains("mali")||id.contains("immortalis");
  boolean adreno=id.contains("adreno");
  boolean custom=(Boolean)call("hasCustomDriver");
  String name=custom?String.valueOf(field("customDriverName").get(a)):"";
  SharedPreferences kr=a.getSharedPreferences("kr_ui",0);
  boolean own=Arrays.asList(files).contains(name);
  String imported=custom&&!own?name:kr.getString("imported","");
  boolean available=!imported.isEmpty()&&new java.io.File(imported).getName().equals(imported)&&new java.io.File(folder(),imported).isFile();
  boolean faux=rp||renderer.toLowerCase(Locale.ROOT).matches(".*g(?:57|77|610|615|710)(?![0-9]).*");
  boolean arm64=Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a");
  boolean pan=mali&&arm64&&Build.VERSION.SDK_INT>=29&&!id.contains("mali-t")&&!id.contains("mali-4")&&!id.contains("mali-g2");
  int mode=field("driverMode").getInt(a);
  LinearLayout col=page("Vulkan 드라이버"),screen=page("화면 해상도"),input=page("게임패드와 화면 표시");
  LinearLayout layout=new LinearLayout(a);layout.setBackgroundColor(0xff111b25);
  LinearLayout nav=new LinearLayout(a);nav.setOrientation(LinearLayout.VERTICAL);nav.setBackgroundColor(0xff0c141d);
  nav.setPadding(dp(8),dp(8),dp(8),dp(8));
  nav.addView(text(Build.MODEL.replace('_',' '),14,Color.WHITE));nav.addView(text(renderer,12,accent));
  ScrollView left=new ScrollView(a);left.addView(nav);
  layout.addView(left,new LinearLayout.LayoutParams(0,-1,0.33f));
  ViewFlipper pages=new ViewFlipper(a);
  layout.addView(pages,new LinearLayout.LayoutParams(0,-1,0.67f));
  LinearLayout cheats=page("치트   ·   시험 기능");
  String source=(String)field("isoUri").get(a);
  CheckBox hp=new CheckBox(a);hp.setChecked(ready(a,source)&&kr.getBoolean("hp_zero",false));
  option(cheats,hp,"피해 배율 0","일반 전투 피해 배율을 0으로 변경합니다.");
  cheats.addView(text("한글 ISO KR13 직접 실행 · INT 전용입니다. 적용 후 게임을 다시 시작하세요. 낙사와 이벤트 사망은 보호하지 않습니다.",13,0xffc9dbe7));
  Button prep=new Button(a);prep.setText("치트용 복사본 준비  ·  4.8 GB");
  cheats.addView(prep);
  TextView status=text(ready(a,source)?"복사본 준비 완료":"준비 시 기존 세이브를 자동 백업합니다.",12,accent);
  cheats.addView(status);prep.setOnClickListener(v->prepare(source,status,prep,hp));
  Button clear=new Button(a);clear.setText("치트용 복사본만 삭제");
  clear.setOnClickListener(v->{
   if(preparing.get())return;
   new AlertDialog.Builder(a).setMessage("앱에서 만든 치트용 복사본만 삭제할까요? 원본 ISO와 저장 파일은 유지됩니다.").setNegativeButton("취소",null).setPositiveButton("삭제",(dlg,which)->{
    if(preparing.get())return;
    File copy=copyFile(a);
    if(copy.exists()&&!copy.delete()){status.setText("삭제 실패");return;}
    kr.edit().remove("hp_source").putBoolean("hp_zero",false).apply();hp.setChecked(false);status.setText("치트 꺼짐 · 원본 ISO 사용");
   }).show();
  });cheats.addView(clear);
  LinearLayout[] bodies={col,screen,input,cheats,saves(),dlc()};
  String[] titles={"Vulkan 드라이버","해상도","패드 · FPS","치트","세이브 백업","DLC"};
  TextView[] tabs=new TextView[titles.length];
  for(int n=0;n<titles.length;n++){
   final int tab=n;
   ScrollView sv=new ScrollView(a);sv.setFillViewport(true);sv.addView(bodies[n]);
   bodies[n].setPadding(dp(10),dp(6),dp(10),dp(10));pages.addView(sv);
   TextView item=text(titles[n],14,Color.WHITE);tabs[n]=item;
   item.setMinHeight(dp(44));item.setGravity(Gravity.CENTER_VERTICAL);item.setFocusable(true);
   item.setOnClickListener(v->{
    pages.setDisplayedChild(tab);
    for(int k=0;k<titles.length;k++)tabs[k].setBackground(box(k==tab?0xff1a514e:0xff0c141d,tabs[k].hasFocus()?Color.WHITE:k==tab?accent:0xff0c141d));
   });
   item.setOnFocusChangeListener((v,on)->v.setBackground(box(pages.getDisplayedChild()==tab?0xff1a514e:0xff0c141d,on?Color.WHITE:pages.getDisplayedChild()==tab?accent:0xff0c141d)));
   nav.addView(item);
  }
  tabs[0].performClick();
  nav.addView(text(summary(),12,accent));
  TextView pad=text("",13,accent);
  pad.setSingleLine(true);pad.setEllipsize(android.text.TextUtils.TruncateAt.END);
  input.addView(pad);
  pad.post(new Runnable(){
   public void run(){
    if(!pad.isAttachedToWindow())return;
    String state="게임패드 연결 대기  ·  USB / 블루투스";
    for(int n:InputDevice.getDeviceIds()){
     InputDevice d=InputDevice.getDevice(n);
     if(d!=null&&!d.isVirtual()&&(d.supportsSource(InputDevice.SOURCE_GAMEPAD)||d.supportsSource(InputDevice.SOURCE_JOYSTICK))){
      state="게임패드 연결됨  ·  "+d.getName();break;
     }
    }
    if(!state.contentEquals(pad.getText()))pad.setText(state);
    pad.postDelayed(this,1000);
   }
  });
  input.addView(text("본편 프레임 제한",14,Color.WHITE));
  RadioGroup frameRate=group(new String[]{"30 FPS · 기본","60 FPS · 시험"},kr.getInt("frame_rate",30)==60?1:0);
  input.addView(frameRate);
  input.addView(text("다음 본편 실행부터 적용됩니다. 1편은 자체 프레임 설정을 사용합니다.",12,0xffb4c6ce));
  List<String> labels=new ArrayList<>();List<Integer> keys=new ArrayList<>();
  labels.add("시스템 기본");keys.add(-2);
  if(pan&&faux){
   labels.add("PanVK faux123  2.0.0"+(rp?"   ·   추천":""));keys.add(2);
   if(rp||id.contains("g77")){labels.add("PanVK faux123  1.1.7   ·   이전 버전");keys.add(3);}
  }
  if(pan){labels.add("PanVK Kbase  26.3.1"+(rp?"   ·   검은 화면 주의":"   ·   범용"));keys.add(1);}
  if(adreno&&arm64){
   if(Build.VERSION.SDK_INT>=33){labels.add("Bones Stable  1.3");keys.add(0);}
   if(Build.VERSION.SDK_INT>=29){labels.add("Turnip  27.0.0 R3");keys.add(5);}
   if(Build.VERSION.SDK_INT>=30){labels.add("TurnipZ  0.5.0");keys.add(6);}
   if(Build.VERSION.SDK_INT>=32){labels.add("Qualcomm  863.1   ·   Duo Lite");keys.add(4);}
  }
  if(available){labels.add("직접 가져옴   ·   "+imported);keys.add(-1);}
  int initial=mode==1&&custom?keys.indexOf(own?Arrays.asList(files).indexOf(name):-1):0;
  RadioGroup driver=group(labels.toArray(new String[0]),Math.max(0,initial));
  col.addView(driver);
  col.addView(text("변경한 드라이버는 다음 게임 실행부터 사용합니다.",12,0xffb4c6ce));
  RadioGroup profile=group(new String[]{"현재 유지","저부하 432p · 2배","균형 540p · 2배","선명 720p · 4배"},0);
  screen.addView(profile);
  TextView help=text("고해상도 시험 설정  ·  GPU 부하와 발열이 늘어납니다.",12,0xffffbd68);
  RadioGroup hd=group(new String[]{"1080p · 1920×1080","QHD · 2560×1440","4K · 3840×2160"},-1);
  screen.addView(help);screen.addView(hd);
  if(level>0 && field("resIdx").getInt(a)==5) {
   profile.clearCheck();hd.check(hd.getChildAt(level-1).getId());
  }
  for(int i=0;i<profile.getChildCount();i++)profile.getChildAt(i).setOnClickListener(v->hd.clearCheck());
  for(int i=0;i<hd.getChildCount();i++)hd.getChildAt(i).setOnClickListener(v->profile.clearCheck());
  SharedPreferences prefs=a.getSharedPreferences("alice_pad_v5",0);

  CheckBox idle=new CheckBox(a),fps=new CheckBox(a),padHide=new CheckBox(a);
  idle.setChecked(a.getSharedPreferences("kr_ui",0).getBoolean("idle",id.contains("retroid")));
  fps.setChecked(prefs.getBoolean("show_stats",true));
  padHide.setChecked(prefs.getBoolean("hide_with_gamepad",true));
  option(input,fps,"FPS 표시","가상 패드를 숨겨도 FPS와 온도를 표시합니다.");
  option(input,idle,"4초 뒤 버튼 숨김","화면을 터치하면 버튼이 다시 나타납니다.");
  option(input,padHide,"게임패드 사용 시 가상 패드 숨김","물리 게임패드의 입력은 항상 유지됩니다.");
  AlertDialog d=new AlertDialog.Builder(a,android.R.style.Theme_Material_Dialog_Alert)
   .setView(layout).setNeutralButton("드라이버 가져오기",(dialog,id2)->{try{call("pickCustomDriver");}catch(Exception e){error(e);}})
   .setNegativeButton("취소",null).setPositiveButton("적용",(dialog,id2)->{
    try{
     int choice=index(driver),extra=index(hd)+1,preset=extra>0?3:index(profile);
     android.util.Log.i("AliceKR","extra="+extra+" preset="+preset+" choice="+choice);
     if(choice<0||preset<0||!driver.getChildAt(choice).isEnabled())return;
     if(hp.isChecked()&&!ready(a,source)){Toast.makeText(a,"복사본을 먼저 준비하세요.",Toast.LENGTH_LONG).show();return;} int key=keys.get(choice);
     if(available)kr.edit().putString("imported",imported).apply();
     String chosen=key==-2?name:key==-1?imported:custom&&name.equals(files[key])?name:extract(key);
     if(key!=-2)field("customDriverName").set(a,chosen);
     int next=key==-2?2:1;
     field("driverMode").setInt(a,next);field("driverManuallySet").setBoolean(a,true);
     field("recoveredFromIncompleteBoot").setBoolean(a,false);
     SharedPreferences.Editor edit=a.getSharedPreferences("alice_launcher_v2",0).edit().putString("custom_driver_name",chosen).putInt("driver_mode",next).putBoolean("driver_manual",true);
     if(preset>0){
      syncResolution(extra);a.getSharedPreferences("kr_ui",0).edit().putInt("high",level).apply();
      int res=new int[]{0,1,3,5}[preset],aniso=preset==3?2:1;
      field("presetIdx").setInt(a,4);field("resIdx").setInt(a,res);field("anisoIdx").setInt(a,aniso);
      edit.putInt("preset_i",4).putInt("res_i",res).putInt("aniso_i",aniso);
     }
     call("refreshUI");edit.apply();prefs.edit().putBoolean("show_stats",fps.isChecked()).putBoolean("hide_with_gamepad",padHide.isChecked()).apply();a.getSharedPreferences("kr_ui",0).edit().putBoolean("hp_zero",hp.isChecked()).putBoolean("idle",idle.isChecked()).putInt("frame_rate",frameRate.getCheckedRadioButtonId()==frameRate.getChildAt(1).getId()?60:30).apply();
     Toast.makeText(a,"설정을 저장했습니다. 다음 게임 시작 시 적용됩니다.",Toast.LENGTH_SHORT).show();
    }catch(Exception e){error(e);}
   }).create();
  d.show();d.getWindow().setLayout(Math.min(dp(850),(int)(a.getResources().getDisplayMetrics().widthPixels*.96)),(int)(a.getResources().getDisplayMetrics().heightPixels*.95));
 }
}
