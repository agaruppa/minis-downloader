package com.tachibana.downloader;

import android.util.Log;
import androidx.multidex.MultiDexApplication;
import com.google.android.material.color.DynamicColors;
import com.tachibana.downloader.control.ControlPrefs;
import com.tachibana.downloader.core.DownloadNotifier;
import com.tachibana.downloader.service.ControlService;
import com.tachibana.downloader.ui.errorreport.ErrorReportActivity;
import java.lang.Thread;
import org.acra.ACRA;
import org.acra.config.CoreConfigurationBuilder;
import org.acra.config.DialogConfigurationBuilder;
import org.acra.config.MailSenderConfigurationBuilder;
import org.acra.data.StringFormat;

/* loaded from: classes3.dex */
public class MainApplication extends MultiDexApplication {
    public static final String TAG = "MainApplication";

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
        CoreConfigurationBuilder coreConfigurationBuilder = new CoreConfigurationBuilder();
        coreConfigurationBuilder.withBuildConfigClass(BuildConfig.class).withReportFormat(StringFormat.JSON);
        coreConfigurationBuilder.withPluginConfigurations(
                new MailSenderConfigurationBuilder().withMailTo("").withEnabled(false).build(),
                new DialogConfigurationBuilder().withEnabled(false).withReportDialogClass(ErrorReportActivity.class).build());
        if (Thread.getDefaultUncaughtExceptionHandler() == null) {
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.tachibana.downloader.MainApplication$$ExternalSyntheticLambda0
                @Override // java.lang.Thread.UncaughtExceptionHandler
                public final void uncaughtException(Thread thread, Throwable th) {
                    Log.e(MainApplication.TAG, "Uncaught exception in " + thread + ": " + Log.getStackTraceString(th));
                }
            });
        }
        dumpAndPurgeAcraReports();
        try {
            ACRA.init(this, coreConfigurationBuilder);
        } catch (Throwable th) {
            Log.w(TAG, "ACRA init failed: " + Log.getStackTraceString(th));
        }
        final Thread.UncaughtExceptionHandler acraHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.tachibana.downloader.MainApplication.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(Thread thread, Throwable th) {
                Log.e(MainApplication.TAG, "Uncaught exception in " + thread + ": " + Log.getStackTraceString(th));
                if (acraHandler != null) {
                    acraHandler.uncaughtException(thread, th);
                }
            }
        });
        DownloadNotifier downloadNotifier = DownloadNotifier.getInstance(this);
        downloadNotifier.makeNotifyChans();
        downloadNotifier.startUpdate();
        try {
            if (new ControlPrefs(this).isEnabled()) {
                ControlService.start(this);
            }
        } catch (Throwable th) {
            Log.w(TAG, "Unable to start control service: " + Log.getStackTraceString(th));
        }
    }

    /* Диагностика: выгрузить содержимое отчётов ACRA в logcat и удалить их,
       чтобы диалог «The app error occurred» не блокировал запуск. */
    private void dumpAndPurgeAcraReports() {
        String[] dirs = new String[]{"ACRA-unapproved", "ACRA-approved"};
        for (int d = 0; d < dirs.length; d++) {
            try {
                java.io.File dir = getDir(dirs[d], android.content.Context.MODE_PRIVATE);
                java.io.File[] files = dir.listFiles();
                if (files == null) {
                    continue;
                }
                for (int i = 0; i < files.length; i++) {
                    java.io.File file = files[i];
                    if (!file.isFile()) {
                        continue;
                    }
                    try {
                        byte[] buf = new byte[(int) file.length()];
                        java.io.FileInputStream in = new java.io.FileInputStream(file);
                        int n = 0;
                        try {
                            n = in.read(buf);
                        } finally {
                            in.close();
                        }
                        Log.e("DMReport", dirs[d] + "/" + file.getName() + ": " + new String(buf, 0, Math.max(n, 0), "UTF-8"));
                    } catch (Throwable th) {
                        Log.e("DMReport", "unable to read " + file, th);
                    }
                    file.delete();
                }
            } catch (Throwable th) {
                Log.e("DMReport", "unable to scan " + dirs[d], th);
            }
        }
    }
}
