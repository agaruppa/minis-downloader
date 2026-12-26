package com.tachibana.downloader.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.control.ControlApi;
import com.tachibana.downloader.control.ControlHttpServer;
import com.tachibana.downloader.control.ControlPrefs;
import com.tachibana.downloader.core.utils.Utils$$ExternalSyntheticApiModelOutline0;
import com.tachibana.downloader.ui.main.MainActivity;
import java.io.IOException;

/* loaded from: classes3.dex */
public class ControlService extends Service {
    public static final String ACTION_RELOAD = "com.tachibana.downloader.service.ControlService.ACTION_RELOAD";
    public static final String ACTION_START = "com.tachibana.downloader.service.ControlService.ACTION_START";
    public static final String ACTION_STOP = "com.tachibana.downloader.service.ControlService.ACTION_STOP";
    private static final String CONTROL_NOTIFY_CHAN_ID = "com.tachibana.downloader.CONTROL_NOTIFY_CHAN";
    private static final int FOREGROUND_NOTIFICATION_ID = 3;
    private static final String TAG = "ControlService";
    private ControlPrefs controlPrefs;
    private ControlHttpServer server;
    private static volatile boolean sRunning = false;

    public static boolean isServerRunning() {
        return sRunning;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    public static void start(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context applicationContext = context.getApplicationContext();
            Intent intent = new Intent(applicationContext, (Class<?>) ControlService.class);
            intent.setAction(ACTION_START);
            if (Build.VERSION.SDK_INT >= 26) {
                applicationContext.startForegroundService(intent);
            } else {
                applicationContext.startService(intent);
            }
        } catch (Throwable th) {
            Log.w(TAG, "Unable to start control service: " + th);
        }
    }

    public static void stop(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context applicationContext = context.getApplicationContext();
            Intent intent = new Intent(applicationContext, (Class<?>) ControlService.class);
            intent.setAction(ACTION_STOP);
            sRunning = false;
            applicationContext.stopService(new Intent(applicationContext, (Class<?>) ControlService.class));
        } catch (Throwable th) {
            Log.w(TAG, "Unable to stop control service: " + th);
        }
    }

    public static void reload(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context applicationContext = context.getApplicationContext();
            Intent intent = new Intent(applicationContext, (Class<?>) ControlService.class);
            intent.setAction(ACTION_RELOAD);
            if (Build.VERSION.SDK_INT >= 26) {
                applicationContext.startForegroundService(intent);
            } else {
                applicationContext.startService(intent);
            }
        } catch (Throwable th) {
            Log.w(TAG, "Unable to reload control service: " + th);
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.controlPrefs = new ControlPrefs(this);
        makeForegroundNotify();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopServer();
            stopForeground(true);
            stopSelf();
            return 2;
        }
        if (ACTION_RELOAD.equals(action)) {
            stopServer();
        }
        makeForegroundNotify();
        startServerIfNeeded();
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        stopServer();
        super.onDestroy();
    }

    private void startServerIfNeeded() {
        if (!this.controlPrefs.isEnabled()) {
            stopServer();
            return;
        }
        int port = this.controlPrefs.getPort();
        ControlHttpServer controlHttpServer = this.server;
        if (controlHttpServer != null && controlHttpServer.isRunning() && this.server.getPort() == port) {
            return;
        }
        stopServer();
        try {
            ControlHttpServer controlHttpServer2 = new ControlHttpServer(this.controlPrefs.getToken(), new ControlApi(getApplicationContext()));
            controlHttpServer2.start(port);
            this.server = controlHttpServer2;
            sRunning = true;
        } catch (IOException e) {
            Log.e(TAG, "Unable to start control server on port " + port + ": " + Log.getStackTraceString(e));
            this.server = null;
        }
    }

    private void stopServer() {
        ControlHttpServer controlHttpServer = this.server;
        this.server = null;
        sRunning = false;
        if (controlHttpServer != null) {
            controlHttpServer.stop();
        }
    }

    private void makeForegroundNotify() {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (Build.VERSION.SDK_INT >= 26) {
            Utils$$ExternalSyntheticApiModelOutline0.m();
            NotificationChannel m = Utils$$ExternalSyntheticApiModelOutline0.m(CONTROL_NOTIFY_CHAN_ID, getString(R.string.control_notification_channel), 2);
            m.setShowBadge(false);
            notificationManager.createNotificationChannel(m);
        }
        Intent intent = new Intent(getApplicationContext(), (Class<?>) MainActivity.class);
        intent.setAction("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.LAUNCHER");
        intent.addFlags(335544320);
        Notification build = new NotificationCompat.Builder(getApplicationContext(), CONTROL_NOTIFY_CHAN_ID).setSmallIcon(R.drawable.ic_app_notification).setContentIntent(PendingIntent.getActivity(getApplicationContext(), 0, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728)).setContentTitle(getString(R.string.control_notification_title)).setContentText("127.0.0.1:" + this.controlPrefs.getPort()).setPriority(-1).setOnlyAlertOnce(true).setOngoing(true).setWhen(System.currentTimeMillis()).build();
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(3, build, 1073741824);
            } else if (Build.VERSION.SDK_INT >= 29) {
                startForeground(3, build, 1);
            } else {
                startForeground(3, build);
            }
        } catch (Throwable th) {
            Log.w(TAG, "startForeground failed, running as plain service", th);
        }
    }
}
