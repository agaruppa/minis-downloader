package com.tachibana.downloader.ui.main;

import android.app.Application;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.lifecycle.AndroidViewModel;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.filter.DownloadFilter;
import com.tachibana.downloader.core.filter.DownloadFilterCollection;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.sorting.BaseSorting;
import com.tachibana.downloader.core.sorting.DownloadSorting;
import com.tachibana.downloader.core.sorting.DownloadSortingComparator;
import com.tachibana.downloader.core.storage.DataRepository;
import io.reactivex.Completable;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.Single;
import io.reactivex.functions.Action;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import java.util.List;

/* loaded from: classes3.dex */
public class DownloadsViewModel extends AndroidViewModel {
    private DownloadFilter categoryFilter;
    private DownloadFilter dateAddedFilter;
    private final DownloadEngine engine;
    private final PublishSubject<Boolean> forceSortAndFilter;
    private final DataRepository repo;
    private final DownloadFilter searchFilter;
    private String searchQuery;
    private DownloadSortingComparator sorting;
    private DownloadFilter statusFilter;

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$new$0(InfoAndPieces infoAndPieces) throws Exception {
        if (TextUtils.isEmpty(this.searchQuery)) {
            return true;
        }
        String trim = this.searchQuery.toLowerCase().trim();
        String str = infoAndPieces.info.fileName;
        String str2 = infoAndPieces.info.description;
        return str.toLowerCase().contains(trim) || (str2 != null && str2.toLowerCase().contains(trim));
    }

    public DownloadsViewModel(Application application) {
        super(application);
        this.sorting = new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.none, BaseSorting.Direction.ASC));
        this.categoryFilter = DownloadFilterCollection.all();
        this.statusFilter = DownloadFilterCollection.all();
        this.dateAddedFilter = DownloadFilterCollection.all();
        this.forceSortAndFilter = PublishSubject.create();
        this.searchFilter = new DownloadFilter() { // from class: com.tachibana.downloader.ui.main.DownloadsViewModel$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                boolean lambda$new$0;
                lambda$new$0 = DownloadsViewModel.this.lambda$new$0(infoAndPieces);
                return lambda$new$0;
            }
        };
        this.repo = RepositoryHelper.getDataRepository(application);
        this.engine = DownloadEngine.getInstance(application);
    }

    public Flowable<List<InfoAndPieces>> observerAllInfoAndPieces() {
        return this.repo.observeAllInfoAndPieces();
    }

    public Single<List<InfoAndPieces>> getAllInfoAndPiecesSingle() {
        return this.repo.getAllInfoAndPiecesSingle();
    }

    /* DM 2.0: «Повторить» для удалённой загрузки — новая запись с той же ссылкой */
    public void retryRemovedDownload(final DownloadInfo info) {
        if (info == null || TextUtils.isEmpty(info.url)) {
            return;
        }
        /* DM 2.0 (B8): папка загрузок не выбрана — запись не создаём, просим выбрать папку */
        if (info.dirPath == null) {
            Toast.makeText(getApplication(), getApplication().getString(R.string.saf_folder_dialog_message), Toast.LENGTH_SHORT).show();
            return;
        }
        Completable.fromAction(new Action() { // from class: DownloadsViewModel.retryRemoved
            @Override // io.reactivex.functions.Action
            public void run() throws Exception {
                DownloadsViewModel.this.doRetryRemoved(info);
            }
        }).subscribeOn(Schedulers.io()).subscribe();
    }

    private void doRetryRemoved(DownloadInfo info) {
        if (info.dirPath == null) {
            /* DM 2.0 (B8): страховка — без папки загрузка осталась бы в STATUS_PENDING навсегда */
            return;
        }
        DownloadInfo fresh = new DownloadInfo(info.dirPath, info.url, info.fileName);
        fresh.description = info.description;
        fresh.mimeType = info.mimeType;
        fresh.userAgent = info.userAgent;
        fresh.unmeteredConnectionsOnly = info.unmeteredConnectionsOnly;
        fresh.retry = info.retry;
        fresh.partialSupport = info.partialSupport;
        fresh.visibility = info.visibility;
        fresh.checksum = info.checksum;
        fresh.uncompressArchive = info.uncompressArchive;
        fresh.dateAdded = System.currentTimeMillis();
        fresh.statusCode = StatusCode.STATUS_PENDING;
        fresh.totalBytes = -1L;
        fresh.numFailed = 0;
        this.repo.addInfo(fresh, null);
        /* статус старой записи уже REMOVED → удаление окончательное */
        this.repo.deleteInfo(info, false);
        this.engine.runDownload(fresh);
    }

    /* DM 2.0: «Убрать из списка» — окончательно удалить запись из БД */
    public void removeRemovedDownload(final DownloadInfo info) {
        if (info == null) {
            return;
        }
        Completable.fromAction(new Action() { // from class: DownloadsViewModel.removeRemoved
            @Override // io.reactivex.functions.Action
            public void run() throws Exception {
                DownloadsViewModel.this.repo.deleteInfo(info, false);
            }
        }).subscribeOn(Schedulers.io()).subscribe();
    }

    public void deleteDownload(DownloadInfo info, boolean withFile) {
        this.engine.deleteDownloads(withFile, info);
    }

    public void deleteDownloads(List<DownloadInfo> infoList, boolean withFile) {
        this.engine.deleteDownloads(withFile, (DownloadInfo[]) infoList.toArray(new DownloadInfo[0]));
    }

    public void setSort(DownloadSortingComparator sorting, boolean force) {
        this.sorting = sorting;
        if (!force || sorting.getSorting().getColumnName().equals(DownloadSorting.SortingColumns.none.name())) {
            return;
        }
        this.forceSortAndFilter.onNext(true);
    }

    public void setCategoryFilter(DownloadFilter categoryFilter, boolean force) {
        this.categoryFilter = categoryFilter;
        if (force) {
            this.forceSortAndFilter.onNext(true);
        }
    }

    public void setStatusFilter(DownloadFilter statusFilter, boolean force) {
        this.statusFilter = statusFilter;
        if (force) {
            this.forceSortAndFilter.onNext(true);
        }
    }

    public void setDateAddedFilter(DownloadFilter dateAddedFilter, boolean force) {
        this.dateAddedFilter = dateAddedFilter;
        if (force) {
            this.forceSortAndFilter.onNext(true);
        }
    }

    public DownloadSortingComparator getSorting() {
        return this.sorting;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
        this.forceSortAndFilter.onNext(true);
    }

    public void resetSearch() {
        setSearchQuery(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$getDownloadFilter$1(InfoAndPieces infoAndPieces) throws Exception {
        return this.categoryFilter.test(infoAndPieces) && this.statusFilter.test(infoAndPieces) && this.dateAddedFilter.test(infoAndPieces) && this.searchFilter.test(infoAndPieces);
    }

    public DownloadFilter getDownloadFilter() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.ui.main.DownloadsViewModel$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                boolean lambda$getDownloadFilter$1;
                lambda$getDownloadFilter$1 = DownloadsViewModel.this.lambda$getDownloadFilter$1(infoAndPieces);
                return lambda$getDownloadFilter$1;
            }
        };
    }

    public Observable<Boolean> onForceSortAndFilter() {
        return this.forceSortAndFilter;
    }

    public void pauseResumeDownload(DownloadInfo info) {
        this.engine.pauseResumeDownload(info.id);
    }

    public void resumeIfError(DownloadInfo info) {
        this.engine.resumeIfError(info.id);
    }
}
