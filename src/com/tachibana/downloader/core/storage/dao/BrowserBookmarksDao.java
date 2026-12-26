package com.tachibana.downloader.core.storage.dao;

import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.List;

/* loaded from: classes3.dex */
public interface BrowserBookmarksDao {
    Single<Long> add(BrowserBookmark bookmark);

    Single<Integer> delete(List<BrowserBookmark> bookmarks);

    Single<BrowserBookmark> getByUrlSingle(String url);

    Flowable<List<BrowserBookmark>> observeAll();

    Single<Integer> update(BrowserBookmark bookmark);
}
