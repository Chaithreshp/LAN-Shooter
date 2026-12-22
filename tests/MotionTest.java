package in.lanshooter.arena;
class MotionTest {
 static class Guest extends Match{
  long time=System.nanoTime();
  Guest(){super(3,"");slot=1;inLobby=false;}
  long now(){return time;}
 }
 public static void main(String[] a)throws Exception{
 Match host=new Match(2,"");host.setup(1,0,10,1,"Blue");host.p[1]=new Match.P(1);host.p[1].name="Green";host.p[1].k=4;
 Guest guest=new Guest();guest.apply(host.packet());assert guest.connected;
 float x=guest.p[1].x;guest.move=1;guest.aim=1.2f;
 for(int i=0;i<5;i++){guest.time+=20000000L;guest.animateGuest();}
 assert guest.p[1].x>x+24&&guest.p[1].a==guest.aim;
 assert host.p[1].x==x;
 System.out.println("PASS guest local movement and aim during 100ms without snapshots");
 float before=guest.p[0].x;host.p[0].x+=60;guest.apply(host.packet());
 guest.time+=16000000L;guest.animateGuest();assert guest.p[0].x>before&&guest.p[0].x<host.p[0].x;
 System.out.println("PASS remote smoothing");
 Match restored=new Match(2,"");restored.setup(0,1,5,1,"Blue");restored.restoreFrame(host.packet());
 assert restored.mode==2&&restored.p[1].k==4&&restored.map==1&&restored.p[0].x==host.p[0].x;
 restored.tick();
 System.out.println("PASS host restore and tick");
 }
}
