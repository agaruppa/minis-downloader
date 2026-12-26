package com.tachibana.downloader.core.model;

import com.tachibana.downloader.core.model.data.DownloadResult;
import java.util.concurrent.Callable;

/* loaded from: classes3.dex */
interface DownloadThread extends Callable<DownloadResult> {
    boolean isRunning();

    void requestPause();

    void requestStop();
}
