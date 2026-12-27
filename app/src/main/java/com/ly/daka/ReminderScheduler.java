package com.ly.daka;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

/**
 * 把网页里设置的提醒时段排进系统闹钟。
 * 每个时段一个闹钟，触发后由 ReminderReceiver 弹通知，并自动续排第二天。
 */
public class ReminderScheduler {

    public static final String SP = "daka_sp";
    public static final String KEY_SLOTS = "slots";
    public static final String KEY_ENABLED = "enabled";

    /** 网页改了设置就调这个：存下来 + 立刻重排所有闹钟 */
    public static void saveAndSchedule(Context ctx, String slotsJson, boolean enabled) {
        SharedPreferences sp = ctx.getSharedPreferences(SP, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_SLOTS, slotsJson).putBoolean(KEY_ENABLED, enabled).apply();
        reschedule(ctx);
    }

    /** 重排全部闹钟：先清掉旧的，再按当前配置排今天/明天最近的一次 */
    public static void reschedule(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(SP, Context.MODE_PRIVATE);
        boolean enabled = sp.getBoolean(KEY_ENABLED, true);
        String json = sp.getString(KEY_SLOTS, "[]");

        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        for (int i = 0; i < 50; i++) {
            am.cancel(pending(ctx, i, null));
        }
        if (!enabled) return;

        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length() && i < 50; i++) {
                JSONObject o = arr.getJSONObject(i);
                String time = o.optString("time", "");
                if (time.length() < 4) continue;
                String[] hm = time.split(":");
                int hh, mm;
                try {
                    hh = Integer.parseInt(hm[0].trim());
                    mm = Integer.parseInt(hm[1].trim());
                } catch (Exception e) {
                    continue;
                }

                Calendar c = Calendar.getInstance();
                c.set(Calendar.HOUR_OF_DAY, hh);
                c.set(Calendar.MINUTE, mm);
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
                if (c.getTimeInMillis() <= System.currentTimeMillis()) {
                    c.add(Calendar.DAY_OF_MONTH, 1);
                }

                Intent it = new Intent(ctx, ReminderReceiver.class);
                it.putExtra("index", i);
                it.putExtra("name", o.optString("name", "吃药"));
                it.putExtra("time", time);
                it.putExtra("meds", o.optString("medsText", ""));

                PendingIntent pi = pending(ctx, i, it);
                long triggerAt = c.getTimeInMillis();

                boolean exact = true;
                if (Build.VERSION.SDK_INT >= 31) {
                    exact = am.canScheduleExactAlarms();
                }
                if (Build.VERSION.SDK_INT >= 23) {
                    if (exact) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                    } else {
                        // 没有精确闹钟权限就退化成不精确的，晚几分钟但不会漏
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                    }
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static PendingIntent pending(Context ctx, int index, Intent it) {
        if (it == null) it = new Intent(ctx, ReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(ctx, index, it, flags);
    }
}
