package in.lanshooter.arena;
class LobbyTest{
 static Match h=new Match(2,""),g=new Match(3,"");
 static void check(boolean ok,String test){if(!ok)throw new AssertionError(test+" "+h.status+" / "+g.status);System.out.println("PASS "+test);}
 interface Wait {boolean ready();}
 static void until(Wait t,String test)throws Exception{
 for(int i=0;i<240&&!t.ready();i++)Thread.sleep(100);check(t.ready(),test);
 }
 public static void main(String[] args)throws Exception{
 try{
 h.setup(2,0,10,1,"North");h.start();until(()->h.roster.length==1,"host lobby");check(h.room.matches("[0-9]{4}"),"four-digit room code");
 h.starting=true;until(()->!h.starting,"cannot start alone");
 g.room=h.room;g.setup(0,0,10,1,"South");g.start();
 until(()->g.roster.length==2&&h.roster.length==2,"roster");
 check(h.roster[1].equals("1:South")&&g.roster[0].equals("0:North"),"names");
 check(Match.post("start|"+g.room+"|"+g.key).equals("!Host only"),"guest blocked");
 h.say("Ready?");g.say("ಹೌದು | yes!");
 until(()->h.chat.length==2&&g.chat.length==2,"chat exchange");
 check(java.util.Arrays.toString(h.chat).contains("ಹೌದು | yes!")&&h.clock==0&&h.inLobby&&g.inLobby,"Unicode and waiting");
 h.starting=true;until(()->!g.inLobby&&g.connected&&!h.alone(),"host starts");
 synchronized(g){g.taps++;g.animateGuest();}until(()->g.p[g.me].ammo<30&&g.map==2,"shot replicated");
 check(Match.post("join|"+g.room+"||Late").equals("!Match already started"),"late join blocked");
 h.live=false;until(()->!g.live,"guest notified of closure");
 }finally{h.live=g.live=false;}
 }
}
