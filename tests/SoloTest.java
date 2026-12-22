package in.lanshooter.arena;
class SoloTest {
 static class Offline extends Match {
  Offline(){super(1,"");}
  void network(){throw new AssertionError("online");}
  void lanRun(){throw new AssertionError("LAN");}
 }
 public static void main(String[] args)throws Exception{
 for(int level=0;level<4;level++)for(int game=0;game<4;game++)for(int count=1;count<=7;count++){
 Offline m=new Offline();m.setup(level,game,5,count,"Player");
 assert !m.online&&!m.inLobby&&m.connected&&m.room.isEmpty()&&m.botCount==count;
 for(int i=1;i<=7;i++)assert (m.p[i]!=null)==(i<=count);
 float x=m.p[1].x;boolean shot=false;
 for(int j=0;j<90;j++){m.tick();m.hostView();if(m.p[1].shot>0)shot=true;}
 assert m.p[1].x!=x&&shot&&m.view(0)!=null&&m.view(1)!=null:level+" "+game+" "+count;
 }
 System.out.println("PASS 112 combinations, movement and shooting");
 Offline m=new Offline();m.setup(0,0,5,2,"Player");m.start();
 try{
 Thread.sleep(250);m.pauseSolo(2,true);int old=m.clock;assert old>0;
 m.pauseSolo(1,true);m.pauseSolo(1,false);Thread.sleep(100);assert m.clock==old;
 m.pauseSolo(2,false);Thread.sleep(160);m.pauseSolo(1,true);assert m.clock>old;
 old=m.clock;Thread.sleep(90);assert old==m.clock;
 m.pauseSolo(1,false);
 }finally{m.live=false;m.join(1000);}
 assert !m.isAlive();
 Offline round=new Offline();round.setup(1,0,5,1,"Test");round.p[0].k=4;round.p[1].shield=0;round.hit(0,1,100);assert round.winner==0;
 for(int i=0;i<301;i++)round.tick();assert round.winner==-1&&round.p[1].hp==100;
 System.out.println("PASS offline loop, nested pause and resume, win and restart");
 }
}
