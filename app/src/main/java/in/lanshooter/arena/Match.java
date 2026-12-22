package in.lanshooter.arena;
import java.net.*;
import java.io.*;
import java.nio.*;
import java.util.*;
import static java.lang.Math.*;
class Match extends Thread {
 static final int W=2080,H=960;
 static String[] maps={"Vine Gorge","Frost Rift","Ember Mine","Moon Docks"},rules={"Deathmatch","Teams","Gun game","Sniper only"},guns={"Ranger","Buckshot","Longshot","Viper","Magnum","Cyclone","Raptor","Nova","Rocket","Comet","Hammer","Wasp"};
 static int[] delay={7,32,43,4,18,3,13,24,52,9,34,5},damage={20,18,90,11,45,8,35,58,100,19,29,13},speed={18,15,38,14,21,18,28,33,10,22,16,17},range={64,23,75,42,43,48,68,65,105,55,29,34},zoom={16,12,23,13,15,14,20,22,18,17,13,12};
 static int[][][] levels={
 {{0,W,H},{0,184,240},{310,505,417},{689,846,234},{1070,1310,392},{1560,1720,626},{1820,W,217},{0,155,672},{652,816,805},{1196,1400,781}},
 {{0,W,H},{240,475,259},{560,785,568},{0,165,803},{945,1125,380},{1340,1495,605},{1620,1860,231},{1910,W,793},{922,1158,824}},
 {{0,W,H},{210,380,300},{490,695,648},{766,990,400},{1055,1270,758},{1380,1540,293},{1740,1930,627},{0,158,735},{1880,W,280},{766,945,835}},
 {{0,W,H},{0,219,603},{296,450,222},{643,827,441},{989,1120,718},{1302,1475,273},{1586,1747,521},{1890,W,702},{584,807,815},{980,1150,188}}};
 static int[][][] walls={
 {{0,411,244,524},{200,733,546,960},{479,608,690,737},{365,176,565,267},{795,420,1087,536},{909,535,1012,642},{868,730,1176,805},{1193,179,1470,281},{1374,508,1511,722},{1511,410,1848,511},{1610,777,2080,877},{1928,374,2080,562}},
 {{0,467,423,560},{285,560,423,708},{174,819,535,960},{556,163,801,268},{677,268,801,430},{696,701,951,756},{950,535,1130,665},{1129,701,1384,756},{1279,163,1524,268},{1279,268,1403,430},{1657,467,2080,560},{1657,560,1795,708},{1545,819,1906,960}},
 {{0,446,333,550},{219,550,333,690},{239,795,720,871},{430,165,590,480},{740,537,1020,644},{858,644,982,700},{948,176,1200,254},{1140,381,1270,584},{1312,690,1515,960},{1478,459,1790,515},{1620,157,1741,363},{1706,789,2080,865}},
 {{0,330,356,410},{117,744,382,960},{402,586,725,675},{514,213,617,461},{775,164,882,312},{840,522,1240,602},{955,379,1125,522},{809,845,1271,960},{1231,665,1468,731},{1492,199,1599,392},{1670,754,1920,960},{1763,324,2080,462}}};
 boolean rock(float x,float y){for(int[] r:walls[map])if(x>r[0]&&x<r[2]&&y>r[1]&&y<r[3])return true;return false;}
 void boom(B b){b.type=21;b.age=0;for(int i=0;i<8;i++)if(p[i]!=null){double d=hypot(p[i].x-b.x,p[i].y-b.y);if(d<106)hit(b.id,i,(int)(155-d));}}
 int map,rule,goal=10,botCount=2;int[] scores=new int[2];
 volatile int gun,throwId;String name="Pilot",gateway="";

 static String clean(String n){return n.replaceAll("[^a-zA-Z0-9_ ]","").trim();}
 void setup(int level,int game,int limit,int bots,String nick){
 map=level;rule=game;goal=limit;botCount=bots;name=nick;p[0].name=name;
 if(mode==2)loadout(p[0],0);
 if(mode==1){
 bots=botCount=max(1,min(7,bots));loot=true;
 for(int i=1;i<8;i++){p[i]=i<=bots?new P(i):null;if(p[i]!=null)p[i].name="Bot "+i;}
 for(int i=0;i<=bots;i++)loadout(p[i],i);
 seed();
 }
 }
 int dropAlert,dropA,dropB;
 void loadout(P q,int id){
 if(!collecting())return;
 q.gun=mode!=1||id==0?0:1+(id*3+q.deaths*7)%10;
 q.reserve=mode!=1||id==0?11:(q.gun==4?3:4);
 q.ammo=capacity[q.gun];q.back=capacity[q.reserve];
 q.cd=0;q.shot=0;
 }
 void swap(P q){
 if(q.reserve<0)return;
 int old=q.gun,load=q.ammo;q.gun=q.reserve;q.ammo=q.back;q.reserve=old;q.back=load;q.reload=0;
 if(mode==1&&q==p[0])q.notice=38;
 }
 int side(int i){return rule==1?i%2:i;}
 void hit(int id,int i,int dmg){
 P t=p[i];if(t==null||t.dead>0||t.shield>0||side(id)==side(i)||winner>=0)return;
 t.flash=5;t.hp-=dmg;if(t.hp<=0){fall(t,t.gun,t.ammo,0);fall(t,t.reserve,t.back,47);if(mode==1&&id==0&&collecting()){dropAlert=125;dropA=t.gun;dropB=t.reserve;}
 t.hp=0;t.dead=100;t.respawnAt=now()+5000000000L;t.deaths++;p[id].k++;if((rule==1?++scores[id%2]:p[id].k)>=goal){winner=id;end=300;}}
 }
 void shoot(P q,int i,int type,float a){
 B b=new B();b.x=q.x;b.y=q.y;b.id=i;b.type=type;float speed=type==20?10:Match.speed[type];b.u=speed*(float)cos(a);b.v=speed*(float)sin(a);if(type==20)b.v-=3;bs.add(b);}
 
