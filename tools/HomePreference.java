// LumaTV host-side recovery tool. Never packaged in the launcher.
import android.content.*;
import android.content.pm.*;
import android.os.*;
import java.util.*;

public final class HomePreference {
    private static final String PACKAGE = "com.lumatv.launcher";
    private static final ComponentName LUMA = new ComponentName(PACKAGE, "org.cosinus.launchertv.Launcher");
    private static final ComponentName OEM = new ComponentName("com.cvte.tv.inspire.oversea",
            "com.cvte.tv.inspire.oversea.InspireMainActivity");
    private static final Intent HOME = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);

    public static void main(String[] args) throws Exception {
        if (Build.VERSION.SDK_INT != 19 || !"CVTE_MSD338_1G".equals(Build.MODEL)
                || android.os.Process.myUid()!=2000 || args.length!=1)
            throw new IllegalStateException("Requires target KitKat shell");
        // app_process has no Activity. Bootstrap a framework Context only.
        // All package operations below use public API 19 methods with the caller's shell UID.
        Looper.prepareMainLooper();
        Class<?> type=Class.forName("android.app.ActivityThread");
        Object thread=type.getMethod("systemMain").invoke(null);
        Context context=(Context)type.getMethod("getSystemContext").invoke(thread);
        PackageManager pm=context.getPackageManager();
        if (pm.checkPermission("android.permission.SET_PREFERRED_APPLICATIONS","com.android.shell")
                !=PackageManager.PERMISSION_GRANTED) throw new SecurityException("Shell permission absent");
        List<ComponentName> options=new ArrayList<ComponentName>();
        int best=0;
        for (ResolveInfo r:pm.queryIntentActivities(HOME,PackageManager.MATCH_DEFAULT_ONLY)) {
            ComponentName name=new ComponentName(r.activityInfo.packageName,r.activityInfo.name);
            options.add(name);
            best=Math.max(best,r.match);
            System.out.println("Candidate "+name.flattenToString()+" match="+r.match);
        }
        ComponentName current=resolved(pm);
        System.out.println("Resolved "+current.flattenToString());
        if ("Inspect".equals(args[0])) return;
        if (!options.contains(OEM)) throw new IllegalStateException("OEM missing");
        if ("ClearLuma".equals(args[0])) {
            if (!LUMA.equals(current)) throw new IllegalStateException("LumaTV is not preferred");
            pm.clearPackagePreferredActivities(PACKAGE);
            if (LUMA.equals(resolved(pm))) throw new IllegalStateException("Preference still active");
        } else if ("SelectLuma".equals(args[0])) {
            if (!current.equals(new ComponentName("android","com.android.internal.app.ResolverActivity"))
                    || !options.contains(LUMA) || best<=0
                    || (pm.getApplicationInfo(PACKAGE,0).flags & ApplicationInfo.FLAG_DEBUGGABLE)!=0)
                throw new IllegalStateException("Expected resolver and production HOME");
            IntentFilter filter=new IntentFilter(Intent.ACTION_MAIN);
            filter.addCategory(Intent.CATEGORY_HOME);
            filter.addCategory(Intent.CATEGORY_DEFAULT);
            pm.addPreferredActivity(filter,best,options.toArray(new ComponentName[options.size()]),LUMA);
            if (!LUMA.equals(resolved(pm))) throw new IllegalStateException("Preference not active");
        } else throw new IllegalArgumentException();
        System.out.println("Verified "+resolved(pm).flattenToString());
    }

    private static ComponentName resolved(PackageManager pm) {
        ActivityInfo a=pm.resolveActivity(HOME,PackageManager.MATCH_DEFAULT_ONLY).activityInfo;
        return new ComponentName(a.packageName,a.name);
    }
}
