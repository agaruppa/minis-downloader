package com.tachibana.downloader.ui.adddownload;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.BaseAlertDialog;
import com.tachibana.downloader.ui.BatteryOptimizationDialog;
import com.tachibana.downloader.ui.FragmentCallback;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;

/* loaded from: classes3.dex */
public class AddDownloadActivity extends AppCompatActivity implements FragmentCallback {
    private static final String TAG_BATTERY_DIALOG = "battery_dialog";
    private static final String TAG_DOWNLOAD_DIALOG = "add_download_dialog";
    public static final String TAG_INIT_PARAMS = "init_params";
    private AddDownloadDialog addDownloadDialog;
    private BatteryOptimizationDialog batteryDialog;
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    private CompositeDisposable disposables = new CompositeDisposable();
    private SettingsRepository pref;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        setTheme(Utils.getAppTheme(getApplicationContext()));
        super.onCreate(savedInstanceState);
        this.pref = RepositoryHelper.getSettingsRepository(getApplicationContext());
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) new ViewModelProvider(this).get(BaseAlertDialog.SharedViewModel.class);
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        AddDownloadDialog addDownloadDialog = (AddDownloadDialog) supportFragmentManager.findFragmentByTag(TAG_DOWNLOAD_DIALOG);
        this.addDownloadDialog = addDownloadDialog;
        if (addDownloadDialog == null) {
            Intent intent = getIntent();
            AddInitParams addInitParams = intent != null ? (AddInitParams) intent.getParcelableExtra(TAG_INIT_PARAMS) : null;
            if (addInitParams == null) {
                addInitParams = new AddInitParams();
            }
            fillInitParams(addInitParams);
            AddDownloadDialog newInstance = AddDownloadDialog.newInstance(addInitParams);
            this.addDownloadDialog = newInstance;
            newInstance.show(supportFragmentManager, TAG_DOWNLOAD_DIALOG);
        }
        this.batteryDialog = (BatteryOptimizationDialog) supportFragmentManager.findFragmentByTag(TAG_BATTERY_DIALOG);
        if (Utils.shouldShowBatteryOptimizationDialog(this)) {
            showBatteryOptimizationDialog();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        subscribeAlertDialog();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.adddownload.AddDownloadActivity$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                AddDownloadActivity.this.lambda$subscribeAlertDialog$0((BaseAlertDialog.Event) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeAlertDialog$0(BaseAlertDialog.Event event) throws Exception {
        if (event.dialogTag != null && event.dialogTag.equals(TAG_BATTERY_DIALOG)) {
            if (event.type != BaseAlertDialog.EventType.DIALOG_SHOWN) {
                this.batteryDialog.dismiss();
                this.pref.askDisableBatteryOptimization(false);
            }
            if (event.type == BaseAlertDialog.EventType.POSITIVE_BUTTON_CLICKED) {
                Utils.requestDisableBatteryOptimization(this);
            }
        }
    }

    private void fillInitParams(AddInitParams params) {
        SettingsRepository settingsRepository = RepositoryHelper.getSettingsRepository(getApplicationContext());
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        if (params.url == null) {
            params.url = getUrlFromIntent();
        }
        if (params.dirPath == null) {
            String saveDownloadsIn = settingsRepository.saveDownloadsIn();
            if (saveDownloadsIn != null && !saveDownloadsIn.isEmpty()) {
                params.dirPath = Uri.parse(saveDownloadsIn);
            }
        }
        if (params.retry == null) {
            params.retry = Boolean.valueOf(defaultSharedPreferences.getBoolean(getString(R.string.add_download_retry_flag), true));
        }
        if (params.replaceFile == null) {
            params.replaceFile = Boolean.valueOf(defaultSharedPreferences.getBoolean(getString(R.string.add_download_replace_file_flag), false));
        }
        if (params.unmeteredConnectionsOnly == null) {
            params.unmeteredConnectionsOnly = Boolean.valueOf(defaultSharedPreferences.getBoolean(getString(R.string.add_download_unmetered_only_flag), false));
        }
        if (params.numPieces == null) {
            params.numPieces = Integer.valueOf(defaultSharedPreferences.getInt(getString(R.string.add_download_num_pieces), 1));
        }
        if (params.uncompressArchive == null) {
            params.uncompressArchive = Boolean.valueOf(defaultSharedPreferences.getBoolean(getString(R.string.add_download_uncompress_archive_flag), false));
        }
    }

    private String getUrlFromIntent() {
        Intent intent = getIntent();
        if (intent == null) {
            return null;
        }
        if (intent.getData() != null) {
            return intent.getData().toString();
        }
        return intent.getStringExtra("android.intent.extra.TEXT");
    }

    private void showBatteryOptimizationDialog() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        if (supportFragmentManager.findFragmentByTag(TAG_BATTERY_DIALOG) == null) {
            this.batteryDialog = BatteryOptimizationDialog.newInstance();
            FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
            beginTransaction.add(this.batteryDialog, TAG_BATTERY_DIALOG);
            beginTransaction.commitAllowingStateLoss();
        }
    }

    @Override // com.tachibana.downloader.ui.FragmentCallback
    public void fragmentFinished(Intent intent, FragmentCallback.ResultCode code) {
        finish();
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        this.addDownloadDialog.onBackPressed();
    }
}
