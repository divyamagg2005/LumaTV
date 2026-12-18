package org.cosinus.launchertv.activities;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.*;
import android.widget.TextView;
import org.cosinus.launchertv.Network;
import org.cosinus.launchertv.R;
import java.lang.ref.WeakReference;
import java.util.Date;
import java.io.*;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;
import org.json.JSONObject;

/** Bound only while the control panel is visible. */
final class PanelWidgets implements Runnable {
    private final Activity host;
    private final TextView time, details, weather;
    private final SharedPreferences prefs;
    private Weather job;

    PanelWidgets(Activity host, TextView time, TextView details, TextView weather, SharedPreferences prefs) {
        this.host=host;
        this.time=time;
        this.details=details;
        this.weather=weather;
        this.prefs=prefs;
    }

    void start() {
        run();
        String city=prefs.getString("weather_city","Off");
        weather.setText("");
        String[] names=host.getResources().getStringArray(org.cosinus.launchertv.R.array.cities);
        int i=java.util.Arrays.asList(names).indexOf(city);
        if (i<=0) return;
        String[] points={"","28.61,77.21","19.08,72.88","22.57,88.36","12.97,77.59",
                "13.08,80.27","51.51,-0.13","40.71,-74.01"};
        String key="weather_"+city;
        long now=System.currentTimeMillis();
        long age=now-prefs.getLong(key+"_time",0);
        boolean cached=age>=0 && age<86400000L;
        weather.setText(host.getString(R.string.widget_weather,city,cached ? prefs.getString(key,"")+" (cached)" : "Unavailable"));
        long since=now-prefs.getLong(key+"_attempt",0);
        if (Network.getState(host)==Network.State.NONE) { if (org.cosinus.launchertv.BuildConfig.DEBUG) android.util.Log.i("LumaTV","weather offline, no request"); return; }
        if (since>=0 && since<3600000L) return;
        prefs.edit().putLong(key+"_attempt",now).apply();
        job=new Weather(this,city);
        job.execute(points[i]);
    }

    @Override public void run() {
        Date now=new Date();
        time.setText(host.getString(R.string.widget_time,android.text.format.DateFormat.getTimeFormat(host).format(now),
                android.text.format.DateFormat.getLongDateFormat(host).format(now)));
        ActivityManager am=(ActivityManager)host.getSystemService(Context.ACTIVITY_SERVICE);
        Debug.MemoryInfo mem=new Debug.MemoryInfo();
        Debug.getMemoryInfo(mem);
        details.setText(host.getString(R.string.widget_device,Network.simulated()?"NONE (simulated)":Network.getState(host),Build.MODEL,
                Build.VERSION.RELEASE,Build.VERSION.SDK_INT,am.getMemoryClass(),mem.getTotalPss()));
        time.postDelayed(this,60000-System.currentTimeMillis()%60000);
    }

    void stop() {
        time.removeCallbacks(this);
        if (job!=null) job.cancel(true);
        job=null;
    }

    private static final class Weather extends AsyncTask<String,Void,String> {
        private final WeakReference<PanelWidgets> owner;
        private final String city;
        Weather(PanelWidgets panel,String city) { owner=new WeakReference<>(panel); this.city=city; }

        @Override protected String doInBackground(String... args) {
            HttpsURLConnection c=null;
            try {
                String[] point=args[0].split(",");
                c=(HttpsURLConnection)new URL("https://api.open-meteo.com/v1/forecast?latitude="+point[0]
                        +"&longitude="+point[1]+"&current=temperature_2m").openConnection();
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(6000);
                c.setReadTimeout(6000);
                int status=c.getResponseCode();
                if (org.cosinus.launchertv.BuildConfig.DEBUG) android.util.Log.i("LumaTV","weather HTTP "+status);
                if (status!=200) return null;
                StringBuilder json=new StringBuilder();
                try (Reader in=new InputStreamReader(c.getInputStream(),"UTF-8")) {
                    char[] buffer=new char[512];
                    int n;
                    while ((n=in.read(buffer))!=-1) {
                        if (isCancelled() || json.length()+n>8192) return null;
                        json.append(buffer,0,n);
                    }
                }
                return new JSONObject(json.toString()).getJSONObject("current").getDouble("temperature_2m")+" °C";
            } catch (Exception unavailable) {
                if (!org.cosinus.launchertv.BuildConfig.DEBUG) return null;
                Throwable reason=unavailable;
                for (int depth=0;reason!=null && depth<5;depth++,reason=reason.getCause()) {
                    String text=String.valueOf(reason.getMessage()).toLowerCase(java.util.Locale.ROOT);
                    String phase=text.contains("trust anchor")?"trust chain":text.contains("protocol version")?"protocol":
                            text.contains("handshake")?"handshake":text.contains("expired")?"expired":"unknown";
                    android.util.Log.w("LumaTV","weather "+reason.getClass().getSimpleName()+" "+phase);
                }
                return null;
            } finally { if (c!=null) c.disconnect(); }
        }
        @Override protected void onPostExecute(String value) {
            PanelWidgets panel=owner.get();
            if (value==null || panel==null || panel.job!=this) return;
            panel.prefs.edit().putString("weather_"+city,value)
                    .putLong("weather_"+city+"_time",System.currentTimeMillis()).apply();
            panel.weather.setText(panel.host.getString(R.string.widget_weather,city,value));
        }
    }
}