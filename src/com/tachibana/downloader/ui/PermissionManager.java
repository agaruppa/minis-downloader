package com.tachibana.downloader.ui;

import android.content.Context;
import android.os.Build;
import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.utils.Utils;
import java.util.ArrayList;
import java.util.Map;

/* loaded from: classes3.dex */
public class PermissionManager {
    private final Context appContext;
    private ActivityResultLauncher<String[]> permissions;
    private SettingsRepository pref;

    public interface Callback {
        void onNotificationResult(boolean isGranted, boolean shouldRequestNotificationPermission);

        void onStorageResult(boolean isGranted, boolean shouldRequestStoragePermission);
    }

    public PermissionManager(final ComponentActivity activity, final Callback callback) {
        Context applicationContext = activity.getApplicationContext();
        this.appContext = applicationContext;
        this.pref = RepositoryHelper.getSettingsRepository(applicationContext);
        this.permissions = activity.registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.PermissionManager$$ExternalSyntheticLambda0
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                PermissionManager.this.lambda$new$0(callback, activity, (Map) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(Callback callback, ComponentActivity componentActivity, Map map) {
        Boolean bool;
        Boolean bool2 = (Boolean) map.get("android.permission.WRITE_EXTERNAL_STORAGE");
        if (bool2 == null) {
            /* 29: на Android 10+ WRITE_EXTERNAL_STORAGE не запрашивается (maxSdkVersion=28) */
            bool2 = Boolean.valueOf(Build.VERSION.SDK_INT >= 29);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            bool = (Boolean) map.get("android.permission.POST_NOTIFICATIONS");
        } else {
            bool = true;
        }
        if (bool2 != null) {
            callback.onStorageResult(bool2.booleanValue(), Utils.shouldRequestStoragePermission(componentActivity));
        }
        if (bool != null) {
            callback.onNotificationResult(bool.booleanValue(), this.pref.askNotificationPermission());
        }
    }

    public void requestPermissions() {
        ArrayList arrayList = new ArrayList();
        /* 29: доступ «ко всем файлам» и WRITE_EXTERNAL_STORAGE на Android 10+ не нужны —
           загрузки идут в папку, выбранную через системный SAF-диалог. */
        if (Build.VERSION.SDK_INT <= 28) {
            arrayList.add("android.permission.WRITE_EXTERNAL_STORAGE");
        }
        if (Build.VERSION.SDK_INT >= 33 && this.pref.askNotificationPermission()) {
            arrayList.add("android.permission.POST_NOTIFICATIONS");
        }
        if (arrayList.isEmpty()) {
            return;
        }
        this.permissions.launch((String[]) arrayList.toArray(new String[0]));
    }

    public void setDoNotAskNotifications(boolean doNotAsk) {
        if (Build.VERSION.SDK_INT >= 33) {
            this.pref.askNotificationPermission(!doNotAsk);
        }
    }

    public boolean checkStoragePermissions() {
        if (Build.VERSION.SDK_INT >= 29) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this.appContext, "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    public boolean checkNotificationsPermissions() {
        return Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(this.appContext, "android.permission.POST_NOTIFICATIONS") == 0;
    }

    public boolean checkPermissions() {
        return checkStoragePermissions() && checkNotificationsPermissions();
    }
}
