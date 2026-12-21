package org.cosinus.launchertv.remote;

import android.app.Service;
import android.content.*;
import android.os.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

public final class RemoteService extends Service {
    static final int DEFAULT_PORT=org.cosinus.launchertv.BuildConfig.DEBUG?8081:8080;
    static volatile RemoteService current;
    static volatile String state="Off",address="";
    private volatile ServerSocket listener;
    private volatile boolean stopped,rebind;
    private final Object change=new Object();
    private final Map<Socket,Long> deadlines=new ConcurrentHashMap<>();
    private final Map<Socket,String> clients=new ConcurrentHashMap<>();
    private final Semaphore channels=new Semaphore(4);
    private final ThreadPoolExecutor peers=pool(8,8);
    private final ThreadPoolExecutor commands=pool(1,2),sound=pool(1,2);
    private final Set<String> ids=new LinkedHashSet<>();
    private Controllers controls;
    private volatile long issued,failed;
    private volatile int failedBinds;
    private static ThreadPoolExecutor pool(int size,int backlog){
        ThreadPoolExecutor p=new ThreadPoolExecutor(size,size,15,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(backlog));
        p.allowCoreThreadTimeOut(true);return p;
    }
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("remote",0);}
    public static void startEnabled(Context c){
        if(prefs(c).getBoolean("enabled",false) && Build.VERSION.SDK_INT==19)
            c.startService(new Intent(c,RemoteService.class));
    }
    public IBinder onBind(Intent i){return null;}
    public int onStartCommand(Intent i,int flags,int id){
        if(!prefs(this).getBoolean("enabled",false) || Build.VERSION.SDK_INT!=19){
            stopSelf();return START_NOT_STICKY;
        }
        if(current!=this){
            current=this;
            controls=new Controllers(this);
            getSharedPreferences("remote_devices",0).edit().clear().apply();
            registerReceiver(network,new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
            new Thread(this::run,"LumaLAN").start();
        }
        return START_STICKY;
    }
    private final BroadcastReceiver network=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){if(!isInitialStickyBroadcast()) restart();}
    };
    private static void close(Socket c){if(c!=null)try{c.close();}catch(IOException ignored){}}
    private static void close(ServerSocket c){if(c!=null)try{c.close();}catch(IOException ignored){}}
    void restart(){
        rebind=true;
        close(listener);
        for(Socket s:deadlines.keySet())close(s);
        synchronized(change){change.notifyAll();}
    }
    public void onDestroy(){
        stopped=true;
        if(current==this){
            current=null;state="Off";address="";
            unregisterReceiver(network);
            
        }
        restart();commands.shutdownNow();sound.shutdownNow();peers.shutdownNow();
        super.onDestroy();
    }

    private InterfaceAddress lan() throws IOException {
        Enumeration<NetworkInterface> interfaces=NetworkInterface.getNetworkInterfaces();
        while(interfaces!=null && interfaces.hasMoreElements()){
            NetworkInterface n=interfaces.nextElement();
            if(!n.getName().matches("(wlan|eth)[0-9]+") || !n.isUp())continue;
            for(InterfaceAddress a:n.getInterfaceAddresses()){
                InetAddress ip=a.getAddress();
                if(ip instanceof Inet4Address && ip.isSiteLocalAddress() && a.getNetworkPrefixLength()>=8
                        && a.getNetworkPrefixLength()<=30)return a;
            }
        }
        return null;
    }
    private static boolean local(InterfaceAddress lan,InetAddress remote){
        if(!remote.isSiteLocalAddress() || !(remote instanceof Inet4Address))return false;
        byte[] x=lan.getAddress().getAddress(),y=remote.getAddress();
        for(int i=0;i<lan.getNetworkPrefixLength();i++)
            if(((x[i/8]^y[i/8])&(128>>(i%8)))!=0)return false;
        return true;
    }

    private void run(){
        while(!stopped){
            try{
                rebind=false;
                InterfaceAddress lan=lan();
                if(lan==null)throw new IOException();
                int port=prefs(this).getInt("port",DEFAULT_PORT);
                if(port<1024 || port>65535 || port==5555)throw new IOException();
                ServerSocket server=new ServerSocket();
                listener=server;
                server.setReuseAddress(true);
                server.bind(new InetSocketAddress(lan.getAddress(),port),8);
                server.setSoTimeout(5000);
                String host=lan.getAddress().getHostAddress()+":"+port;
                if(stopped)break;
                address="http://"+host;state="Ready";
                long last=0;
                while(!stopped && !server.isClosed()){
                    long now=SystemClock.elapsedRealtime();
                    if(now-last>4000){
                        last=now;
                        for(Map.Entry<Socket,Long> e:deadlines.entrySet())
                            if(e.getValue()<now)close(e.getKey());
                    }
                    Socket s;
                    try{s=server.accept();}catch(SocketTimeoutException timeout){continue;}
                    if(stopped || !local(lan,s.getInetAddress())){close(s);continue;}
                    deadlines.put(s,now+12000);
                    try{peers.execute(()->handle(s,host));}
                    catch(RejectedExecutionException full){deadlines.remove(s);close(s);}
                }
            }catch(IOException error){
                if(!stopped && !rebind){
                    state=error instanceof BindException?"Port busy":"Waiting for LAN";
                    failedBinds++;
                }
            }finally{
                close(listener);
                for(Socket s:deadlines.keySet())close(s);
                if(current==this)address="";
            }
            if(!stopped)synchronized(change){
                try{change.wait(rebind || state.equals("Ready")?300:15000);}catch(InterruptedException done){return;}
            }
        }
    }
    String diagnostics(){return clients.size()+" connected · "+issued+" commands · "+failed+" failed · "+failedBinds+" bind retries";}
    private static void reply(Wire w,int status,JSONObject json)throws IOException {
        w.response(status,"application/json",json.toString().getBytes(Wire.UTF8));
    }
    private static JSONObject error(String message)throws JSONException{
        return new JSONObject().put("error",message);
    }
    private void handle(Socket s,String host){
        try{
            Wire w=new Wire(s);
            if(!w.request(host)){reply(w,403,error("invalid request"));return;}
            String path=w.path;
            if(!w.method.equals("GET")){reply(w,405,error("method"));return;}
            if(path.equals("/ws")){
                if(!channels.tryAcquire()){reply(w,503,error("busy"));return;}
                try{channel(w);}finally{channels.release();}
            }else if(path.equals("/health"))reply(w,200,new JSONObject().put("version",1));
            else if(path.equals("/") || path.matches("/(remote\\.(css|js)|manifest.webmanifest|icon(192|512)\\.png)")){
                String file=path.equals("/")?"index.html":path.substring(1);
                String type=file.endsWith("css")?"text/css":file.endsWith("js")?"application/javascript":
                        file.endsWith("png")?"image/png":file.endsWith("webmanifest")?"application/manifest+json":"text/html; charset=utf-8";
                InputStream stream=getAssets().open("remote/"+file);
                try{
                    byte[] b=new byte[4096];
                    ByteArrayOutputStream data=new ByteArrayOutputStream();
                    int n;
                    while((n=stream.read(b))!=-1)data.write(b,0,n);
                    w.response(200,type,data.toByteArray());
                }finally{stream.close();}
            }else{
                if(!"1".equals(w.headers.get("x-luma-remote"))){reply(w,403,error("missing header"));return;}
                if(path.equals("/device") || path.equals("/status") || path.equals("/capabilities"))
                    reply(w,200,controls.status());
                else if(path.equals("/apps")) reply(w,200,new JSONObject().put("apps",controls.apps()));
                else if(path.matches("/icon/[A-Za-z0-9_.]{1,180}")){
                    byte[] png=controls.icon(path.substring(6));
                    if(png!=null)w.response(200,"image/png",png);else reply(w,404,error("missing"));
                }else reply(w,404,error("missing"));
            }
        }catch(Exception disconnected){ /* Fail closed, no client data in logs. */ }
        finally{clients.remove(s);deadlines.remove(s);close(s);}
    }

    private static JSONObject ack(String id,String status)throws JSONException{
        return new JSONObject().put("version",1).put("id",id).put("status",status);
    }
    private void channel(Wire w)throws Exception{
        w.upgrade();
        clients.put(w.socket,"active");
        w.socket.setSoTimeout(45000);
        deadlines.put(w.socket,SystemClock.elapsedRealtime()+45000);
        w.text(ack("ready","ok").put("device",controls.status()).toString());
        long window=0;
        int count=0;
        while(!stopped){
            String raw=w.read();
            if(raw==null)return;
            long now=SystemClock.elapsedRealtime();
            deadlines.put(w.socket,now+45000);
            if(now-window>=1000){window=now;count=0;}
            if(++count>20)return;
            String id="";
            try{
                JSONObject cmd=new JSONObject(raw);
                if(!(cmd.opt("id") instanceof String) || !cmd.getString("id").matches("[A-Za-z0-9_-]{1,48}"))
                    throw new JSONException("id");
                id=cmd.getString("id");
                if(!Integer.valueOf(1).equals(cmd.opt("version"))){
                    w.text(ack(id,"incompatible").toString());continue;
                }
                if(count>10){w.text(ack(id,"limited").toString());continue;}
                String type=cmd.getString("type");
                JSONObject payload=cmd.getJSONObject("payload");
                if("device.status".equals(type)){
                    w.text(ack(id,"ok").put("device",controls.status()).toString());continue;
                }
                Controllers.Action action=controls.action(type,payload,()->!stopped && !w.socket.isClosed() && clients.containsKey(w.socket));
                if(action==null){w.text(ack(id,"unsupported").toString());continue;}
                enqueue(w,id,action,now,type);
            }catch(JSONException | IllegalArgumentException invalid){w.text(ack(id,"invalid").toString());}
        }
    }
    private void enqueue(Wire w,String id,Controllers.Action action,long now,String type)throws Exception{
        String marker=id;
        long parsed=SystemClock.elapsedRealtime();
        CountDownLatch sent=new CountDownLatch(1);
        Runnable task=()->{
            try{
                sent.await();
                if(stopped || w.socket.isClosed() || !clients.containsKey(w.socket))return;
                long started=SystemClock.elapsedRealtime();
                boolean stale=started-now>("input.pointer".equals(type)?160:450);
                Timing.reset();
                boolean ok=false;
                if(!stale)try{ok=action.run();}catch(Exception ignored){}
                if(!ok)failed++;
                JSONObject reply=ack(id,stale?"expired":ok?"ok":"unavailable");
                Timing.add(reply,parsed-now,started-parsed,SystemClock.elapsedRealtime()-started);
                if(org.cosinus.launchertv.BuildConfig.DEBUG && "input.digits".equals(type))
                    reply.put("numeric",true);
                w.text(reply.toString());
            }catch(Exception disconnected){close(w.socket);}
        };
        String status;
        synchronized(ids){
            if(ids.contains(marker))status="duplicate";
            else try{
                ("audio.volume".equals(type)?sound:commands).execute(task);
                ids.add(marker);
                if(ids.size()>256)ids.remove(ids.iterator().next());
                issued++;
                status="accepted";
            }catch(RejectedExecutionException busy){status="busy";}
        }
        try{w.text(ack(id,status).toString());}finally{sent.countDown();}
    }
}