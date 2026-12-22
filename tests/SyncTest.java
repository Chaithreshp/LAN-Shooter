package in.lanshooter.arena;
class SyncTest{
 public static void main(String[] args)throws Exception{
 ReplayTest.Host h=new ReplayTest.Host(true,0);MotionTest.Guest g=new MotionTest.Guest();g.time=h.time;
 ReplayTest.input(h,g);
 Match.P t=h.p[0],s=h.p[1];
 t.x=1080;t.y=100;t.shield=0;s.x=1000;s.y=100;s.shield=0;
 h.tick();g.apply(h.packet());g.animateGuest();
 assert g.p[1].rewindOK;
 g.taps++;g.animateGuest();
 for(int n=0;n<6;n++){g.time+=20000000L;g.animateGuest();}
 assert g.pendingDamage[0]==20&&t.hp==100;
 for(int n=0;n<9;n++){h.time+=20000000L;h.tick();}
 ReplayTest.input(h,g);t.x=1250;
 for(int n=0;n<6;n++){h.time+=20000000L;h.tick();}
 assert t.hp==80:t.hp;
 g.apply(h.packet());assert g.pendingDamage[0]==0;
 System.out.println("PASS delayed damage and reconciliation");
 h.hostView();g.move=1;g.time+=20000000;g.animateGuest();ReplayTest.input(h,g);
 h.time+=20000000;h.hostView();float a=h.view(1).x;
 h.time+=16000000;h.hostView();assert h.view(1).x>a;
 System.out.println("PASS host renders movement between packets");
 h.secrets[1]=g.secrets[1]=new byte[16];
 byte[] probe=g.envelope(1,1,41,new byte[0],0);
 assert h.localMessage(probe,probe.length,true)!=null;
 assert h.localMessage(probe,probe.length,true)==null;
 byte[] bad=g.envelope(1,1,42,new byte[0],0);bad[18]++;
 assert h.localMessage(bad,bad.length,true)==null;
 System.out.println("PASS direct pairing, duplicate and invalid packet rejection");
 }
}
