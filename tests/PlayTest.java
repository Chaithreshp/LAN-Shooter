package in.lanshooter.arena;
class PlayTest{
 static void play(boolean net)throws Exception{
 Match h=new Match(2,""),g=new Match(3,"127.0.0.1");
 h.online=g.online=h.inLobby=g.inLobby=net;
 h.localTest=g.localTest=true;h.fastEnabled=g.fastEnabled=!Boolean.getBoolean("relay");
 try{
 h.setup(0,0,10,1,"Host");g.setup(0,0,10,1,"Guest");
 h.start();
 if(net){for(int i=0;i<240&&h.roster.length<1;i++)Thread.sleep(100);g.room=h.room;}
 g.start();
 if(net){for(int i=0;i<240&&h.roster.length<2;i++)Thread.sleep(100);h.starting=true;}
 for(int i=0;i<300&&(!g.connected||g.inLobby||!g.stream);i++)Thread.sleep(100);
 if(!g.connected||!g.stream)throw new Error("connect "+g.status);
 long start=System.nanoTime();
 int acks=0,prev=0;double peak=0;
 while(System.nanoTime()-start<7000000000L){
 long ms=(System.nanoTime()-start)/1000000;
 synchronized(g){
 g.move=ms>5200?0:ms%900<450?1:-1;
 g.lift=ms%1200<540&&ms<5200?1:0;
 if(ms>=750&&g.taps==0){g.taps++;g.firing=true;}if(ms>1500)g.firing=false;
 g.animateGuest();
 int ack=g.p[g.me].ack;if(ack!=prev){acks++;prev=ack;}
 double error=Math.hypot(g.offsetX,g.offsetY);if(error>peak+1)System.out.println("correction at "+ms+" ms step "+g.sequence+" ack "+ack+" offset "+error);peak=Math.max(peak,error);
 }
 Thread.sleep(8);
 }
 System.out.println((net?"online":"LAN")+" sent steps "+g.sequence+" confirmed "+prev+" distinct acknowledgements "+acks+" peak correction "+peak);
 if(g.localSounds<4||g.p[g.me].ammo!=30-g.localSounds)throw new AssertionError("shots "+g.localSounds+" ammo "+g.p[g.me].ammo);
 System.out.println("Confirmed "+g.localSounds+" shots");
 if(net){System.out.println("Direct "+g.direct(g.me)+" updates "+g.updateRate);if(g.direct(g.me)!=g.fastEnabled)throw new AssertionError("route");}
 if(prev<100||!g.connected||!g.p[g.me].numbered)throw new AssertionError("movement");
 }finally{h.live=g.live=false;}
 }
 public static void main(String[] args)throws Exception{play(false);play(true);}
}
