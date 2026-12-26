package com.tachibana.downloader.service;

import android.content.Context;
import androidx.work.ListenableWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.DownloadScheduler;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.storage.DataRepository;
import java.util.List;

/* loaded from: classes3.dex */
public class RunAllWorker extends Worker {
    private static final String TAG = "RunAllWorker";
    public static final String TAG_IGNORE_PAUSED = "ignore_paused";

    public RunAllWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override // androidx.work.Worker
    public ListenableWorker.Result doWork() {
        Context applicationContext = getApplicationContext();
        DataRepository dataRepository = RepositoryHelper.getDataRepository(applicationContext);
        boolean z = getInputData().getBoolean(TAG_IGNORE_PAUSED, false);
        List<DownloadInfo> allInfo = dataRepository.getAllInfo();
        if (allInfo.isEmpty()) {
            return ListenableWorker.Result.success();
        }
        for (DownloadInfo downloadInfo : allInfo) {
            if (downloadInfo != null && (downloadInfo.statusCode == 198 || (!z && downloadInfo.statusCode == 197))) {
                DownloadScheduler.run(applicationContext, downloadInfo);
            }
        }
        return ListenableWorker.Result.success();
    }
}
