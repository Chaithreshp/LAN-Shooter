package in.lanshooter.arena;
import java.net.*;
import java.util.Arrays;
class LocalTest {
 public static void main(String[]args)throws Exception{
 Match h=new Match(2,""),g=new Match(3,"127.0.0.1");h.online=g.online=h.inLobby=g.inLobby=false;
 try{
 h.setup(3,0,10,1,"Home");g.setup(0,0,5,1,"Guest");h.start();Thread.sleep(350);
 try(DatagramSocket d=new DatagramSocket()){
 d.setSoTimeout(1500);d.send(new DatagramPacket(Match.query,4,InetAddress.getByName("127.0.0.1"),Match.PORT));
 DatagramPacket p=new DatagramPacket(new byte[4],4);d.receive(p);assert Arrays.equals(p.getData(),Match.answer)&&p.getPort()==Match.PORT;
 System.out.println("LAN discovery reply passed");}
 g.start();Thread.sleep(550);
 assert g.connected&&g.map==3&&g.me==1&&h.p[1].name.equals("Guest"):g.status;
 synchronized(g){g.firing=true;g.taps++;g.animateGuest();g.firing=false;}Thread.sleep(200);assert g.p[1].ammo<30;
 System.out.println("LAN join, names, settings and firing passed");
 }finally{h.live=g.live=false;}
 }
}
