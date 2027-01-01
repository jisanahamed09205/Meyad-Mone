package com.meyad.mone;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.CalendarContract;
import android.text.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainActivity extends Activity {
    static final String[] OLD = {"🛂 পাসপোর্ট", "🚗 ড্রাইভিং লাইসেন্স", "📋 গাড়ির কাগজ", "✈️ ভিসা", "🛡️ বীমা", "🏢 ট্রেড লাইসেন্স", "📄 অন্যান্য"};
    static final String[] EXTRA = {"📶 MB / ইন্টারনেট প্যাক", "📱 টপ-আপ / সিম মেয়াদ"};
    static final String NEW = "➕ নতুন ক্যাটাগরি";
    private LinearLayout list, stats, chips;
    private TextView hero;
    private String query = "", picked = null; // picked = বাছাই করা ক্যাটাগরি
    private int filter = 0; // 0 সব, 1 শীঘ্রই, 2 মেয়াদোত্তীর্ণ

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        L.load(this);
        LinearLayout root = column();
        root.setBackgroundColor(color(R.color.bg));
        LinearLayout head = column();
        head.setPadding(dp(20), dp(18), dp(20), dp(20));
        head.setBackground(new Deco(0xFF0B0B0E, dp(22), dp(1), true));
        LinearLayout top = new LinearLayout(this);
        top.addView(text(L.t("মেয়াদ মনে"), 30, Deco.GOLD, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView about = text("ⓘ", 24, Color.WHITE, false);
        about.setPadding(dp(12), 0, 0, dp(8));
        about.setContentDescription(L.t("অ্যাপ সম্পর্কে"));
        about.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(L.t("মেয়াদ মনে ৭.০"))
                .setMessage(L.t("ডেভেলপার ও মালিক: Jisan Molla\n\n© 2027 Jisan Molla")).setPositiveButton(L.t("ঠিক আছে"), null)
                .setNeutralButton(L.en ? "Portfolio" : "পোর্টফোলিও", (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://jisanmolla-dev.vercel.app")));
                    } catch (ActivityNotFoundException e) { toast("https://jisanmolla-dev.vercel.app"); }
                }).show());
        top.addView(about);
        TextView lang = text(L.en ? "বাংলা" : "English", 13, Color.WHITE, true);
        lang.setPadding(dp(12), dp(6), dp(12), dp(6));
        lang.setBackground(round(0x33FFFFFF, 14));
        lang.setOnClickListener(v -> {
            getSharedPreferences("docs", 0).edit().putBoolean("en", !L.en).apply();
            L.en = !L.en;
            CheckJob.check(this);
            recreate();
        });
        top.addView(lang, 1);
        head.addView(top);
        hero = text("", 14, 0xFFD5F3EA, false);
        hero.setPadding(dp(14), dp(12), dp(14), dp(12));
        hero.setBackground(round(0x22FFFFFF, 16));
        head.addView(hero, margins(0, 12));
        stats = new LinearLayout(this);
        head.addView(stats);
        root.addView(head);

        EditText search = field(L.t("🔍 নাম বা নম্বর দিয়ে খুঁজুন"), "");
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            public void onTextChanged(CharSequence s, int a, int c, int d) { query = s.toString().toLowerCase(); refresh(); }
            public void afterTextChanged(Editable e) { }
        });
        root.addView(search, margins(16, 8));

        chips = new LinearLayout(this);
        chips.setPadding(dp(12), 0, dp(12), dp(4));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.addView(chips);
        root.addView(hs);

        list = column();
        list.setPadding(dp(16), 0, dp(16), dp(16));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView credit = text(L.en ? "Developer & Owner: Jisan Molla\nTap to contact ↗" : "ডেভেলপার ও মালিক: Jisan Molla\nযোগাযোগ করতে চাপুন ↗", 12, Deco.GOLD, false);
        credit.setGravity(Gravity.END);
        credit.setPadding(dp(16), dp(6), dp(16), 0);
        credit.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://jisanmolla-dev.vercel.app")));
            } catch (ActivityNotFoundException e) { toast("https://jisanmolla-dev.vercel.app"); }
        });
        LinearLayout.LayoutParams corner = new LinearLayout.LayoutParams(-2, -2);
        corner.gravity = Gravity.END;
        root.addView(credit, corner);

        LinearLayout bar = new LinearLayout(this);
        Button backup = button(L.t("☰ আরও"), 0x22808080, color(R.color.ink));
        backup.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(L.t("☰ আরও"))
                .setItems(new String[]{L.t("ব্যাকআপ পাঠান / সেভ করুন"), L.t("ব্যাকআপ ফাইল থেকে ফেরত আনুন"), L.t("তালিকা শেয়ার করুন"), L.t("অ্যালার্ম পরীক্ষা করুন"), L.t("রিংটোন ও নোটিফিকেশন সেটিং")}, (d, w) -> {
                    if (w == 0) startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, Store.load(this).toString()), L.t("ব্যাকআপ")));
                    else if (w == 2) shareList();
                    else if (w == 3) { CheckJob.channels(this); CheckJob.post(this, 1, L.t("মেয়াদ মনে"), L.t("অ্যালার্ম পরীক্ষা"), true); }
                    else if (w == 4) startActivity(Build.VERSION.SDK_INT >= 26
                            ? new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName())
                            : new Intent(android.provider.Settings.ACTION_SOUND_SETTINGS));
                    else startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                            .addCategory(Intent.CATEGORY_OPENABLE), 2);
                }).show());
        Button add = button(L.t("+ নতুন ডকুমেন্ট"), Deco.GOLD, 0xFF111111);
        add.setOnClickListener(v -> edit(null));
        bar.addView(backup, new LinearLayout.LayoutParams(0, dp(54), 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(54), 2);
        lp.leftMargin = dp(10);
        bar.addView(add, lp);
        root.addView(bar, margins(16, 10));
        setContentView(root);

        if (!getSharedPreferences("docs", 0).contains("en"))
            new AlertDialog.Builder(this).setTitle("ভাষা বাছুন / Choose language").setCancelable(false)
                    .setItems(new String[]{"বাংলা", "English"}, (d, w) -> {
                        getSharedPreferences("docs", 0).edit().putBoolean("en", w == 1).apply();
                        recreate();
                    }).show();
        else if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        CheckJob.schedule(this);
        Alarms.sync(this);
    }

    @Override protected void onResume() { super.onResume(); refresh(); CheckJob.check(this); }
    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) { CheckJob.check(this); }

    @Override protected void onActivityResult(int req, int result, Intent data) {
        if (req != 2 || result != RESULT_OK || data == null) return;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data.getData()), "UTF-8"))) {
            StringBuilder s = new StringBuilder();
            for (String line; (line = in.readLine()) != null; ) s.append(line).append('\n');
            JSONArray a = new JSONArray(s.toString());
            for (int i = 0; i < a.length(); i++) { // ভুল ফাইল হলে এখানেই থামবে
                JSONObject d = a.getJSONObject(i);
                d.getString("name"); d.getInt("id"); LocalDate.parse(d.getString("date"));
            }
            new AlertDialog.Builder(this).setMessage(L.t("বর্তমান তালিকা বদলে ব্যাকআপের তালিকা আনবেন?"))
                    .setPositiveButton(L.t("হ্যাঁ"), (d, w) -> { Store.save(this, a); Alarms.sync(this); refresh(); })
                    .setNegativeButton(L.t("না"), null).show();
        } catch (Exception e) { toast(L.t("ব্যাকআপ ফাইলটি পড়া যায়নি")); }
    }

    private void refresh() {
        JSONArray a = Store.load(this);
        List<JSONObject> docs = new ArrayList<>();
        int soon = 0, expired = 0;
        for (int i = 0; i < a.length(); i++) {
            JSONObject d = a.optJSONObject(i);
            int s = state(d);
            if (s == 1) soon++;
            if (s == 2) expired++;
            if ((filter == 0 || filter == s) && (d.optString("name") + d.optString("number")).toLowerCase().contains(query)
                    && (picked == null || picked.equals(cat(d)))) docs.add(d);
        }
        stats.removeAllViews();
        int[] counts = {a.length(), soon, expired};
        String[] labels = {L.t("মোট"), L.t("শীঘ্রই শেষ"), L.t("মেয়াদ শেষ")};
        for (int i = 0; i < 3; i++) {
            final int f = i;
            TextView t = text(counts[i] + "\n" + labels[i], 15, filter == i ? 0xFF111111 : Deco.GOLD, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(10), 0, dp(10));
            t.setBackground(round(filter == i ? Deco.GOLD : 0xFF15151A, 14));
            t.setOnClickListener(v -> { filter = f; refresh(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(4), 0, dp(4), 0);
            stats.addView(t, lp);
        }
        docs.sort(Comparator.comparing(d -> d.optString("date")));
        list.removeAllViews();
        JSONObject next = null;
        for (int i = 0; i < a.length(); i++) {
            JSONObject d = a.optJSONObject(i);
            if (Store.daysLeft(d) >= 0 && (next == null || d.optString("date").compareTo(next.optString("date")) < 0)) next = d;
        }
        hero.setText(next == null ? L.t("আপনার ডকুমেন্ট ও প্যাকের মেয়াদ এক জায়গায় রাখুন")
                : L.t("⏳ সবচেয়ে কাছের মেয়াদ\n") + next.optString("name") + " · " + Store.status(Store.daysLeft(next)));
        chips.removeAllViews();
        chip(L.t("সব ক্যাটাগরি"), null);
        Set<String> used = new LinkedHashSet<>();
        for (int i = 0; i < a.length(); i++) used.add(cat(a.optJSONObject(i)));
        if (picked != null) used.add(picked);
        for (String c : used) chip(L.t(c), c);
        if (docs.isEmpty()) {
            TextView t = text(a.length() == 0 ? L.t("🗂️\nএখনো কোনো ডকুমেন্ট নেই\nনিচের বোতাম চেপে প্রথমটি যোগ করুন") : L.t("এখানে কিছু পাওয়া যায়নি"), 16, color(R.color.muted), false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(48), 0, 0);
            list.addView(t);
        }
        for (JSONObject d : docs) list.addView(card(d), margins(0, 6));
    }

    private int state(JSONObject d) {
        long n = Store.daysLeft(d);
        return n < 0 ? 2 : n <= d.optInt("lead", 30) ? 1 : 0;
    }

    private String cat(JSONObject d) {
        return d.has("cat") ? d.optString("cat") : OLD[d.optInt("type", 6)];
    }

    private List<String> categories() {
        Set<String> s = new LinkedHashSet<>(Arrays.asList(OLD));
        s.addAll(Arrays.asList(EXTRA));
        s.addAll(getSharedPreferences("docs", 0).getStringSet("cats", new HashSet<>()));
        JSONArray a = Store.load(this);
        for (int i = 0; i < a.length(); i++) s.add(cat(a.optJSONObject(i)));
        List<String> out = new ArrayList<>(s);
        out.add(NEW);
        return out;
    }

    private void chip(String label, String value) {
        boolean on = Objects.equals(picked, value);
        TextView t = text(label, 13, on ? 0xFF111111 : color(R.color.ink), on);
        t.setPadding(dp(14), dp(8), dp(14), dp(8));
        t.setBackground(round(on ? Deco.GOLD : color(R.color.card), 20));
        t.setOnClickListener(v -> { picked = value; refresh(); });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.setMargins(dp(4), 0, dp(4), 0);
        chips.addView(t, p);
    }

    private View card(JSONObject d) {
        int tone = new int[]{0xFF55C2A0, 0xFFE8B84B, 0xFFE57373}[state(d)];
        String c = L.t(cat(d));
        int space = c.indexOf(' ');
        boolean hasIcon = space > 0 && !Character.isLetterOrDigit(c.codePointAt(0));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));
        row.setBackground(round(color(R.color.card), 22));
        row.setElevation(dp(3));
        TextView icon = text(hasIcon ? c.substring(0, space) : "🏷️", 24, color(R.color.ink), false);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round((tone & 0x00FFFFFF) | 0x22000000, 16));
        row.addView(icon, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout mid = column();
        mid.setPadding(dp(12), 0, dp(8), 0);
        mid.addView(text(d.optString("name"), 17, color(R.color.ink), true));
        mid.addView(text(hasIcon ? c.substring(space + 1) : c, 12, color(R.color.muted), false));
        mid.addView(text(nice(LocalDate.parse(d.optString("date"))) + Alarms.label(d), 13, color(R.color.muted), false));
        row.addView(mid, new LinearLayout.LayoutParams(0, -2, 1));
        long n = Store.daysLeft(d);
        TextView badge = text(n == 0 ? L.t("আজ\nশেষ") : String.format(L.locale(), "%d", Math.abs(n)) + (n < 0 ? L.t("\nদিন আগে") : L.t("\nদিন বাকি")), 13, tone, true);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(10), dp(8), dp(10), dp(8));
        badge.setBackground(round((tone & 0x00FFFFFF) | 0x1A000000, 14));
        row.addView(badge);
        row.setOnClickListener(v -> details(d));
        return row;
    }

    private void details(JSONObject d) {
        String info = L.t(cat(d)) + L.t("\nনম্বর: ") + d.optString("number", "") + L.t("\nমেয়াদ: ")
                + nice(LocalDate.parse(d.optString("date"))) + Alarms.label(d) + "\n" + Store.status(Store.daysLeft(d)) + "\n\n" + d.optString("note");
        new AlertDialog.Builder(this).setTitle(d.optString("name")).setMessage(info)
                .setPositiveButton(L.t("সম্পাদনা / রিনিউ"), (x, w) -> edit(d))
                .setNegativeButton(L.t("ক্যালেন্ডারে দিন"), (x, w) -> {
                    long at = LocalDate.parse(d.optString("date")).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
                    try {
                        startActivity(new Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI)
                                .putExtra(CalendarContract.Events.TITLE, d.optString("name") + L.t(" এর মেয়াদ শেষ"))
                                .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
                                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, at));
                    } catch (ActivityNotFoundException e) { toast(L.t("ক্যালেন্ডার অ্যাপ পাওয়া যায়নি")); }
                })
                .setNeutralButton(L.t("মুছুন"), (x, w) -> new AlertDialog.Builder(this).setMessage(L.t("এটি মুছে ফেলবেন?"))
                        .setPositiveButton(L.t("মুছুন"), (y, z) -> put(d.optInt("id"), null))
                        .setNegativeButton(L.t("না"), null).show())
                .show();
    }

    private void edit(JSONObject old) {
        JSONObject o = old == null ? new JSONObject() : old;
        LinearLayout box = column();
        box.setPadding(dp(20), dp(8), dp(20), 0);
        List<String> cats = categories();
        Spinner type = spinner(cats.stream().map(L::t).toArray(String[]::new), old == null ? Math.max(0, cats.indexOf(picked)) : cats.indexOf(cat(o)));
        EditText custom = field(L.t("নতুন ক্যাটাগরির নাম লিখুন"), "");
        EditText name = field(L.t("নাম (যেমন: আমার পাসপোর্ট)"), o.optString("name"));
        EditText number = field(L.t("নম্বর (ঐচ্ছিক)"), o.optString("number"));
        EditText note = field(L.t("নোট (ঐচ্ছিক)"), o.optString("note"));
        EditText lead = field(L.t("কত দিন আগে থেকে মনে করাবে"), String.valueOf(o.optInt("lead", 30)));
        lead.setInputType(InputType.TYPE_CLASS_NUMBER);
        type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int i, long id) {
                custom.setVisibility(NEW.equals(cats.get(i)) ? View.VISIBLE : View.GONE);
                if (old == null && Arrays.asList(EXTRA).contains(cats.get(i))) lead.setText("2");
            }
            public void onNothingSelected(AdapterView<?> p) { }
        });
        CheckBox ring = new CheckBox(this);
        ring.setText(L.t("🔔 অ্যালার্ম রিংটোন বাজবে"));
        ring.setChecked(o.optBoolean("alarm"));
        LocalDate[] end = {old == null ? null : LocalDate.parse(o.optString("date"))};
        Button date = button(old == null ? L.t("📅 মেয়াদ শেষের তারিখ") : "📅 " + nice(end[0]), 0xFF1B1A17, color(R.color.ink));
        date.setOnClickListener(v -> {
            LocalDate s = end[0] == null ? LocalDate.now() : end[0];
            new DatePickerDialog(this, (x, y, m, day) -> {
                end[0] = LocalDate.of(y, m + 1, day);
                date.setText("📅 " + nice(end[0]));
            }, s.getYear(), s.getMonthValue() - 1, s.getDayOfMonth()).show();
        });
        String[] time = {o.optString("time")};
        Button clock = button(time[0].isEmpty() ? L.t("⏰ সময় (ঐচ্ছিক)") : "⏰ " + time[0], 0xFF1B1A17, color(R.color.ink));
        clock.setOnClickListener(v -> new TimePickerDialog(this, (x, h, m) -> {
            time[0] = String.format(Locale.US, "%02d:%02d", h, m);
            clock.setText("⏰ " + time[0]);
        }, 9, 0, false).show());
        clock.setOnLongClickListener(v -> { time[0] = ""; clock.setText(L.t("⏰ সময় (ঐচ্ছিক)")); return true; });
        LinearLayout quick = new LinearLayout(this);
        int[] days = {7, 30, 365};
        String[] labels = {L.t("৭ দিন"), L.t("৩০ দিন"), L.t("১ বছর")};
        for (int i = 0; i < 3; i++) {
            final int n = days[i];
            Button q = button(labels[i], 0x18808080, color(R.color.ink));
            q.setOnClickListener(v -> { end[0] = LocalDate.now().plusDays(n); date.setText("📅 " + nice(end[0])); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            quick.addView(q, p);
        }
        for (View v : new View[]{type, custom, name, number, date, clock, text(L.t("সময় মুছতে বোতামটি চেপে ধরুন"), 12, color(R.color.muted), false), text(L.t("অথবা আজ থেকে মেয়াদ:"), 12, color(R.color.muted), false), quick,
                text(L.t("রিমাইন্ডার শুরু হবে (দিন আগে):"), 12, color(R.color.muted), false), lead, ring, note}) box.addView(v, margins(0, 4));
        ScrollView sv = new ScrollView(this);
        sv.addView(box);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(old == null ? L.t("নতুন যোগ করুন") : L.t("সম্পাদনা"))
                .setView(sv).setPositiveButton(L.t("সেভ করুন"), null).setNegativeButton(L.t("বাতিল"), null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String c = cats.get(type.getSelectedItemPosition());
            if (NEW.equals(c)) c = custom.getText().toString().trim();
            int before;
            try { before = Integer.parseInt(lead.getText().toString()); } catch (NumberFormatException e) { before = -1; }
            if (n.isEmpty() || c.isEmpty() || end[0] == null || before < 0 || before > 3650) {
                toast(L.t("নাম, ক্যাটাগরি, তারিখ ও দিন (০-৩৬৫০) ঠিকভাবে দিন"));
                return;
            }
            SharedPreferences prefs = getSharedPreferences("docs", 0);
            Set<String> mine = new HashSet<>(prefs.getStringSet("cats", new HashSet<>()));
            mine.add(c);
            prefs.edit().putStringSet("cats", mine).apply();
            int id = o.optInt("id", (int) (System.currentTimeMillis() / 1000));
            picked = null;
            try {
                put(id, new JSONObject().put("id", id).put("name", n).put("date", end[0].toString()).put("cat", c)
                        .put("number", number.getText().toString().trim()).put("note", note.getText().toString().trim())
                        .put("lead", before).put("time", time[0]).put("alarm", ring.isChecked()).put("stage", 0));
            } catch (JSONException e) { return; }
            dialog.dismiss();
            CheckJob.check(this);
        });
    }

    // value == null হলে মুছে ফেলে
    private void put(int id, JSONObject value) {
        JSONArray a = Store.load(this);
        int i = 0;
        while (i < a.length() && a.optJSONObject(i).optInt("id") != id) i++;
        if (value == null) a.remove(i);
        else try { a.put(i, value); } catch (JSONException ignored) { }
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(id);
        Store.save(this, a);
        Alarms.cancel(this, id);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(-id);
        Alarms.sync(this);
        refresh();
    }

    private void shareList() {
        JSONArray a = Store.load(this);
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            JSONObject d = a.optJSONObject(i);
            s.append(d.optString("name")).append(": ").append(nice(LocalDate.parse(d.optString("date")))).append(Alarms.label(d)).append('\n');
        }
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, s.toString()), L.t("তালিকা শেয়ার করুন")));
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private int color(int id) { return getResources().getColor(id); }
    private String nice(LocalDate d) {
        return new java.text.SimpleDateFormat("d MMMM yyyy", L.locale())
                .format(new GregorianCalendar(d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).getTime());
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout.LayoutParams margins(int x, int y) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(x), dp(y), dp(x), dp(y));
        return p;
    }
    private Drawable round(int fill, int radius) { return new Deco(fill, dp(radius) * 0.6f, dp(1), false); }
    private TextView text(String s, int size, int c, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(c);
        if (bold) t.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        else t.setTypeface(Typeface.SERIF);
        t.setPadding(0, dp(2), 0, dp(2));
        return t;
    }
    private Button button(String s, int fill, int ink) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false); b.setTextColor(ink); b.setTextSize(15);
        b.setBackground(round(fill, 16));
        return b;
    }
    private EditText field(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint); e.setText(value); e.setTextSize(15);
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setBackground(round(0x18808080, 14));
        return e;
    }
    private Spinner spinner(String[] items, int selected) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items));
        s.setSelection(selected);
        return s;
    }
}
