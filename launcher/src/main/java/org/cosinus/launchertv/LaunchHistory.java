package org.cosinus.launchertv;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Local successful startActivity requests only. Package IDs cannot contain commas. */
public final class LaunchHistory {
    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("local_launches", Context.MODE_PRIVATE);
    }

    public static List<String> read(Context context) {
        List<String> ids = new ArrayList<>();
        String raw = store(context).getString("packages", "");
        if (!raw.isEmpty()) Collections.addAll(ids, raw.split(","));
        return ids;
    }

    public static void record(Context context, String id) {
        List<String> ids = read(context);
        ids.remove(id);
        ids.add(0, id);
        if (ids.size() > 8) ids.remove(ids.size()-1);
        store(context).edit().putString("packages", android.text.TextUtils.join(",", ids)).apply();
    }
}