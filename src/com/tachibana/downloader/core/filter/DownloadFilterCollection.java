package com.tachibana.downloader.core.filter;

import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.utils.DateUtils;
import com.tachibana.downloader.core.utils.MimeTypeUtils;

/* loaded from: classes3.dex */
public class DownloadFilterCollection {
    static /* synthetic */ boolean lambda$all$0(InfoAndPieces infoAndPieces) throws Exception {
        return true;
    }

    public static DownloadFilter all() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$all$0(infoAndPieces);
            }
        };
    }

    public static DownloadFilter category(final MimeTypeUtils.Category category) {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) {
                boolean equals;
                equals = MimeTypeUtils.getCategory(infoAndPieces.info.mimeType).equals(category);
                return equals;
            }
        };
    }

    public static DownloadFilter statusStopped() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) {
                boolean isStatusStoppedOrPaused;
                isStatusStoppedOrPaused = StatusCode.isStatusStoppedOrPaused(infoAndPieces.info.statusCode);
                return isStatusStoppedOrPaused;
            }
        };
    }

    public static DownloadFilter statusRunning() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda7
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$statusRunning$3(infoAndPieces);
            }
        };
    }

    static /* synthetic */ boolean lambda$statusRunning$3(InfoAndPieces infoAndPieces) throws Exception {
        return infoAndPieces.info.statusCode == 192 || infoAndPieces.info.statusCode == 193;
    }

    public static DownloadFilter dateAddedToday() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda3
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$dateAddedToday$4(infoAndPieces);
            }
        };
    }

    static /* synthetic */ boolean lambda$dateAddedToday$4(InfoAndPieces infoAndPieces) throws Exception {
        long j = infoAndPieces.info.dateAdded;
        long currentTimeMillis = System.currentTimeMillis();
        return j >= DateUtils.startOfToday(currentTimeMillis) && j <= DateUtils.endOfToday(currentTimeMillis);
    }

    public static DownloadFilter dateAddedYesterday() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$dateAddedYesterday$5(infoAndPieces);
            }
        };
    }

    static /* synthetic */ boolean lambda$dateAddedYesterday$5(InfoAndPieces infoAndPieces) throws Exception {
        long j = infoAndPieces.info.dateAdded;
        long currentTimeMillis = System.currentTimeMillis();
        return j >= DateUtils.startOfYesterday(currentTimeMillis) && j <= DateUtils.endOfYesterday(currentTimeMillis);
    }

    public static DownloadFilter dateAddedWeek() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda2
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$dateAddedWeek$6(infoAndPieces);
            }
        };
    }

    static /* synthetic */ boolean lambda$dateAddedWeek$6(InfoAndPieces infoAndPieces) throws Exception {
        long j = infoAndPieces.info.dateAdded;
        long currentTimeMillis = System.currentTimeMillis();
        return j >= DateUtils.startOfWeek(currentTimeMillis) && j <= DateUtils.endOfWeek(currentTimeMillis);
    }

    public static DownloadFilter dateAddedMonth() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda8
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$dateAddedMonth$7(infoAndPieces);
            }
        };
    }

    static /* synthetic */ boolean lambda$dateAddedMonth$7(InfoAndPieces infoAndPieces) throws Exception {
        long j = infoAndPieces.info.dateAdded;
        long currentTimeMillis = System.currentTimeMillis();
        return j >= DateUtils.startOfMonth(currentTimeMillis) && j <= DateUtils.endOfMonth(currentTimeMillis);
    }

    public static DownloadFilter dateAddedYear() {
        return new DownloadFilter() { // from class: com.tachibana.downloader.core.filter.DownloadFilterCollection$$ExternalSyntheticLambda4
            @Override // io.reactivex.functions.Predicate
            public final boolean test(InfoAndPieces infoAndPieces) throws Exception {
                return DownloadFilterCollection.lambda$dateAddedYear$8(infoAndPieces);
            }
        };
    }

    static /* synthetic */ boolean lambda$dateAddedYear$8(InfoAndPieces infoAndPieces) throws Exception {
        long j = infoAndPieces.info.dateAdded;
        long currentTimeMillis = System.currentTimeMillis();
        return j >= DateUtils.startOfYear(currentTimeMillis) && j <= DateUtils.endOfYear(currentTimeMillis);
    }
}
