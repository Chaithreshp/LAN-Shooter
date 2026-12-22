package in.lanshooter.arena;
class PaceTest {
 static void run(boolean online,int hz)throws Exception{
 Match h=new Match(2,""); h.p[1]=new Match.P(1);
 h.p[1].x=875;h.p[1].y=706;
 MotionTest.Guest g=new MotionTest.Guest();g.online=online;
 g.apply(h.packet());g.move=1;
 long base=g.time;float prev=g.p[1].x;
 int changed=0;
 for(int i=1;i<=hz*4/5;i++){
 g.time=base+i*1000000000L/hz;
 int tick=i*50/hz;
 if(i%(hz/10)==0||i%(hz/6)==0){
 h.clock=Math.max(0,tick-(online?7:2));
 h.p[1].x=875+6*h.clock;g.apply(h.packet());
 }
 g.animateGuest();
 float dx=g.p[1].x-prev;
 if(dx>0)changed++;
 assert dx>0&&dx<=310f/hz:dx;
 prev=g.p[1].x;
 }
 System.out.println((online?"Online":"LAN")+" "+hz+" Hz, forward movement "+changed+"/"+(hz*4/5)+" frames");
 g.move=0;h.p[1].x=prev-36;
 for(int i=1;i<=hz*2;i++){
 g.time+=1000000000L/hz;
 if(i%(hz/10)==0){h.clock+=5;g.apply(h.packet());}
 g.animateGuest();
 }
 assert Math.abs(g.p[1].x-h.p[1].x)<1;
 h.p[1].deaths++;h.p[1].x=220;g.apply(h.packet());g.animateGuest();assert g.p[1].x==220;
 }
 public static void main(String[] args)throws Exception{
 for(boolean online:new boolean[]{false,true})for(int hz:new int[]{60,120})run(online,hz);
 }
}
