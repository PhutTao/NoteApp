package com.example.noteapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "NOTE_APP";

    @Override
    public void onReceive(Context context, Intent intent) {
        String content = intent.getStringExtra("content");
        if (content == null) content = "Đến giờ xem ghi chú";

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("Nhắc nhở ghi chú")
                        .setContentText(content)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true);

        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    // tạo kênh nếu cần (trong Application hoặc NewNote đã có tạoChannel)
}
