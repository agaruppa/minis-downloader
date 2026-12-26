package com.tachibana.downloader.ui.main;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.filter.DownloadFilter;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.BaseAlertDialog;
import com.tachibana.downloader.ui.adddownload.AddDownloadActivity;
import com.tachibana.downloader.ui.adddownload.AddInitParams;
import com.tachibana.downloader.ui.main.DownloadListAdapter;
import io.reactivex.functions.Consumer;
import java.util.Collections;

/* loaded from: classes3.dex */
public class FinishedDownloadsFragment extends DownloadsFragment implements DownloadListAdapter.FinishClickListener, DownloadListAdapter.ErrorClickListener {
    private static final String TAG = "FinishedDownloadsFragment";
    private static final String TAG_DELETE_DOWNLOAD_DIALOG = "delete_download_dialog";
    private static final String TAG_DOWNLOAD_FOR_DELETION = "download_for_deletion";
    private BaseAlertDialog deleteDownloadDialog;
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    private DownloadInfo downloadForDeletion;

    public static FinishedDownloadsFragment newInstance() {
        FinishedDownloadsFragment finishedDownloadsFragment = new FinishedDownloadsFragment();
        finishedDownloadsFragment.setArguments(new Bundle());
        return finishedDownloadsFragment;
    }

    public FinishedDownloadsFragment() {
        super(new DownloadFilter() { // from class: com.tachibana.downloader.ui.main.FinishedDownloadsFragment$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) {
                boolean isStatusCompleted;
                int statusCode = infoAndPieces.info.statusCode;
                isStatusCompleted = StatusCode.isStatusCompleted(statusCode) && !StatusCode.isStatusRemoved(statusCode);
                return isStatusCompleted;
            }
        });
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        subscribeAdapter();
        subscribeAlertDialog();
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.FinishedDownloadsFragment$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                FinishedDownloadsFragment.this.lambda$subscribeAlertDialog$1((BaseAlertDialog.Event) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeAlertDialog$1(BaseAlertDialog.Event event) throws Exception {
        if (event.dialogTag == null || !event.dialogTag.equals(TAG_DELETE_DOWNLOAD_DIALOG) || this.deleteDownloadDialog == null) {
            return;
        }
        int i = AnonymousClass1.$SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[event.type.ordinal()];
        if (i == 1) {
            Dialog dialog = this.deleteDownloadDialog.getDialog();
            if (dialog != null && this.downloadForDeletion != null) {
                deleteDownload(this.downloadForDeletion, ((CheckBox) dialog.findViewById(R.id.delete_with_file)).isChecked());
            }
        } else if (i != 2) {
            return;
        }
        this.downloadForDeletion = null;
        this.deleteDownloadDialog.dismiss();
    }

    /* renamed from: com.tachibana.downloader.ui.main.FinishedDownloadsFragment$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType;

        static {
            int[] iArr = new int[BaseAlertDialog.EventType.values().length];
            $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType = iArr;
            try {
                iArr[BaseAlertDialog.EventType.POSITIVE_BUTTON_CLICKED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[BaseAlertDialog.EventType.NEGATIVE_BUTTON_CLICKED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (savedInstanceState != null) {
            this.downloadForDeletion = (DownloadInfo) savedInstanceState.getParcelable(TAG_DOWNLOAD_FOR_DELETION);
        }
        this.deleteDownloadDialog = (BaseAlertDialog) getChildFragmentManager().findFragmentByTag(TAG_DELETE_DOWNLOAD_DIALOG);
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) new ViewModelProvider(this.activity).get(BaseAlertDialog.SharedViewModel.class);
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        outState.putParcelable(TAG_DOWNLOAD_FOR_DELETION, this.downloadForDeletion);
        super.onSaveInstanceState(outState);
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, com.tachibana.downloader.ui.main.DownloadListAdapter.ClickListener
    public void onItemClicked(DownloadItem item) {
        Intent createOpenFileIntent = Utils.createOpenFileIntent(this.activity.getApplicationContext(), item.info);
        if (createOpenFileIntent != null) {
            startActivity(Intent.createChooser(createOpenFileIntent, getString(R.string.open_using)));
        } else {
            Toast.makeText(this.activity.getApplicationContext(), getString(R.string.file_not_available), 0).show();
        }
    }

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.FinishClickListener, com.tachibana.downloader.ui.main.DownloadListAdapter.ErrorClickListener
    public void onItemMenuClicked(int menuId, DownloadItem item) {
        switch (menuId) {
            case R.id.delete_menu /* 2131296444 */:
                this.downloadForDeletion = item.info;
                showDeleteDownloadDialog();
                break;
            case R.id.open_details_menu /* 2131296687 */:
                showDetailsDialog(item.info.id);
                break;
            case R.id.redownload_menu /* 2131296727 */:
                showAddDownloadDialog(item.info);
                break;
            case R.id.share_menu /* 2131296796 */:
                shareDownload(item);
                break;
            case R.id.share_url_menu /* 2131296797 */:
                shareUrl(item);
                break;
        }
    }

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.ErrorClickListener
    public void onItemResumeClicked(DownloadItem item) {
        this.viewModel.resumeIfError(item.info);
    }

    private void showDeleteDownloadDialog() {
        if (isAdded()) {
            FragmentManager childFragmentManager = getChildFragmentManager();
            if (childFragmentManager.findFragmentByTag(TAG_DELETE_DOWNLOAD_DIALOG) == null) {
                BaseAlertDialog newInstance = BaseAlertDialog.newInstance(getString(R.string.deleting), getString(R.string.delete_selected_download), R.layout.dialog_delete_downloads, getString(R.string.ok), getString(R.string.cancel), null, false);
                this.deleteDownloadDialog = newInstance;
                newInstance.show(childFragmentManager, TAG_DELETE_DOWNLOAD_DIALOG);
            }
        }
    }

    private void deleteDownload(DownloadInfo info, boolean withFile) {
        this.viewModel.deleteDownload(info, withFile);
    }

    private void shareDownload(DownloadItem item) {
        Intent makeFileShareIntent = Utils.makeFileShareIntent(this.activity.getApplicationContext(), Collections.singletonList(item));
        if (makeFileShareIntent != null) {
            startActivity(Intent.createChooser(makeFileShareIntent, getString(R.string.share_via)));
        } else {
            Toast.makeText(this.activity.getApplicationContext(), getResources().getQuantityString(R.plurals.unable_sharing, 1), 0).show();
        }
    }

    private void shareUrl(DownloadItem item) {
        startActivity(Intent.createChooser(Utils.makeShareUrlIntent(item.info.url), getString(R.string.share_via)));
    }

    private void showAddDownloadDialog(DownloadInfo info) {
        AddInitParams addInitParams = new AddInitParams();
        addInitParams.url = info.url;
        addInitParams.dirPath = info.dirPath;
        addInitParams.fileName = info.fileName;
        addInitParams.description = info.description;
        addInitParams.userAgent = info.userAgent;
        addInitParams.unmeteredConnectionsOnly = Boolean.valueOf(info.unmeteredConnectionsOnly);
        addInitParams.retry = Boolean.valueOf(info.retry);
        addInitParams.replaceFile = true;
        Intent intent = new Intent(this.activity, (Class<?>) AddDownloadActivity.class);
        intent.putExtra(AddDownloadActivity.TAG_INIT_PARAMS, addInitParams);
        startActivity(intent);
    }
}
