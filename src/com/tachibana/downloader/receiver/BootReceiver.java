package com.tachibana.downloader.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.tachibana.downloader.control.ControlPrefs;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.service.ControlService;

/* loaded from: classes3.dex */
public class BootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals("android.intent.action.BOOT_COMPLETED")) {
            if (RepositoryHelper.getSettingsRepository(context.getApplicationContext()).autostart()) {
                DownloadEngine.getInstance(context.getApplicationContext()).restoreDownloads();
            }
            try {
                if (new ControlPrefs(context.getApplicationContext()).isEnabled()) {
                    ControlService.start(context.getApplicationContext());
                }
            } catch (Throwable th) {
                Log.w("BootReceiver", "control service start failed", th);
            }
        }
    }
}
