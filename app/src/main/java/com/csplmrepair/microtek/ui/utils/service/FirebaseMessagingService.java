package com.csplmrepair.microtek.ui.utils.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.media.RingtoneManager;
import android.net.Uri;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.csplmrepair.microtek.R;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Random;

public class FirebaseMessagingService extends com.google.firebase.messaging.FirebaseMessagingService {

    private static String TAG = "PUSHNOTIFICATION";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        if (remoteMessage.getNotification().getBody() != null) {
            Log.d(TAG, "onMessageReceived: " + remoteMessage.getNotification().getBody());
            Log.d(TAG, "onMessageReceived: " + remoteMessage.getNotification().getTitle());
            Log.d(TAG, "onMessageReceived: " + remoteMessage.getNotification().getClickAction());
            Random rand = new Random();
            int rand_int = rand.nextInt(999999);
            showNotification(remoteMessage.getNotification().getBody(), this, remoteMessage.getNotification().getTitle(),
                    rand_int);
        }
    }

    public static void showNotification(String msg, Context context, String type, int id) {

        NotificationManager mNotifyManager;
        NotificationCompat.Builder mBuilder;
        mNotifyManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(type,
                    type,
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("YOUR_NOTIFICATION_CHANNEL_DISCRIPTION");
            mNotifyManager.createNotificationChannel(channel);
        }
        mBuilder = new NotificationCompat.Builder(context, type);
        final Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        /*if (type.equalsIgnoreCase("Offers")) {
            Intent notificationIntent = new Intent(context, ShoppingActivity.class);
            notificationIntent.putExtra("Offers", "Offers");
            TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
            stackBuilder.addNextIntentWithParentStack(notificationIntent);
            notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            *//*PendingIntent intent = PendingIntent.getActivity(context, 0,
                    notificationIntent, 0);*//*
            PendingIntent intent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setContentIntent(intent);
        } else if (type.equalsIgnoreCase("PO Status")) {

            *//*if (!NotificationUtils.isAppIsInBackground(context)) {
                // app is in foreground, broadcast the push message
                String[] order = msg.split(" ");
                Intent pushNotification = new Intent(Config.PUSH_NOTIFICATION);
                pushNotification.putExtra("OrderNo", order[2]);
                pushNotification.putExtra("message", order[2]);
                LocalBroadcastManager.getInstance(context).sendBroadcast(pushNotification);
            } else {*//*
            //This document CAUSR001PO9 is Rejected
            Intent notificationIntent = new Intent(context, ShoppingActivity.class);
            String[] order = msg.split(" ");
            notificationIntent.putExtra("Orderno", order[2]);
            notificationIntent.putExtra("message", order[2]);
            Log.d("TAG", "onMessageReceived: " + order[2]);
                *//*Intent ntent = new Intent();
                ntent.putExtra("OrderNo", order[2]);
                LocalBroadcastManager.getInstance(context).sendBroadcast(ntent);*//*
            //sendBroadcast(intent);
            TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
            stackBuilder.addNextIntentWithParentStack(notificationIntent);
            notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            *//*PendingIntent intent = PendingIntent.getActivity(context, 0,
                    notificationIntent, 0);*//*
            PendingIntent intent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setContentIntent(intent);
            //}
        }*/

        //notification.setLatestEventInfo(context, title, message, intent);

       /* mBuilder.setContentTitle("Microtek Care")*/
        mBuilder.setContentTitle("Microtek")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                .setContentText(msg)
                .setSound(defaultSoundUri)
                .setAutoCancel(true)
                .setSmallIcon(R.drawable.logo)
                .setColor(15953697)
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.drawable.logo));
        mBuilder.build().flags |= Notification.FLAG_AUTO_CANCEL;
        mNotifyManager.notify(id, mBuilder.build());
    }

}