 static class P {
 long inputAt;boolean hasMotion;boolean rewindOK;int[] shotLag;
 boolean shotsOK;int confirmed,requestedShot,shotGun;float[] angles;
 boolean numbered;int ack;float credit;long creditTime;
 long respawnAt;String name="Pilot";int ladder,ammo=30,back,ctrl,oldCtrl,punch,reload,notice,targetKey,reserve=-1,previous,gun,requested,grenade,token,prior,deaths,shot;boolean blend;float angle,vx,vy,tx,ty,x,y,v,a,f=100,m,j; boolean fire,jet,tap;int lastTap;int hp=100,k,cd,dead,shield=55,flash;SocketAddress addr;long seen;
 P(int i){x=108+(i*991%1870);y=80;}
 }
 static class B{int rewind;float travel,x,y,u,v;int id,type,age;}
 P[] p=new P[8];ArrayList<B> bs=new ArrayList<>();
 int mode,me,winner=-1,end,clock;
 volatile boolean live=true;volatile String status="";
 volatile float move,lift,aim;volatile boolean firing;volatile int taps;
 String ip;long last;
 Match(int mode,String ip){this.mode=mode;this.ip=ip;p[0]=new P(0);if(mode==1){online=inLobby=false;connected=true;}if(mode==3)status="Connecting...";}
 static final int MED=12;
 static class Drop{long until;int x,y,kind,wait,life,key,rounds;}
 Drop[] items=new Drop[112];
 boolean loot=true;
 boolean collecting(){return loot&&rule<2;}
 void place(int slot){
 Drop d=items[slot];if(d==null)items[slot]=d=new Drop();
 int[][] ledges=levels[map],blocks=walls[map];
 for(int tries=0;tries<160;tries++){
 int n=(int)(random()*(ledges.length+blocks.length));
 int[] a=n<ledges.length?ledges[n]:blocks[n-ledges.length];
 int x=a[0]+40+(int)(random()*((n<ledges.length?a[1]:a[2])-a[0]-80)),y=(n<ledges.length?a[2]:a[1])-24;
 if(hypot(d.x-x,d.y-y)<145)continue;
 boolean clear=true;
 for(int[] r:blocks)if(x+36>r[0]&&x-36<r[2]&&y+24>r[1]&&y-45<r[3])clear=false;
 for(Drop other:items)if(other!=null&&other!=d&&other.wait==0&&hypot(other.x-x,other.y-y)<145)clear=false;
 for(P q:p)if(q!=null&&q.dead==0&&hypot(q.x-x,q.y-y)<85)clear=false;
 if(!clear)continue;
 d.key=++serial;d.x=x;d.y=y;d.wait=0;d.kind=MED;
 if(slot>=4){
 int choices=0;
 for(int k=1;k<12;k++){
 boolean used=false;for(Drop o:items)if(o!=null&&o.life==0&&o.wait==0&&o.kind==k)used=true;
 if(!used&&random()*(++choices)<1)d.kind=k;
 }d.rounds=capacity[d.kind];}
 return;
 }
 d.wait=25;
 }
 void seed(){items=new Drop[112];for(int i=0;i<(collecting()?12:4);i++)place(i);}
 static final int[] capacity={30,7,5,36,6,65,15,8,2,24,5,18};
 volatile int controls,target;
 int serial;
 static final long TTL=10000000000L;
 long now(){return System.nanoTime();}
 int ground(int x,int y){
 int floor=H-24;
 for(int[] a:levels[map])if(x>=a[0]&&x<=a[1]&&y<=a[2]-24)floor=min(floor,a[2]-24);
 for(int[] r:walls[map])if(x+12>r[0]&&x-12<r[2]&&y<=r[1]-24)floor=min(floor,r[1]-24);
 return floor;
 }
 void fall(P q,int kind,int rounds,int offset){
 if(kind<0||!collecting())return;
 Drop d=new Drop();d.kind=kind;d.rounds=rounds;d.life=10;d.key=++serial;d.until=now()+TTL;
 int origin=(int)q.x,top=(int)q.y,base=ground(origin,top),best=Integer.MAX_VALUE;
 for(int dx:new int[]{offset,-offset,0,52,-52,30,-30,72,-72}){
 int x=max(16,min(W-16,origin+dx)),y=ground(x,top);
 if(rock(x,top)||rock(x,y)||rock((x+origin)/2,top))continue;
 int cost=abs(y-base)*8+abs(x-origin-offset);
 for(Drop other:items)if(other!=null&&other.wait==0&&abs(other.y-y)<30&&abs(other.x-x)<48)cost+=180;
 if(cost<best){d.x=x;d.y=y;best=cost;}
 }
 if(best==Integer.MAX_VALUE){d.x=origin;d.y=base;}
 int slot=12;
 for(int i=12;i<items.length;i++){if(items[i]==null){slot=i;break;}if(items[i].until<items[slot].until)slot=i;}
 items[slot]=d;
 }
 void settle(){
 long time=now();
 for(int i=12;i<items.length;i++){
 Drop d=items[i];if(d==null)continue;
 long left=d.until-time;
 if(left<=0)items[i]=null;else d.life=(int)((left+999999999L)/1000000000L);
 }}
 boolean reachable(P q,Drop d){
 if(d==null||d.kind==MED||d.wait!=0||q.dead>0||abs(q.x-d.x)>78||abs(q.y-d.y)>47)return false;
 if(d.until!=0&&now()>=d.until)return false;
 for(int i=1;i<6;i++)if(rock(q.x+(d.x-q.x)*i/6f,q.y+(d.y-q.y)*i/6f))return false;
 return true;
 }
 Drop nearby(P q){return nearby(q,null);}
 Drop nearby(P q,Drop skip){
 Drop best=null;double closest=9999;
 for(Drop d:items)if(d!=skip&&reachable(q,d)){
 double dist=hypot(q.x-d.x,q.y-d.y)+(d.life==0?60:0);
 if(dist<closest){closest=dist;best=d;}}
 return best;
 }
 boolean take(P q,int key){
 if(key==0||!collecting()||winner>=0)return false;
 for(Drop d:items)if(d!=null&&d.key==key&&reachable(q,d)){equip(q,d);return true;}
 return false;
 }
 void equip(P q,Drop d){
 if(!reachable(q,d))return;
 int slot=-1;
 for(int i=0;i<items.length;i++)if(items[i]==d){slot=i;break;}
 if(slot<0)return;
 if(slot>=12)items[slot]=null;else d.wait=300+(int)(random()*201);
 fall(q,q.gun,q.ammo,-42);
 q.gun=d.kind;q.ammo=d.rounds;q.reload=0;q.cd=max(q.cd,6);
 }
 void extra(P q,int id){
 if(q.punch>0)q.punch--;
 if(q.notice>0)q.notice--;
 if(q.reload>0&&--q.reload==0)q.ammo=capacity[q.gun];
 int act=q.ctrl==q.oldCtrl?0:q.ctrl&3;q.oldCtrl=q.ctrl;
 if((act==1||q.ammo==0)&&q.reload==0&&q.ammo<capacity[q.gun])q.reload=q.gun==8?70:45;
 if(act==2&&q.punch==0&&rule!=3){q.punch=32;
 for(int k=0;k<8;k++)if(p[k]!=null&&side(k)!=side(id)&&hypot(p[k].x-q.x,p[k].y-q.y)<72&&!rock((p[k].x+q.x)/2,(p[k].y+q.y)/2))hit(id,k,48);}
 }
 void collect(P q,boolean bot){
 for(Drop d:items)if(d!=null&&d.kind==MED&&d.wait==0&&q.hp<100&&abs(q.x-d.x)<34&&abs(q.y-d.y)<32){
 q.hp=min(100,q.hp+50);d.wait=500+(int)(random()*251);break;
 }
 if(!collecting())return;
 int action=q.requested==q.previous?0:q.requested&3;q.previous=q.requested;
 if(action==1||(bot&&q.ammo==0&&q.back>0))swap(q);
 if(!bot&&action==2)take(q,q.targetKey);
 }
 void motion(P q,int i){
 float nx=max(15,min(W-15,q.x+q.m*6));
 for(int[] r:walls[map])if(q.y+24>r[1]&&q.y-23<r[3]&&nx+13>r[0]&&nx-13<r[2]){nx=q.x;if(mode==1&&i>0)q.j=1;}
 q.x=nx;q.jet=q.j>.22;q.f=100;
 if(q.jet){q.v=max(-6,q.v-.74f);}else{q.v=min(8,q.v+(map==3?.21f:.38f));}
 float ny=q.y+q.v;
 for(int[] r:levels[map])if(q.x>=r[0]&&q.x<=r[1]&&q.y+24<=r[2]&&ny+24>=r[2]&&(q.j>-.55||r[2]==H)){ny=r[2]-24;q.v=0;}
 for(int[] r:walls[map])if(q.x+13>r[0]&&q.x-13<r[2]){
 if(q.y+24<=r[1]&&ny+24>=r[1]){ny=r[1]-24;q.v=0;}
 if(q.y-23>=r[3]&&ny-23<=r[3]){ny=r[3]+23;q.v=0;}}
 q.y=max(43,ny);
 }
 // Each 34-byte input carries the latest fixed physics steps, packing repeated controls.
 // Repeated relay reads are harmless. The host executes each step at most once.
 static final int HISTORY=17,MAX_STEPS=60,STREAM=725735;
 final byte[] commands=new byte[128];
 int sequence;
 boolean stream;
 static byte command(float m,float j){
 return (byte)((round(m*31)+31)|(j>.22f?64:j<-.55f?128:0));
 }
 void execute(P q,int id,byte c){
 q.m=max(-1,min(1,((c&63)-31)/31f));q.j=(c&64)!=0?1:(c&128)!=0?-1:0;
 motion(q,id);
 }
 // Either the network or the display can service an input deadline.
 // Both use the match monitor and the same sequence, so no step runs twice.
 void advanceInput(long t){
 if(t-stepTime>250000000L)stepTime=t;
 sim.m=move;sim.j=lift;
 while(stepTime+20000000L<=t){stepTime+=20000000L;
 if(stream){byte c=command(move,lift);commands[++sequence&127]=c;execute(sim,me,c);}
 else motion(sim,me);remember();}
 }
 synchronized void writeInput(ByteBuffer out){
 ((Buffer)out).clear();
 boolean numbered=connected&&stream&&me>0&&p[me]!=null;
 if(numbered&&p[me].dead==0&&winner<0&&(!online||!inLobby)){
 long stamp=now();if(stamp-sampleTime<2000000000L)advanceInput(stamp);
 }
 if(numbered&&p[me].shotsOK&&!predicting){
 resetFire(p[me]);predicting=true;

 }
 boolean sendShots=numbered&&predicting&&p[me].shotsOK;
 // The pickup key is only consumed for a pickup action. Otherwise use
 // these four bytes for three independent firing angles during a burst.
 boolean angles=sendShots&&(!collecting()||(gun&3)!=2);
 
 if(numbered){
 float angle=sendShots&&!angles&&fired!=p[me].confirmed?lastFireAim:aim;
 out.putInt(sendShots?(SHOTS+visualGun+(angles?12:0))|(p[me].rewindOK?lastFireTick<<24:0):STREAM).putShort((short)sequence).putShort((short)round(angle*10000)).put((byte)p[me].deaths);
 // Newest first. 11xxxxxx repeats the previous command, so holding
 // the stick can survive a gap longer than the uncompressed 340 ms.
 int back=0;
 for(int n=0;n<HISTORY;n++){
 byte c=commands[(sequence-back)&127];int run=1;
 while(back+run<MAX_STEPS&&commands[(sequence-back-run)&127]==c)run++;
 out.put(c);back++;
 if(run>1&&n+1<HISTORY){out.put((byte)(192+run-1));n++;back+=run-1;}
 }
 }else{
 // An angle just outside atan2's range marks an initial sync. Older
 // hosts accept this as an ordinary stationary input.
 if(!connected)out.putInt(725731).putFloat(0).putFloat(0).putFloat(3.149f);
 else out.putInt(725731).putFloat(move).putFloat(lift).putFloat(aim);
 }
 out.put((byte)(sendShots?fired:((taps<<1)|(connected&&firing&&(!stream||predicting)?1:0)))).put((byte)gun).put((byte)throwId);
 if(!numbered)for(int i=0;i<10;i++)out.put((byte)(i<name.length()?name.charAt(i):32));
 out.put((byte)controls).putInt(angles?recentAim:target);
 }
 final byte[] unpacked=new byte[MAX_STEPS];
 void acceptSteps(P q,int id){
 int seq=buf.getShort()&65535;
 float a=buf.getShort()/10000f;
 int life=buf.get()&255,base=buf.position();
 ((Buffer)buf).position(base+HISTORY);
 if(abs(a)>3.15f||life!=(q.deaths&255)||q.dead>0||winner>=0)return;
 int count=(seq-q.ack)&65535;
 if(count>32767)return;
 q.a=a;
 long time=now();
 if(!q.numbered){q.credit=HISTORY;q.creditTime=time;q.numbered=true;}
 q.credit=min(MAX_STEPS,q.credit+(time-q.creditTime)/20000000f);q.creditTime=time;
 int limit=min(count,(int)q.credit),steps=0;
 for(int n=0;n<HISTORY&&steps<limit;n++){
 byte c=buf.get(base+n);
 if((c&192)!=192)unpacked[steps++]=c;
 else if(steps>0){
 byte prior=unpacked[steps-1];
 for(int r=c&63;r>0&&steps<limit;r--)unpacked[steps++]=prior;
 }
 }
 for(int i=steps-1;i>=0;i--)execute(q,id,unpacked[i]);
 if(steps>0)q.inputAt=align(q.inputAt,count,time);
 q.credit-=steps;q.ack=seq;
 }
 void reconcile(P q,int self){
 int pending=(sequence-q.ack)&65535;
 if(pending>127){sequence=q.ack;pending=0;}
 float x=sim.x,y=sim.y;
 sim.x=q.x;sim.y=q.y;sim.v=q.v;
 for(int i=pending-1;i>=0;i--)execute(sim,self,commands[(sequence-i)&127]);
 offsetX+=x-sim.x;offsetY+=y-sim.y;
 if(hypot(offsetX,offsetY)>200)offsetX=offsetY=0;
 }
 // Keep local physics separate from the displayed pose and incoming host poses.
 final P sim=new P(0),preview=new P(0);
 long renderTime,stepTime,sampleTime,windowStart;
 int sampleTick,updates,updateRate,history;
 float offsetX,offsetY;
 final float[] hx=new float[32],hy=new float[32];
 void remember(){
 int k=history++&31;hx[k]=sim.x;hy[k]=sim.y;
 }
 void targets(P[] next,int self,int tick,boolean reset){
 long t=now();
 reset|=last==0||self!=me||!connected||t-sampleTime>(stream?2000000000L:900000000L);
 float interval=(t-sampleTime)/1e9f;
 int ticks=tick-sampleTick;
 float elapsed=ticks>0&&ticks<=45?ticks*.02f:interval;
 sampleTick=tick;sampleTime=t;
 if(windowStart==0)windowStart=t;
 updates++;
 if(t-windowStart>=1000000000L){updateRate=round(updates*1e9f/(t-windowStart));updates=0;windowStart=t;}
 for(int i=0;i<8;i++){
 P q=next[i],old=p[i];if(q==null)continue;
 q.tx=q.x;q.ty=q.y;
 boolean spawn=reset||old==null||old.dead>0||q.dead>0||q.deaths!=old.deaths||!old.name.equals(q.name);
 if(i==self){
 if(spawn||(!stream&&hypot(q.x-sim.x,q.y-sim.y)>320)){
 sequence=q.ack;Arrays.fill(commands,(byte)31);
 sim.x=q.x;sim.y=q.y;sim.v=q.v;stepTime=renderTime=t;history=0;remember();offsetX=offsetY=0;
 continue;
 }
 if(stream&&q.numbered){
 reconcile(q,self);
 q.x=old.x;q.y=old.y;continue;
 }
 // A delayed pose often belongs to a point already traversed. Compare to
 // recent prediction history so a late packet doesn't undo current input.
 float dx=q.x-sim.x,dy=q.y-sim.y;
 for(int n=1;n<min(history,online?22:6);n++){
 int k=(history-1-n)&31;float x=q.x-hx[k],y=q.y-hy[k];
 if(x*x+y*y<dx*dx+dy*dy){dx=x;dy=y;}
 }
 float gain=min(1,max(.08f,elapsed*7));
 if(abs(dx)>.5f||abs(dy)>.5f){
 float x=dx*gain,y=dy*gain;
 sim.x+=x;sim.y+=y;offsetX-=x;offsetY-=y;
 for(int n=0;n<min(history,32);n++){int k=(history-1-n)&31;hx[k]+=x;hy[k]+=y;}
 if(abs(dy)>15&&elapsed>.01f)sim.v=max(-6,min(8,(q.y-old.ty)*.02f/elapsed));
 }
 }else{
 if(q.hasMotion){
 int diff=i==0?ticks:spawn?0:(q.ack-old.ack)&65535;
 q.inputAt=align(spawn?0:old.inputAt,diff,t-q.inputAt);
 }
 if(spawn||hypot(old.x-q.x,old.y-q.y)>300)continue;
 float seconds=max(.02f,elapsed);
 q.vx=max(-300,min(300,(q.x-old.tx)/seconds));
 q.vy=max(-300,min(400,(q.y-old.ty)/seconds));
 q.angle=q.a;q.a=old.a;q.blend=true;
 }
 q.x=old.x;q.y=old.y;
 }
 }
 // Guest effects use the same weapon timings as the host. Only host bullets deal damage.
 static final int SHOTS=725760;
 final ArrayList<B> tracers=new ArrayList<>();
 boolean predicting;
 int fired,seenTaps,visualGun=-1,visualLife=-1,flash,localSounds;
 int lastFireTick,recentAim;float lastFireAim;
 long nextFire,flashUntil,tracerTime;
 static float scatter(int w,int pellet,int serial,int id){
 int seed=(serial*131+id*3571+w*43)*1103515245+12345;
 float noise=((seed>>>8)&65535)/65536f-.5f;
 return pellet*(w==10?.043f:.075f)+noise*(w==5?.18f:w==3?.13f:w==11?.09f:0);
 }
 int visibleAmmo(P m){
 return predicting&&m.shotsOK?max(0,m.ammo-((fired-m.confirmed)&255)):m.ammo;
 }
 void resetFire(P m){
 if(!predicting||visualLife!=m.deaths||((fired-m.confirmed)&255)>=128)fired=m.confirmed;nextFire=flashUntil=0;flash=0;
 visualGun=m.gun;visualLife=m.deaths;tracers.clear();tracerTime=now();
 }
 boolean blocked(B b){
 if(b.x<0||b.x>W||b.y<0||b.y>H||rock(b.x,b.y))return true;
 for(int i=0;i<8;i++){
 P target=p[i];if(target==null||target.dead>0||target.shield>0||side(i)==side(me))continue;
 if(abs(b.x-target.x)<14&&abs(b.y-target.y)<23){previewHit(i,b);return true;}
 }
 return false;
 }
 boolean advance(B b,float ticks){
 b.travel+=ticks;if(b.travel>range[b.type])return false;
 int n=max(1,(int)ceil(ticks*speed[b.type]/5));
 for(int k=0;k<n;k++){
 b.x+=b.u*ticks/n;b.y+=b.v*ticks/n;
 if(blocked(b))return false;
 }
 return true;
 }
 void localFire(P m,long t,float age){
 if(!predicting||visualLife!=m.deaths||visualGun!=m.gun){resetFire(m);predicting=true;}
 boolean pressed=taps!=seenTaps;seenTaps=taps;
 float ticks=min(6,max(0,(t-tracerTime)/20000000f));tracerTime=t;
 for(int i=tracers.size()-1;i>=0;i--)if(!advance(tracers.get(i),ticks))tracers.remove(i);
 flash=(int)max(0,(flashUntil-t+19999999L)/20000000L);
 if(m.dead>0||age>=2||m.reload>0||visibleAmmo(m)<=0||(!firing&&!pressed)||t<nextFire)return;
 int w=m.gun;
 fired=(fired+1)&255;lastFireAim=aim;lastFireTick=sampleTick;recentAim=(recentAim<<10)|(round(aim*511f/(float)PI)&1023);
 long period=delay[w]*20000000L;
 nextFire=(pressed||t-nextFire>20000000L?t:nextFire)+period;
 flashUntil=t+60000000L;flash=3;localSounds++;
 int spread=w==1?3:w==10?2:0;
 for(int j=-spread;j<=spread;j++){
 float a=lastFireAim+scatter(w,j,fired,me);
 B b=new B();b.x=m.x;b.y=m.y;b.id=me;b.type=w;
 b.u=speed[w]*(float)cos(a);b.v=speed[w]*(float)sin(a);
 if(advance(b,muzzle[w]/(float)speed[w]))tracers.add(b);
 }
 }
 static final int[] muzzle={43,41,56,31,26,47,48,49,45,38,33,24};
 void queueShots(P q,int serial,int weapon,int life,boolean angles,int viewTick){
 q.fire=q.tap=false;
 int added=(serial-q.requestedShot)&255;
 if(added==0||added>=128)return;
 q.requestedShot=serial;
 if(q.dead>0||winner>=0||life!=(q.deaths&255)||weapon!=q.gun||q.reload>0||q.ammo==0){
 q.confirmed=serial;return;
 }
 int queued=(serial-q.confirmed)&255;
 if(queued>12)q.confirmed=(serial-12)&255;
 if(q.angles==null)q.angles=new float[16];
 if(q.shotLag==null)q.shotLag=new int[16];
 int recent=buf.getInt(30);
 for(int i=0;i<min(12,added);i++){
 int angle=(recent>>>(10*min(2,i)))&1023;
 q.shotLag[(serial-i)&15]=min(15,((clock-viewTick)&255)+i*delay[weapon]);
 q.angles[(serial-i)&15]=angles?(angle>=512?angle-1024:angle)*(float)PI/511f:q.a;
 }
 q.shotGun=weapon;
 }
 void animateGuest(){
 if(mode!=3||!connected||(online&&inLobby)||winner>=0)return;
 long t=now();float dt=max(0,min(.065f,(t-renderTime)/1e9f));renderTime=t;
 if(t-stepTime>250000000L)stepTime=t;
 P m=p[me];if(m==null)return;
 float age=max(0,(t-sampleTime)/1e9f);
 if(m.dead==0&&age<(stream?2f:online?.65f:.25f)){
 advanceInput(t);
 preview.x=sim.x;preview.y=sim.y;preview.v=sim.v;preview.m=move;preview.j=lift;
 if(stream)execute(preview,me,command(move,lift));else motion(preview,me);
 float part=max(0,min(1,(t-stepTime)/20000000f));
 float decay=(float)exp(-dt*12);
 offsetX*=decay;offsetY*=decay;
 m.x=sim.x+(preview.x-sim.x)*part+offsetX;
 m.y=sim.y+(preview.y-sim.y)*part+offsetY;
 m.jet=preview.jet;m.a=aim;m.v=sim.v;
 }else stepTime=t;
 localFire(m,t,age);
 boolean remote=online&&!direct(me);
 float ahead=min(age,remote?.16f:.045f),f=1-(float)exp(-dt*(remote?27:78));
 for(int i=0;i<8;i++){
 P q=p[i];if(i==me||q==null||q.dead>0||!q.blend)continue;
 if(q.hasMotion){
 float steps=min(remote?15f:3f,max(0,(t-q.inputAt)/(float)STEP));
 P v=project(q,i,q.tx,q.ty,steps,false);
 q.x+=(v.x-q.x)*f;q.y+=(v.y-q.y)*f;
 }else{
 q.x+=(max(15,min(W-15,q.tx+q.vx*ahead))-q.x)*f;
 q.y+=(max(43,min(H-24,q.ty+q.vy*ahead))-q.y)*f;
 }
 float a=q.angle-q.a;q.a+=f*(float)atan2(sin(a),cos(a));
 }
 if(age>.10f)for(P other:p)if(other!=null)other.flash=other.shot=0;
 if(age<.14f)for(B b:bs)if(b.type!=21){b.x+=b.u*dt*50;b.y+=b.v*dt*50;}
 }
 // Host keeps the last 320 ms of target positions. Never rewind through a
 // respawn or a shield. Damage and score changes only happen on the host.
 static class Pose{
 P owner;float x,y,a;long stamp;int generation;
 final float[] hx=new float[16],hy=new float[16];
 final int[] life=new int[16],tick=new int[16];
 }
 final Pose[] poses=new Pose[8];
 final P aheadPlayer=new P(0);
 long viewTime;
 void savePositions(){
 for(int i=0;i<8;i++){
 P q=p[i];if(q==null)continue;
 Pose v=poses[i];
 if(v==null||v.owner!=q){poses[i]=v=new Pose();v.owner=q;}
 int k=clock&15;v.hx[k]=q.x;v.hy[k]=q.y;v.tick[k]=clock;
 v.life[k]=q.dead>0||q.shield>0?-1:q.deaths;
 }
 }
 boolean intersects(B b,int i,P q){
 float x=q.x,y=q.y;
 Pose v=poses[i];
 if(b.rewind>0&&v!=null&&v.owner==q){
 int at=clock-b.rewind,k=at&15;
 if(at>0&&v.tick[k]==at){
 if(v.life[k]!=q.deaths)return false;
 x=v.hx[k];y=v.hy[k];
 }
 }
 return abs(b.x-x)<14&&abs(b.y-y)<23;
 }
 // Advance a separate render pose between input packets. No predicted
 // coordinate is echoed back as the guest's confirmed position.
 // Track the sender's fixed-step clock locally. Packet arrival jitter should
 // not reset a character's movement phase or its speed.
 static final long STEP=20000000L;
 long tickAt;
 static long align(long last,int diff,long arrival){
 if(last==0||diff>60||diff<0)return arrival;
 if(diff==0)return last;
 long predicted=last+diff*STEP;
 long drift=arrival-predicted;
 if(abs(drift)>350000000L)return arrival;
 return predicted+max(-2000000L,min(160000L,drift));
 }
 // Run the same terrain collision and jet physics for a fractional frame.
 // All writes go to a reusable drawing copy, never the collision state.
 P project(P q,int i,float x,float y,float steps,boolean self){
 P v=aheadPlayer;v.x=x;v.y=y;v.v=q.v;v.m=self?move:q.m;v.j=self?lift:q.j;
 int whole=(int)steps;
 for(int k=0;k<whole;k++)motion(v,i);
 float px=v.x,py=v.y;motion(v,i);
 v.x=px+(v.x-px)*(steps-whole);v.y=py+(v.y-py)*(steps-whole);
 return v;
 }
 void hostView(){
 if(mode==3||soloPause!=0)return;
 long t=now();float dt=min(.07f,max(0,(t-viewTime)/1e9f));viewTime=t;
 for(int i=0;i<8;i++){
 P q=p[i];Pose r=poses[i];if(q==null||r==null||r.owner!=q||(mode==2&&i>0&&!q.numbered))continue;
 if(q.dead>0||winner>=0||r.generation!=q.deaths||t-r.stamp>250000000L||hypot(r.x-q.x,r.y-q.y)>235){
 r.x=q.x;r.y=q.y;r.a=q.a;r.stamp=t;r.generation=q.deaths;continue;
 }
 boolean remote=online&&!direct(i);
 long anchor=i==0||mode==1?tickAt:q.inputAt;
 float steps=anchor==0?0:min(i==0||mode==1?1f:remote?15f:3f,max(0,(t-anchor)/(float)STEP));
 P v=project(q,i,q.x,q.y,steps,i==0);
 float weight=i==0?1:1-(float)exp(-dt*(remote?27:78));
 r.x+=(v.x-r.x)*weight;r.y+=(v.y-r.y)*weight;
 r.a=i==0?aim:r.a+weight*(float)atan2(sin(q.a-r.a),cos(q.a-r.a));r.stamp=t;
 }
 }
 Pose view(int i){
 Pose v=poses[i];
 return mode!=3&&v!=null&&v.stamp!=0&&p[i]==v.owner&&(mode==1||i==0||p[i].numbered)?v:null;
 }
 // Amber segments are provisional. New HP from the host settles the estimate.
 final int[] pendingDamage=new int[8];
 final long[] pendingUntil=new long[8],impactUntil=new long[8];
 void previewHit(int i,B b){
 if(b.type==8)return;
 long t=now();
 if(t>pendingUntil[i])pendingDamage[i]=0;
 pendingDamage[i]=min(p[i].hp,pendingDamage[i]+(rule==3?100:damage[b.type]));
 pendingUntil[i]=t+(online&&!direct(me)?850000000L:180000000L);
 impactUntil[i]=t+95000000L;
 }
 void settleHits(P[] next,boolean reset){
 long t=now();
 for(int i=0;i<8;i++){
 P old=p[i],q=next[i];
 if(reset||q==null||old==null||q.dead>0||q.deaths!=old.deaths||q.hp>old.hp||q.shield>0||t>=pendingUntil[i]){
 pendingDamage[i]=0;pendingUntil[i]=0;
 }else{
 if(old.hp>q.hp)q.flash=max(4,q.flash);
 pendingDamage[i]=max(0,pendingDamage[i]-(old.hp-q.hp));
 }
 }
 }
  void tick(){
 settle();
 if(winner>=0){if(--end<=0){winner=-1;seed();scores[0]=scores[1]=0;bs.clear();for(P q:p)if(q!=null){q.ladder=q.k=q.deaths=q.grenade=0;q.dead=1;q.respawnAt=now();}}return;}
 clock++;if(mode!=3){tickAt=align(tickAt,1,now());savePositions();}if(dropAlert>0)dropAlert--;if(items[0]==null)seed();for(int slot=0;slot<12;slot++){Drop d=items[slot];if(d!=null&&d.wait>0&&--d.wait==0)place(slot);}
 for(int i=0;i<8;i++){
 P q=p[i];if(q==null)continue;
 if(q.dead>0){q.confirmed=q.requestedShot;q.tap=false;long left=q.respawnAt-now();q.dead=(int)max(0,min(100,(left+49999999L)/50000000L));if(q.dead==0){q.flash=q.shot=q.cd=0;q.x=50+(float)random()*1970;q.y=50;q.hp=100;q.v=0;q.f=100;q.shield=60;q.prior=q.token;q.previous=q.requested;q.reserve=-1;q.gun=0;q.ammo=30;q.oldCtrl=q.ctrl;q.reload=q.punch=q.notice=0;loadout(q,i);}continue;}
 if(mode==1&&i>0){
 P t=null;double best=9999;for(int l=0;l<8;l++)if(p[l]!=null&&side(l)!=side(i)&&p[l].dead==0){double dist=hypot(p[l].x-q.x,p[l].y-q.y);if(dist<best){best=dist;t=p[l];}}
 if(t==null){q.fire=false;t=q;}if(!collecting())q.requested=(i+q.k)%12;
 float dx=t.x-q.x,dy=t.y-q.y;
 q.m=(float)(abs(dx)>310?signum(dx)*.76:sin(clock*.048+i)*.68);
 q.j=dy< -35||sin(clock*.045+i)>0.8?1:0;
 q.a=(float)(atan2(dy,dx)+.17*sin(clock*.09+i));q.fire=t!=q&&clock%95<60;
 }
 if(q.shield>0)q.shield--;if(q.flash>0)q.flash--;
 if(!q.numbered)motion(q,i);
 collect(q,mode==1&&i>0);
 if(!collecting()){
 if(rule==2){if((mode==1&&i>0)||(q.requested!=q.previous&&(q.requested&3)==1))q.ladder=q.k%12;q.previous=q.requested;}
 int w=rule==3?2:rule==2?q.ladder:q.requested%12;if(q.gun!=w){q.gun=w;q.ammo=capacity[w];q.reload=0;}}
 extra(q,i);
 if(q.grenade>0)q.grenade--;if(q.shot>0)q.shot--;
 if(q.token!=q.prior){q.prior=q.token;if(rule<2&&q.grenade==0){shoot(q,i,20,q.a);q.grenade=250;}}
 if(q.gun!=q.shotGun||q.ammo==0||q.reload>0)q.confirmed=q.requestedShot;
 boolean queued=q.confirmed!=q.requestedShot&&q.angles!=null;
 if(--q.cd<=0&&(queued||q.fire||q.tap)&&q.reload==0&&q.ammo>0){q.tap=false;q.ammo--;int w=q.gun;
 // Credit at most 300 ms of already elapsed cooldown to a late burst.
 int owed=queued?min(15,min(-q.cd,delay[w]*(((q.requestedShot-q.confirmed)&255)-1))):0;
 q.cd=delay[w]+(mode==1&&i>0?7:0)-owed;q.shot=3;
 int spread=w==1?3:w==10?2:0;
 if(queued){
 q.confirmed=(q.confirmed+1)&255;
 for(int j=-spread;j<=spread;j++){
 shoot(q,i,w,q.angles[q.confirmed&15]+scatter(w,j,q.confirmed,i));
 bs.get(bs.size()-1).rewind=q.shotLag[q.confirmed&15];
 }
 }else for(int j=-spread;j<=spread;j++)shoot(q,i,w,q.a+j*(w==10?.043f:.075f)+(float)(random()-.5)*(w==5?.18f:w==3?.13f:w==11?.09f:0));}
 }
 for(int z=bs.size()-1;z>=0;z--){
 B b=bs.get(z);if(p[b.id]==null){bs.remove(z);continue;}b.age++;
 if(b.type==21){if(b.age>12)bs.remove(z);continue;}
 if(b.type==20){
 b.v+=.22f;if(b.y+b.v<43||b.y+b.v>H-6||rock(b.x,b.y+b.v))b.v*=-.65f;
 if(b.x+b.u<0||b.x+b.u>W||rock(b.x+b.u,b.y))b.u*=-.8f;
 b.x+=b.u;b.y+=b.v;if(b.age>=48)boom(b);continue;}
 // Travel through each missed segment so cover and shields still apply.
 int advance=b.age==1&&b.type!=8?min(7,b.rewind/2):0;
 for(int pass=0;pass<=advance;pass++){
 if(pass!=0){b.age++;b.rewind--;}
 if(b.age>range[b.type]){if(b.type==8)boom(b);else bs.remove(z);break;}
 boolean done=false;
 for(int step=0;step<3&&!done;step++){
 b.x+=b.u/3;b.y+=b.v/3;
 if(b.x<0||b.x>W||b.y<0||b.y>H||rock(b.x,b.y)){done=true;if(b.type==8)boom(b);else bs.remove(z);break;}
 for(int i=0;i<8;i++){P t=p[i];if(side(i)==side(b.id)||t==null||t.dead>0||t.shield>0)continue;
 if(intersects(b,i,t)){if(b.type==8)boom(b);else{bs.remove(z);hit(b.id,i,rule==3?100:damage[b.type]);}done=true;break;}}
 }
 if(done)break;
 }
 }
 }
  void putName(String n){for(int i=0;i<10;i++)buf.put((byte)(i<n.length()?n.charAt(i):32));}
 String readNick(){byte[] n=new byte[10];buf.get(n);return clean(new String(n,java.nio.charset.StandardCharsets.US_ASCII));}
  ByteBuffer buf=ByteBuffer.allocate(4096);
 void snapshot(int id){
 ((Buffer)buf).clear();buf.putInt(725732).put((byte)id).put((byte)winner).putShort((short)(loot?1:0)).put((byte)map).put((byte)rule).put((byte)goal).put((byte)scores[0]).put((byte)scores[1]).putShort((short)end);
 for(Drop d:items){if(d==null||d.wait>0)buf.put((byte)-1);else buf.put((byte)d.kind).putShort((short)d.x).putShort((short)d.y).putInt(d.key).put((byte)d.rounds).put((byte)d.life);}
 for(P q:p){if(q==null){buf.put((byte)0);continue;}buf.put((byte)1).putFloat(q.x).putFloat(q.y).putFloat(q.a).put((byte)q.hp).put((byte)q.k).put((byte)q.f).put((byte)q.dead).put((byte)q.shield).put((byte)q.flash).put((byte)(q.jet?1:0)).put((byte)q.gun).put((byte)q.reserve).putShort((short)q.grenade).put((byte)q.deaths).put((byte)q.shot).put((byte)q.ammo).put((byte)q.back).put((byte)q.reload).put((byte)q.punch).put((byte)q.notice);putName(q.name);}
 // Additional records use reserved index zero, ignored by v4.8 readers.
 long stamp=now();
 for(int i=0;i<8;i++){
 P q=p[i];if(q==null||q.dead>0||(i!=0&&!q.numbered))continue;
 long at=i==0?tickAt:q.inputAt;
 int phase=at==0?0:(int)min(255,max(0,(stamp-at)/1000000L));
 buf.putShort(Short.MIN_VALUE).put((byte)i).put((byte)phase).put((byte)0).put((byte)-4)
    .putShort((short)round(q.v*1000)).put(command(q.m,q.j));
 }
 // Reserved off-map records carry the last simulated input and vertical speed.
 for(int i=1;i<8;i++){
 P q=p[i];if(q==null||!q.numbered)continue;
 buf.putShort(Short.MIN_VALUE).putShort((short)q.ack).put((byte)(i|128)).put((byte)-2).putShort((short)round(q.v*1000)).put((byte)q.confirmed);
 }
 for(B b:bs){if(buf.remaining()<13)break;buf.putShort((short)b.x).putShort((short)b.y).put((byte)b.id).put((byte)b.type).put((byte)b.age).put((byte)b.u).put((byte)b.v);}
 buf.putInt(clock|Integer.MIN_VALUE);
 }
 boolean online=true;
 volatile String room="";

