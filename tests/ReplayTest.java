package in.lanshooter.arena;
import java.net.*;
import java.nio.*;
import java.util.*;
class ReplayTest {
 static class Host extends Match{
 long time=1000000000L;
 Host(boolean net,int level){super(2,"");online=net;setup(level,0,10,1,"Host");}
 long now(){return time;}
 }
 static InetSocketAddress peer=new InetSocketAddress(1);
 static void input(Host h,MotionTest.Guest g)throws Exception{
 if(h.online){h.apply("1:"+g.packet());return;}
 g.writeInput(h.buf);((Buffer)h.buf).flip();h.receive(peer);
 }
 static void run(boolean net,int hz,int level)throws Exception{
 Host h=new Host(net,level);MotionTest.Guest g=new MotionTest.Guest();
 g.time=h.time;g.online=net;g.name="Guest";
 input(h,g);for(int k=0;k<30;k++)h.tick();assert h.p[1].y==80;g.apply(h.packet());input(h,g);g.apply(h.packet());
 assert h.p[1].name.equals("Guest")&&g.p[1].numbered;
 Match.P ref=new Match.P(1);
 long start=h.time;
 int ticks=0,next=2,packets=0;
 ArrayDeque<String> frames=new ArrayDeque<>();
 int[] spacing={3,7,2,11,5,9,4,26};
 float maxError=0;
 for(int frame=1;frame<=hz*12;frame++){
 h.time=g.time=start+frame*1000000000L/hz;
 g.move=(frame*3/hz)%2==0?1:-1;
 g.lift=frame%hz<hz*.52?1:frame%hz>hz*.88?-1:0;
 g.animateGuest();
 while(ticks<frame*50/hz){
 ticks++;ref.m=g.move;ref.j=g.lift;h.motion(ref,1);
 }
 if(ticks>=next){
 input(h,g);input(h,g);
 assert h.p[1].ack==ticks:ticks+" "+g.sequence+" "+h.p[1].ack;
 assert Math.abs(ref.x-h.p[1].x)<.01&&Math.abs(ref.y-h.p[1].y)<.01:"host drift "+ticks;
 frames.add(h.packet());
 if(frames.size()>2){String data=frames.remove();g.apply(data);g.apply(data);}
 next=ticks+spacing[packets++%spacing.length];
 }
 maxError=Math.max(maxError,(float)Math.hypot(ref.x-g.sim.x,ref.y-g.sim.y));
 assert Math.abs(g.offsetX)+Math.abs(g.offsetY)<.01:frame+" "+g.offsetX+" "+g.offsetY;
 }
 assert maxError<.01:maxError;
 System.out.println((net?"Online":"LAN")+" "+hz+"Hz map "+level+" 600 ticks max position error "+maxError);
 }
 public static void main(String[] args)throws Exception{
 for(int map=0;map<4;map++)for(boolean net:new boolean[]{false,true})for(int hz:new int[]{60,120})run(net,hz,map);
 }
}
