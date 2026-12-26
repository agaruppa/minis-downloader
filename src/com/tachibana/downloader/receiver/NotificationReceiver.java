package com.tachibana.downloader.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.service.DownloadService;
import com.tachibana.downloader.ui.main.MainActivity;

/* loaded from: classes3.dex */
public class NotificationReceiver extends BroadcastReceiver {
    public static final String NOTIFY_ACTION_CANCEL = "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_CANCEL";
    public static final String NOTIFY_ACTION_PAUSE_ALL = "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_PAUSE_ALL";
    public static final String NOTIFY_ACTION_PAUSE_RESUME = "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_PAUSE_RESUME";
    public static final String NOTIFY_ACTION_REPORT_APPLYING_PARAMS_ERROR = "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_REPORT_APPLYING_PARAMS_ERROR";
    public static final String NOTIFY_ACTION_RESUME_ALL = "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_RESUME_ALL";
    public static final String NOTIFY_ACTION_SHUTDOWN_APP = "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_SHUTDOWN_APP";
    public static final String TAG_ERR = "err";
    public static final String TAG_ID = "id";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) {
            return;
        }
        action.hashCode();
        switch (action) {
            case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_CANCEL":
                Intent intent2 = new Intent(context.getApplicationContext(), (Class<?>) DownloadService.class);
                intent2.setAction(NOTIFY_ACTION_CANCEL);
                intent2.putExtra("id", intent.getSerializableExtra("id"));
                context.startService(intent2);
                break;
            case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_PAUSE_RESUME":
                Intent intent3 = new Intent(context.getApplicationContext(), (Class<?>) DownloadService.class);
                intent3.setAction(NOTIFY_ACTION_PAUSE_RESUME);
                intent3.putExtra("id", intent.getSerializableExtra("id"));
                context.startService(intent3);
                break;
            case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_REPORT_APPLYING_PARAMS_ERROR":
                Throwable th = (Throwable) intent.getSerializableExtra("err");
                if (th != null) {
                    Utils.reportError(th, null);
                    break;
                }
                break;
            case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_SHUTDOWN_APP":
                Intent intent4 = new Intent(context.getApplicationContext(), (Class<?>) MainActivity.class);
                intent4.addFlags(335544320);
                intent4.setAction(NOTIFY_ACTION_SHUTDOWN_APP);
                context.startActivity(intent4);
                Intent intent5 = new Intent(context.getApplicationContext(), (Class<?>) DownloadService.class);
                intent5.setAction(NOTIFY_ACTION_SHUTDOWN_APP);
                context.startService(intent5);
                break;
            case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_PAUSE_ALL":
                Intent intent6 = new Intent(context.getApplicationContext(), (Class<?>) DownloadService.class);
                intent6.setAction(NOTIFY_ACTION_PAUSE_ALL);
                context.startService(intent6);
                break;
            case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_RESUME_ALL":
                Intent intent7 = new Intent(context.getApplicationContext(), (Class<?>) DownloadService.class);
                intent7.setAction(NOTIFY_ACTION_RESUME_ALL);
                context.startService(intent7);
                break;
        }
    }
}
