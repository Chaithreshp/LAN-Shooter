package in.lanshooter.arena;
import android.net.nsd.*;
import android.net.nsd.NsdManager.*;
import android.content.Context;
import java.net.*;
class WifiRooms implements RegistrationListener, DiscoveryListener, ResolveListener {
 final String type="_lanshot33._tcp.";
 Match match; NsdManager nsd;android.net.wifi.WifiManager.MulticastLock lock;
 WifiRooms(Context ctx,Match m){
 match=m;
 try{
 android.net.wifi.WifiManager wm=(android.net.wifi.WifiManager)ctx.getSystemService(Context.WIFI_SERVICE);
 try{lock=wm.createMulticastLock("Shooter");lock.acquire();}catch(Exception ignored){}
 if(m.mode==3){
 int v=wm.getDhcpInfo().gateway;
 if(v!=0)m.gateway=(v&255)+"."+((v>>>8)&255)+"."+((v>>>16)&255)+"."+(v>>>24);
 }
 }catch(Exception ignored){}
 try{
 nsd=(NsdManager)ctx.getSystemService(Context.NSD_SERVICE);
 if(m.mode==2){
 NsdServiceInfo info=new NsdServiceInfo();info.setServiceType(type);info.setServiceName("LAN Shooter");info.setPort(Match.PORT);
 nsd.registerService(info,1,this);
 }else nsd.discoverServices(type,1,this);
 }catch(Exception ignored){}
 }
 void close(){
 try{if(lock!=null&&lock.isHeld())lock.release();}catch(Exception ignored){}
 try{if(match.mode==2)nsd.unregisterService(this);else nsd.stopServiceDiscovery(this);}catch(Exception ignored){}
 }
 public void onServiceFound(NsdServiceInfo i){try{if(!match.connected)nsd.resolveService(i,this);}catch(Exception ignored){}}
 public void onServiceResolved(NsdServiceInfo i){if(i.getPort()==Match.PORT&&i.getHost() instanceof Inet4Address&&i.getHost().isSiteLocalAddress())match.found=i.getHost().getHostAddress();}
 public void onServiceLost(NsdServiceInfo i){match.found="";}
 public void onRegistrationFailed(NsdServiceInfo i,int e){}
 public void onUnregistrationFailed(NsdServiceInfo i,int e){}
 public void onServiceRegistered(NsdServiceInfo i){}
 public void onServiceUnregistered(NsdServiceInfo i){}
 public void onResolveFailed(NsdServiceInfo i,int e){}
 public void onStartDiscoveryFailed(String t,int e){}
 public void onStopDiscoveryFailed(String t,int e){}
 public void onDiscoveryStarted(String t){}
 public void onDiscoveryStopped(String t){}
}
