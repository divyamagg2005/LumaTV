package org.cosinus.launchertv.remote;

import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.*;
import android.util.Base64;

/** Single bounded HTTP request or RFC 6455 text channel. No upgrades, extensions or proxying beyond WebSocket. */
final class Wire {
    static final Charset UTF8=Charset.forName("UTF-8");
    final Socket socket;
    final DataInputStream in;
    final OutputStream out;
    final Map<String,String> headers=new HashMap<>();
    String path,method;
    Wire(Socket s) throws IOException {
        socket=s;
        s.setSoTimeout(5000);
        s.setTcpNoDelay(true);
        in=new DataInputStream(new BufferedInputStream(s.getInputStream(),2048));
        out=s.getOutputStream();
    }

    boolean request(String host) throws IOException {
        byte[] buffer=new byte[8192];
        for(int n=0;n<buffer.length;n++){
            int c=in.read();
            if(c<0 || (c<32 && c!=13 && c!=10) || c>126) return false;
            buffer[n]=(byte)c;
            if(n<3 || c!=10 || buffer[n-1]!=13 || buffer[n-2]!=10 || buffer[n-3]!=13) continue;
            String[] lines=new String(buffer,0,n-3,UTF8).split("\r\n");
            String[] req=lines[0].split(" ");
            if(req.length!=3 || !req[2].equals("HTTP/1.1")) return false;
            method=req[0]; path=req[1];
            for(int j=1;j<lines.length;j++){
                int i=lines[j].indexOf(':');
                if(i<=0) return false;
                String key=lines[j].substring(0,i).toLowerCase(Locale.US);
                if(!key.matches("[a-z0-9-]+") || headers.put(key,lines[j].substring(i+1).trim())!=null) return false;
            }
            String origin=headers.get("origin");
            return host.equals(headers.get("host")) && !headers.containsKey("transfer-encoding")
                    && (origin==null || origin.equals("http://"+host));
        }
        return false;
    }

    void response(int code,String type,byte[] bytes) throws IOException {
        String h="HTTP/1.1 "+code+(code==200?" OK":" Error")+"\r\nContent-Type: "+type+
                "\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY\r\n"+
                "Referrer-Policy: no-referrer\r\nConnection: close\r\nContent-Length: "+bytes.length+"\r\n\r\n";
        out.write(h.getBytes(UTF8));out.write(bytes);out.flush();
    }

    void upgrade() throws Exception {
        String k=headers.get("sec-websocket-key");
        if(!method.equals("GET") || !headers.containsKey("origin") ||
                !"websocket".equalsIgnoreCase(headers.get("upgrade")) || !"13".equals(headers.get("sec-websocket-version"))
                || k==null || !k.matches("[A-Za-z0-9+/]{22}==") ||
                !Arrays.asList(String.valueOf(headers.get("connection")).toLowerCase(Locale.US).split(", *")).contains("upgrade"))
            throw new IOException();
        String answer=Base64.encodeToString(MessageDigest.getInstance("SHA-1").digest(
                (k+"258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(UTF8)),Base64.NO_WRAP);
        out.write(("HTTP/1.1 101 Switching Protocols\r\nConnection: Upgrade\r\nUpgrade: websocket\r\nSec-WebSocket-Accept: "+answer+"\r\n\r\n").getBytes(UTF8));
        out.flush();
    }

    synchronized void frame(int op,byte[] data) throws IOException {
        int n=data.length;
        if(n>65535) throw new IOException();
        out.write(n<126?new byte[]{(byte)(128|op),(byte)n}:
                new byte[]{(byte)(128|op),126,(byte)(n>>8),(byte)n});
        out.write(data);out.flush();
    }
    void text(String s) throws IOException {frame(1,s.getBytes(UTF8));}

    String read() throws IOException {
        for(int i=0;i<5;i++){
            int op=in.readUnsignedByte(),n=in.readUnsignedByte();
            if((n&128)==0 || (op!=129 && op!=136 && op!=137 && op!=138)) throw new IOException();
            n&=127;
            if(n==127 || (op!=129 && n>125)) throw new IOException();
            if(n==126){n=in.readUnsignedShort();if(n<126 || n>2048) throw new IOException();}
            byte[] mask=new byte[4],data=new byte[n];
            in.readFully(mask);in.readFully(data);
            for(int j=0;j<n;j++) data[j]^=mask[j&3];
            if(op==136){frame(8,new byte[0]);return null;}
            if(op==137) frame(10,data);
            if(op==129) return UTF8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
        }
        throw new IOException();
    }
}
