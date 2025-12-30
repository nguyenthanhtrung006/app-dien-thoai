package com.example.doancuoikyappbandienthoai;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.example.doancuoikyappbandienthoai.FRAGMENT.ThongbaoFragment;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class ThongbaoFB extends FirebaseMessagingService {
    public static  String CHANELL_ID = "FCM_CHANNEL";


    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);
        if(message.getNotification()!=null){
            // hiển thị thông báo
            showNotification(message.getNotification().getTitle(),
                    message.getNotification().getBody()
            );

        }
}

    private void showNotification(String title, String body) {
// truyền đén màn hình mình muon hiện ra
        Intent intent = new Intent(this, MagiamgiaActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(this,111,intent,PendingIntent.FLAG_ONE_SHOT
                | PendingIntent.FLAG_IMMUTABLE);
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this,"FCM_CHANNEL")
                .setContentTitle(title)
                .setContentText(body)
                .setSmallIcon(R.drawable.thongbao)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            NotificationChannel channel = new NotificationChannel(CHANELL_ID,"FCM Notifation ",NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
            //  builder.setChannelId(CHANELL_ID);

        }
        notificationManager.notify(111,builder.build());


    }



    }