 boolean tls;
 void receive(SocketAddress addr){
 if(mode==2){
 if(buf.remaining()!=34)return;
 int rawKind=buf.getInt(),kind=rawKind&0xffffff;boolean numberedShot=kind>=SHOTS&&kind<SHOTS+24;boolean numbered=kind==STREAM||numberedShot;
 if(!numbered&&kind!=725731)return;
 float m=0,j=0,a=0;
 if(!numbered){
 m=buf.getFloat();j=buf.getFloat();a=buf.getFloat();if(!(abs(m)<=1&&abs(j)<=1&&abs(a)<=3.15))return;
 }
 int id=-1;
 if(online)id=((InetSocketAddress)addr).getPort();
 else for(int i=1;i<8;i++){if(p[i]==null){if(id==-1)id=i;}else if(addr.equals(p[i].addr)){id=i;break;}}
 if(id<0)return;if(p[id]==null){p[id]=new P(id);loadout(p[id],id);}
 P q=p[id];q.addr=addr;q.seen=clock;
 if(numbered)acceptSteps(q,id);
 else if(a==3.149f){
 if(!q.numbered){q.numbered=true;q.ack=0;q.credit=HISTORY;q.creditTime=now();}
 q.m=q.j=0;
 }else{q.numbered=false;q.ack=0;q.m=m;q.j=j;q.a=a;}
 int trigger=buf.get()&255;
 if(numberedShot)queueShots(q,trigger,(kind-SHOTS)%12,buf.get(8)&255,kind>=SHOTS+12,rawKind>>>24);
 else{q.fire=(trigger&1)!=0;if((trigger>>1)!=q.lastTap){q.tap=!q.fire;q.lastTap=trigger>>1;}}q.requested=buf.get()&255;q.token=buf.get()&255;if(!numbered)q.name=readNick();q.ctrl=buf.get()&255;q.targetKey=buf.getInt();
 }else{
 if(buf.getInt()!=725732)return;int id=buf.get(),win=buf.get(),h=buf.getShort();
 int level=buf.get(),game=buf.get(),limit=buf.get(),s0=buf.get(),s1=buf.get(),timer=buf.getShort();
 if(level<0||level>3||game<0||game>3)return;
 Drop[] drops=new Drop[112];
 for(int j=0;j<112;j++){int kind=buf.get();if(kind==-1)continue;if(kind<0||kind>MED)return;Drop d=drops[j]=new Drop();d.kind=kind;d.x=buf.getShort();d.y=buf.getShort();d.key=buf.getInt();d.rounds=buf.get()&255;d.life=buf.get()&255;}
 P[] next=new P[8];for(int i=0;i<8;i++)if(buf.get()!=0){P q=next[i]=new P(i);q.x=buf.getFloat();q.y=buf.getFloat();q.a=buf.getFloat();q.hp=max(0,(int)buf.get());q.k=buf.get();q.f=buf.get();q.dead=buf.get();q.shield=buf.get();q.flash=buf.get();q.jet=buf.get()!=0;q.gun=(buf.get()&255)%12;q.reserve=buf.get();if(q.reserve< -1||q.reserve>11)return;q.grenade=buf.getShort();q.deaths=buf.get()&255;q.shot=buf.get();q.ammo=buf.get()&255;q.back=buf.get()&255;q.reload=buf.get();q.punch=buf.get();q.notice=buf.get();q.name=readNick();}
 if(id<(online?0:1)||id>7||next[id]==null||win>7||win< -1)return;
 bs.clear();while(buf.remaining()>=9){
 if(buf.getShort(buf.position())==Short.MIN_VALUE){
 buf.getShort();int ack=buf.getShort()&65535,flags=buf.get()&255,index=flags&7;int info=buf.get();boolean ok=info==-2;float velocity=buf.getShort()/1000f;int confirmed=buf.get()&255;
 if(info==-4&&index==0&&(ack>>>8)<8&&abs(velocity)<=8){
 P source=next[ack>>>8];if(source!=null){
 source.hasMotion=true;source.v=velocity;source.inputAt=(ack&255)*1000000L;
 source.m=max(-1,min(1,((confirmed&63)-31)/31f));source.j=(confirmed&64)!=0?1:(confirmed&128)!=0?-1:0;
 }
 continue;
 }
 P owner=next[index];if(owner!=null&&index>0&&abs(velocity)<=8){owner.rewindOK=(flags&128)!=0;owner.shotsOK=ok;owner.confirmed=owner.requestedShot=confirmed;owner.numbered=true;owner.ack=ack;owner.v=velocity;}
 continue;
 }
 B b=new B();b.x=buf.getShort();b.y=buf.getShort();b.id=buf.get()&7;b.type=buf.get();b.age=buf.get();b.u=buf.get();b.v=buf.get();bs.add(b);}
 int tick=buf.remaining()==4?buf.getInt():0;
 stream=tick<0;tick&=Integer.MAX_VALUE;
 if(id>0){
 if(!connected||id!=me||level!=map||win!=winner||next[id].dead>0||p[id]==null||p[id].deaths!=next[id].deaths){
 predicting=false;tracers.clear();seenTaps=taps;flash=0;
 }
 settleHits(next,!connected||id!=me||level!=map||win!=winner);
 targets(next,id,tick,level!=map||win!=winner);
 }
 map=level;rule=game;goal=limit;scores[0]=s0;scores[1]=s1;end=timer;p=next;me=id;winner=win;items=drops;loot=h==1;last=now();status="";
 }}
 volatile boolean connected;
 static final String URL_ROOM="https://lan-shooter-rooms.sacreddrift11.chatgpt.site/v48";
 volatile String key="";
 int slot;
 static String post(String payload)throws IOException{
 HttpURLConnection h=(HttpURLConnection)new URL(URL_ROOM).openConnection();
 h.setConnectTimeout(10000);h.setReadTimeout(10000);h.setDoOutput(true);
 h.setInstanceFollowRedirects(false);h.setRequestProperty("Content-Type","text/plain");
 byte[] bytes=payload.getBytes("US-ASCII");h.setFixedLengthStreamingMode(bytes.length);
 try(OutputStream out=h.getOutputStream()){out.write(bytes);}
 if(h.getResponseCode()!=200)throw new IOException("Room service unavailable");
 try(InputStream in=h.getInputStream()){
 ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] a=new byte[2048];int n;
 while((n=in.read(a))!=-1){if(b.size()+n>18000)throw new IOException();b.write(a,0,n);}
 return b.toString("US-ASCII");
 }
 }
 synchronized String packet(){
 if(mode==2)snapshot(0);
 else if(pairStart!=0&&!connected&&now()-pairStart<1800000000L&&secrets[slot]!=null){
 ((Buffer)buf).clear();buf.putInt(PAIR).put(secrets[slot]);putName(name);buf.putInt(0);
 }
 else{
 writeInput(buf);
 }
 return android.util.Base64.encodeToString(buf.array(),0,buf.position(),2);
 }
 byte[] previousFrame;
 synchronized void apply(String data)throws Exception{
 if(mode==2){
 boolean[] active=new boolean[8];
 if(!data.isEmpty())for(String record:data.split(",")){
 int i=record.charAt(0)-48;if(i<1||i>7)continue;
 if(direct(i)){active[i]=true;continue;}
 if(record.endsWith(":idle")){if(p[i]!=null){p[i].confirmed=p[i].requestedShot;active[i]=true;p[i].m=p[i].j=0;p[i].fire=p[i].tap=false;}continue;}
 byte[] input=android.util.Base64.decode(record.substring(2),2);if(input.length!=34)continue;
 if(ByteBuffer.wrap(input).getInt()==PAIR){pair(i,input);active[i]=true;continue;}
 ((Buffer)buf).clear();buf.put(input);((Buffer)buf).flip();
 receive(new InetSocketAddress(i));
 active[i]=true;
 }
 for(int i=1;i<8;i++)if(!active[i]){p[i]=null;secrets[i]=null;fastAt[i]=0;}
 connected=true;status="";
 }else if(!data.isEmpty()){
 byte[] frame=android.util.Base64.decode(data,2);
 if(frame.length<16||frame.length>4096)throw new IOException();
 if(direct(slot))return;
 if(connected&&fastAt[slot]!=0&&frame.length>=4&&now()-fastAt[slot]<1200000000L&&
 (ByteBuffer.wrap(frame).getInt(frame.length-4)&Integer.MAX_VALUE)<sampleTick)return;
 frame[4]=(byte)slot;
 if(connected&&Arrays.equals(previousFrame,frame)){received=now();return;}
 previousFrame=frame;((Buffer)buf).clear();buf.put(frame);((Buffer)buf).flip();
 long before=last;receive(null);if(last!=before){connected=true;received=now();}
 }
 }
 volatile boolean inLobby=true,starting;
 volatile String[] roster={},chat={};
 java.util.concurrent.ConcurrentLinkedQueue<String> outbox=new java.util.concurrent.ConcurrentLinkedQueue<>();
 void say(String line){
 if(!inLobby||!live||line.trim().isEmpty()||outbox.size()>=5)return;
 byte[] b=line.trim().getBytes(java.nio.charset.StandardCharsets.UTF_8);
 outbox.add(android.util.Base64.encodeToString(b,0,b.length,2)+"|"+UUID.randomUUID().toString().replace("-",""));
 }
 boolean lobbyPoll()throws Exception{
 String draft=outbox.peek();boolean begin=mode==2&&starting&&draft==null;
 String cmd=(begin?"start":draft==null?"poll":"say")+"|"+room+"|"+key;
 String result=post(draft==null?cmd:cmd+"|"+draft);
 if(result.startsWith("!")){status=result.substring(1);live=false;return false;}
 if(draft!=null)outbox.poll();
 if(result.equals("GO")){
 synchronized(this){connected=mode==2;status="Starting match…";inLobby=false;}
 return true;
 }
 String[] data=result.split("[|]");
 if(!data[0].equals("WAIT"))throw new IOException();
 String[] lines=new String[data.length-2];
 for(int i=2;i<data.length;i++){
 String[] parts=data[i].split(":",3);
 String message=new String(android.util.Base64.decode(parts[2],2),java.nio.charset.StandardCharsets.UTF_8).replaceAll("[\\p{Cntrl}]"," ");
 lines[i-2]=parts[0]+":"+parts[1]+":"+message;
 }
 roster=data[1].split(",");chat=lines;connected=true;
 if(begin)starting=false;
 status="";
 return false;
 }
 volatile boolean background,waitingHost;
 volatile long success,received;
 int sentShot;long sentAt,applied;
 volatile boolean restoring;
 synchronized void restoreFrame(String data)throws Exception{
 if(data.isEmpty())return;
 byte[] raw=android.util.Base64.decode(data,2);
 ((Buffer)buf).clear();buf.put(raw);((Buffer)buf).flip();
 mode=3;try{receive(null);}finally{mode=2;}
 for(P q:p)if(q!=null){if(q.dead>0)q.respawnAt=now()+q.dead*50000000L;
 if(!collecting())q.requested=q.gun;}
 for(Drop d:items)if(d!=null){serial=max(serial,d.key);if(d.life>0)d.until=now()+d.life*1000000000L;}
 if(!collecting())gun=p[0].gun;
 }
 // Exchange a random, per-seat key through the authenticated HTTPS room.
 // Only authenticated private-network peers can use the fast path.
 static final int FAST=39877,PAIR=725809;
 final byte[][] secrets=new byte[8][];
 final long[] fastAt=new long[8],lastNonce=new long[8];
 long pairStart;
 volatile boolean fastEnabled=true;
 boolean localTest;
 boolean direct(int i){return fastEnabled&&fastAt[i]!=0&&now()-fastAt[i]<240000000L;}
 boolean allDirect(){
 if(mode==3)return direct(me);
 if(alone())return false;
 for(int i=1;i<8;i++)if(p[i]!=null&&!direct(i))return false;
 return true;
 }
 void pair(int i,byte[] input){
 byte[] secret=Arrays.copyOfRange(input,4,20);
 if(!Arrays.equals(secrets[i],secret)){secrets[i]=secret;fastAt[i]=lastNonce[i]=0;}
 if(p[i]==null){p[i]=new P(i);loadout(p[i],i);}
 P q=p[i];q.name=clean(new String(input,20,10,java.nio.charset.StandardCharsets.US_ASCII));
 if(!q.numbered){q.numbered=true;q.credit=HISTORY;q.creditTime=now();}
 }
 static byte[] sign(byte[] key,byte[] data,int len)throws Exception{
 javax.crypto.Mac mac=javax.crypto.Mac.getInstance("HmacSHA256");
 mac.init(new javax.crypto.spec.SecretKeySpec(key,"HmacSHA256"));
 mac.update(data,0,len);return mac.doFinal();
 }
 byte[] envelope(int i,int kind,long nonce,byte[] payload,int len)throws Exception{
 byte[] key=secrets[i];ByteBuffer b=ByteBuffer.allocate(10+len+32);
 b.put((byte)i).put((byte)kind).putLong(nonce).put(payload,0,len);
 b.put(sign(key,b.array(),10+len));return b.array();
 }
 void sendLocal(DatagramSocket d,SocketAddress addr,byte[] data)throws IOException{
 d.send(new DatagramPacket(data,data.length,addr));
 }
 Set<InetAddress> destinations()throws Exception{
 Set<InetAddress> list=new HashSet<>();
 if(localTest){list.add(InetAddress.getByName("127.0.0.1"));return list;}
 list.add(InetAddress.getByName("255.255.255.255"));
 for(NetworkInterface nic:Collections.list(NetworkInterface.getNetworkInterfaces())){
 if(nic.getName().matches("^(rmnet|ccmni|pdp|tun|v4-rmnet|wwan|r_rmnet).*"))continue;
 for(InterfaceAddress a:nic.getInterfaceAddresses())if(a.getAddress().isSiteLocalAddress()&&a.getBroadcast()!=null)list.add(a.getBroadcast());
 }
 return list;
 }
 synchronized byte[] localMessage(byte[] data,int len,boolean host)throws Exception{
 if(!live||!fastEnabled||len<42)return null;
 ByteBuffer msg=ByteBuffer.wrap(data,0,len);int i=msg.get()&255,kind=msg.get();
 long nonce=msg.getLong();
 if(i<1||i>7||secrets[i]==null||nonce<=lastNonce[i]||(!host&&i!=slot))return null;
 if(!java.security.MessageDigest.isEqual(sign(secrets[i],data,len-32),Arrays.copyOfRange(data,len-32,len)))return null;
 if(host){
 if(p[i]==null)return null;
 if(kind==1&&len==42){lastNonce[i]=nonce;return envelope(i,2,nonce,data,0);}
 if(kind!=3||len!=76||now()-success>5000000000L)return null;
 ((Buffer)buf).clear();buf.put(data,10,34);((Buffer)buf).flip();receive(new InetSocketAddress(i));
 lastNonce[i]=nonce;fastAt[i]=now();snapshot(i);
 return envelope(i,4,nonce,buf.array(),buf.position());
 }
 if(kind==2&&len==42){lastNonce[i]=nonce;return new byte[0];}
 if(kind!=4||len<58||len>4138||data[14]!=i)return null;
 ((Buffer)buf).clear();buf.put(data,10,len-42);((Buffer)buf).flip();
 long before=last;receive(null);if(last==before)return null;
 fastAt[i]=received=now();connected=true;waitingHost=false;lastNonce[i]=nonce;
 return new byte[0];
 }
 void fastLoop(){
 boolean host=mode==2;
 try(DatagramSocket d=new DatagramSocket(host?FAST:0)){
 d.setBroadcast(true);d.setSoTimeout(host?300:10);
 SocketAddress peer=null;long probe=0,sent=0,foundAt=0;
 byte[] bytes=new byte[4200];ByteBuffer input=ByteBuffer.allocate(34);
 while(live&&fastEnabled){
 try{
 long t=now();
 if(!host){
 if(peer!=null&&t-max(foundAt,fastAt[slot])>600000000L)peer=null;
 if(peer==null&&t-probe>1800000000L){
 probe=t;
 byte[] request=envelope(slot,1,t,bytes,0);
 for(InetAddress a:destinations())try{sendLocal(d,new InetSocketAddress(a,FAST),request);}catch(IOException ignored){}
 }
 if(peer!=null&&t-sent>=19000000L){
 sent=t;writeInput(input);sendLocal(d,peer,envelope(slot,3,t,input.array(),34));
 }
 }
 if(!host)d.setSoTimeout(peer==null?160:(int)max(1,min(20,(sent+STEP-now()+999999L)/1000000L)));
 DatagramPacket in=new DatagramPacket(bytes,bytes.length);d.receive(in);
 if(!in.getAddress().isSiteLocalAddress()&&!(localTest&&in.getAddress().isLoopbackAddress()))continue;
 if(!host&&(in.getPort()!=FAST||now()-ByteBuffer.wrap(bytes).getLong(2)>240000000L))continue;
 byte[] response=localMessage(bytes,in.getLength(),host);
 if(response==null)continue;
 if(host)sendLocal(d,in.getSocketAddress(),response);
 else{peer=in.getSocketAddress();foundAt=now();}
 }catch(SocketTimeoutException ignored){}catch(Exception ignored){Thread.sleep(40);}
 }
 }catch(Exception ignored){}
 }
 // Bound the number of overlapping relay requests.
 void exchange(){
 while(live){
 long seq=0;String body=null;
 synchronized(this){
 long t=now();
 if(t-sentAt>=(allDirect()?320000000L:(mode==2&&alone())?100000000L:mode==3&&sentShot!=fired?8000000L:32000000L)){
 sentShot=fired;
 sentAt=seq=t;
 String serial="000000000000000000"+seq;
 body=(mode==2?"frame":"input")+"|"+room+"|"+key+"|"+packet()+"|"+serial.substring(serial.length()-18);
 }
 }
 try{
 if(body==null){Thread.sleep(9);continue;}
 String data=post(body);
 synchronized(this){
 if(!live||seq<=applied)continue;
 if(data.startsWith("!")){status=data.substring(1);live=connected=false;return;}
 applied=seq;success=now();
 waitingHost=data.equals("PAUSE");
 if(waitingHost){connected=false;status="Waiting for host to return…";}
 else apply(data);
 }
 if(waitingHost)Thread.sleep(800);
 }catch(Exception e){
 if(!allDirect()&&now()-success>4500000000L){connected=false;status="Reconnecting to room…";}
 try{Thread.sleep(450);}catch(InterruptedException ignored){return;}
 }
 }
 }
 void network(){
 boolean host=mode==2;
 try{
 if(key.isEmpty()){
 status=host?"Creating room…":"Joining "+room;
 String answer=post((host?"create|":"join|"+room)+"||"+name);
 if(answer.startsWith("!")){status=answer.substring(1);return;}
 String[] parts=answer.split("[|]");
 if(host){room=parts[0];key=parts[1];connected=true;status="";}
 else{slot=Integer.parseInt(parts[1]);key=parts[0];status="Loading lobby…";}
 }
 while(live&&inLobby){
 try{
 if(restoring&&host){
 String frame=post("restore|"+room+"|"+key);
 if(frame.startsWith("!")){status=frame.substring(1);return;}
 restoreFrame(frame);restoring=false;
 }
 if(lobbyPoll())break;
 for(int wait=0;live&&!starting&&outbox.isEmpty()&&wait<10;wait++)Thread.sleep(85);
 }catch(Exception e){connected=false;status="Reconnecting to room…";Thread.sleep(950);}
 }
 if(live){
 success=now();
 if(fastEnabled&&!restoring){
 if(!host){secrets[slot]=new byte[16];new java.security.SecureRandom().nextBytes(secrets[slot]);pairStart=now();}
 new Thread(this::fastLoop).start();
 }
 for(int n=0;n<3;n++)new Thread(this::exchange).start();exchange();
 }
 }catch(Exception e){status="Could not connect • Check internet";}
 finally{connected=false;live=false;if(!key.isEmpty())try{post("leave|"+room+"|"+key);}catch(Exception ignored){}}
 }
 boolean alone(){for(int i=1;i<8;i++)if(p[i]!=null)return false;return true;}
 // Pause reasons are independent, so returning to an open dialog keeps the match frozen.
 int soloPause;long pausedAt;
 synchronized void pauseSolo(int reason,boolean pause){
 if(mode!=1)return;
 int before=soloPause;
 soloPause=pause?before|reason:before&~reason;
 if(before==0&&soloPause!=0)pausedAt=now();
 if(before!=0&&soloPause==0){
 long elapsed=now()-pausedAt;
 for(P q:p)if(q!=null&&q.dead>0)q.respawnAt+=elapsed;
 for(Drop d:items)if(d!=null&&d.until!=0)d.until+=elapsed;
 tickAt=0;notifyAll();
 }
 }
 void drive(boolean net)throws InterruptedException{
 long deadline=now();
 while(live){
 synchronized(this){
 while(live&&soloPause!=0){wait(250);deadline=now();}
 if(!live)return;
 if(!net||(!inLobby&&connected&&!alone())){
 P q=p[0];q.m=move;q.j=lift;q.a=aim;q.fire=firing;q.requested=gun;q.token=throwId;q.ctrl=controls;q.targetKey=target;
 tick();
 }
 }
 deadline+=STEP;
 long left=deadline-now();
 if(left< -STEP){deadline=now();continue;}
 if(left>0)Thread.sleep(left/1000000L,(int)(left%1000000L));
 }
 }
 public void run(){
 if(mode==1){
 try{drive(false);}catch(InterruptedException e){interrupt();}finally{live=false;}
 return;
 }
 if(!online){lanRun();return;}
 if(mode==3){network();return;}
 new Thread(this::network).start();
 try{drive(true);}catch(InterruptedException e){live=false;}
 }
 interface Route {Socket open(String ip)throws Exception;}
 Route route;
 
 static final int PORT=39876;
 void serve(Socket s){
 SocketAddress addr=s.getRemoteSocketAddress();
 try(Socket sock=s){
 sock.setTcpNoDelay(true);sock.setSoTimeout(3000);
 DataInputStream in=new DataInputStream(sock.getInputStream());
 OutputStream out=sock.getOutputStream();out.write(ByteBuffer.allocate(4).putInt(HELLO).array());byte[] input=new byte[34],reply=new byte[4098];
 while(live){
 in.readFully(input);int len;
 synchronized(this){
 if(!live)return;
 ((Buffer)buf).clear();buf.put(input);((Buffer)buf).flip();receive(addr);
 int id=1;while(id<8&&(p[id]==null||!addr.equals(p[id].addr)))id++;
 if(id==8){len=0;}else{
 snapshot(id);len=buf.position();System.arraycopy(buf.array(),0,reply,2,len);}
 }
 reply[0]=(byte)(len>>8);reply[1]=(byte)len;out.write(reply,0,len+2);if(len==0)return;
 }
 }catch(IOException ignored){}finally{synchronized(this){for(int i=1;i<8;i++)if(p[i]!=null&&addr.equals(p[i].addr))p[i]=null;}}
 }
 static final int HELLO=0x4c533333;
 static byte[] query={76,83,55,63},answer={76,83,55,33};
 void announce(){
 try(DatagramSocket d=new DatagramSocket(PORT)){
 d.setSoTimeout(350);
 while(live){
 DatagramPacket pkt=new DatagramPacket(new byte[4],4);
 try{d.receive(pkt);if(Arrays.equals(pkt.getData(),query))d.send(new DatagramPacket(answer,4,pkt.getSocketAddress()));}catch(IOException ignored){}
 }
 }catch(IOException ignored){}
 }
 interface Binder{void bind(DatagramSocket s)throws Exception;}
 Binder wifi;volatile String found="";
 String findRoom(){
 try(DatagramSocket d=new DatagramSocket(null)){
 if(wifi!=null)try{wifi.bind(d);}catch(Exception ignored){}
 if(!d.isBound())d.bind(new InetSocketAddress(0));
 d.setBroadcast(true);d.setSoTimeout(420);
 Set<InetAddress> targets=new HashSet<>();
 targets.add(InetAddress.getByName("255.255.255.255"));
 if(!gateway.isEmpty())targets.add(InetAddress.getByName(gateway));
 try{for(NetworkInterface n:Collections.list(NetworkInterface.getNetworkInterfaces())){
 if(n.getName().matches("^(rmnet|ccmni|pdp|tun|v4-rmnet|wwan|r_rmnet).*"))continue;
 for(InterfaceAddress a:n.getInterfaceAddresses())if(a.getBroadcast()!=null&&a.getAddress().isSiteLocalAddress())targets.add(a.getBroadcast());
 }}catch(Exception ignored){}
 for(InetAddress a:targets)try{d.send(new DatagramPacket(query,4,a,PORT));}catch(IOException ignored){}
 for(int i=0;i<8;i++){
 DatagramPacket pkt=new DatagramPacket(new byte[4],4);d.receive(pkt);
 if(pkt.getPort()==PORT&&Arrays.equals(pkt.getData(),answer)&&pkt.getAddress().isSiteLocalAddress())return pkt.getAddress().getHostAddress();
 }
 }catch(Exception ignored){}
 String ns=found;return ns.isEmpty()?gateway:ns;
 }
 void joinRoom(){
 boolean auto=ip.isEmpty();
 while(live){
 if(auto){status="Finding a room on Wi-Fi...";ip=findRoom();if(!live)return;if(ip.isEmpty()){try{Thread.sleep(450);}catch(Exception ignored){}continue;}}
 try(Socket s=route==null?new Socket():route.open(ip)){
 InetAddress host=InetAddress.getByName(ip);
 if(!host.isSiteLocalAddress()&&!host.isLoopbackAddress())throw new IOException();
 s.connect(new InetSocketAddress(host,PORT),2000);s.setTcpNoDelay(true);s.setSoTimeout(2500);
 DataInputStream in=new DataInputStream(s.getInputStream());OutputStream out=s.getOutputStream();if(in.readInt()!=HELLO)throw new IOException();
 // Limit outstanding inputs while allowing input sampling during a delayed reply.
 java.util.concurrent.Semaphore capacity=new java.util.concurrent.Semaphore(4);
 Thread sender=new Thread(()->{
 ByteBuffer input=ByteBuffer.allocate(34);
 try{
 while(live&&!s.isClosed()){
 capacity.acquire();
 long due;
 synchronized(this){writeInput(input);due=connected&&stream?stepTime+STEP:now()+STEP;}
 out.write(input.array());
 long wait=min(STEP,max(2000000L,due-now()));
 Thread.sleep(wait/1000000L,(int)(wait%1000000L));
 }
 }catch(Exception ignored){}finally{try{s.close();}catch(IOException ignored){}}
 });
 sender.start();
 try{while(live){
 int len=in.readUnsignedShort();
 if(len==0){status="Room full • Retrying";break;}
 if(len<16||len>4096)throw new IOException();
 in.readFully(buf.array(),0,len);
 synchronized(this){((Buffer)buf).clear();((Buffer)buf).limit(len);long before=last;receive(null);if(last==before)throw new IOException();connected=true;}
 capacity.release();
 }}finally{sender.interrupt();}
 }catch(Exception e){if(ip.equals(found))found="";status="Searching for LAN host…";}
 connected=false;if(live)try{Thread.sleep(800);}catch(InterruptedException e){return;}
 }}
 void lanRun(){
 if(mode==3){joinRoom();return;}
 ServerSocket server=null;
 java.util.concurrent.ThreadPoolExecutor pool=new java.util.concurrent.ThreadPoolExecutor(0,10,3,java.util.concurrent.TimeUnit.SECONDS,new java.util.concurrent.SynchronousQueue<Runnable>());
 try{
 if(mode==2){
 server=new ServerSocket();server.setReuseAddress(true);server.bind(new InetSocketAddress(PORT));final ServerSocket listener=server;
 new Thread(()->{
 while(live)try{
 final Socket peer=listener.accept();
 try{pool.execute(()->serve(peer));}catch(java.util.concurrent.RejectedExecutionException e){peer.close();}
 }catch(IOException closed){break;}
 }).start();
 new Thread(this::announce).start();status="HOST";
 }
 drive(false);
 }catch(Exception e){status="Room failed • Exit and retry";}finally{live=false;pool.shutdown();if(server!=null)try{server.close();}catch(IOException ignored){}}
 }
}
