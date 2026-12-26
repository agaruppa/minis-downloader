package com.tachibana.downloader.core.storage;

import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.List;

/* loaded from: classes3.dex */
public class BrowserRepositoryImpl implements BrowserRepository {
    private final AppDatabase db;

    public BrowserRepositoryImpl(AppDatabase db) {
        this.db = db;
    }

    @Override // com.tachibana.downloader.core.storage.BrowserRepository
    public Single<Long> addBookmark(BrowserBookmark bookmark) {
        return this.db.browserBookmarksDao().add(bookmark);
    }

    @Override // com.tachibana.downloader.core.storage.BrowserRepository
    public Single<Integer> deleteBookmarks(List<BrowserBookmark> bookmarks) {
        return this.db.browserBookmarksDao().delete(bookmarks);
    }

    @Override // com.tachibana.downloader.core.storage.BrowserRepository
    public Single<Integer> updateBookmark(BrowserBookmark bookmark) {
        return this.db.browserBookmarksDao().update(bookmark);
    }

    @Override // com.tachibana.downloader.core.storage.BrowserRepository
    public Single<BrowserBookmark> getBookmarkByUrlSingle(String url) {
        return this.db.browserBookmarksDao().getByUrlSingle(url);
    }

    @Override // com.tachibana.downloader.core.storage.BrowserRepository
    public Flowable<List<BrowserBookmark>> observeAllBookmarks() {
        return this.db.browserBookmarksDao().observeAll();
    }
}
