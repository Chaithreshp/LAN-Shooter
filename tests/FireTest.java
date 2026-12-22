package in.lanshooter.arena;
class FireTest {
 static void test(boolean online,int w)throws Exception{
 ReplayTest.Host h=new ReplayTest.Host(online,0);
 MotionTest.Guest g=new MotionTest.Guest();g.online=online;g.time=h.time;
 ReplayTest.input(h,g);
 Match.P q=h.p[1];q.gun=w;q.ammo=Match.capacity[w];
 q.x=1000;q.y=85;q.shield=0;g.apply(h.packet());g.animateGuest();
 int ammo=q.ammo;
 g.taps++;g.animateGuest();
 assert g.localSounds==1&&g.flash==3&&g.visibleAmmo(g.p[1])==ammo-1;
 assert g.tracers.size()==(w==1?7:w==10?5:1):w;
 assert h.bs.isEmpty()&&q.ammo==ammo;
 float x=g.tracers.get(0).x;
 g.time+=8000000L;g.animateGuest();assert g.tracers.get(0).x>x;
 ReplayTest.input(h,g);ReplayTest.input(h,g);h.tick();
 assert q.ammo==ammo-1&&q.confirmed==1;
 g.apply(h.packet());g.animateGuest();assert g.localSounds==1;
 for(int i=0;i<=Match.delay[w];i++){ReplayTest.input(h,g);h.tick();}
 assert q.ammo==ammo-1:"duplicate "+w;
 g.apply(h.packet());g.time+=30000000L;g.animateGuest();
 q.reload=10;g.apply(h.packet());g.taps++;g.time+=1000000000L;g.animateGuest();assert g.localSounds==1;
 q.reload=0;q.dead=80;g.apply(h.packet());g.taps++;g.animateGuest();assert g.localSounds==1;
 }
 static void burst(boolean net)throws Exception{
 ReplayTest.Host h=new ReplayTest.Host(net,0);
 MotionTest.Guest g=new MotionTest.Guest();g.online=net;g.time=h.time;
 ReplayTest.input(h,g);Match.P q=h.p[1];q.confirmed=q.requestedShot=254;
 g.apply(h.packet());g.firing=true;
 for(int i=0;i<43;i++){g.aim=i*.03f;g.animateGuest();g.time+=10000000L;}
 g.firing=false;assert g.localSounds==4&&g.fired==2;
 ReplayTest.input(h,g);ReplayTest.input(h,g);
 for(int j=0;j<3;j++)assert Math.abs(q.angles[(2-j)&15]-(42-14*j)*.03f)<.004;
 for(int i=0;i<50;i++)h.tick();
 assert q.ammo==26&&q.confirmed==2;
 g.apply(h.packet());g.animateGuest();assert g.visibleAmmo(g.p[1])==26;
 }
 public static void main(String[]args)throws Exception{
 for(boolean net:new boolean[]{false,true}){
 for(int w=0;w<12;w++)test(net,w);
 burst(net);System.out.println((net?"Online":"LAN")+" PASS 12 weapons, instant tap, delayed burst, duplicate, wrap, reload and death");
 }
 }
}
