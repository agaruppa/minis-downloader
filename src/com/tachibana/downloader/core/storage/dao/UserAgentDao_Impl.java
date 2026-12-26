package com.tachibana.downloader.core.storage.dao;

import android.database.Cursor;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tachibana.downloader.core.model.data.entity.UserAgent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

/* loaded from: classes3.dex */
public final class UserAgentDao_Impl implements UserAgentDao {
    private final RoomDatabase __db;
    private final EntityDeletionOrUpdateAdapter<UserAgent> __deletionAdapterOfUserAgent;
    private final EntityInsertionAdapter<UserAgent> __insertionAdapterOfUserAgent;

    public UserAgentDao_Impl(RoomDatabase __db) {
        this.__db = __db;
        this.__insertionAdapterOfUserAgent = new EntityInsertionAdapter<UserAgent>(__db) { // from class: com.tachibana.downloader.core.storage.dao.UserAgentDao_Impl.1
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "INSERT OR REPLACE INTO `UserAgent` (`id`,`userAgent`,`readOnly`) VALUES (nullif(?, 0),?,?)";
            }

            @Override // androidx.room.EntityInsertionAdapter
            public void bind(SupportSQLiteStatement supportSQLiteStatement, UserAgent userAgent) {
                supportSQLiteStatement.bindLong(1, userAgent.id);
                if (userAgent.userAgent == null) {
                    supportSQLiteStatement.bindNull(2);
                } else {
                    supportSQLiteStatement.bindString(2, userAgent.userAgent);
                }
                supportSQLiteStatement.bindLong(3, userAgent.readOnly ? 1L : 0L);
            }
        };
        this.__deletionAdapterOfUserAgent = new EntityDeletionOrUpdateAdapter<UserAgent>(__db) { // from class: com.tachibana.downloader.core.storage.dao.UserAgentDao_Impl.2
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "DELETE FROM `UserAgent` WHERE `id` = ?";
            }

            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement stmt, UserAgent value) {
                stmt.bindLong(1, value.id);
            }
        };
    }

    @Override // com.tachibana.downloader.core.storage.dao.UserAgentDao
    public void add(final UserAgent agent) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfUserAgent.insert(agent);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.UserAgentDao
    public void add(final UserAgent[] agent) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfUserAgent.insert(agent);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.UserAgentDao
    public void delete(final UserAgent agent) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__deletionAdapterOfUserAgent.handle(agent);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.UserAgentDao
    public LiveData<List<UserAgent>> observeAll() {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM UserAgent", 0);
        return this.__db.getInvalidationTracker().createLiveData(new String[]{"UserAgent"}, false, new Callable<List<UserAgent>>() { // from class: com.tachibana.downloader.core.storage.dao.UserAgentDao_Impl.3
            @Override // java.util.concurrent.Callable
            public List<UserAgent> call() throws Exception {
                Cursor query = DBUtil.query(UserAgentDao_Impl.this.__db, acquire, false, null);
                try {
                    int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
                    int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                    int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "readOnly");
                    ArrayList arrayList = new ArrayList(query.getCount());
                    while (query.moveToNext()) {
                        UserAgent userAgent = new UserAgent(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2));
                        userAgent.id = query.getLong(columnIndexOrThrow);
                        userAgent.readOnly = query.getInt(columnIndexOrThrow3) != 0;
                        arrayList.add(userAgent);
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

    public static List<Class<?>> getRequiredConverters() {
        return Collections.EMPTY_LIST;
    }
}
