package in.lanshooter.arena;
class Combat{
 public static void main(String[] a)throws Exception{
 for(int w=0;w<12;w++){
 Match m=new Match(2,"");m.loot=false;Match.P shooter=m.p[0],victim=m.p[1]=new Match.P(1);
 shooter.x=85;victim.x=205;shooter.y=victim.y=936;shooter.shield=victim.shield=0;
 shooter.requested=w;shooter.fire=true;
 for(int i=0;i<110&&victim.dead==0;i++)m.tick();
 assert victim.dead>0:Match.guns[w];
 Match client=new Match(3,"");m.snapshot(1);((java.nio.Buffer)m.buf).flip();client.buf=m.buf;client.receive(null);assert client.p[0].gun==w;
 System.out.println(Match.guns[w]+" damage & state passed");}
 Match m=new Match(2,"");m.loot=false;Match.P h=m.p[0],t=m.p[1]=new Match.P(1);h.x=100;t.x=670;h.y=t.y=936;h.fire=true;h.requested=2;h.m=1;
 for(int i=0;i<180;i++)m.tick();
 assert h.x<=232&&t.hp==100;System.out.println("cover OK");
 for(int i=0;i<4;i++){Match r=new Match(1,"");r.setup(i,0,20,7,"Pilot");for(int k=0;k<4000;k++){r.tick();for(Match.P q:r.p)assert !r.rock(q.x,q.y)&&q.x>0&&q.x<2080&&q.y<=936;}}
 System.out.println("bounds OK");
 }}
