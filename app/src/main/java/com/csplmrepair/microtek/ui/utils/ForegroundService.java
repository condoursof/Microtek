package com.csplmrepair.microtek.ui.utils;

import static android.app.PendingIntent.FLAG_MUTABLE;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.MainActivity;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;


public class ForegroundService extends Service {
    public static final String MESSAGE_STATUS = "message_status";
    private static final String CHANNEL_ID = "ForegroundServiceChannel";
    public static int notify = 1000 * 900;
    private PendingIntent alarmIntent;
    Intent notificationIntent;
    String input = "";

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("inputExtra")) {
            input = intent.getStringExtra("inputExtra");
        } else {
            input = "";
        }
        createNotificationChannel();
        notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,
                0, notificationIntent, FLAG_MUTABLE);


        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("GPS Location Tracking")
                .setContentText(input)
                .setOngoing(true)
                .setAutoCancel(false)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSmallIcon(R.drawable.ic_location)
                .setContentIntent(pendingIntent)
                .build();

        final WorkManager mWorkManager = WorkManager.getInstance();
        final PeriodicWorkRequest mRequest
                = new PeriodicWorkRequest.Builder(NotificationWorker.class, 10, TimeUnit.MINUTES)
                .build();
        mWorkManager.enqueueUniquePeriodicWork("LocationData", ExistingPeriodicWorkPolicy.KEEP, mRequest);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForeground(1, notification);
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }


}
