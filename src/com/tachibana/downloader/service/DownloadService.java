package com.tachibana.downloader.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.DownloadNotifier;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.ChangeableParams;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.core.model.DownloadEngineListener;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.receiver.NotificationReceiver;
import com.tachibana.downloader.ui.main.MainActivity;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import java.util.UUID;

/* loaded from: classes3.dex */
public class DownloadService extends Service {
    public static final String ACTION_CHANGE_PARAMS = "com.tachibana.downloader.service.ACTION_CHANGE_PARAMS";
    public static final String ACTION_RUN_DOWNLOAD = "com.tachibana.downloader.service.ACTION_RUN_DOWNLOAD";
    public static final String ACTION_SHUTDOWN = "com.tachibana.downloader.service.DownloadService.ACTION_SHUTDOWN";
    private static final int APPLYING_PARAMS_NOTIFICATION_ID = 2;
    private static final int FOREGROUND_NOTIFICATION_ID = 1;
    private static final String TAG = "DownloadService";
    public static final String TAG_DOWNLOAD_ID = "download_id";
    public static final String TAG_PARAMS = "params";
    private boolean downloadsApplyingParams;
    private DownloadEngine engine;
    private NotificationCompat.Builder foregroundNotify;
    private boolean isAlreadyRunning;
    private NotificationManager notifyManager;
    private SettingsRepository pref;
    private PowerManager.WakeLock wakeLock;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final DownloadEngineListener listener = new DownloadEngineListener() { // from class: com.tachibana.downloader.service.DownloadService.1
        @Override // com.tachibana.downloader.core.model.DownloadEngineListener
        public void onDownloadsCompleted() {
            if (DownloadService.this.checkStopService()) {
                DownloadService.this.stopService();
            }
        }

        @Override // com.tachibana.downloader.core.model.DownloadEngineListener
        public void onApplyingParams(UUID id) {
            DownloadService.this.downloadsApplyingParams = true;
            DownloadService.this.makeApplyingParamsNotify();
        }

        @Override // com.tachibana.downloader.core.model.DownloadEngineListener
        public void onParamsApplied(UUID id, String name, Throwable e) {
            DownloadService.this.downloadsApplyingParams = false;
            DownloadService.this.makeApplyingParamsNotify();
            if (e != null && name != null) {
                DownloadService.this.makeApplyingParamsErrorNotify(id, name, e);
            }
            if (DownloadService.this.checkStopService()) {
                DownloadService.this.stopService();
            }
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.notifyManager = (NotificationManager) getSystemService("notification");
        this.pref = RepositoryHelper.getSettingsRepository(getApplicationContext());
        this.engine = DownloadEngine.getInstance(getApplicationContext());
        makeForegroundNotify();
    }

    private void init() {
        String str = TAG;
        Log.i(str, "Start " + str);
        this.disposables.add(this.pref.observeSettingsChanged().subscribe(new Consumer() { // from class: com.tachibana.downloader.service.DownloadService$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                DownloadService.this.handleSettingsChanged((String) obj);
            }
        }));
        setKeepCpuAwake(this.pref.cpuDoNotSleep());
        this.engine.addListener(this.listener);
        makeForegroundNotify();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkStopService() {
        if (this.downloadsApplyingParams) {
            return false;
        }
        return !this.engine.hasActiveDownloads();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopService() {
        this.disposables.clear();
        this.engine.removeListener(this.listener);
        this.isAlreadyRunning = false;
        setKeepCpuAwake(false);
        stopForeground(true);
        stopSelf();
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        String str = TAG;
        Log.i(str, "Stop " + str);
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
        DownloadEngine downloadEngine = this.engine;
        if (downloadEngine != null) {
            downloadEngine.stopDownloads();
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        DownloadEngine downloadEngine;
        DownloadEngine downloadEngine2;
        DownloadEngine downloadEngine3;
        DownloadEngine downloadEngine4;
        super.onStartCommand(intent, flags, startId);
        if (!this.isAlreadyRunning) {
            this.isAlreadyRunning = true;
            init();
            if (intent == null || intent.getAction() == null) {
                this.engine.restoreDownloads();
            }
        }
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            action.hashCode();
            switch (action) {
                case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_CANCEL":
                    UUID uuid = (UUID) intent.getSerializableExtra("id");
                    if (uuid != null && (downloadEngine = this.engine) != null) {
                        downloadEngine.deleteDownloads(true, uuid);
                        break;
                    }
                    break;
                case "com.tachibana.downloader.service.ACTION_CHANGE_PARAMS":
                    UUID uuid2 = (UUID) intent.getSerializableExtra(TAG_DOWNLOAD_ID);
                    ChangeableParams changeableParams = (ChangeableParams) intent.getParcelableExtra(TAG_PARAMS);
                    if (uuid2 != null && changeableParams != null) {
                        this.downloadsApplyingParams = true;
                        makeApplyingParamsNotify();
                        this.engine.doChangeParams(uuid2, changeableParams);
                        break;
                    }
                    break;
                case "com.tachibana.downloader.service.ACTION_RUN_DOWNLOAD":
                    UUID uuid3 = (UUID) intent.getSerializableExtra(TAG_DOWNLOAD_ID);
                    if (uuid3 != null && (downloadEngine2 = this.engine) != null) {
                        downloadEngine2.doRunDownload(uuid3);
                        break;
                    }
                    break;
                case "com.tachibana.downloader.service.DownloadService.ACTION_SHUTDOWN":
                case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_SHUTDOWN_APP":
                    DownloadEngine downloadEngine5 = this.engine;
                    if (downloadEngine5 != null) {
                        downloadEngine5.stopDownloads();
                    }
                    if (!this.downloadsApplyingParams && ((downloadEngine3 = this.engine) == null || !downloadEngine3.hasActiveDownloads())) {
                        stopService();
                    }
                    return 2;
                case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_PAUSE_RESUME":
                    UUID uuid4 = (UUID) intent.getSerializableExtra("id");
                    if (uuid4 != null && (downloadEngine4 = this.engine) != null) {
                        downloadEngine4.pauseResumeDownload(uuid4);
                        break;
                    }
                    break;
                case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_PAUSE_ALL":
                    DownloadEngine downloadEngine6 = this.engine;
                    if (downloadEngine6 != null) {
                        downloadEngine6.pauseAllDownloads();
                        break;
                    }
                    break;
                case "com.tachibana.downloader.receiver.NotificationReceiver.NOTIFY_ACTION_RESUME_ALL":
                    DownloadEngine downloadEngine7 = this.engine;
                    if (downloadEngine7 != null) {
                        downloadEngine7.resumeDownloads(false);
                        break;
                    }
                    break;
            }
        }
        return 1;
    }

    private void setKeepCpuAwake(boolean enable) {
        if (enable) {
            if (this.wakeLock == null) {
                this.wakeLock = ((PowerManager) getSystemService("power")).newWakeLock(1, TAG);
            }
            if (this.wakeLock.isHeld()) {
                return;
            }
            this.wakeLock.acquire();
            return;
        }
        PowerManager.WakeLock wakeLock = this.wakeLock;
        if (wakeLock != null && wakeLock.isHeld()) {
            this.wakeLock.release();
        }
    }

    private void makeForegroundNotify() {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) MainActivity.class);
        intent.setAction("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.LAUNCHER");
        intent.addFlags(335544320);
        NotificationCompat.Builder when = new NotificationCompat.Builder(getApplicationContext(), DownloadNotifier.FOREGROUND_NOTIFY_CHAN_ID).setSmallIcon(R.drawable.ic_app_notification).setContentIntent(PendingIntent.getActivity(getApplicationContext(), 0, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728)).setContentTitle(getString(R.string.app_running_in_the_background)).setWhen(System.currentTimeMillis());
        this.foregroundNotify = when;
        when.addAction(makePauseAllAction());
        this.foregroundNotify.addAction(makeResumeAllAction());
        this.foregroundNotify.addAction(makeShutdownAction());
        this.foregroundNotify.setCategory("progress");
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(1, this.foregroundNotify.build(), 1073741824);
            } else {
                startForeground(1, this.foregroundNotify.build());
            }
        } catch (Throwable th) {
            Log.w(TAG, "startForeground failed: " + th);
        }
    }

    private NotificationCompat.Action makePauseAllAction() {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) NotificationReceiver.class);
        intent.setAction(NotificationReceiver.NOTIFY_ACTION_PAUSE_ALL);
        return new NotificationCompat.Action.Builder(R.drawable.ic_pause_white_24dp, getString(R.string.pause_all), PendingIntent.getBroadcast(getApplicationContext(), 0, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728)).build();
    }

    private NotificationCompat.Action makeResumeAllAction() {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) NotificationReceiver.class);
        intent.setAction(NotificationReceiver.NOTIFY_ACTION_RESUME_ALL);
        return new NotificationCompat.Action.Builder(R.drawable.ic_play_arrow_white_24dp, getString(R.string.resume_all), PendingIntent.getBroadcast(getApplicationContext(), 0, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728)).build();
    }

    private NotificationCompat.Action makeShutdownAction() {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) NotificationReceiver.class);
        intent.setAction(NotificationReceiver.NOTIFY_ACTION_SHUTDOWN_APP);
        return new NotificationCompat.Action.Builder(R.drawable.ic_power_white_24dp, getString(R.string.shutdown), PendingIntent.getBroadcast(getApplicationContext(), 0, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728)).build();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeApplyingParamsNotify() {
        if (!this.downloadsApplyingParams) {
            this.notifyManager.cancel(2);
            return;
        }
        NotificationCompat.Builder when = new NotificationCompat.Builder(getApplicationContext(), DownloadNotifier.DEFAULT_NOTIFY_CHAN_ID).setContentTitle(getString(R.string.applying_params_title)).setTicker(getString(R.string.applying_params_title)).setContentText(getString(R.string.applying_params_for_downloads)).setSmallIcon(R.drawable.ic_warning_white_24dp).setAutoCancel(false).setOnlyAlertOnce(true).setOngoing(true).setWhen(System.currentTimeMillis());
        when.setCategory(NotificationCompat.CATEGORY_STATUS);
        this.notifyManager.notify(2, when.build());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeApplyingParamsErrorNotify(UUID id, String name, Throwable e) {
        String string = getString(R.string.applying_params_error_title, new Object[]{name});
        NotificationCompat.Builder when = new NotificationCompat.Builder(getApplicationContext(), DownloadNotifier.DEFAULT_NOTIFY_CHAN_ID).setContentTitle(string).setTicker(string).setContentText(e.toString()).setSmallIcon(R.drawable.ic_error_white_24dp).setAutoCancel(true).setOngoing(false).setWhen(System.currentTimeMillis());
        when.setCategory("err");
        when.addAction(makeReportAction(e));
        this.notifyManager.notify(id.hashCode(), when.build());
    }

    private NotificationCompat.Action makeReportAction(Throwable e) {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) NotificationReceiver.class);
        intent.setAction(NotificationReceiver.NOTIFY_ACTION_REPORT_APPLYING_PARAMS_ERROR);
        intent.putExtra("err", e);
        return new NotificationCompat.Action.Builder(R.drawable.ic_send_white_24dp, getString(R.string.report), PendingIntent.getBroadcast(getApplicationContext(), 0, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728)).build();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSettingsChanged(String key) {
        if (key.equals(getString(R.string.pref_key_cpu_do_not_sleep))) {
            setKeepCpuAwake(this.pref.cpuDoNotSleep());
        }
    }
}
