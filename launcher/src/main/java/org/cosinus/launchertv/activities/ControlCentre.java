package org.cosinus.launchertv.activities;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.cosinus.launchertv.*;

public final class ControlCentre extends Activity {
    private SharedPreferences prefs;
    private AudioManager audio;
    private PanelWidgets widgets;
    private TextView volume, quality, motion;
    private LinearLayout left, right;
    private boolean started;
    private AlertDialog qualityDialog;
    private static final int MUSIC=AudioManager.STREAM_MUSIC;

    private int dp(int n) { return Utils.getPixelFromDp(this,n); }
    private LinearLayout column(LinearLayout row,int weight) {
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(24),dp(18),dp(24),dp(18));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,weight);
        lp.setMargins(dp(8),0,dp(8),0);
        row.addView(panel,lp);
        GlassRenderer.panel(panel,GlassSurface.Kind.PANEL);
        return panel;
    }
    private TextView label(LinearLayout parent,String text,int size,int height) {
        TextView v=new TextView(this);
        v.setText(text);
        v.setTextColor(Color.WHITE);
        v.setTextSize(size);
        v.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(v,new LinearLayout.LayoutParams(-1,dp(height)));
        return v;
    }
    private TextView button(LinearLayout parent,String title,View.OnClickListener onClick) {
        TextView v=label(parent,title,19,50);
        v.setBackgroundResource(R.drawable.application_selector);
        v.setPadding(dp(16),0,dp(12),0);
        v.setFocusable(true);
        v.setOnClickListener(onClick);
        return v;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=PreferenceManager.getDefaultSharedPreferences(this);
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        LinearLayout row=new LinearLayout(this);
        row.setBackgroundColor(getResources().getColor(R.color.night));
        row.setPadding(dp(52),dp(40),dp(52),dp(40));
        left=column(row,5);
        right=column(row,7);
        setContentView(row);
        label(left,"Control Centre",32,56);
        TextView time=label(left,"",26,92);
        TextView details=label(left,"",19,180);
        TextView weather=label(left,"",18,60);
        widgets=new PanelWidgets(this,time,details,weather,prefs);
        button(left,"Clock screensaver   ›",v->{ setResult(RESULT_OK); finish(); });
        button(left,"Weather and clock settings",v->settings("weather_city"));
        button(left,"Dock and favorites layout",v->settings(Preferences.PREFERENCE_GRID_X));
        button(left,"All launcher settings",v->settings(null));

        if (audio!=null && audio.getStreamMaxVolume(MUSIC)>0 && !fixed()) {
            volume=button(right,"",v->toggle());
            volume.setOnKeyListener((v,key,event)->{
                if (key!=KeyEvent.KEYCODE_DPAD_LEFT && key!=KeyEvent.KEYCODE_DPAD_RIGHT) return false;
                if (event.getAction()==KeyEvent.ACTION_DOWN)
                    adjust(audio.getStreamVolume(MUSIC)+(key==KeyEvent.KEYCODE_DPAD_LEFT?-1:1));
                return true;
            });
        } else label(right,"Media volume unavailable",18,50);
        external("Wi-Fi via Network settings",new Intent(Settings.ACTION_WIFI_SETTINGS),null);
        external("System settings",new Intent(Settings.ACTION_SETTINGS),null);
        Intent viewer=checked(new Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.TV_HOME")
                .setPackage("com.cvte.tv.setting").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                "com.cvte.tv.setting.TvSettingActivity");
        Intent picker=checked(new Intent("android.intent.action.INPUTSOURCE").setPackage("com.cvte.tv.hotkey"),
                "com.cvte.tv.hotkey.InputSourceActivity");
        if (picker!=null) button(right,"TV sources    ›",v->{
            // CVTE's picker switches the tuner but closes onto the previous task.
            // Put the OEM video surface below it so HDMI remains visible on dismissal.
            try {
                if (viewer!=null) startActivity(viewer);
                startActivity(picker);
            } catch (ActivityNotFoundException | SecurityException denied) { unavailable(); }
        });
        external("Original TV launcher",new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .setPackage("com.cvte.tv.inspire.oversea"),"com.cvte.tv.inspire.oversea.InspireMainActivity");
        quality=button(right,"",v->{
            if (protectedSettings()) return;
            qualityDialog=new AlertDialog.Builder(this).setTitle("Graphics quality")
                    .setSingleChoiceItems(R.array.quality_labels,GlassRenderer.preferred(this),(d,i)->{
                        prefs.edit().putString("glass_quality",getResources().getStringArray(R.array.quality_values)[i]).apply();
                        d.dismiss(); refresh();
                    }).show();
        });
        motion=button(right,"",v->{
            if (protectedSettings()) return;
            prefs.edit().putBoolean("reduce_motion",!GlassRenderer.reduced(this)).apply();
            refresh();
        });
        button(right,"Wallpaper and photos",v->settings("preference_choose_image"));
        button(right,"Wallpaper dimming",v->settings("dim"));
        if (viewer!=null) externalButton("Watch current input",viewer);
        if (volume!=null) volume.requestFocus();
        else right.requestFocus();
    }

    private boolean fixed() {
        return android.os.Build.VERSION.SDK_INT>=21 && audio.isVolumeFixed();
    }
    private void adjust(int value) {
        int target=Math.max(0,Math.min(value,audio.getStreamMaxVolume(MUSIC)));
        try {
            audio.setStreamVolume(MUSIC,target,0);
            if (audio.getStreamVolume(MUSIC)!=target) unavailable();
        } catch (SecurityException denied) { unavailable(); }
        refresh();
    }
    private void toggle() {
        int value=audio.getStreamVolume(MUSIC);
        if (value>0) {
            prefs.edit().putInt("media_restore",value).apply();
            adjust(0);
        } else adjust(prefs.getInt("media_restore",1));
    }
    private void refresh() {
        if (volume!=null) {
            int n=audio.getStreamVolume(MUSIC);
            volume.setText(getString(R.string.media_level,n,audio.getStreamMaxVolume(MUSIC),n==0?"Restore":"Mute"));
        }
        quality.setText(getString(R.string.action_value,getString(R.string.glass_quality),
                getResources().getStringArray(R.array.quality_labels)[GlassRenderer.preferred(this)]));
        motion.setText(getString(R.string.action_value,getString(R.string.reduce_motion),GlassRenderer.reduced(this)?"On":"Off"));
    }
    private boolean protectedSettings() {
        if (!new Protection(this).isEnabled()) return false;
        settings(null);
        return true;
    }
    private void settings(String section) {
        Intent i=new Intent(this,Preferences.class);
        if (section!=null) i.putExtra("section",section);
        startActivity(i);
    }
    private void unavailable() { Toast.makeText(this,"Unavailable on this TV",Toast.LENGTH_SHORT).show(); }

    private Intent checked(Intent intent,String expected) {
        ResolveInfo info=getPackageManager().resolveActivity(intent,PackageManager.MATCH_DEFAULT_ONLY);
        if (info==null || !info.activityInfo.exported || info.activityInfo.permission!=null) return null;
        ActivityInfo a=info.activityInfo;
        if (expected!=null && (!expected.equals(a.name) || (a.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM)==0)) return null;
        Protection protection=new Protection(this);
        if (protection.isHidden(a.packageName) || protection.isLocked(a.packageName)) return null;
        intent.setClassName(a.packageName,a.name);
        return intent;
    }

    private void external(String label,Intent intent,String expected) {
        if (checked(intent,expected)!=null) externalButton(label,intent);
    }

    private void externalButton(String label,Intent intent) {
        button(right,label+"    ›",v->{
            try {
                startActivity(intent);
                if (intent.hasCategory(Intent.CATEGORY_HOME)) LaunchHistory.record(this,intent.getComponent().getPackageName());
            } catch (ActivityNotFoundException | SecurityException denied) { unavailable(); }
        });
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
        widgets.start();
        started=true;
    }
    @Override protected void onPause() {
        started=false;
        if (qualityDialog!=null) qualityDialog.dismiss();
        qualityDialog=null;
        widgets.stop();
        super.onPause();
    }
    @Override public boolean onKeyUp(int key,KeyEvent event) {
        boolean result=super.onKeyUp(key,event);
        if (started && (key==KeyEvent.KEYCODE_VOLUME_DOWN || key==KeyEvent.KEYCODE_VOLUME_UP)) refresh();
        return result;
    }
}