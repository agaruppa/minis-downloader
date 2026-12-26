package com.tachibana.downloader.core.storage;

import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.List;

/* loaded from: classes3.dex */
public interface BrowserRepository {
    Single<Long> addBookmark(BrowserBookmark bookmark);

    Single<Integer> deleteBookmarks(List<BrowserBookmark> bookmarks);

    Single<BrowserBookmark> getBookmarkByUrlSingle(String url);

    Flowable<List<BrowserBookmark>> observeAllBookmarks();

    Single<Integer> updateBookmark(BrowserBookmark bookmark);
}
