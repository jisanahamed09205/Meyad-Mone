package com.meyad.mone;

import android.content.Context;
import org.json.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

class Store {
    static JSONArray load(Context c) {
        try {
            return new JSONArray(c.getSharedPreferences("docs", 0).getString("list", "[]"));
        } catch (JSONException e) { return new JSONArray(); }
    }
    static void save(Context c, JSONArray a) {
        c.getSharedPreferences("docs", 0).edit().putString("list", a.toString()).apply();
    }
    static long daysLeft(JSONObject d) {
        return ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(d.optString("date")));
    }
    static String status(long n) {
        if (n < 0) return L.t("মেয়াদ শেষ হয়েছে ") + (-n) + L.t(" দিন আগে");
        if (n == 0) return L.t("আজই মেয়াদ শেষ");
        return L.t("আর ") + n + L.t(" দিন বাকি");
    }
}
