package com.tachibana.downloader.service;

import android.content.Context;
import androidx.work.ListenableWorker;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.DownloadScheduler;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.storage.DataRepository;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/* loaded from: classes3.dex */
public class RescheduleAllWorker extends Worker {
    public RescheduleAllWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override // androidx.work.Worker
    public ListenableWorker.Result doWork() {
        String str;
        String str2;
        Context applicationContext = getApplicationContext();
        DataRepository dataRepository = RepositoryHelper.getDataRepository(applicationContext);
        try {
            for (WorkInfo workInfo : WorkManager.getInstance(applicationContext).getWorkInfosByTag(DownloadScheduler.TAG_WORK_RUN_TYPE).get()) {
                if (!workInfo.getState().isFinished()) {
                    Iterator<String> it = workInfo.getTags().iterator();
                    while (true) {
                        str = null;
                        if (!it.hasNext()) {
                            str2 = null;
                            break;
                        }
                        str2 = it.next();
                        if (!str2.equals(DownloadScheduler.TAG_WORK_RUN_TYPE) && str2.startsWith(DownloadScheduler.TAG_WORK_RUN_TYPE)) {
                            break;
                        }
                    }
                    if (str2 != null) {
                        str = DownloadScheduler.extractDownloadIdFromTag(str2);
                    }
                    if (str != null) {
                        try {
                            DownloadInfo infoById = dataRepository.getInfoById(UUID.fromString(str));
                            if (infoById != null) {
                                DownloadScheduler.run(applicationContext, infoById);
                            }
                        } catch (Exception unused) {
                        }
                    }
                }
            }
        } catch (InterruptedException | ExecutionException unused2) {
        }
        return ListenableWorker.Result.success();
    }
}
