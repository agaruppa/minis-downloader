package com.tachibana.downloader.core.sorting;

import com.tachibana.downloader.core.sorting.DownloadSorting;
import com.tachibana.downloader.ui.main.DownloadItem;
import java.util.Comparator;

/* loaded from: classes3.dex */
public class DownloadSortingComparator implements Comparator<DownloadItem> {
    private final DownloadSorting sorting;

    public DownloadSortingComparator(DownloadSorting sorting) {
        this.sorting = sorting;
    }

    public DownloadSorting getSorting() {
        return this.sorting;
    }

    @Override // java.util.Comparator
    public int compare(DownloadItem o1, DownloadItem o2) {
        return DownloadSorting.SortingColumns.fromValue(this.sorting.getColumnName()).compare(o1, o2, this.sorting.getDirection());
    }
}
