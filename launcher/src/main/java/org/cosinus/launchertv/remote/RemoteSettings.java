package org.cosinus.launchertv.remote;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.content.*;
import android.graphics.*;
import org.cosinus.launchertv.*;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import java.util.*;

public final class RemoteSettings extends Activity {
    private LinearLayout actions,info;
    private TextView toggle,status,stats,port;
    private ImageView qr;
    private String last="";
    private SharedPreferences prefs;
    private final Handler handler=new Handler();
    private int dp(int n){return Utils.getPixelFromDp(this,n);}
    private TextView row(LinearLayout parent,String label,int size,View.OnClickListener click){
        TextView v=new TextView(this);
        v.setText(label);v.setTextColor(Color.WHITE);v.setTextSize(size);
        v.setPadding(dp(12),dp(6),dp(12),dp(6));
        v.setGravity(Gravity.CENTER_VERTICAL);
        if(click!=null){
            v.setMinHeight(dp(60));v.setBackgroundResource(R.drawable.application_selector);
            v.setFocusable(true);v.setOnClickListener(click);
        }
        parent.addView(v,-1,-2);
        return v;
    }
    private LinearLayout column(LinearLayout root){
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(20),dp(18),dp(20),dp(18));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);
        p.setMargins(dp(10),0,dp(10),0);root.addView(c,p);
        GlassRenderer.panel(c,GlassSurface.Kind.PANEL);
        return c;
    }
    private boolean enabled(){return prefs.getBoolean("enabled",false);}
    public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=RemoteService.prefs(this);
        LinearLayout root=new LinearLayout(this);
        root.setBackgroundColor(0xff101932);root.setPadding(dp(52),dp(44),dp(52),dp(44));
        actions=column(root);info=column(root);
        row(actions,"Luma Remote",32,null);
        row(actions,"Anyone on your LAN can control this TV. No login or encryption. Starts after boot when enabled.",18,null);
        toggle=row(actions,"",23,v->{
            boolean on=!enabled();
            prefs.edit().putBoolean("enabled",on).apply();
            if(on)RemoteService.startEnabled(this);
            else{stopService(new Intent(this,RemoteService.class));}
            refresh();
        });
        port=row(actions,"",22,v->editPort());
        row(actions,"Restart server",22,v->{restart();refresh();});
        status=row(info,"",23,null);
        qr=new ImageView(this);qr.setContentDescription("Scan to open Luma Remote");
        info.addView(qr,-1,dp(218));
        row(info,"Navigation, volume, apps, sources, English text and touch. Disconnect desktop ADB for external keys and touch.",18,null);
        stats=row(info,"",17,null);
        setContentView(root);
        if(Build.VERSION.SDK_INT!=19){finish();return;}
        toggle.requestFocus();
    }
    private void restart(){
        if(!enabled()){Toast.makeText(this,"Server disabled",Toast.LENGTH_SHORT).show();return;}
        RemoteService s=RemoteService.current;
        if(s!=null)s.restart();else RemoteService.startEnabled(this);
    }
    private void editPort(){
        EditText n=new EditText(this);n.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        n.setText(String.valueOf(prefs.getInt("port",RemoteService.DEFAULT_PORT)));n.selectAll();
        new AlertDialog.Builder(this).setTitle("Port 1024–65535 except 5555").setView(n)
        .setNegativeButton("Cancel",null).setPositiveButton("Save",(a,b)->{
            int value=0;
            try{value=Integer.parseInt(n.getText().toString());}catch(NumberFormatException ignored){}
            if(value<1024||value>65535||value==5555){Toast.makeText(this,"Invalid port",Toast.LENGTH_SHORT).show();return;}
            prefs.edit().putInt("port",value).apply();if(enabled())restart();refresh();
        }).show();
    }
    private void refresh(){
        handler.removeCallbacksAndMessages(null);
        String url=RemoteService.address;
        toggle.setText(enabled()?"Disable server":"Enable server");
        port.setText(getString(R.string.remote_port,prefs.getInt("port",RemoteService.DEFAULT_PORT)));
        status.setText(!enabled()?"Disabled":RemoteService.state+"  "+url);
        RemoteService s=RemoteService.current;
        stats.setText(s==null?"No active connections":s.diagnostics());
        if(!last.equals(url)){
            last=url;qr.setImageBitmap(null);
            if(!url.isEmpty())try{
                BitMatrix m=new com.google.zxing.qrcode.QRCodeWriter().encode(url,BarcodeFormat.QR_CODE,198,198);
                Bitmap bmp=Bitmap.createBitmap(198,198,Bitmap.Config.RGB_565);
                bmp.eraseColor(Color.WHITE);
                for(int y=0;y<198;y++)for(int x=0;x<198;x++)if(m.get(x,y))bmp.setPixel(x,y,Color.BLACK);
                qr.setImageBitmap(bmp);
            }catch(WriterException ignored){ /* URL remains visible */ }
        }
        handler.postDelayed(this::refresh,1500);
    }
    protected void onResume(){super.onResume();refresh();}
    protected void onPause(){handler.removeCallbacksAndMessages(null);super.onPause();}
}