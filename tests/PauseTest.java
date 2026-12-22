package in.lanshooter.arena;
class PauseTest{
 public static void main(String[] a)throws Exception{
 String[] room=Match.post("create|||A").split("[|]");
 String code=room[0], h=code+"|"+room[1],g=code+"|"+Match.post("join|"+code+"||B").split("[|]")[0];
 try{
 if(!Match.post("start|"+h).equals("GO"))throw new Error("start");
 String input=java.util.Base64.getEncoder().encodeToString(new byte[34]);
 Match m=new Match(2,"");m.setup(2,0,5,1,"A");String first=m.packet();
 String answer=Match.post("frame|"+h+"|"+first+"|000000000000000002");
 if(answer.startsWith("!"))throw new Error(answer);
 Match.post("frame|"+h+"|AAAA|000000000000000001");
 if(!first.equals(Match.post("restore|"+h)))throw new Error("late update overwrote snapshot");
 System.out.println("PASS ordered updates");
 Thread.sleep(36000);
 String paused=Match.post("input|"+g+"|"+input+"|000000000000000004");
 if(!paused.equals("PAUSE"))throw new Error("pause "+paused.substring(0,Math.min(10,paused.length())));
 System.out.println("PASS guest waits beyond 30s");
 Match.post("frame|"+h+"|"+first+"|000000000000000005");
 if(!first.equals(Match.post("input|"+g+"|"+input+"|000000000000000006")))throw new Error("resume");
 System.out.println("PASS same room resumed");
 }finally{Match.post("leave|"+h);}
 }
}
