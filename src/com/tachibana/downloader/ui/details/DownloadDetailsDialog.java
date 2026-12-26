package com.tachibana.downloader.ui.details;

import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.Formatter;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.exception.FileAlreadyExistsException;
import com.tachibana.downloader.core.exception.FreeSpaceException;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.system.FileSystemContracts;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.databinding.DialogDownloadDetailsBinding;
import com.tachibana.downloader.ui.BaseAlertDialog;
import com.tachibana.downloader.ui.ClipboardDialog;
import com.tachibana.downloader.ui.adddownload.AddDownloadActivity;
import com.tachibana.downloader.ui.adddownload.AddInitParams;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import java.util.UUID;

/* loaded from: classes3.dex */
public class DownloadDetailsDialog extends DialogFragment {
    private static final String TAG = "DownloadDetailsDialog";
    private static final String TAG_CHECKSUM_CLIPBOARD_DIALOG = "checksum_clipboard_dialog";
    private static final String TAG_CUR_CLIPBOARD_TAG = "cur_clipboard_tag";
    private static final String TAG_ID = "id";
    private static final String TAG_OPEN_DIR_ERROR_DIALOG = "open_dir_error_dialog";
    private static final String TAG_REPLACE_FILE_DIALOG = "replace_file_dialog";
    private static final String TAG_URL_CLIPBOARD_DIALOG = "url_clipboard_dialog";
    private AppCompatActivity activity;
    private AlertDialog alert;
    private DialogDownloadDetailsBinding binding;
    private ClipboardDialog clipboardDialog;
    private ClipboardDialog.SharedViewModel clipboardViewModel;
    private String curClipboardTag;
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    private DownloadDetailsViewModel viewModel;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final ClipboardManager.OnPrimaryClipChangedListener clipListener = new ClipboardManager.OnPrimaryClipChangedListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda3
        @Override // android.content.ClipboardManager.OnPrimaryClipChangedListener
        public final void onPrimaryClipChanged() {
            DownloadDetailsDialog.this.switchClipboardButton();
        }
    };
    private final ViewTreeObserver.OnWindowFocusChangeListener onFocusChanged = new ViewTreeObserver.OnWindowFocusChangeListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda4
        @Override // android.view.ViewTreeObserver.OnWindowFocusChangeListener
        public final void onWindowFocusChanged(boolean z) {
            DownloadDetailsDialog.this.lambda$new$4(z);
        }
    };
    final ActivityResultLauncher<Uri> chooseDir = registerForActivityResult(new FileSystemContracts.OpenDirectory(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda5
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            DownloadDetailsDialog.this.lambda$new$12((Uri) obj);
        }
    });

    public static DownloadDetailsDialog newInstance(UUID downloadId) {
        DownloadDetailsDialog downloadDetailsDialog = new DownloadDetailsDialog();
        Bundle bundle = new Bundle();
        bundle.putSerializable("id", downloadId);
        downloadDetailsDialog.setArguments(bundle);
        return downloadDetailsDialog;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity) {
            this.activity = (AppCompatActivity) context;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        getDialog().setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnKeyListener
            public final boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                boolean lambda$onResume$0;
                lambda$onResume$0 = DownloadDetailsDialog.this.lambda$onResume$0(dialogInterface, i, keyEvent);
                return lambda$onResume$0;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onResume$0(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        if (keyEvent.getAction() != 0) {
            return true;
        }
        onBackPressed();
        return true;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        unsubscribeClipboardManager();
        this.disposables.clear();
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        observeDownload();
        subscribeAlertDialog();
        subscribeClipboardManager();
    }

    private void observeDownload() {
        final UUID uuid = (UUID) getArguments().getSerializable("id");
        this.disposables.add(this.viewModel.observeInfoAndPieces(uuid).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda11
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadDetailsDialog.this.lambda$observeDownload$1((InfoAndPieces) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda12
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                Log.e(DownloadDetailsDialog.TAG, "Getting info " + uuid + " error: " + Log.getStackTraceString((Throwable) obj));
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$observeDownload$1(InfoAndPieces infoAndPieces) throws Exception {
        if (infoAndPieces == null) {
            finish();
        } else {
            this.viewModel.updateInfo(infoAndPieces);
        }
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda13
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                DownloadDetailsDialog.this.handleAlertDialogEvent((BaseAlertDialog.Event) obj);
            }
        }));
        this.disposables.add(this.clipboardViewModel.observeSelectedItem().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda14
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadDetailsDialog.this.lambda$subscribeAlertDialog$3((ClipboardDialog.Item) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeAlertDialog$3(ClipboardDialog.Item item) throws Exception {
        String str = item.dialogTag;
        str.hashCode();
        if (str.equals(TAG_CHECKSUM_CLIPBOARD_DIALOG)) {
            handleChecksumClipItem(item.str);
        } else if (str.equals(TAG_URL_CLIPBOARD_DIALOG)) {
            handleUrlClipItem(item.str);
        }
    }

    private void subscribeClipboardManager() {
        ((ClipboardManager) this.activity.getSystemService("clipboard")).addPrimaryClipChangedListener(this.clipListener);
    }

    private void unsubscribeClipboardManager() {
        ((ClipboardManager) this.activity.getSystemService("clipboard")).removePrimaryClipChangedListener(this.clipListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchClipboardButton() {
        this.viewModel.showClipboardButton.set(Utils.getClipData(this.activity.getApplicationContext()) != null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$4(boolean z) {
        switchClipboardButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAlertDialogEvent(BaseAlertDialog.Event event) {
        if (event.dialogTag != null && event.dialogTag.equals(TAG_REPLACE_FILE_DIALOG) && event.type == BaseAlertDialog.EventType.POSITIVE_BUTTON_CLICKED) {
            applyChangedParams(true);
        }
    }

    private void handleUrlClipItem(String item) {
        if (TextUtils.isEmpty(item)) {
            return;
        }
        this.viewModel.mutableParams.setUrl(item);
    }

    private void handleChecksumClipItem(String item) {
        if (TextUtils.isEmpty(item)) {
            return;
        }
        this.viewModel.mutableParams.setChecksum(item);
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.viewModel = (DownloadDetailsViewModel) new ViewModelProvider(this).get(DownloadDetailsViewModel.class);
        ViewModelProvider viewModelProvider = new ViewModelProvider(this.activity);
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) viewModelProvider.get(BaseAlertDialog.SharedViewModel.class);
        this.clipboardViewModel = (ClipboardDialog.SharedViewModel) viewModelProvider.get(ClipboardDialog.SharedViewModel.class);
    }

    @Override // androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (this.activity == null) {
            this.activity = (AppCompatActivity) getActivity();
        }
        if (savedInstanceState != null) {
            this.curClipboardTag = savedInstanceState.getString(TAG_CUR_CLIPBOARD_TAG);
        }
        this.clipboardDialog = (ClipboardDialog) getChildFragmentManager().findFragmentByTag(this.curClipboardTag);
        DialogDownloadDetailsBinding dialogDownloadDetailsBinding = (DialogDownloadDetailsBinding) DataBindingUtil.inflate(LayoutInflater.from(this.activity), R.layout.dialog_download_details, null, false);
        this.binding = dialogDownloadDetailsBinding;
        dialogDownloadDetailsBinding.setViewModel(this.viewModel);
        initLayoutView();
        this.binding.getRoot().getViewTreeObserver().addOnWindowFocusChangeListener(this.onFocusChanged);
        return this.alert;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding.getRoot().getViewTreeObserver().removeOnWindowFocusChangeListener(this.onFocusChanged);
        super.onDestroyView();
    }

    private void initLayoutView() {
        this.binding.link.addTextChangedListener(new TextWatcher() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                DownloadDetailsDialog.this.binding.layoutLink.setErrorEnabled(false);
                DownloadDetailsDialog.this.binding.layoutLink.setError(null);
            }
        });
        this.binding.name.addTextChangedListener(new TextWatcher() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                DownloadDetailsDialog.this.binding.layoutName.setErrorEnabled(false);
                DownloadDetailsDialog.this.binding.layoutName.setError(null);
            }
        });
        this.binding.checksum.addTextChangedListener(new TextWatcher() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                DownloadDetailsDialog.this.checkChecksumField(s);
            }
        });
        this.binding.folderChooserButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DownloadDetailsDialog.this.lambda$initLayoutView$5(view);
            }
        });
        this.binding.urlClipboardButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DownloadDetailsDialog.this.lambda$initLayoutView$6(view);
            }
        });
        this.binding.checksumClipboardButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DownloadDetailsDialog.this.lambda$initLayoutView$7(view);
            }
        });
        switchClipboardButton();
        initAlertDialog(this.binding.getRoot());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initLayoutView$5(View view) {
        this.chooseDir.launch(this.viewModel.mutableParams.getDirPath());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initLayoutView$6(View view) {
        showClipboardDialog(TAG_URL_CLIPBOARD_DIALOG);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initLayoutView$7(View view) {
        showClipboardDialog(TAG_CHECKSUM_CLIPBOARD_DIALOG);
    }

    private void initAlertDialog(View view) {
        AlertDialog create = new AlertDialog.Builder(this.activity).setTitle(R.string.download_details).setPositiveButton(R.string.close, (DialogInterface.OnClickListener) null).setNegativeButton(R.string.apply, (DialogInterface.OnClickListener) null).setNeutralButton(R.string.redownload, (DialogInterface.OnClickListener) null).setView(view).create();
        this.alert = create;
        create.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                DownloadDetailsDialog.this.lambda$initAlertDialog$11(dialogInterface);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAlertDialog$11(DialogInterface dialogInterface) {
        Button button = this.alert.getButton(-1);
        Button button2 = this.alert.getButton(-2);
        Button button3 = this.alert.getButton(-3);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DownloadDetailsDialog.this.lambda$initAlertDialog$8(view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DownloadDetailsDialog.this.lambda$initAlertDialog$9(view);
            }
        });
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsDialog$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DownloadDetailsDialog.this.lambda$initAlertDialog$10(view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAlertDialog$8(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAlertDialog$9(View view) {
        applyChangedParams(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAlertDialog$10(View view) {
        showAddDownloadDialog();
    }

    private void showAddDownloadDialog() {
        DownloadInfo downloadInfo = this.viewModel.info.getDownloadInfo();
        if (downloadInfo == null) {
            return;
        }
        AddInitParams addInitParams = new AddInitParams();
        addInitParams.url = downloadInfo.url;
        addInitParams.dirPath = downloadInfo.dirPath;
        addInitParams.fileName = downloadInfo.fileName;
        addInitParams.description = downloadInfo.description;
        addInitParams.userAgent = downloadInfo.userAgent;
        addInitParams.unmeteredConnectionsOnly = Boolean.valueOf(downloadInfo.unmeteredConnectionsOnly);
        addInitParams.retry = Boolean.valueOf(downloadInfo.retry);
        addInitParams.replaceFile = true;
        Intent intent = new Intent(this.activity, (Class<?>) AddDownloadActivity.class);
        intent.putExtra(AddDownloadActivity.TAG_INIT_PARAMS, addInitParams);
        startActivity(intent);
        finish();
    }

    private void applyChangedParams(boolean checkFileExists) {
        if (checkUrlField(this.binding.link.getText()) && checkNameField(this.binding.name.getText())) {
            try {
                if (this.viewModel.applyChangedParams(checkFileExists)) {
                    finish();
                }
            } catch (FileAlreadyExistsException unused) {
                showReplaceFileDialog();
            } catch (FreeSpaceException unused2) {
                showFreeSpaceErrorToast();
            }
        }
    }

    private boolean checkUrlField(Editable s) {
        if (s == null) {
            return false;
        }
        if (TextUtils.isEmpty(s)) {
            this.binding.layoutLink.setErrorEnabled(true);
            this.binding.layoutLink.setError(getString(R.string.download_error_empty_link));
            this.binding.layoutLink.requestFocus();
            return false;
        }
        this.binding.layoutLink.setErrorEnabled(false);
        this.binding.layoutLink.setError(null);
        return true;
    }

    private boolean checkNameField(Editable s) {
        if (s == null) {
            return false;
        }
        if (TextUtils.isEmpty(s)) {
            this.binding.layoutName.setErrorEnabled(true);
            this.binding.layoutName.setError(getString(R.string.download_error_empty_name));
            this.binding.layoutName.requestFocus();
            return false;
        }
        if (!this.viewModel.fs.isValidFatFilename(s.toString())) {
            this.binding.layoutName.setErrorEnabled(true);
            this.binding.layoutName.setError(getString(R.string.download_error_name_is_not_correct, this.viewModel.fs.buildValidFatFilename(s.toString())));
            this.binding.layoutName.requestFocus();
            return false;
        }
        this.binding.layoutName.setErrorEnabled(false);
        this.binding.layoutName.setError(null);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkChecksumField(Editable s) {
        if (!TextUtils.isEmpty(s) && !this.viewModel.isChecksumValid(s.toString())) {
            this.binding.layoutChecksum.setErrorEnabled(true);
            this.binding.layoutChecksum.setError(getString(R.string.error_invalid_checksum));
            this.binding.layoutChecksum.requestFocus();
        } else {
            this.binding.layoutChecksum.setErrorEnabled(false);
            this.binding.layoutChecksum.setError(null);
        }
    }

    private void showFreeSpaceErrorToast() {
        DownloadInfo downloadInfo = this.viewModel.info.getDownloadInfo();
        if (downloadInfo == null) {
            return;
        }
        String formatFileSize = Formatter.formatFileSize(this.activity, downloadInfo.totalBytes);
        Toast.makeText(this.activity.getApplicationContext(), this.activity.getString(R.string.download_error_no_enough_free_space, new Object[]{Formatter.formatFileSize(this.activity, this.viewModel.info.getStorageFreeSpace()), formatFileSize}), 1).show();
    }

    private void showClipboardDialog(String tag) {
        if (isAdded()) {
            FragmentManager childFragmentManager = getChildFragmentManager();
            if (childFragmentManager.findFragmentByTag(tag) == null) {
                this.curClipboardTag = tag;
                ClipboardDialog newInstance = ClipboardDialog.newInstance();
                this.clipboardDialog = newInstance;
                newInstance.show(childFragmentManager, tag);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$12(Uri uri) {
        if (uri == null) {
            return;
        }
        try {
            this.viewModel.fs.takePermissions(uri);
            this.viewModel.mutableParams.setDirPath(uri);
        } catch (Exception e) {
            Log.e(TAG, "Unable to open directory: " + Log.getStackTraceString(e));
            showOpenDirErrorDialog();
        }
    }

    private void showOpenDirErrorDialog() {
        if (isAdded()) {
            FragmentManager childFragmentManager = getChildFragmentManager();
            if (childFragmentManager.findFragmentByTag(TAG_OPEN_DIR_ERROR_DIALOG) == null) {
                BaseAlertDialog.newInstance(getString(R.string.error), getString(R.string.unable_to_open_folder), 0, getString(R.string.ok), null, null, true).show(childFragmentManager, TAG_OPEN_DIR_ERROR_DIALOG);
            }
        }
    }

    private void showReplaceFileDialog() {
        if (isAdded()) {
            FragmentManager childFragmentManager = getChildFragmentManager();
            if (childFragmentManager.findFragmentByTag(TAG_REPLACE_FILE_DIALOG) == null) {
                BaseAlertDialog.newInstance(getString(R.string.replace_file), getString(R.string.error_file_exists), 0, getString(R.string.yes), getString(R.string.no), null, true).show(childFragmentManager, TAG_REPLACE_FILE_DIALOG);
            }
        }
    }

    private void onBackPressed() {
        finish();
    }

    private void finish() {
        this.alert.dismiss();
    }
}
