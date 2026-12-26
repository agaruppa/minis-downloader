package com.tachibana.downloader.core.model;

import android.content.Context;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.service.GetAndRunDownloadWorker;
import com.tachibana.downloader.service.RescheduleAllWorker;
import com.tachibana.downloader.service.RestoreDownloadsWorker;
import com.tachibana.downloader.service.RunAllWorker;
import com.tachibana.downloader.service.RunDownloadWorker;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/* loaded from: classes3.dex */
public class DownloadScheduler {
    private static final int RETRY_FIRST_DELAY = 30;
    private static final String TAG = "DownloadScheduler";
    public static final String TAG_WORK_GET_AND_RUN_TYPE = "get_and_run";
    public static final String TAG_WORK_RESCHEDULE_TYPE = "reschedule";
    public static final String TAG_WORK_RESTORE_DOWNLOADS_TYPE = "restore_downloads";
    public static final String TAG_WORK_RUN_ALL_TYPE = "run_all";
    public static final String TAG_WORK_RUN_TYPE = "run";
    private static final Random random = new Random();

    public static void run(Context appContext, DownloadInfo info) {
        String downloadTag = getDownloadTag(info.id);
        WorkManager.getInstance(appContext).enqueueUniqueWork(downloadTag, ExistingWorkPolicy.REPLACE, new OneTimeWorkRequest.Builder(RunDownloadWorker.class).setInputData(new Data.Builder().putString("id", info.id.toString()).build()).setConstraints(getConstraints(appContext, info)).setInitialDelay(getInitialDelay(info), TimeUnit.MILLISECONDS).addTag(TAG_WORK_RUN_TYPE).addTag(downloadTag).build());
    }

    public static void run(Context appContext, UUID id) {
        WorkManager.getInstance(appContext).enqueue(new OneTimeWorkRequest.Builder(GetAndRunDownloadWorker.class).setInputData(new Data.Builder().putString("id", id.toString()).build()).addTag(TAG_WORK_GET_AND_RUN_TYPE).build());
    }

    public static void undone(Context context, DownloadInfo info) {
        WorkManager.getInstance(context).cancelAllWorkByTag(getDownloadTag(info.id));
    }

    public static void rescheduleAll(Context appContext) {
        WorkManager.getInstance(appContext).enqueue(new OneTimeWorkRequest.Builder(RescheduleAllWorker.class).addTag(TAG_WORK_RESCHEDULE_TYPE).build());
    }

    public static void runAll(Context appContext, boolean ignorePaused) {
        WorkManager.getInstance(appContext).enqueue(new OneTimeWorkRequest.Builder(RunAllWorker.class).setInputData(new Data.Builder().putBoolean(RunAllWorker.TAG_IGNORE_PAUSED, ignorePaused).build()).addTag(TAG_WORK_RUN_ALL_TYPE).build());
    }

    public static void restoreDownloads(Context appContext) {
        WorkManager.getInstance(appContext).enqueue(new OneTimeWorkRequest.Builder(RestoreDownloadsWorker.class).addTag(TAG_WORK_RESTORE_DOWNLOADS_TYPE).build());
    }

    public static String getDownloadTag(UUID downloadId) {
        return "run:" + downloadId;
    }

    public static String extractDownloadIdFromTag(String tag) {
        return tag.substring(tag.indexOf(":") + 1);
    }

    private static Constraints getConstraints(Context context, DownloadInfo info) {
        SettingsRepository settingsRepository = RepositoryHelper.getSettingsRepository(context);
        NetworkType networkType = NetworkType.CONNECTED;
        boolean onlyCharging = settingsRepository.onlyCharging();
        boolean batteryControl = settingsRepository.batteryControl();
        if (settingsRepository.enableRoaming()) {
            networkType = NetworkType.NOT_ROAMING;
        }
        if ((info != null && info.unmeteredConnectionsOnly) || settingsRepository.unmeteredConnectionsOnly()) {
            networkType = NetworkType.UNMETERED;
        }
        return new Constraints.Builder().setRequiredNetworkType(networkType).setRequiresCharging(onlyCharging).setRequiresBatteryNotLow(batteryControl).build();
    }

    private static long getInitialDelay(DownloadInfo info) {
        long fuzzDelay;
        if (info.statusCode != 194) {
            return 0L;
        }
        long currentTimeMillis = System.currentTimeMillis();
        if (info.retryAfter > 0) {
            fuzzDelay = info.lastModify + fuzzDelay(info.retryAfter);
        } else {
            fuzzDelay = fuzzDelay((1 << (info.numFailed - 1)) * WorkRequest.DEFAULT_BACKOFF_DELAY_MILLIS) + info.lastModify;
        }
        return Math.max(0L, fuzzDelay - currentTimeMillis);
    }

    private static long fuzzDelay(long delay) {
        return delay + random.nextInt((int) (delay / 2));
    }
}
