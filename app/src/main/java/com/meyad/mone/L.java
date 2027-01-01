package com.meyad.mone;

import android.content.Context;
import java.util.*;

class L {
    static boolean en;
    private static final Map<String, String> EN = new HashMap<>();
    static void load(Context c) { en = c.getSharedPreferences("docs", 0).getBoolean("en", false); }
    static String t(String bn) { return en && EN.containsKey(bn) ? EN.get(bn) : bn; }
    static Locale locale() { return en ? Locale.ENGLISH : new Locale("bn", "BD"); }
    static {
        EN.put("নির্ধারিত সময় হয়েছে", "It's time");
        EN.put("☰ আরও", "☰ More");
        EN.put("তালিকা শেয়ার করুন", "Share list");
        EN.put("অ্যালার্ম পরীক্ষা করুন", "Test alarm");
        EN.put("অ্যালার্ম পরীক্ষা", "Alarm test");
        EN.put("রিংটোন ও নোটিফিকেশন সেটিং", "Ringtone and notification settings");
        EN.put("⏰ সময় (ঐচ্ছিক)", "⏰ Time (optional)");
        EN.put("সময় মুছতে বোতামটি চেপে ধরুন", "Long-press the button to clear the time");
        EN.put("মেয়াদ অ্যালার্ম", "Expiry alarm");
        EN.put("🔔 অ্যালার্ম রিংটোন বাজবে", "🔔 Ring an alarm tone");
        EN.put("মেয়াদ শেষ হয়েছে ", "Expired ");
        EN.put(" দিন আগে", " days ago");
        EN.put("আজই মেয়াদ শেষ", "Expires today");
        EN.put("আর ", "");
        EN.put(" দিন বাকি", " days left");
        EN.put("মেয়াদ রিমাইন্ডার", "Expiry reminders");
        EN.put("। রিনিউ করুন।", ". Please renew.");
        EN.put("মেয়াদ মনে", "Meyad Mone");
        EN.put("অ্যাপ সম্পর্কে", "About");
        EN.put("মেয়াদ মনে ৭.০", "Meyad Mone 7.0");
        EN.put("ডেভেলপার ও মালিক: Jisan Molla\n\n© 2027 Jisan Molla", "Developer and owner: Jisan Molla\n\n© 2027 Jisan Molla");
        EN.put("ঠিক আছে", "OK");
        EN.put("🔍 নাম বা নম্বর দিয়ে খুঁজুন", "🔍 Search by name or number");
        EN.put("ব্যাকআপ", "Backup");
        EN.put("ব্যাকআপ পাঠান / সেভ করুন", "Send / save backup");
        EN.put("ব্যাকআপ ফাইল থেকে ফেরত আনুন", "Restore from backup file");
        EN.put("+ নতুন ডকুমেন্ট", "+ Add document");
        EN.put("বর্তমান তালিকা বদলে ব্যাকআপের তালিকা আনবেন?", "Replace the current list with the backup?");
        EN.put("হ্যাঁ", "Yes");
        EN.put("না", "No");
        EN.put("ব্যাকআপ ফাইলটি পড়া যায়নি", "Could not read the backup file");
        EN.put("মোট", "Total");
        EN.put("শীঘ্রই শেষ", "Expiring");
        EN.put("মেয়াদ শেষ", "Expired");
        EN.put("আপনার ডকুমেন্ট ও প্যাকের মেয়াদ এক জায়গায় রাখুন", "Keep all your expiry dates in one place");
        EN.put("⏳ সবচেয়ে কাছের মেয়াদ\n", "⏳ Next to expire\n");
        EN.put("সব ক্যাটাগরি", "All categories");
        EN.put("🗂️\nএখনো কোনো ডকুমেন্ট নেই\nনিচের বোতাম চেপে প্রথমটি যোগ করুন", "🗂️\nNo documents yet\nTap the button below to add one");
        EN.put("এখানে কিছু পাওয়া যায়নি", "Nothing found");
        EN.put("আজ\nশেষ", "Ends\ntoday");
        EN.put("\nদিন আগে", "\ndays ago");
        EN.put("\nদিন বাকি", "\ndays left");
        EN.put("\nনম্বর: ", "\nNumber: ");
        EN.put("\nমেয়াদ: ", "\nExpires: ");
        EN.put("সম্পাদনা / রিনিউ", "Edit / renew");
        EN.put("ক্যালেন্ডারে দিন", "Add to calendar");
        EN.put(" এর মেয়াদ শেষ", " expires");
        EN.put("ক্যালেন্ডার অ্যাপ পাওয়া যায়নি", "No calendar app found");
        EN.put("মুছুন", "Delete");
        EN.put("এটি মুছে ফেলবেন?", "Delete this item?");
        EN.put("নতুন ক্যাটাগরির নাম লিখুন", "New category name");
        EN.put("নাম (যেমন: আমার পাসপোর্ট)", "Name (e.g. My passport)");
        EN.put("নম্বর (ঐচ্ছিক)", "Number (optional)");
        EN.put("নোট (ঐচ্ছিক)", "Note (optional)");
        EN.put("কত দিন আগে থেকে মনে করাবে", "Days before expiry");
        EN.put("📅 মেয়াদ শেষের তারিখ", "📅 Expiry date");
        EN.put("৭ দিন", "7 days");
        EN.put("৩০ দিন", "30 days");
        EN.put("১ বছর", "1 year");
        EN.put("অথবা আজ থেকে মেয়াদ:", "Or valid from today for:");
        EN.put("রিমাইন্ডার শুরু হবে (দিন আগে):", "Start reminding (days before):");
        EN.put("নতুন যোগ করুন", "Add new");
        EN.put("সম্পাদনা", "Edit");
        EN.put("সেভ করুন", "Save");
        EN.put("বাতিল", "Cancel");
        EN.put("নাম, ক্যাটাগরি, তারিখ ও দিন (০-৩৬৫০) ঠিকভাবে দিন", "Enter name, category, date and days (0-3650)");
        EN.put("🛂 পাসপোর্ট", "🛂 Passport");
        EN.put("🚗 ড্রাইভিং লাইসেন্স", "🚗 Driving licence");
        EN.put("📋 গাড়ির কাগজ", "📋 Vehicle papers");
        EN.put("✈️ ভিসা", "✈️ Visa");
        EN.put("🛡️ বীমা", "🛡️ Insurance");
        EN.put("🏢 ট্রেড লাইসেন্স", "🏢 Trade licence");
        EN.put("📄 অন্যান্য", "📄 Other");
        EN.put("📶 MB / ইন্টারনেট প্যাক", "📶 MB / Internet pack");
        EN.put("📱 টপ-আপ / সিম মেয়াদ", "📱 Top-up / SIM validity");
        EN.put("➕ নতুন ক্যাটাগরি", "➕ New category");
    }
}
