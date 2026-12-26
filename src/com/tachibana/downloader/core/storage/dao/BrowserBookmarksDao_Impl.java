package com.tachibana.downloader.core.storage.dao;

import android.database.Cursor;
import androidx.room.EmptyResultSetException;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.RxRoom;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.ui.browser.BrowserContextMenuDialog;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

/* loaded from: classes3.dex */
public final class BrowserBookmarksDao_Impl implements BrowserBookmarksDao {
    private final RoomDatabase __db;
    private final EntityDeletionOrUpdateAdapter<BrowserBookmark> __deletionAdapterOfBrowserBookmark;
    private final EntityInsertionAdapter<BrowserBookmark> __insertionAdapterOfBrowserBookmark;
    private final EntityDeletionOrUpdateAdapter<BrowserBookmark> __updateAdapterOfBrowserBookmark;

    public BrowserBookmarksDao_Impl(RoomDatabase __db) {
        this.__db = __db;
        this.__insertionAdapterOfBrowserBookmark = new EntityInsertionAdapter<BrowserBookmark>(__db) { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.1
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "INSERT OR REPLACE INTO `BrowserBookmark` (`url`,`name`,`dateAdded`) VALUES (?,?,?)";
            }

            @Override // androidx.room.EntityInsertionAdapter
            public void bind(SupportSQLiteStatement stmt, BrowserBookmark value) {
                if (value.url == null) {
                    stmt.bindNull(1);
                } else {
                    stmt.bindString(1, value.url);
                }
                if (value.name == null) {
                    stmt.bindNull(2);
                } else {
                    stmt.bindString(2, value.name);
                }
                stmt.bindLong(3, value.dateAdded);
            }
        };
        this.__deletionAdapterOfBrowserBookmark = new EntityDeletionOrUpdateAdapter<BrowserBookmark>(__db) { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.2
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "DELETE FROM `BrowserBookmark` WHERE `url` = ?";
            }

            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement stmt, BrowserBookmark value) {
                if (value.url == null) {
                    stmt.bindNull(1);
                } else {
                    stmt.bindString(1, value.url);
                }
            }
        };
        this.__updateAdapterOfBrowserBookmark = new EntityDeletionOrUpdateAdapter<BrowserBookmark>(__db) { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.3
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "UPDATE OR ABORT `BrowserBookmark` SET `url` = ?,`name` = ?,`dateAdded` = ? WHERE `url` = ?";
            }

            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement stmt, BrowserBookmark value) {
                if (value.url == null) {
                    stmt.bindNull(1);
                } else {
                    stmt.bindString(1, value.url);
                }
                if (value.name == null) {
                    stmt.bindNull(2);
                } else {
                    stmt.bindString(2, value.name);
                }
                stmt.bindLong(3, value.dateAdded);
                if (value.url == null) {
                    stmt.bindNull(4);
                } else {
                    stmt.bindString(4, value.url);
                }
            }
        };
    }

    @Override // com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao
    public Single<Long> add(final BrowserBookmark bookmark) {
        return Single.fromCallable(new Callable<Long>() { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.4
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Long call() throws Exception {
                BrowserBookmarksDao_Impl.this.__db.beginTransaction();
                try {
                    long insertAndReturnId = BrowserBookmarksDao_Impl.this.__insertionAdapterOfBrowserBookmark.insertAndReturnId(bookmark);
                    BrowserBookmarksDao_Impl.this.__db.setTransactionSuccessful();
                    return Long.valueOf(insertAndReturnId);
                } finally {
                    BrowserBookmarksDao_Impl.this.__db.endTransaction();
                }
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao
    public Single<Integer> delete(final List<BrowserBookmark> bookmarks) {
        return Single.fromCallable(new Callable<Integer>() { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.5
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() throws Exception {
                BrowserBookmarksDao_Impl.this.__db.beginTransaction();
                try {
                    int handleMultiple = BrowserBookmarksDao_Impl.this.__deletionAdapterOfBrowserBookmark.handleMultiple(bookmarks);
                    BrowserBookmarksDao_Impl.this.__db.setTransactionSuccessful();
                    return Integer.valueOf(handleMultiple);
                } finally {
                    BrowserBookmarksDao_Impl.this.__db.endTransaction();
                }
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao
    public Single<Integer> update(final BrowserBookmark bookmark) {
        return Single.fromCallable(new Callable<Integer>() { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.6
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() throws Exception {
                BrowserBookmarksDao_Impl.this.__db.beginTransaction();
                try {
                    int handle = BrowserBookmarksDao_Impl.this.__updateAdapterOfBrowserBookmark.handle(bookmark);
                    BrowserBookmarksDao_Impl.this.__db.setTransactionSuccessful();
                    return Integer.valueOf(handle);
                } finally {
                    BrowserBookmarksDao_Impl.this.__db.endTransaction();
                }
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao
    public Flowable<List<BrowserBookmark>> observeAll() {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM BrowserBookmark", 0);
        return RxRoom.createFlowable(this.__db, false, new String[]{"BrowserBookmark"}, new Callable<List<BrowserBookmark>>() { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.7
            @Override // java.util.concurrent.Callable
            public List<BrowserBookmark> call() throws Exception {
                Cursor query = DBUtil.query(BrowserBookmarksDao_Impl.this.__db, acquire, false, null);
                try {
                    int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
                    int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "name");
                    int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
                    ArrayList arrayList = new ArrayList(query.getCount());
                    while (query.moveToNext()) {
                        arrayList.add(new BrowserBookmark(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow), query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2), query.getLong(columnIndexOrThrow3)));
                    }
                    return arrayList;
                } finally {
                    query.close();
                }
            }

            protected void finalize() {
                acquire.release();
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao
    public Single<BrowserBookmark> getByUrlSingle(final String url) {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM BrowserBookmark WHERE url = ?", 1);
        if (url == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, url);
        }
        return RxRoom.createSingle(new Callable<BrowserBookmark>() { // from class: com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl.8
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public BrowserBookmark call() throws Exception {
                BrowserBookmark browserBookmark = null;
                String string = null;
                Cursor query = DBUtil.query(BrowserBookmarksDao_Impl.this.__db, acquire, false, null);
                try {
                    int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
                    int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "name");
                    int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
                    if (query.moveToFirst()) {
                        String string2 = query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow);
                        if (!query.isNull(columnIndexOrThrow2)) {
                            string = query.getString(columnIndexOrThrow2);
                        }
                        browserBookmark = new BrowserBookmark(string2, string, query.getLong(columnIndexOrThrow3));
                    }
                    if (browserBookmark != null) {
                        return browserBookmark;
                    }
                    throw new EmptyResultSetException("Query returned empty result set");
                } finally {
                    query.close();
                }
            }

            protected void finalize() {
                acquire.release();
            }
        });
    }

    public static List<Class<?>> getRequiredConverters() {
        return Collections.EMPTY_LIST;
    }
}
