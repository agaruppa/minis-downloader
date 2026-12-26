package com.tachibana.downloader.core.model.data;

import java.util.UUID;

/* loaded from: classes3.dex */
public class DownloadResult {
    public UUID infoId;
    public Status status;

    public enum Status {
        FINISHED,
        PAUSED,
        STOPPED
    }

    public DownloadResult(UUID infoId, Status status) {
        this.infoId = infoId;
        this.status = status;
    }
}
