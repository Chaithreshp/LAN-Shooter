package in.lanshooter.arena;
class SmoothTest{
 static void run(int hz,boolean remote)throws Exception{
 ReplayTest.Host h=new ReplayTest.Host(remote,0);
 MotionTest.Guest g=new MotionTest.Guest();g.online=remote;g.time=h.time;
 ReplayTest.input(h,g);Match.P local=h.p[0],peer=h.p[1];
 local.x=peer.x=700;local.y=peer.y=65;local.v=peer.v=-6;
 local.m=local.j=h.move=h.lift=g.move=g.lift=1;
 h.tick();g.apply(h.packet());g.animateGuest();h.hostView();
 int[] spacing=remote?new int[]{120,240,180,260,140,220,260,180}:new int[]{20,20,40,20,20,20,20,40};
 int packet=0,next=20,ticks=0;
 long start=g.time;
 double[] prev={local.x,peer.x,local.x},error=new double[3];int[] repeats=new int[3];int frames=0;
 for(int i=1;i<=hz*2;i++){
 long elapsed=i*1000000000L/hz;
 h.time=g.time=start+elapsed;
 while(ticks<elapsed/20000000L){ticks++;h.tick();}
 g.animateGuest();
 if(elapsed>=next*1000000L){
 ReplayTest.input(h,g);g.apply(h.packet());next+=spacing[packet++%spacing.length];
 }
 h.hostView();
 double[] x={h.view(0)==null?local.x:h.view(0).x,h.view(1).x,g.p[0].x};
 if(i>hz/3){
 frames++;
 for(int j=0;j<3;j++){
 double dx=x[j]-prev[j];if(dx<.01)repeats[j]++;
 error[j]+=Math.abs(dx-300.0/hz);
 }
 }
 prev=x;
 }
 System.out.printf("%dHz %s, %d frames, repeats %d/%d/%d, mean step error %.3f/%.3f/%.3f%n",hz,remote?"relay":"WiFi",frames,repeats[0],repeats[1],repeats[2],error[0]/frames,error[1]/frames,error[2]/frames);
 if(Boolean.getBoolean("strict"))for(int j=0;j<3;j++)assert repeats[j]==0&&error[j]/frames<.35;
 }
 public static void main(String[] args)throws Exception{for(int n:new int[]{60,90,120})for(boolean b:new boolean[]{false,true})run(n,b);}
}
