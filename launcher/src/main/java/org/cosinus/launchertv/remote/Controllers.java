package org.cosinus.launchertv.remote;

import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Build;
import android.provider.Settings;
import org.cosinus.launchertv.*;
import org.cosinus.launchertv.views.ApplicationView;
import org.json.*;
import java.util.*;
import java.io.*;

final class Controllers {
    private final Context app;
    private final AudioManager audio;
    private final SharedPreferences prefs;
    private static final int MUSIC=AudioManager.STREAM_MUSIC;

    Controllers(Context c){
        app=c.getApplicationContext();
        audio=(AudioManager)app.getSystemService(Context.AUDIO_SERVICE);
        prefs=app.getSharedPreferences("remote",0);
    }

    JSONObject status() throws JSONException {
        JSONObject s=new JSONObject().put("version",1).put("model",Build.MODEL)
                .put("android",Build.VERSION.RELEASE).put("sdk",Build.VERSION.SDK_INT);
        if(audio!=null){
            int volume=audio.getStreamVolume(MUSIC);
            s.put("volume",volume).put("max",audio.getStreamMaxVolume(MUSIC)).put("muted",volume==0);
        }
        JSONArray caps=new JSONArray();
        if(Build.VERSION.SDK_INT==19) caps.put("input.digits").put("input.key").put("input.text").put("input.click").put("input.pointer");
        if(audio!=null && audio.getStreamMaxVolume(MUSIC)>0) caps.put("audio.volume");
        for(String name:new String[]{"picker","watch","original","settings","wifi"})
            if(shortcut(name)!=null) caps.put(name);
        if(tvMenuAvailable())caps.put("television.menu");
        return s.put("capabilities",caps.put("application.launch"));
    }

    private boolean allowed(String id){
        return !id.equals(app.getPackageName()) && !id.equals("com.lumatv.launcher.debug")
                && !new Protection(app).isLocked(id);
    }

    JSONArray apps() throws JSONException {
        JSONArray list=new JSONArray();
        SharedPreferences slots=app.getSharedPreferences(Setup.APPLICATIONS_NAME,0);
        Setup setup=new Setup(app);
        Map<String,Integer> favorites=new HashMap<>();
        for(int i=0;i<Math.min(100,setup.getGridX()*setup.getGridY());i++)
            favorites.put(slots.getString(ApplicationView.getPreferenceKey(i),""),i);
        for(AppInfo item:AppCatalog.loadApplications(app)){
            String id=item.getId();
            if(!item.isPackageEntry() || !allowed(id))continue;
            list.put(new JSONObject().put("id",id).put("name",item.getName())
                    .put("favorite",favorites.containsKey(id)?favorites.get(id):-1));
        }
        return list;
    }

    private AppInfo find(String id){
        if(!allowed(id))return null;
        for(AppInfo a:CatalogStore.snapshot(app))if(a.isPackageEntry() && id.equals(a.getId()))return a;
        return null;
    }

    synchronized byte[] icon(String id){
        AppInfo info=find(id);
        if(info==null)return null;
        Bitmap image=CatalogStore.icon(info);
        if(image==null){
            Drawable d=info.loadIcon(app.getPackageManager()).mutate();
            image=Bitmap.createBitmap(68,68,Bitmap.Config.ARGB_8888);
            int w=Math.max(1,d.getIntrinsicWidth()),h=Math.max(1,d.getIntrinsicHeight());
            float scale=68f/Math.max(w,h);
            int x=(68-Math.round(w*scale))/2,y=(68-Math.round(h*scale))/2;
            d.setBounds(x,y,68-x,68-y);
            d.draw(new Canvas(image));
            CatalogStore.remember(info,image);
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.PNG,100,out);
        return out.toByteArray();
    }

    private Intent shortcut(String name){
        String pkg=null,cls=null;
        Intent i;
        switch(name){
            case "picker":return shortcut("original"); // avoid CVTE's crashing picker timeout
            case "watch":
                pkg="com.cvte.tv.setting";cls=pkg+".TvSettingActivity";
                i=new Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.TV_HOME");
                break;
            case "original":
                pkg="com.cvte.tv.inspire.oversea";cls=pkg+".InspireMainActivity";
                i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
                break;
            case "settings":i=new Intent(Settings.ACTION_SETTINGS);break;
            case "wifi":i=new Intent(Settings.ACTION_WIFI_SETTINGS);break;
            default:return null;
        }
        if(pkg!=null)i.setPackage(pkg);
        ResolveInfo match=app.getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
        if(match==null)return null;
        ActivityInfo a=match.activityInfo;
        if(!a.exported || a.permission!=null || !allowed(a.packageName)
                || (a.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)==0
                || (cls!=null && !cls.equals(a.name)))return null;
        return i.setClassName(a.packageName,a.name);
    }

