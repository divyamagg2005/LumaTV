package org.cosinus.launchertv.remote;

import java.io.*;
import java.net.*;
import java.nio.*;

/** KitKat only. Fixed local endpoint. Never accepts a shell line, host or service from clients. */
final class LocalInput {
    enum Key {
        UP(19), DOWN(20), LEFT(21), RIGHT(22), OK(23), HOME(3), BACK(4), MENU(82),
        ENTER(66), BACKSPACE(67);
        final int code;
        Key(int code) { this.code=code; }
    }

    static boolean key(Key key) throws IOException {
        return execute("input keyevent "+key.code);
    }

    // One KitKat invocation, distinct down/up pairs in original order.
    static boolean digits(String digits)throws IOException {
        if(digits==null || digits.length()<1 || digits.length()>16)return false;
        StringBuilder keys=new StringBuilder("input keyevent");
        for(int i=0;i<digits.length();i++){
            int n=digits.charAt(i)-'0';
            if(n<0||n>9)return false;
            keys.append(' ').append(android.view.KeyEvent.KEYCODE_0+n);
        }
        return execute(keys.toString());
    }

    static boolean type(String text) throws IOException {
        String alphabet="abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 .:/_?@&=+#-";
        StringBuilder encoded=new StringBuilder();
        if(text.length()<1 || text.length()>60)return false;
        for(int i=0;i<text.length();i++){
            int index=alphabet.indexOf(text.charAt(i));
            if(index<0)return false;
            if(alphabet.charAt(index)==' ')encoded.append("%s");
            else encoded.append(alphabet.charAt(index));
        }
        return execute("input text '"+encoded+"'");
    }
    static boolean touch(int[] p) throws IOException {
        for(int i=0;i<p.length;i++)if(p[i]<0 || p[i]>=(i%2==0?1280:720))return false;
        if(p.length==2)return execute("input tap "+p[0]+" "+p[1]);
        return execute("input swipe "+p[0]+" "+p[1]+" "+p[2]+" "+p[3]+" 350");
    }

    private static final int CNXN=0x4e584e43, AUTH=0x48545541, OPEN=0x4e45504f,
            OKAY=0x59414b4f, CLSE=0x45534c43, WRTE=0x45545257;

    private static int sum(byte[] body) {
        int n=0;
        for (byte b:body) n+=b&255;
        return n;
    }

    private static void send(OutputStream out,int op,int a,int b,String value) throws IOException {
        byte[] data=value.getBytes("UTF-8");
        out.write(ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN).putInt(op).putInt(a)
                .putInt(b).putInt(data.length).putInt(sum(data)).putInt(~op).array());
        out.write(data);
        out.flush();
    }

    private static boolean execute(String fixed) throws IOException {
        Timing trace=Timing.current();
        Socket socket=new Socket();
        try {
            socket.connect(new InetSocketAddress("127.0.0.1",5555),800);
            socket.setSoTimeout(1200);
            socket.setTcpNoDelay(true);
            OutputStream out=socket.getOutputStream();
            DataInputStream in=new DataInputStream(socket.getInputStream());
            send(out,CNXN,0x01000000,4096,"host::\0");
            int peer=0;
            StringBuilder result=new StringBuilder();
            for(int i=0;i<10;i++){
                byte[] header=new byte[24];
                in.readFully(header);
                ByteBuffer buf=ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
                int op=buf.getInt(),a=buf.getInt(),b=buf.getInt(),size=buf.getInt(),check=buf.getInt();
                if(buf.getInt()!=~op || size<0 || size>4096) return false;
                byte[] bytes=new byte[size];
                in.readFully(bytes);
                if(sum(bytes)!=check) return false;
                if(op==AUTH) throw new IOException("authorization required");
                if(i==0 && op==CNXN){
                    if(trace!=null)trace.connected=android.os.SystemClock.elapsedRealtime();
                    socket.setSoTimeout(6500);
                }
                if(i==0 && op==CNXN) send(out,OPEN,1,0,"shell:"+(trace==null?"":"echo STAGE && ")+fixed+" && echo LUMA_OK\0");
                else if(i==1 && op==OKAY && b==1 && a!=0) peer=a;
                else if(peer!=0 && a==peer && b==1 && op==WRTE) {
                    if(trace!=null && trace.shell==0)trace.shell=android.os.SystemClock.elapsedRealtime();
                    result.append(new String(bytes,"UTF-8"));
                    send(out,OKAY,1,peer,"");
                } else if(peer!=0 && b==1 && op==CLSE) {
                    return result.toString().replace("STAGE","").trim().equals("LUMA_OK");
                } else return false;
            }
            return false;
        } finally { socket.close(); }
    }
}
