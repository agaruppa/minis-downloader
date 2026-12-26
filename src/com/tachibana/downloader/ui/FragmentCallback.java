package com.tachibana.downloader.ui;

import android.content.Intent;

/* loaded from: classes3.dex */
public interface FragmentCallback {
    public static final String TAG = "FragmentCallback";

    public enum ResultCode {
        OK,
        CANCEL,
        BACK
    }

    void fragmentFinished(Intent intent, ResultCode code);
}
