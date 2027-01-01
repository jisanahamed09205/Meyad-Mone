package com.meyad.mone;

import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;
import java.time.*;

// সময় দেওয়া আইটেমের জন্য নির্দিষ্ট সময়ের অ্যালার্ম
public class Alarms extends BroadcastReceiver {
    static long at(JSONObject d) {
        if (d.optString("time").isEmpty()) return 0;
        return LocalDateTime.of(LocalDate.parse(d.optString("date")), LocalTime.parse(d.optString("time")))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    static String label(JSONObject d) {
        return d.optString("time").isEmpty() ? "" : " · " + d.optString("time");
    }

    private static PendingIntent pending(Context c, int id) {
        return PendingIntent.getBroadcast(c, id, new Intent(c, Alarms.class).putExtra("id", id),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void cancel(Context c, int id) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pending(c, id));
    }

    static void sync(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        JSONArray a = Store.load(c);
        for (int i = 0; i < a.length(); i++) {
            JSONObject d = a.optJSONObject(i);
            long when = at(d);
            if (when <= System.currentTimeMillis()) continue;
            PendingIntent p = pending(c, d.optInt("id"));
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
            else if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
            else am.setExact(AlarmManager.RTC_WAKEUP, when, p);
        }
    }

    @Override public void onReceive(Context c, Intent intent) {
        int id = intent.getIntExtra("id", 0);
        JSONArray a = Store.load(c);
        for (int i = 0; i < a.length(); i++) {
            JSONObject d = a.optJSONObject(i);
            if (id != 0 && d.optInt("id") == id && at(d) > 0 && at(d) <= System.currentTimeMillis() + 60000) {
                L.load(c);
                CheckJob.channels(c);
                CheckJob.post(c, -id, d.optString("name"), L.t("নির্ধারিত সময় হয়েছে"), d.optBoolean("alarm"));
            }
        }
        sync(c); // রিস্টার্টের পর আবার সেট করে
    }
}
