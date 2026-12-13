import java.nio.file.*;
import java.util.*;
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableArrayPayload;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.instruction.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.rewriter.*;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod;
class Localize {
 static int removed;
 static Method stripReport(Method m){
  var imp=m.getImplementation();
  if(imp!=null && m.getDefiningClass().equals("Lcom/alice/android/AliceActivity;")){
   boolean leave=false;
   for(var i:imp.getInstructions())if(i instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference fn && fn.getName().equals("finishAffinity"))leave=true;
   if(leave){
    if(!m.getParameterTypes().toString().equals("[Landroid/content/DialogInterface;, I]")&&m.getParameterTypes().size()!=2)throw new Error("unexpected exit method");
    var fn=new ImmutableMethodReference("Lkr/almr/DevicePanel;","leaveGame",List.of("Landroid/app/Activity;"),"V");
    var body=new ImmutableMethodImplementation(3,List.of(new ImmutableInstruction35c(Opcode.INVOKE_STATIC,1,0,0,0,0,0,fn),new ImmutableInstruction10x(Opcode.RETURN_VOID)),List.of(),List.of());
    return new ImmutableMethod(m.getDefiningClass(),m.getName(),m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),body);
   }
   boolean libs=m.getName().equals("getLibraries");
   if(!libs&&!m.getName().equals("getArguments"))return m;
   var seq=new ArrayList<Instruction>();
   int total=imp.getRegisterCount();
   if(libs){
    var target=new ImmutableMethodReference("Lkr/almr/DevicePanel;","libraries",List.of("Landroid/app/Activity;"),"[Ljava/lang/String;");
    seq.add(new ImmutableInstruction35c(Opcode.INVOKE_STATIC,1,1,0,0,0,0,target));
    seq.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT,0));
    seq.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT,0));
    total=2;
   }else{
    int hits=0;
    for(var i:imp.getInstructions()){
     if(i instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c call && call.getReference() instanceof MethodReference fn && fn.getName().equals("toArray") && fn.getDefiningClass().equals("Ljava/util/List;")){
      var target=new ImmutableMethodReference("Lkr/almr/DevicePanel;","gameArgs",List.of("Ljava/util/List;","[Ljava/lang/Object;"),"[Ljava/lang/Object;");
      seq.add(new ImmutableInstruction35c(Opcode.INVOKE_STATIC,2,call.getRegisterC(),call.getRegisterD(),0,0,0,target));hits++;
     }else seq.add(i);
    }
    if(hits!=1)throw new Error("argument list not found");
   }
   var body=new ImmutableMethodImplementation(total,seq,libs?List.of():imp.getTryBlocks(),libs?List.of():imp.getDebugItems());
   return new ImmutableMethod(m.getDefiningClass(),m.getName(),m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),body);
  }
  if(imp==null||!m.getDefiningClass().equals("Lcom/alice/android/LauncherActivity;"))return m;
  var code=new ArrayList<Instruction>();imp.getInstructions().forEach(code::add);
  boolean stub=m.getName().equals("sendReport")||m.getName().equals("showReportDialog");
  boolean changed=stub;
  if(stub){code.clear();code.add(new ImmutableInstruction10x(Opcode.RETURN_VOID));removed++;}
  else for(int j=0;j<code.size();j++){
   if(!(code.get(j) instanceof ReferenceInstruction ref)||!(ref.getReference() instanceof StringReference str))continue;
   boolean alert=str.getString().equals("Enviar informe");
   if(!alert&&!str.getString().equals("Reportar un fallo"))continue;
   if(!(code.get(j+1) instanceof ReferenceInstruction ri)||!(ri.getReference() instanceof MethodReference fn)||!fn.getName().equals(alert?"setNeutralButton":"addPill"))throw new Error("unexpected report control");
   var ins=(com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c)ri;
   if(alert&&ins.getRegisterC()!=((OneRegisterInstruction)code.get(j+2)).getRegisterA())throw new Error();
   int end=j+(alert?3:5), units=0;
   if(!alert && !((MethodReference)((ReferenceInstruction)code.get(end-1)).getReference()).getName().equals("setText"))throw new Error();
   for(int x=j;x<end;x++)units+=code.get(x).getCodeUnits();
   code.subList(j,end).clear();
   for(int x=0;x<units;x++)code.add(j,new ImmutableInstruction10x(Opcode.NOP));
   removed++;changed=true;
  }
  if(!changed)return m;
  var newBody=new ImmutableMethodImplementation(imp.getRegisterCount(),code,stub?List.of():imp.getTryBlocks(),stub?List.of():imp.getDebugItems());
  return new ImmutableMethod(m.getDefiningClass(),m.getName(),m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),newBody);
 }
 public static void main(String[] args)throws Exception {
 var file=DexFileFactory.loadDexFile("original.dex",Opcodes.forApi(26));
 var strings=file.getStringSection();
 Map<String,String> map=new HashMap<>();
 Set<String> used=new HashSet<>();
 for(String s:Files.readAllLines(Path.of("ko.txt"))){
 if(s.isBlank())continue;
 var a=s.split(" ",2);map.put(strings.get(Integer.parseInt(a[0])),a[1].replace("\\n","\n").replace("~"," "));
 }
 for(var c:file.getClasses())if(c.getType().startsWith("Lcom/alice/"))for(var m:c.getMethods()){
 var code=m.getImplementation();if(code==null)continue;
 for(var i:code.getInstructions())if(i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference sr)used.add(sr.getString());
 }
 var order=List.of(5,1,4,6,3,2);
 int count=0;
 for(var c:file.getClasses())for(var m:c.getMethods()){
 var code=m.getImplementation();if(code==null)continue;
 for(var i:code.getInstructions())if(i instanceof ArrayPayload a && a.getArrayElements().equals(order)){
 if(!c.getType().endsWith("/LauncherActivity;")||!m.getName().equals("<clinit>"))throw new Error();
 count++;
 }}
 if(count!=1)throw new Error("Unexpected language table");
 for(String s:map.keySet())if(!used.contains(s))throw new Error("Unknown translation index");


 var mod=new RewriterModule(){
 public Rewriter<Method> getMethodRewriter(Rewriters rs){
 var standard=new MethodRewriter(rs);
 return m->standard.rewrite(stripReport(m));
 }
 public Rewriter<Instruction> getInstructionRewriter(Rewriters rs){return i->{
 if(i.getOpcode()==Opcode.INVOKE_VIRTUAL && i instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c fd &&
 fd.getReference() instanceof MethodReference open && open.getDefiningClass().equals("Landroid/content/ContentResolver;") &&
 open.getName().equals("openFileDescriptor") && fd.getRegisterCount()==3){
 var hook=new ImmutableMethodReference("Lkr/almr/DevicePanel;","openISO",List.of("Landroid/content/ContentResolver;","Landroid/net/Uri;","Ljava/lang/String;"),"Landroid/os/ParcelFileDescriptor;");
 return new ImmutableInstruction35c(Opcode.INVOKE_STATIC,3,fd.getRegisterC(),fd.getRegisterD(),fd.getRegisterE(),0,0,hook);
 }
 if(i.getOpcode()==Opcode.INVOKE_VIRTUAL && i instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c window &&
 window.getReference() instanceof MethodReference flag && flag.getDefiningClass().equals("Landroid/view/Window;") &&
 flag.getName().equals("addFlags") && window.getRegisterCount()==2){
 var fn=new ImmutableMethodReference("Lkr/almr/DevicePanel;","windowFlags",List.of("Landroid/view/Window;","I"),"V");
 return new ImmutableInstruction35c(Opcode.INVOKE_STATIC,2,window.getRegisterC(),window.getRegisterD(),0,0,0,fn);
 }
 if(i.getOpcode()==Opcode.INVOKE_VIRTUAL && i instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c pair &&
 pair.getReference() instanceof MethodReference fn && fn.getDefiningClass().equals("Ljava/lang/String;") &&
 fn.getName().equals("concat") && pair.getRegisterCount()==2 && pair.getRegisterC()==3 && pair.getRegisterD()==1){
 var join=new ImmutableMethodReference("Lkr/almr/DevicePanel;","join",List.of("Ljava/lang/String;","Ljava/lang/String;"),"Ljava/lang/String;");
 return new ImmutableInstruction35c(Opcode.INVOKE_STATIC,2,3,1,0,0,0,join);
 }
 if(i instanceof ReferenceInstruction call && call.getReference() instanceof MethodReference method &&
 method.getDefiningClass().equals("Lcom/alice/android/SupportDialog;") && method.getName().equals("attach")){
 if(i.getOpcode()!=Opcode.INVOKE_STATIC || i.getCodeUnits()!=3)throw new Error();
 var site=(com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c)i;
 var target=new ImmutableMethodReference("Lkr/almr/DevicePanel;","attach",method.getParameterTypes(),method.getReturnType());
 return new ImmutableInstruction35c(i.getOpcode(),3,site.getRegisterC(),site.getRegisterD(),site.getRegisterE(),0,0,target);
 }
 if(i instanceof ArrayPayload a && a.getArrayElements().equals(order))
 return new ImmutableArrayPayload(4,List.of(1,5,4,6,3,2));
 if(i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s && map.containsKey(s.getString())){
 var t=new ImmutableStringReference(map.get(s.getString()));
 int a=((OneRegisterInstruction)i).getRegisterA();
 if(i.getOpcode()==Opcode.CONST_STRING)return new ImmutableInstruction21c(i.getOpcode(),a,t);
 return new ImmutableInstruction31c(i.getOpcode(),a,t);
 }
 return i;};}};
 var revised=new DexRewriter(mod).getDexFileRewriter().rewrite(file);
 var kept=new ArrayList<ClassDef>(revised.getClasses().stream().filter(c->!c.getType().startsWith("Lcom/alice/android/SupportDialog")&&!c.getType().startsWith("Lcom/alice/android/CrashReporter")).toList());
 var panel=DexFileFactory.loadDexFile("extra/classes.dex",Opcodes.forApi(26));
 kept.addAll(panel.getClasses());
 DexFileFactory.writeDexFile("classes.dex",new com.android.tools.smali.dexlib2.immutable.ImmutableDexFile(file.getOpcodes(),kept));
 var out=DexFileFactory.loadDexFile("classes.dex",Opcodes.forApi(26));
 if(out.getStringSection().stream().anyMatch(x->x.contains("CrashReporter")||x.equals("android.intent.action.SEND")||x.contains("보고서 보내기")||x.equals("오류 신고")))throw new Error("Report code still present");
 System.out.println("Removed report controls and handlers: "+removed);
 for(int x:List.of(210,211,383,384,476,933,990,10,217,233,947,963,1077,1537))map.remove(strings.get(x));
 var absent=new ArrayList<Integer>();
 for(int x=0;x<strings.size();x++)if(map.containsKey(strings.get(x))&&!out.getStringSection().contains(map.get(strings.get(x))))absent.add(x);
 if(!absent.isEmpty())throw new Error("Missing indices "+absent);
 System.out.println(map.size()+" translations checked");
 if(out.getStringSection().stream().anyMatch(s->s.contains("SupportDialog")||s.contains("paypal.me")||s.contains("Apoyar")))throw new Error();
 if(file.getClasses().size()-13+panel.getClasses().size()!=out.getClasses().size())throw new Error();
 }
}