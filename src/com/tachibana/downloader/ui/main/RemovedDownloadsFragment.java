package com.tachibana.downloader.ui.main;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.filter.DownloadFilter;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.ui.main.DownloadListAdapter;

/* DM 2.0: вкладка «Удалённые» — мягко удалённые загрузки */
public class RemovedDownloadsFragment extends DownloadsFragment implements DownloadListAdapter.RemovedClickListener {
    private static final String TAG = "RemovedDownloadsFragment";

    public static RemovedDownloadsFragment newInstance() {
        RemovedDownloadsFragment removedDownloadsFragment = new RemovedDownloadsFragment();
        removedDownloadsFragment.setArguments(new Bundle());
        return removedDownloadsFragment;
    }

    public RemovedDownloadsFragment() {
        super(new DownloadFilter() { // from class: com.tachibana.downloader.ui.main.RemovedDownloadsFragment.1
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return StatusCode.isStatusRemoved(infoAndPieces.info.statusCode);
            }
        });
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View onCreateView = super.onCreateView(layoutInflater, viewGroup, bundle);
        if (this.binding != null) {
            this.binding.emptyViewDownloadListTitle.setText(R.string.removed_list_empty);
            this.binding.emptyViewDownloadListHint.setText(R.string.removed_list_empty_hint);
        }
        return onCreateView;
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        subscribeAdapter();
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, com.tachibana.downloader.ui.main.DownloadListAdapter.ClickListener
    public void onItemClicked(DownloadItem downloadItem) {
    }

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.RemovedClickListener
    public void onItemRetryClicked(DownloadItem downloadItem) {
        if (downloadItem == null || downloadItem.info == null) {
            return;
        }
        if (TextUtils.isEmpty(downloadItem.info.url)) {
            if (getContext() != null) {
                Toast.makeText(getContext(), R.string.removed_no_url, Toast.LENGTH_SHORT).show();
            }
            return;
        }
        this.viewModel.retryRemovedDownload(downloadItem.info);
    }

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.RemovedClickListener
    public void onItemRemoveClicked(DownloadItem downloadItem) {
        if (downloadItem == null || downloadItem.info == null) {
            return;
        }
        this.viewModel.removeRemovedDownload(downloadItem.info);
    }
}