    private boolean launch(Intent i){
        if(i==null)return false;
        ActivityInfo a=i.resolveActivityInfo(app.getPackageManager(),0);
        if(a==null || !a.exported || a.permission!=null || !allowed(a.packageName))return false;
        app.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        LaunchHistory.record(app,a.packageName);
        return true;
    }

    private boolean tvMenuAvailable(){
        return Build.VERSION.SDK_INT==19 && "CVTE_MSD338_1G".equals(Build.MODEL) && shortcut("watch")!=null;
    }

    interface Action {boolean run() throws Exception;}
    interface Connection {boolean active();}
    private boolean openMenu(Connection connection)throws Exception{
        if(!launch(shortcut("watch")))return false;
        // CVTE drops Menu during the transition into video. Never replay it.
        for(int i=0;i<50;i++){
            Thread.sleep(100);
            if(!connection.active())return false;
        }
        return LocalInput.key(LocalInput.Key.MENU);
    }
    Action action(String type,JSONObject p,Connection connection) throws JSONException {
        if(Build.VERSION.SDK_INT==19 && ("input.click".equals(type)||"input.pointer".equals(type))){
            int[] points=new int[type.equals("input.click")?2:4];
            if(p.length()!=points.length)return null;
            String[] fields={"x","y","endX","endY"};
            for(int i=0;i<points.length;i++){
                if(!(p.opt(fields[i]) instanceof Integer))return null;
                points[i]=p.getInt(fields[i]);
                if(points[i]<0||points[i]>=(i%2==0?1280:720))return null;
            }
            return ()->{
                Boolean handled=points.length==2?Foreground.dispatch(0,points):Foreground.swipe(points);
                return handled==null?LocalInput.touch(points):handled;
            };
        }
        if(p.length()!=1 || !(p.opt(p.keys().next().toString()) instanceof String))return null;
        switch(type){
            case "input.digits":
                String digits=p.getString("digits");
                if(Build.VERSION.SDK_INT!=19 || !digits.matches("[0-9]{1,16}"))return null;
                return ()->LocalInput.digits(digits);
            case "television.menu":
                if(!"open".equals(p.opt("action")) || !tvMenuAvailable())return null;
                return ()->openMenu(connection);
            case "input.text":
                String text=p.getString("text");
                if(Build.VERSION.SDK_INT!=19||!text.matches("[A-Za-z0-9 .:/_?@&=+#-]{1,60}"))return null;
                return ()->LocalInput.type(text);
            case "input.key":
                if(Build.VERSION.SDK_INT!=19 || !(p.opt("key") instanceof String))return null;
                LocalInput.Key key=LocalInput.Key.valueOf(p.getString("key"));
                if(key==LocalInput.Key.HOME)return ()->{
                    app.startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    return true;
                };
                return ()->{
                    Boolean handled=Foreground.dispatch(key.code,null);
                    return handled==null?LocalInput.key(key):handled;
                };
            case "application.launch":
                String id=p.getString("id");
                if(!id.matches("[A-Za-z0-9_.]{1,180}"))return null;
                return ()->find(id)!=null && launch(AppCatalog.getLaunchIntentForPackage(app,id));
            case "television.source":
                String target=p.getString("target");
                if(shortcut(target)==null)return null;
                return ()->launch(shortcut(target));
            case "audio.volume":
                if(audio==null)return null;
                String op=p.getString("action");
                if(!op.equals("up") && !op.equals("down") && !op.equals("mute"))return null;
                return ()->{
                    int current=audio.getStreamVolume(MUSIC),max=audio.getStreamMaxVolume(MUSIC);
                    int value=current+(op.equals("up")?1:-1);
                    if(op.equals("mute")){
                        if(current>0)prefs.edit().putInt("restore",current).apply();
                        value=current>0?0:prefs.getInt("restore",1);
                    }
                    value=Math.max(0,Math.min(value,max));
                    audio.setStreamVolume(MUSIC,value,0);
                    return audio.getStreamVolume(MUSIC)==value;
                };
            default:return null;
        }
    }
}