package com.tachibana.downloader.ui.main;

import android.os.Bundle;
import com.tachibana.downloader.core.filter.DownloadFilter;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.ui.main.DownloadListAdapter;

/* loaded from: classes3.dex */
public class QueuedDownloadsFragment extends DownloadsFragment implements DownloadListAdapter.QueueClickListener {
    private static final String TAG = "QueuedDownloadsFragment";

    public static QueuedDownloadsFragment newInstance() {
        QueuedDownloadsFragment queuedDownloadsFragment = new QueuedDownloadsFragment();
        queuedDownloadsFragment.setArguments(new Bundle());
        return queuedDownloadsFragment;
    }

    public QueuedDownloadsFragment() {
        super(new DownloadFilter() { // from class: com.tachibana.downloader.ui.main.QueuedDownloadsFragment$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return QueuedDownloadsFragment.lambda$new$0(infoAndPieces);
            }
        });
    }

    static /* synthetic */ boolean lambda$new$0(InfoAndPieces infoAndPieces) throws Exception {
        int statusCode = infoAndPieces.info.statusCode;
        return !StatusCode.isStatusCompleted(statusCode) && !StatusCode.isStatusRemoved(statusCode);
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        subscribeAdapter();
    }

    @Override // com.tachibana.downloader.ui.main.DownloadsFragment, com.tachibana.downloader.ui.main.DownloadListAdapter.ClickListener
    public void onItemClicked(DownloadItem item) {
        showDetailsDialog(item.info.id);
    }

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.QueueClickListener
    public void onItemPauseClicked(DownloadItem item) {
        this.viewModel.pauseResumeDownload(item.info);
    }

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.QueueClickListener
    public void onItemCancelClicked(DownloadItem item) {
        this.viewModel.deleteDownload(item.info, true);
    }
}
