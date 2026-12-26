package com.tachibana.downloader.core.model;

import java.util.UUID;

/* loaded from: classes3.dex */
public abstract class DownloadEngineListener {
    public void onApplyingParams(UUID id) {
    }

    public void onDownloadsCompleted() {
    }

    public void onParamsApplied(UUID id, String name, Throwable e) {
    }
}
