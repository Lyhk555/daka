package com.ly.daka;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** 闹钟到点：弹通知；顺手把明天的同一个时段排上 */
public class ReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "daka_remind";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        // 开机/重装后闹钟会清空，重排一次
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) {
            ReminderScheduler.reschedule(ctx);
            return;
        }

        String name = intent.getStringExtra("name");
        String time = intent.getStringExtra("time");
        String meds = intent.getStringExtra("meds");
        int index = intent.getIntExtra("index", 0);
        if (name == null || name.isEmpty()) name = "吃药";

        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "吃药提醒", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("按你设置的时间提醒吃药");
            ch.enableVibration(true);
            ch.setVibrationPattern(new long[]{0, 300, 150, 300});
            nm.createNotificationChannel(ch);
        }

        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content = PendingIntent.getActivity(ctx, 1000, open,
                Build.VERSION.SDK_INT >= 23
                        ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                        : PendingIntent.FLAG_UPDATE_CURRENT);

        String title = "该吃药了 · " + name + (time == null || time.isEmpty() ? "" : " " + time);
        String text = (meds == null || meds.isEmpty()) ? "点开完成打卡" : meds;

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(ctx, CHANNEL_ID)
                : new Notification.Builder(ctx);

        b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(content)
                .setPriority(Notification.PRIORITY_HIGH);

        nm.notify(index + 1, b.build());

        // 排明天的同一时段
        ReminderScheduler.reschedule(ctx);
    }
}
