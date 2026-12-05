
package com.example.libertiesevents;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class EventReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {


        String title = intent.getStringExtra("eventTitle");

        //  notification manager
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);


        String channelId = "event_reminders";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Event reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            manager.createNotificationChannel(channel);
        }

        // Build
        Notification.Builder notification;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(context, channelId);
        } else {
            notification = new Notification.Builder(context);
        }

        notification
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Event reminder")
                .setContentText(title + " starts in one hour!");

        // Display
        try {
            manager.notify(1, notification.build());
        } catch (SecurityException e) {

        }
    }
}
