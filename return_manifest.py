import struct
def with_return_activity(b):
 # v0.5.0-beta binary XML. Preserve every original string index.
 u=lambda x:struct.pack('<I',x)
 read=lambda x:struct.unpack_from('<I',b,x)[0]
 assert (read(12),read(16),read(20),read(24),read(2040))==(2028,51,0,0,104)
 strings=b[240:2036]
 extra=b''
 for s in ['process','kr.almr.DevicePanel$ReturnActivity', ':handoff']:
  extra+=u(len(strings))
  strings+=struct.pack('<H',len(s))+s.encode('utf-16le')+bytes(2)
 strings+=bytes(-len(strings)%4)
 pool=b[8:12]+u(244+len(strings))+u(54)+bytes(8)+u(244)+bytes(4)+b[36:240]+extra+strings
 ids=b[2036:2040]+u(216)+b[2044:2140]+bytes(27*4)+u(0x01010011)
 pos=2140
 while not (b[pos:pos+2]==b'\x03\x01' and read(pos+20)==34):
  pos+=read(pos+4)
 def tag(t,size):return struct.pack('<HHIIi iI',t,16,size,1,-1,-1,28)
 def attr(k,v):return struct.pack('<IIIHBBI',41,k,v,8,0,3,v)
 # no intent filter, not exported
 node=tag(258,76)+struct.pack('<6H',20,20,2,0,0,0)+attr(3,52)+attr(51,53)+tag(259,24)
 body=pool+ids+b[2140:pos]+node+b[pos:]
 return b[:4]+u(len(body)+8)+body

def with_ui21_version(original):
 data=bytearray(original)
 before=struct.pack('<H',10)+'0.5.0-beta'.encode('utf-16le')+bytes(2)
 after=struct.pack('<H',4)+'UI21'.encode('utf-16le')+bytes(14)
 assert len(before)==len(after) and data.count(before)==1
 data=data.replace(before,after)
 ids=[]
 changed=0
 pos=8
 while pos<len(data):
  kind,header,size=struct.unpack_from('<HHI',data,pos)
  assert size>=header and size>0
  if kind==0x180:
   ids=list(struct.unpack_from('<'+'I'*((size-header)//4),data,pos+header))
  if kind==0x102:
   start,stride,count=struct.unpack_from('<HHH',data,pos+24)
   for j in range(count):
    attr=pos+16+start+j*stride
    name=struct.unpack_from('<I',data,attr+4)[0]
    if name<len(ids) and ids[name]==0x0101021b:
     assert struct.unpack_from('<I',data,attr+16)[0]==7
     struct.pack_into('<I',data,attr+16,21)
     changed+=1
  pos+=size
 assert changed==1
 return bytes(data)
