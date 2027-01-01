package com.meyad.mone;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.media.*;
import android.os.Build;
import org.json.*;
import java.util.Calendar;

public class CheckJob extends JobService {
    static void schedule(Context c) {
        JobScheduler s = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (!s.getAllPendingJobs().isEmpty()) return;
        s.schedule(new JobInfo.Builder(1, new ComponentName(c, CheckJob.class))
                .setPeriodic(12 * 60 * 60 * 1000L).setPersisted(true).build());
    }

    static void channels(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel("expiry", L.t("মেয়াদ রিমাইন্ডার"), NotificationManager.IMPORTANCE_HIGH));
        nm.deleteNotificationChannel("alarm");
        NotificationChannel ring = new NotificationChannel("ring", L.t("মেয়াদ অ্যালার্ম"), NotificationManager.IMPORTANCE_HIGH);
        ring.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build());
        ring.enableVibration(true);
        nm.createNotificationChannel(ring);
    }

    // রিংটোন ভলিউমে বাজে
    static void post(Context c, int id, String title, String body, boolean alarm) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, alarm ? "ring" : "expiry")
                : new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH);
        if (Build.VERSION.SDK_INT < 26) {
            if (alarm) b.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE), AudioManager.STREAM_RING);
            else b.setDefaults(Notification.DEFAULT_ALL);
        }
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification n = b.setSmallIcon(R.drawable.ic_app).setContentTitle(title).setContentText(body)
                .setContentIntent(open).setAutoCancel(true).build();
        if (alarm) n.flags |= Notification.FLAG_INSISTENT;
        ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(id, n);
    }

    static void check(Context c) {
        L.load(c);
        channels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 24 && !nm.areNotificationsEnabled()) return;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        JSONArray a = Store.load(c);
        try {
            for (int i = 0; i < a.length(); i++) {
                JSONObject d = a.getJSONObject(i);
                long n = Store.daysLeft(d);
                int lead = d.optInt("lead", 30);
                int stage = n < 0 ? 4 : n <= Math.min(1, lead) ? 3 : n <= Math.min(7, lead) ? 2 : n <= lead ? 1 : 0;
                boolean alarm = d.optBoolean("alarm");
                // রাতে অ্যালার্ম বাজবে না
                if (stage <= d.optInt("stage") || (alarm && (hour < 8 || hour >= 21))) continue;
                post(c, d.getInt("id"), d.getString("name"), Store.status(n) + L.t("। রিনিউ করুন।"), alarm);
                d.put("stage", stage);
            }
            Store.save(c, a);
        } catch (JSONException ignored) { }
    }

    @Override public boolean onStartJob(JobParameters p) { check(this); return false; }
    @Override public boolean onStopJob(JobParameters p) { return false; }
}
