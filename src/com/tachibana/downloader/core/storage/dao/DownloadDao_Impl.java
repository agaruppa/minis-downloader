package com.tachibana.downloader.core.storage.dao;

import android.database.Cursor;
import android.net.Uri;
import androidx.collection.ArrayMap;
import androidx.room.EmptyResultSetException;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.RxRoom;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.Header;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.storage.converter.UUIDConverter;
import com.tachibana.downloader.core.storage.converter.UriConverter;
import com.tachibana.downloader.ui.browser.BrowserContextMenuDialog;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;

/* loaded from: classes3.dex */
public final class DownloadDao_Impl extends DownloadDao {
    private final RoomDatabase __db;
    private final EntityDeletionOrUpdateAdapter<DownloadInfo> __deletionAdapterOfDownloadInfo;
    private final EntityInsertionAdapter<DownloadInfo> __insertionAdapterOfDownloadInfo;
    private final EntityInsertionAdapter<DownloadPiece> __insertionAdapterOfDownloadPiece;
    private final EntityInsertionAdapter<Header> __insertionAdapterOfHeader;
    private final SharedSQLiteStatement __preparedStmtOfDeleteInfoByUrl;
    private final SharedSQLiteStatement __preparedStmtOfDeletePieces;
    private final EntityDeletionOrUpdateAdapter<DownloadInfo> __updateAdapterOfDownloadInfo;
    private final EntityDeletionOrUpdateAdapter<DownloadInfo> __updateAdapterOfDownloadInfoIfNotRemoved;
    private final EntityDeletionOrUpdateAdapter<DownloadPiece> __updateAdapterOfDownloadPiece;

    public DownloadDao_Impl(RoomDatabase __db) {
        this.__db = __db;
        this.__insertionAdapterOfDownloadPiece = new EntityInsertionAdapter<DownloadPiece>(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.1
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "INSERT OR REPLACE INTO `DownloadPiece` (`pieceIndex`,`infoId`,`size`,`curBytes`,`statusCode`,`statusMsg`,`speed`) VALUES (?,?,?,?,?,?,?)";
            }

            @Override // androidx.room.EntityInsertionAdapter
            public void bind(SupportSQLiteStatement stmt, DownloadPiece value) {
                stmt.bindLong(1, value.index);
                String fromUUID = UUIDConverter.fromUUID(value.infoId);
                if (fromUUID == null) {
                    stmt.bindNull(2);
                } else {
                    stmt.bindString(2, fromUUID);
                }
                stmt.bindLong(3, value.size);
                stmt.bindLong(4, value.curBytes);
                stmt.bindLong(5, value.statusCode);
                if (value.statusMsg == null) {
                    stmt.bindNull(6);
                } else {
                    stmt.bindString(6, value.statusMsg);
                }
                stmt.bindLong(7, value.speed);
            }
        };
        this.__insertionAdapterOfHeader = new EntityInsertionAdapter<Header>(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.2
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "INSERT OR REPLACE INTO `download_info_headers` (`id`,`infoId`,`name`,`value`) VALUES (nullif(?, 0),?,?,?)";
            }

            @Override // androidx.room.EntityInsertionAdapter
            public void bind(SupportSQLiteStatement stmt, Header value) {
                stmt.bindLong(1, value.id);
                String fromUUID = UUIDConverter.fromUUID(value.infoId);
                if (fromUUID == null) {
                    stmt.bindNull(2);
                } else {
                    stmt.bindString(2, fromUUID);
                }
                if (value.name == null) {
                    stmt.bindNull(3);
                } else {
                    stmt.bindString(3, value.name);
                }
                if (value.value == null) {
                    stmt.bindNull(4);
                } else {
                    stmt.bindString(4, value.value);
                }
            }
        };
        this.__insertionAdapterOfDownloadInfo = new EntityInsertionAdapter<DownloadInfo>(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.3
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "INSERT OR ABORT INTO `DownloadInfo` (`id`,`dirPath`,`url`,`fileName`,`description`,`mimeType`,`totalBytes`,`numPieces`,`statusCode`,`unmeteredConnectionsOnly`,`retry`,`partialSupport`,`statusMsg`,`dateAdded`,`visibility`,`hasMetadata`,`userAgent`,`numFailed`,`retryAfter`,`lastModify`,`checksum`,`uncompressArchive`,`dateRemoved`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            }

            @Override // androidx.room.EntityInsertionAdapter
            public void bind(SupportSQLiteStatement supportSQLiteStatement, DownloadInfo downloadInfo) {
                String fromUUID = UUIDConverter.fromUUID(downloadInfo.id);
                if (fromUUID == null) {
                    supportSQLiteStatement.bindNull(1);
                } else {
                    supportSQLiteStatement.bindString(1, fromUUID);
                }
                String fromUri = UriConverter.fromUri(downloadInfo.dirPath);
                if (fromUri == null) {
                    supportSQLiteStatement.bindNull(2);
                } else {
                    supportSQLiteStatement.bindString(2, fromUri);
                }
                if (downloadInfo.url == null) {
                    supportSQLiteStatement.bindNull(3);
                } else {
                    supportSQLiteStatement.bindString(3, downloadInfo.url);
                }
                if (downloadInfo.fileName == null) {
                    supportSQLiteStatement.bindNull(4);
                } else {
                    supportSQLiteStatement.bindString(4, downloadInfo.fileName);
                }
                if (downloadInfo.description == null) {
                    supportSQLiteStatement.bindNull(5);
                } else {
                    supportSQLiteStatement.bindString(5, downloadInfo.description);
                }
                if (downloadInfo.mimeType == null) {
                    supportSQLiteStatement.bindNull(6);
                } else {
                    supportSQLiteStatement.bindString(6, downloadInfo.mimeType);
                }
                supportSQLiteStatement.bindLong(7, downloadInfo.totalBytes);
                supportSQLiteStatement.bindLong(8, downloadInfo.getNumPieces());
                supportSQLiteStatement.bindLong(9, downloadInfo.statusCode);
                supportSQLiteStatement.bindLong(10, downloadInfo.unmeteredConnectionsOnly ? 1L : 0L);
                supportSQLiteStatement.bindLong(11, downloadInfo.retry ? 1L : 0L);
                supportSQLiteStatement.bindLong(12, downloadInfo.partialSupport ? 1L : 0L);
                if (downloadInfo.statusMsg == null) {
                    supportSQLiteStatement.bindNull(13);
                } else {
                    supportSQLiteStatement.bindString(13, downloadInfo.statusMsg);
                }
                supportSQLiteStatement.bindLong(14, downloadInfo.dateAdded);
                supportSQLiteStatement.bindLong(15, downloadInfo.visibility);
                supportSQLiteStatement.bindLong(16, downloadInfo.hasMetadata ? 1L : 0L);
                if (downloadInfo.userAgent == null) {
                    supportSQLiteStatement.bindNull(17);
                } else {
                    supportSQLiteStatement.bindString(17, downloadInfo.userAgent);
                }
                supportSQLiteStatement.bindLong(18, downloadInfo.numFailed);
                supportSQLiteStatement.bindLong(19, downloadInfo.retryAfter);
                supportSQLiteStatement.bindLong(20, downloadInfo.lastModify);
                if (downloadInfo.checksum == null) {
                    supportSQLiteStatement.bindNull(21);
                } else {
                    supportSQLiteStatement.bindString(21, downloadInfo.checksum);
                }
                supportSQLiteStatement.bindLong(22, downloadInfo.uncompressArchive ? 1L : 0L);
                supportSQLiteStatement.bindLong(23, downloadInfo.dateRemoved);
            }
        };
        this.__deletionAdapterOfDownloadInfo = new EntityDeletionOrUpdateAdapter<DownloadInfo>(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.4
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "DELETE FROM `DownloadInfo` WHERE `id` = ?";
            }

            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement stmt, DownloadInfo value) {
                String fromUUID = UUIDConverter.fromUUID(value.id);
                if (fromUUID == null) {
                    stmt.bindNull(1);
                } else {
                    stmt.bindString(1, fromUUID);
                }
            }
        };
        this.__updateAdapterOfDownloadInfo = new EntityDeletionOrUpdateAdapter<DownloadInfo>(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.5
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "UPDATE OR ABORT `DownloadInfo` SET `id` = ?,`dirPath` = ?,`url` = ?,`fileName` = ?,`description` = ?,`mimeType` = ?,`totalBytes` = ?,`numPieces` = ?,`statusCode` = ?,`unmeteredConnectionsOnly` = ?,`retry` = ?,`partialSupport` = ?,`statusMsg` = ?,`dateAdded` = ?,`visibility` = ?,`hasMetadata` = ?,`userAgent` = ?,`numFailed` = ?,`retryAfter` = ?,`lastModify` = ?,`checksum` = ?,`uncompressArchive` = ?,`dateRemoved` = ? WHERE `id` = ?";
            }

            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement supportSQLiteStatement, DownloadInfo downloadInfo) {
                String fromUUID = UUIDConverter.fromUUID(downloadInfo.id);
                if (fromUUID == null) {
                    supportSQLiteStatement.bindNull(1);
                } else {
                    supportSQLiteStatement.bindString(1, fromUUID);
                }
                String fromUri = UriConverter.fromUri(downloadInfo.dirPath);
                if (fromUri == null) {
                    supportSQLiteStatement.bindNull(2);
                } else {
                    supportSQLiteStatement.bindString(2, fromUri);
                }
                if (downloadInfo.url == null) {
                    supportSQLiteStatement.bindNull(3);
                } else {
                    supportSQLiteStatement.bindString(3, downloadInfo.url);
                }
                if (downloadInfo.fileName == null) {
                    supportSQLiteStatement.bindNull(4);
                } else {
                    supportSQLiteStatement.bindString(4, downloadInfo.fileName);
                }
                if (downloadInfo.description == null) {
                    supportSQLiteStatement.bindNull(5);
                } else {
                    supportSQLiteStatement.bindString(5, downloadInfo.description);
                }
                if (downloadInfo.mimeType == null) {
                    supportSQLiteStatement.bindNull(6);
                } else {
                    supportSQLiteStatement.bindString(6, downloadInfo.mimeType);
                }
                supportSQLiteStatement.bindLong(7, downloadInfo.totalBytes);
                supportSQLiteStatement.bindLong(8, downloadInfo.getNumPieces());
                supportSQLiteStatement.bindLong(9, downloadInfo.statusCode);
                supportSQLiteStatement.bindLong(10, downloadInfo.unmeteredConnectionsOnly ? 1L : 0L);
                supportSQLiteStatement.bindLong(11, downloadInfo.retry ? 1L : 0L);
                supportSQLiteStatement.bindLong(12, downloadInfo.partialSupport ? 1L : 0L);
                if (downloadInfo.statusMsg == null) {
                    supportSQLiteStatement.bindNull(13);
                } else {
                    supportSQLiteStatement.bindString(13, downloadInfo.statusMsg);
                }
                supportSQLiteStatement.bindLong(14, downloadInfo.dateAdded);
                supportSQLiteStatement.bindLong(15, downloadInfo.visibility);
                supportSQLiteStatement.bindLong(16, downloadInfo.hasMetadata ? 1L : 0L);
                if (downloadInfo.userAgent == null) {
                    supportSQLiteStatement.bindNull(17);
                } else {
                    supportSQLiteStatement.bindString(17, downloadInfo.userAgent);
                }
                supportSQLiteStatement.bindLong(18, downloadInfo.numFailed);
                supportSQLiteStatement.bindLong(19, downloadInfo.retryAfter);
                supportSQLiteStatement.bindLong(20, downloadInfo.lastModify);
                if (downloadInfo.checksum == null) {
                    supportSQLiteStatement.bindNull(21);
                } else {
                    supportSQLiteStatement.bindString(21, downloadInfo.checksum);
                }
                supportSQLiteStatement.bindLong(22, downloadInfo.uncompressArchive ? 1L : 0L);
                supportSQLiteStatement.bindLong(23, downloadInfo.dateRemoved);
                String fromUUID2 = UUIDConverter.fromUUID(downloadInfo.id);
                if (fromUUID2 == null) {
                    supportSQLiteStatement.bindNull(24);
                } else {
                    supportSQLiteStatement.bindString(24, fromUUID2);
                }
            }
        };
        this.__updateAdapterOfDownloadPiece = new EntityDeletionOrUpdateAdapter<DownloadPiece>(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.6
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "UPDATE OR ABORT `DownloadPiece` SET `pieceIndex` = ?,`infoId` = ?,`size` = ?,`curBytes` = ?,`statusCode` = ?,`statusMsg` = ?,`speed` = ? WHERE `pieceIndex` = ? AND `infoId` = ?";
            }

            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement stmt, DownloadPiece value) {
                stmt.bindLong(1, value.index);
                String fromUUID = UUIDConverter.fromUUID(value.infoId);
                if (fromUUID == null) {
                    stmt.bindNull(2);
                } else {
                    stmt.bindString(2, fromUUID);
                }
                stmt.bindLong(3, value.size);
                stmt.bindLong(4, value.curBytes);
                stmt.bindLong(5, value.statusCode);
                if (value.statusMsg == null) {
                    stmt.bindNull(6);
                } else {
                    stmt.bindString(6, value.statusMsg);
                }
                stmt.bindLong(7, value.speed);
                stmt.bindLong(8, value.index);
                String fromUUID2 = UUIDConverter.fromUUID(value.infoId);
                if (fromUUID2 == null) {
                    stmt.bindNull(9);
                } else {
                    stmt.bindString(9, fromUUID2);
                }
            }
        };
        this.__preparedStmtOfDeleteInfoByUrl = new SharedSQLiteStatement(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.7
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "DELETE FROM DownloadInfo WHERE url = ?";
            }
        };
        this.__preparedStmtOfDeletePieces = new SharedSQLiteStatement(__db) { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.8
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "DELETE FROM DownloadPiece WHERE infoId = ?";
            }
        };
        this.__updateAdapterOfDownloadInfoIfNotRemoved = new UpdateIfNotRemovedAdapter(__db);
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void addPieces(final List<DownloadPiece> pieces) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfDownloadPiece.insert(pieces);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void addHeaders(final List<Header> headers) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfHeader.insert(headers);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void addHeader(final Header header) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfHeader.insert(header);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void add_info(final DownloadInfo info) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfDownloadInfo.insert(info);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void deleteInfo(final DownloadInfo info) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__deletionAdapterOfDownloadInfo.handle(info);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void updateInfo(final DownloadInfo info) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__updateAdapterOfDownloadInfo.handle(info);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public boolean updateInfoIfNotRemoved(final DownloadInfo info) {
        /* DM 2.0 (D2): один SQL-вызов UPDATE ... WHERE id = ? AND statusCode != 199 —
         * запись, уже помеченная удалённой (199), не перезаписывается */
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            int handle = this.__updateAdapterOfDownloadInfoIfNotRemoved.handle(info);
            this.__db.setTransactionSuccessful();
            return handle > 0;
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public int updatePiece(final DownloadPiece piece) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            int handle = this.__updateAdapterOfDownloadPiece.handle(piece);
            this.__db.setTransactionSuccessful();
            return handle;
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void addInfo(final DownloadInfo info) {
        this.__db.beginTransaction();
        try {
            super.addInfo(info);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void addInfo(final DownloadInfo info, final List<Header> headers) {
        this.__db.beginTransaction();
        try {
            super.addInfo(info, headers);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void replaceInfoByUrl(final DownloadInfo info, final List<Header> headers) {
        this.__db.beginTransaction();
        try {
            super.replaceInfoByUrl(info, headers);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void updateInfoWithPieces(final DownloadInfo info) {
        this.__db.beginTransaction();
        try {
            super.updateInfoWithPieces(info);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void deleteInfoByUrl(final String url) {
        this.__db.assertNotSuspendingTransaction();
        SupportSQLiteStatement acquire = this.__preparedStmtOfDeleteInfoByUrl.acquire();
        if (url == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, url);
        }
        this.__db.beginTransaction();
        try {
            acquire.executeUpdateDelete();
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
            this.__preparedStmtOfDeleteInfoByUrl.release(acquire);
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public void deletePieces(final UUID infoId) {
        this.__db.assertNotSuspendingTransaction();
        SupportSQLiteStatement acquire = this.__preparedStmtOfDeletePieces.acquire();
        String fromUUID = UUIDConverter.fromUUID(infoId);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        this.__db.beginTransaction();
        try {
            acquire.executeUpdateDelete();
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
            this.__preparedStmtOfDeletePieces.release(acquire);
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public List<DownloadInfo> getAllInfo() {
        RoomSQLiteQuery roomSQLiteQuery;
        int i;
        String string;
        int i2;
        String string2;
        int i3;
        boolean z;
        int i4;
        int i5;
        boolean z2;
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadInfo", 0);
        this.__db.assertNotSuspendingTransaction();
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
            int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "dirPath");
            int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
            int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "fileName");
            int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "description");
            int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "mimeType");
            int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "totalBytes");
            int columnIndexOrThrow8 = CursorUtil.getColumnIndexOrThrow(query, "numPieces");
            int columnIndexOrThrow9 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
            int columnIndexOrThrow10 = CursorUtil.getColumnIndexOrThrow(query, "unmeteredConnectionsOnly");
            int columnIndexOrThrow11 = CursorUtil.getColumnIndexOrThrow(query, "retry");
            int columnIndexOrThrow12 = CursorUtil.getColumnIndexOrThrow(query, "partialSupport");
            int columnIndexOrThrow13 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
            int columnIndexOrThrow14 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
            roomSQLiteQuery = acquire;
            try {
                int columnIndexOrThrow15 = CursorUtil.getColumnIndexOrThrow(query, "visibility");
                int columnIndexOrThrow16 = CursorUtil.getColumnIndexOrThrow(query, "hasMetadata");
                int columnIndexOrThrow17 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                int columnIndexOrThrow18 = CursorUtil.getColumnIndexOrThrow(query, "numFailed");
                int columnIndexOrThrow19 = CursorUtil.getColumnIndexOrThrow(query, "retryAfter");
                int columnIndexOrThrow20 = CursorUtil.getColumnIndexOrThrow(query, "lastModify");
                int columnIndexOrThrow21 = CursorUtil.getColumnIndexOrThrow(query, "checksum");
                int columnIndexOrThrow22 = CursorUtil.getColumnIndexOrThrow(query, "uncompressArchive");
                int i6 = columnIndexOrThrow14;
                ArrayList arrayList = new ArrayList(query.getCount());
                while (query.moveToNext()) {
                    Uri uri = UriConverter.toUri(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2));
                    if (query.isNull(columnIndexOrThrow3)) {
                        i = columnIndexOrThrow2;
                        string = null;
                    } else {
                        i = columnIndexOrThrow2;
                        string = query.getString(columnIndexOrThrow3);
                    }
                    if (query.isNull(columnIndexOrThrow4)) {
                        i2 = columnIndexOrThrow3;
                        string2 = null;
                    } else {
                        i2 = columnIndexOrThrow3;
                        string2 = query.getString(columnIndexOrThrow4);
                    }
                    int i7 = columnIndexOrThrow4;
                    DownloadInfo downloadInfo = new DownloadInfo(uri, string, string2);
                    downloadInfo.id = UUIDConverter.toUUID(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow));
                    if (query.isNull(columnIndexOrThrow5)) {
                        downloadInfo.description = null;
                    } else {
                        downloadInfo.description = query.getString(columnIndexOrThrow5);
                    }
                    if (query.isNull(columnIndexOrThrow6)) {
                        downloadInfo.mimeType = null;
                    } else {
                        downloadInfo.mimeType = query.getString(columnIndexOrThrow6);
                    }
                    downloadInfo.totalBytes = query.getLong(columnIndexOrThrow7);
                    downloadInfo.setNumPieces(query.getInt(columnIndexOrThrow8));
                    downloadInfo.statusCode = query.getInt(columnIndexOrThrow9);
                    downloadInfo.unmeteredConnectionsOnly = query.getInt(columnIndexOrThrow10) != 0;
                    downloadInfo.retry = query.getInt(columnIndexOrThrow11) != 0;
                    downloadInfo.partialSupport = query.getInt(columnIndexOrThrow12) != 0;
                    if (query.isNull(columnIndexOrThrow13)) {
                        downloadInfo.statusMsg = null;
                    } else {
                        downloadInfo.statusMsg = query.getString(columnIndexOrThrow13);
                    }
                    int i8 = i6;
                    downloadInfo.dateAdded = query.getLong(i8);
                    int i9 = columnIndexOrThrow15;
                    downloadInfo.visibility = query.getInt(i9);
                    int i10 = columnIndexOrThrow16;
                    if (query.getInt(i10) != 0) {
                        i3 = columnIndexOrThrow;
                        z = true;
                    } else {
                        i3 = columnIndexOrThrow;
                        z = false;
                    }
                    downloadInfo.hasMetadata = z;
                    int i11 = columnIndexOrThrow17;
                    if (query.isNull(i11)) {
                        i4 = i8;
                        downloadInfo.userAgent = null;
                    } else {
                        i4 = i8;
                        downloadInfo.userAgent = query.getString(i11);
                    }
                    columnIndexOrThrow17 = i11;
                    int i12 = columnIndexOrThrow18;
                    downloadInfo.numFailed = query.getInt(i12);
                    columnIndexOrThrow18 = i12;
                    int i13 = columnIndexOrThrow19;
                    downloadInfo.retryAfter = query.getInt(i13);
                    int i14 = columnIndexOrThrow20;
                    downloadInfo.lastModify = query.getLong(i14);
                    int i15 = columnIndexOrThrow21;
                    if (query.isNull(i15)) {
                        downloadInfo.checksum = null;
                    } else {
                        downloadInfo.checksum = query.getString(i15);
                    }
                    int i16 = columnIndexOrThrow22;
                    if (query.getInt(i16) != 0) {
                        i5 = i13;
                        z2 = true;
                    } else {
                        i5 = i13;
                        z2 = false;
                    }
                    downloadInfo.uncompressArchive = z2;
                    downloadInfo.dateRemoved = query.getLong(query.getColumnIndexOrThrow("dateRemoved"));
                    arrayList.add(downloadInfo);
                    columnIndexOrThrow22 = i16;
                    columnIndexOrThrow = i3;
                    i6 = i4;
                    columnIndexOrThrow15 = i9;
                    columnIndexOrThrow16 = i10;
                    columnIndexOrThrow19 = i5;
                    columnIndexOrThrow4 = i7;
                    columnIndexOrThrow3 = i2;
                    columnIndexOrThrow20 = i14;
                    columnIndexOrThrow21 = i15;
                    columnIndexOrThrow2 = i;
                }
                query.close();
                roomSQLiteQuery.release();
                return arrayList;
            } finally {
                query.close();
                roomSQLiteQuery.release();
            }
        } finally {
            acquire.release();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public Flowable<List<InfoAndPieces>> observeAllInfoAndPieces() {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadInfo", 0);
        return RxRoom.createFlowable(this.__db, true, new String[]{"DownloadPiece", "DownloadInfo"}, new Callable<List<InfoAndPieces>>() { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.9
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.concurrent.Callable
            public List<InfoAndPieces> call() throws Exception {
                int i;
                String string;
                int i2;
                String string2;
                int i3;
                boolean z;
                int i4;
                int i5;
                boolean z2;
                int i6;
                DownloadDao_Impl.this.__db.beginTransaction();
                try {
                    Cursor query = DBUtil.query(DownloadDao_Impl.this.__db, acquire, true, null);
                    try {
                        int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
                        int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "dirPath");
                        int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
                        int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "fileName");
                        int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "description");
                        int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "mimeType");
                        int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "totalBytes");
                        int columnIndexOrThrow8 = CursorUtil.getColumnIndexOrThrow(query, "numPieces");
                        int columnIndexOrThrow9 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
                        int columnIndexOrThrow10 = CursorUtil.getColumnIndexOrThrow(query, "unmeteredConnectionsOnly");
                        int columnIndexOrThrow11 = CursorUtil.getColumnIndexOrThrow(query, "retry");
                        int columnIndexOrThrow12 = CursorUtil.getColumnIndexOrThrow(query, "partialSupport");
                        int columnIndexOrThrow13 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
                        int columnIndexOrThrow14 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
                        int columnIndexOrThrow15 = CursorUtil.getColumnIndexOrThrow(query, "visibility");
                        int columnIndexOrThrow16 = CursorUtil.getColumnIndexOrThrow(query, "hasMetadata");
                        int columnIndexOrThrow17 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                        int columnIndexOrThrow18 = CursorUtil.getColumnIndexOrThrow(query, "numFailed");
                        int columnIndexOrThrow19 = CursorUtil.getColumnIndexOrThrow(query, "retryAfter");
                        int columnIndexOrThrow20 = CursorUtil.getColumnIndexOrThrow(query, "lastModify");
                        int columnIndexOrThrow21 = CursorUtil.getColumnIndexOrThrow(query, "checksum");
                        int columnIndexOrThrow22 = CursorUtil.getColumnIndexOrThrow(query, "uncompressArchive");
                        ArrayMap arrayMap = new ArrayMap();
                        while (query.moveToNext()) {
                            int i7 = columnIndexOrThrow13;
                            String string3 = query.getString(columnIndexOrThrow);
                            if (((ArrayList) arrayMap.get(string3)) == null) {
                                i6 = columnIndexOrThrow12;
                                arrayMap.put(string3, new ArrayList());
                            } else {
                                i6 = columnIndexOrThrow12;
                            }
                            columnIndexOrThrow13 = i7;
                            columnIndexOrThrow12 = i6;
                        }
                        int i8 = columnIndexOrThrow13;
                        int i9 = columnIndexOrThrow12;
                        query.moveToPosition(-1);
                        DownloadDao_Impl.this.__fetchRelationshipDownloadPieceAscomTachibanaDownloaderCoreModelDataEntityDownloadPiece(arrayMap);
                        ArrayList arrayList = new ArrayList(query.getCount());
                        while (query.moveToNext()) {
                            Uri uri = UriConverter.toUri(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2));
                            if (query.isNull(columnIndexOrThrow3)) {
                                i = columnIndexOrThrow2;
                                string = null;
                            } else {
                                i = columnIndexOrThrow2;
                                string = query.getString(columnIndexOrThrow3);
                            }
                            if (query.isNull(columnIndexOrThrow4)) {
                                i2 = columnIndexOrThrow3;
                                string2 = null;
                            } else {
                                i2 = columnIndexOrThrow3;
                                string2 = query.getString(columnIndexOrThrow4);
                            }
                            int i10 = columnIndexOrThrow4;
                            DownloadInfo downloadInfo = new DownloadInfo(uri, string, string2);
                            downloadInfo.id = UUIDConverter.toUUID(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow));
                            if (query.isNull(columnIndexOrThrow5)) {
                                downloadInfo.description = null;
                            } else {
                                downloadInfo.description = query.getString(columnIndexOrThrow5);
                            }
                            if (query.isNull(columnIndexOrThrow6)) {
                                downloadInfo.mimeType = null;
                            } else {
                                downloadInfo.mimeType = query.getString(columnIndexOrThrow6);
                            }
                            downloadInfo.totalBytes = query.getLong(columnIndexOrThrow7);
                            downloadInfo.setNumPieces(query.getInt(columnIndexOrThrow8));
                            downloadInfo.statusCode = query.getInt(columnIndexOrThrow9);
                            downloadInfo.unmeteredConnectionsOnly = query.getInt(columnIndexOrThrow10) != 0;
                            downloadInfo.retry = query.getInt(columnIndexOrThrow11) != 0;
                            int i11 = i9;
                            downloadInfo.partialSupport = query.getInt(i11) != 0;
                            int i12 = i8;
                            if (query.isNull(i12)) {
                                downloadInfo.statusMsg = null;
                            } else {
                                downloadInfo.statusMsg = query.getString(i12);
                            }
                            int i13 = columnIndexOrThrow6;
                            int i14 = columnIndexOrThrow14;
                            int i15 = columnIndexOrThrow5;
                            downloadInfo.dateAdded = query.getLong(i14);
                            int i16 = columnIndexOrThrow15;
                            downloadInfo.visibility = query.getInt(i16);
                            int i17 = columnIndexOrThrow16;
                            if (query.getInt(i17) != 0) {
                                i3 = i11;
                                z = true;
                            } else {
                                i3 = i11;
                                z = false;
                            }
                            downloadInfo.hasMetadata = z;
                            int i18 = columnIndexOrThrow17;
                            if (query.isNull(i18)) {
                                i4 = i14;
                                downloadInfo.userAgent = null;
                            } else {
                                i4 = i14;
                                downloadInfo.userAgent = query.getString(i18);
                            }
                            columnIndexOrThrow17 = i18;
                            int i19 = columnIndexOrThrow18;
                            downloadInfo.numFailed = query.getInt(i19);
                            columnIndexOrThrow18 = i19;
                            int i20 = columnIndexOrThrow19;
                            downloadInfo.retryAfter = query.getInt(i20);
                            int i21 = columnIndexOrThrow20;
                            downloadInfo.lastModify = query.getLong(i21);
                            int i22 = columnIndexOrThrow21;
                            if (query.isNull(i22)) {
                                downloadInfo.checksum = null;
                            } else {
                                downloadInfo.checksum = query.getString(i22);
                            }
                            int i23 = columnIndexOrThrow22;
                            if (query.getInt(i23) != 0) {
                                i5 = i20;
                                z2 = true;
                            } else {
                                i5 = i20;
                                z2 = false;
                            }
                            downloadInfo.uncompressArchive = z2;
                            downloadInfo.dateRemoved = query.getLong(query.getColumnIndexOrThrow("dateRemoved"));
                            ArrayList arrayList2 = (ArrayList) arrayMap.get(query.getString(columnIndexOrThrow));
                            if (arrayList2 == null) {
                                arrayList2 = new ArrayList();
                            }
                            int i24 = columnIndexOrThrow;
                            InfoAndPieces infoAndPieces = new InfoAndPieces();
                            infoAndPieces.info = downloadInfo;
                            infoAndPieces.pieces = arrayList2;
                            arrayList.add(infoAndPieces);
                            i8 = i12;
                            columnIndexOrThrow = i24;
                            columnIndexOrThrow4 = i10;
                            columnIndexOrThrow2 = i;
                            columnIndexOrThrow22 = i23;
                            columnIndexOrThrow6 = i13;
                            i9 = i3;
                            columnIndexOrThrow15 = i16;
                            columnIndexOrThrow19 = i5;
                            columnIndexOrThrow21 = i22;
                            columnIndexOrThrow5 = i15;
                            columnIndexOrThrow14 = i4;
                            columnIndexOrThrow16 = i17;
                            columnIndexOrThrow20 = i21;
                            columnIndexOrThrow3 = i2;
                        }
                        DownloadDao_Impl.this.__db.setTransactionSuccessful();
                        return arrayList;
                    } finally {
                        query.close();
                    }
                } finally {
                    DownloadDao_Impl.this.__db.endTransaction();
                }
            }

            protected void finalize() {
                acquire.release();
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public Flowable<InfoAndPieces> observeInfoAndPiecesById(final UUID id) {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadInfo WHERE id = ?", 1);
        String fromUUID = UUIDConverter.fromUUID(id);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        return RxRoom.createFlowable(this.__db, true, new String[]{"DownloadPiece", "DownloadInfo"}, new Callable<InfoAndPieces>() { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.10
            /* JADX WARN: Can't rename method to resolve collision */
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.concurrent.Callable
            public InfoAndPieces call() throws Exception {
                InfoAndPieces infoAndPieces;
                int i;
                DownloadDao_Impl.this.__db.beginTransaction();
                try {
                    Cursor query = DBUtil.query(DownloadDao_Impl.this.__db, acquire, true, null);
                    try {
                        int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
                        int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "dirPath");
                        int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
                        int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "fileName");
                        int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "description");
                        int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "mimeType");
                        int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "totalBytes");
                        int columnIndexOrThrow8 = CursorUtil.getColumnIndexOrThrow(query, "numPieces");
                        int columnIndexOrThrow9 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
                        int columnIndexOrThrow10 = CursorUtil.getColumnIndexOrThrow(query, "unmeteredConnectionsOnly");
                        int columnIndexOrThrow11 = CursorUtil.getColumnIndexOrThrow(query, "retry");
                        int columnIndexOrThrow12 = CursorUtil.getColumnIndexOrThrow(query, "partialSupport");
                        int columnIndexOrThrow13 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
                        int columnIndexOrThrow14 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
                        int columnIndexOrThrow15 = CursorUtil.getColumnIndexOrThrow(query, "visibility");
                        int columnIndexOrThrow16 = CursorUtil.getColumnIndexOrThrow(query, "hasMetadata");
                        int columnIndexOrThrow17 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                        int columnIndexOrThrow18 = CursorUtil.getColumnIndexOrThrow(query, "numFailed");
                        int columnIndexOrThrow19 = CursorUtil.getColumnIndexOrThrow(query, "retryAfter");
                        int columnIndexOrThrow20 = CursorUtil.getColumnIndexOrThrow(query, "lastModify");
                        int columnIndexOrThrow21 = CursorUtil.getColumnIndexOrThrow(query, "checksum");
                        int columnIndexOrThrow22 = CursorUtil.getColumnIndexOrThrow(query, "uncompressArchive");
                        ArrayMap arrayMap = new ArrayMap();
                        while (query.moveToNext()) {
                            int i2 = columnIndexOrThrow13;
                            String string = query.getString(columnIndexOrThrow);
                            if (((ArrayList) arrayMap.get(string)) == null) {
                                i = columnIndexOrThrow12;
                                arrayMap.put(string, new ArrayList());
                            } else {
                                i = columnIndexOrThrow12;
                            }
                            columnIndexOrThrow13 = i2;
                            columnIndexOrThrow12 = i;
                        }
                        int i3 = columnIndexOrThrow13;
                        int i4 = columnIndexOrThrow12;
                        query.moveToPosition(-1);
                        DownloadDao_Impl.this.__fetchRelationshipDownloadPieceAscomTachibanaDownloaderCoreModelDataEntityDownloadPiece(arrayMap);
                        if (query.moveToFirst()) {
                            DownloadInfo downloadInfo = new DownloadInfo(UriConverter.toUri(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.isNull(columnIndexOrThrow3) ? null : query.getString(columnIndexOrThrow3), query.isNull(columnIndexOrThrow4) ? null : query.getString(columnIndexOrThrow4));
                            downloadInfo.id = UUIDConverter.toUUID(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow));
                            if (query.isNull(columnIndexOrThrow5)) {
                                downloadInfo.description = null;
                            } else {
                                downloadInfo.description = query.getString(columnIndexOrThrow5);
                            }
                            if (query.isNull(columnIndexOrThrow6)) {
                                downloadInfo.mimeType = null;
                            } else {
                                downloadInfo.mimeType = query.getString(columnIndexOrThrow6);
                            }
                            downloadInfo.totalBytes = query.getLong(columnIndexOrThrow7);
                            downloadInfo.setNumPieces(query.getInt(columnIndexOrThrow8));
                            downloadInfo.statusCode = query.getInt(columnIndexOrThrow9);
                            downloadInfo.unmeteredConnectionsOnly = query.getInt(columnIndexOrThrow10) != 0;
                            downloadInfo.retry = query.getInt(columnIndexOrThrow11) != 0;
                            downloadInfo.partialSupport = query.getInt(i4) != 0;
                            if (query.isNull(i3)) {
                                downloadInfo.statusMsg = null;
                            } else {
                                downloadInfo.statusMsg = query.getString(i3);
                            }
                            downloadInfo.dateAdded = query.getLong(columnIndexOrThrow14);
                            downloadInfo.visibility = query.getInt(columnIndexOrThrow15);
                            downloadInfo.hasMetadata = query.getInt(columnIndexOrThrow16) != 0;
                            if (query.isNull(columnIndexOrThrow17)) {
                                downloadInfo.userAgent = null;
                            } else {
                                downloadInfo.userAgent = query.getString(columnIndexOrThrow17);
                            }
                            downloadInfo.numFailed = query.getInt(columnIndexOrThrow18);
                            downloadInfo.retryAfter = query.getInt(columnIndexOrThrow19);
                            downloadInfo.lastModify = query.getLong(columnIndexOrThrow20);
                            if (query.isNull(columnIndexOrThrow21)) {
                                downloadInfo.checksum = null;
                            } else {
                                downloadInfo.checksum = query.getString(columnIndexOrThrow21);
                            }
                            downloadInfo.uncompressArchive = query.getInt(columnIndexOrThrow22) != 0;
                            downloadInfo.dateRemoved = query.getLong(query.getColumnIndexOrThrow("dateRemoved"));
                            ArrayList arrayList = (ArrayList) arrayMap.get(query.getString(columnIndexOrThrow));
                            if (arrayList == null) {
                                arrayList = new ArrayList();
                            }
                            infoAndPieces = new InfoAndPieces();
                            infoAndPieces.info = downloadInfo;
                            infoAndPieces.pieces = arrayList;
                        } else {
                            infoAndPieces = null;
                        }
                        DownloadDao_Impl.this.__db.setTransactionSuccessful();
                        return infoAndPieces;
                    } finally {
                        query.close();
                    }
                } finally {
                    DownloadDao_Impl.this.__db.endTransaction();
                }
            }

            protected void finalize() {
                acquire.release();
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public Single<List<InfoAndPieces>> getAllInfoAndPiecesSingle() {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadInfo", 0);
        return RxRoom.createSingle(new Callable<List<InfoAndPieces>>() { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.11
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.concurrent.Callable
            public List<InfoAndPieces> call() throws Exception {
                int i;
                String string;
                int i2;
                String string2;
                int i3;
                boolean z;
                int i4;
                int i5;
                boolean z2;
                int i6;
                DownloadDao_Impl.this.__db.beginTransaction();
                try {
                    Cursor query = DBUtil.query(DownloadDao_Impl.this.__db, acquire, true, null);
                    try {
                        int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
                        int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "dirPath");
                        int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
                        int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "fileName");
                        int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "description");
                        int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "mimeType");
                        int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "totalBytes");
                        int columnIndexOrThrow8 = CursorUtil.getColumnIndexOrThrow(query, "numPieces");
                        int columnIndexOrThrow9 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
                        int columnIndexOrThrow10 = CursorUtil.getColumnIndexOrThrow(query, "unmeteredConnectionsOnly");
                        int columnIndexOrThrow11 = CursorUtil.getColumnIndexOrThrow(query, "retry");
                        int columnIndexOrThrow12 = CursorUtil.getColumnIndexOrThrow(query, "partialSupport");
                        int columnIndexOrThrow13 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
                        int columnIndexOrThrow14 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
                        int columnIndexOrThrow15 = CursorUtil.getColumnIndexOrThrow(query, "visibility");
                        int columnIndexOrThrow16 = CursorUtil.getColumnIndexOrThrow(query, "hasMetadata");
                        int columnIndexOrThrow17 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                        int columnIndexOrThrow18 = CursorUtil.getColumnIndexOrThrow(query, "numFailed");
                        int columnIndexOrThrow19 = CursorUtil.getColumnIndexOrThrow(query, "retryAfter");
                        int columnIndexOrThrow20 = CursorUtil.getColumnIndexOrThrow(query, "lastModify");
                        int columnIndexOrThrow21 = CursorUtil.getColumnIndexOrThrow(query, "checksum");
                        int columnIndexOrThrow22 = CursorUtil.getColumnIndexOrThrow(query, "uncompressArchive");
                        ArrayMap arrayMap = new ArrayMap();
                        while (query.moveToNext()) {
                            int i7 = columnIndexOrThrow13;
                            String string3 = query.getString(columnIndexOrThrow);
                            if (((ArrayList) arrayMap.get(string3)) == null) {
                                i6 = columnIndexOrThrow12;
                                arrayMap.put(string3, new ArrayList());
                            } else {
                                i6 = columnIndexOrThrow12;
                            }
                            columnIndexOrThrow13 = i7;
                            columnIndexOrThrow12 = i6;
                        }
                        int i8 = columnIndexOrThrow13;
                        int i9 = columnIndexOrThrow12;
                        query.moveToPosition(-1);
                        DownloadDao_Impl.this.__fetchRelationshipDownloadPieceAscomTachibanaDownloaderCoreModelDataEntityDownloadPiece(arrayMap);
                        ArrayList arrayList = new ArrayList(query.getCount());
                        while (query.moveToNext()) {
                            Uri uri = UriConverter.toUri(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2));
                            if (query.isNull(columnIndexOrThrow3)) {
                                i = columnIndexOrThrow2;
                                string = null;
                            } else {
                                i = columnIndexOrThrow2;
                                string = query.getString(columnIndexOrThrow3);
                            }
                            if (query.isNull(columnIndexOrThrow4)) {
                                i2 = columnIndexOrThrow3;
                                string2 = null;
                            } else {
                                i2 = columnIndexOrThrow3;
                                string2 = query.getString(columnIndexOrThrow4);
                            }
                            int i10 = columnIndexOrThrow4;
                            DownloadInfo downloadInfo = new DownloadInfo(uri, string, string2);
                            downloadInfo.id = UUIDConverter.toUUID(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow));
                            if (query.isNull(columnIndexOrThrow5)) {
                                downloadInfo.description = null;
                            } else {
                                downloadInfo.description = query.getString(columnIndexOrThrow5);
                            }
                            if (query.isNull(columnIndexOrThrow6)) {
                                downloadInfo.mimeType = null;
                            } else {
                                downloadInfo.mimeType = query.getString(columnIndexOrThrow6);
                            }
                            downloadInfo.totalBytes = query.getLong(columnIndexOrThrow7);
                            downloadInfo.setNumPieces(query.getInt(columnIndexOrThrow8));
                            downloadInfo.statusCode = query.getInt(columnIndexOrThrow9);
                            downloadInfo.unmeteredConnectionsOnly = query.getInt(columnIndexOrThrow10) != 0;
                            downloadInfo.retry = query.getInt(columnIndexOrThrow11) != 0;
                            int i11 = i9;
                            downloadInfo.partialSupport = query.getInt(i11) != 0;
                            int i12 = i8;
                            if (query.isNull(i12)) {
                                downloadInfo.statusMsg = null;
                            } else {
                                downloadInfo.statusMsg = query.getString(i12);
                            }
                            int i13 = columnIndexOrThrow6;
                            int i14 = columnIndexOrThrow14;
                            int i15 = columnIndexOrThrow5;
                            downloadInfo.dateAdded = query.getLong(i14);
                            int i16 = columnIndexOrThrow15;
                            downloadInfo.visibility = query.getInt(i16);
                            int i17 = columnIndexOrThrow16;
                            if (query.getInt(i17) != 0) {
                                i3 = i11;
                                z = true;
                            } else {
                                i3 = i11;
                                z = false;
                            }
                            downloadInfo.hasMetadata = z;
                            int i18 = columnIndexOrThrow17;
                            if (query.isNull(i18)) {
                                i4 = i14;
                                downloadInfo.userAgent = null;
                            } else {
                                i4 = i14;
                                downloadInfo.userAgent = query.getString(i18);
                            }
                            columnIndexOrThrow17 = i18;
                            int i19 = columnIndexOrThrow18;
                            downloadInfo.numFailed = query.getInt(i19);
                            columnIndexOrThrow18 = i19;
                            int i20 = columnIndexOrThrow19;
                            downloadInfo.retryAfter = query.getInt(i20);
                            int i21 = columnIndexOrThrow20;
                            downloadInfo.lastModify = query.getLong(i21);
                            int i22 = columnIndexOrThrow21;
                            if (query.isNull(i22)) {
                                downloadInfo.checksum = null;
                            } else {
                                downloadInfo.checksum = query.getString(i22);
                            }
                            int i23 = columnIndexOrThrow22;
                            if (query.getInt(i23) != 0) {
                                i5 = i20;
                                z2 = true;
                            } else {
                                i5 = i20;
                                z2 = false;
                            }
                            downloadInfo.uncompressArchive = z2;
                            downloadInfo.dateRemoved = query.getLong(query.getColumnIndexOrThrow("dateRemoved"));
                            ArrayList arrayList2 = (ArrayList) arrayMap.get(query.getString(columnIndexOrThrow));
                            if (arrayList2 == null) {
                                arrayList2 = new ArrayList();
                            }
                            int i24 = columnIndexOrThrow;
                            InfoAndPieces infoAndPieces = new InfoAndPieces();
                            infoAndPieces.info = downloadInfo;
                            infoAndPieces.pieces = arrayList2;
                            arrayList.add(infoAndPieces);
                            i8 = i12;
                            columnIndexOrThrow = i24;
                            columnIndexOrThrow4 = i10;
                            columnIndexOrThrow2 = i;
                            columnIndexOrThrow22 = i23;
                            columnIndexOrThrow6 = i13;
                            i9 = i3;
                            columnIndexOrThrow15 = i16;
                            columnIndexOrThrow19 = i5;
                            columnIndexOrThrow21 = i22;
                            columnIndexOrThrow5 = i15;
                            columnIndexOrThrow14 = i4;
                            columnIndexOrThrow16 = i17;
                            columnIndexOrThrow20 = i21;
                            columnIndexOrThrow3 = i2;
                        }
                        DownloadDao_Impl.this.__db.setTransactionSuccessful();
                        return arrayList;
                    } finally {
                        query.close();
                    }
                } finally {
                    DownloadDao_Impl.this.__db.endTransaction();
                }
            }

            protected void finalize() {
                acquire.release();
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public DownloadInfo getInfoById(final UUID id) {
        RoomSQLiteQuery roomSQLiteQuery;
        DownloadInfo downloadInfo;
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadInfo WHERE id = ?", 1);
        String fromUUID = UUIDConverter.fromUUID(id);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        this.__db.assertNotSuspendingTransaction();
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
            int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "dirPath");
            int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
            int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "fileName");
            int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "description");
            int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "mimeType");
            int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "totalBytes");
            int columnIndexOrThrow8 = CursorUtil.getColumnIndexOrThrow(query, "numPieces");
            int columnIndexOrThrow9 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
            int columnIndexOrThrow10 = CursorUtil.getColumnIndexOrThrow(query, "unmeteredConnectionsOnly");
            int columnIndexOrThrow11 = CursorUtil.getColumnIndexOrThrow(query, "retry");
            int columnIndexOrThrow12 = CursorUtil.getColumnIndexOrThrow(query, "partialSupport");
            int columnIndexOrThrow13 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
            int columnIndexOrThrow14 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
            roomSQLiteQuery = acquire;
            try {
                int columnIndexOrThrow15 = CursorUtil.getColumnIndexOrThrow(query, "visibility");
                int columnIndexOrThrow16 = CursorUtil.getColumnIndexOrThrow(query, "hasMetadata");
                int columnIndexOrThrow17 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                int columnIndexOrThrow18 = CursorUtil.getColumnIndexOrThrow(query, "numFailed");
                int columnIndexOrThrow19 = CursorUtil.getColumnIndexOrThrow(query, "retryAfter");
                int columnIndexOrThrow20 = CursorUtil.getColumnIndexOrThrow(query, "lastModify");
                int columnIndexOrThrow21 = CursorUtil.getColumnIndexOrThrow(query, "checksum");
                int columnIndexOrThrow22 = CursorUtil.getColumnIndexOrThrow(query, "uncompressArchive");
                if (query.moveToFirst()) {
                    DownloadInfo downloadInfo2 = new DownloadInfo(UriConverter.toUri(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.isNull(columnIndexOrThrow3) ? null : query.getString(columnIndexOrThrow3), query.isNull(columnIndexOrThrow4) ? null : query.getString(columnIndexOrThrow4));
                    downloadInfo2.id = UUIDConverter.toUUID(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow));
                    if (query.isNull(columnIndexOrThrow5)) {
                        downloadInfo2.description = null;
                    } else {
                        downloadInfo2.description = query.getString(columnIndexOrThrow5);
                    }
                    if (query.isNull(columnIndexOrThrow6)) {
                        downloadInfo2.mimeType = null;
                    } else {
                        downloadInfo2.mimeType = query.getString(columnIndexOrThrow6);
                    }
                    downloadInfo2.totalBytes = query.getLong(columnIndexOrThrow7);
                    downloadInfo2.setNumPieces(query.getInt(columnIndexOrThrow8));
                    downloadInfo2.statusCode = query.getInt(columnIndexOrThrow9);
                    downloadInfo2.unmeteredConnectionsOnly = query.getInt(columnIndexOrThrow10) != 0;
                    downloadInfo2.retry = query.getInt(columnIndexOrThrow11) != 0;
                    downloadInfo2.partialSupport = query.getInt(columnIndexOrThrow12) != 0;
                    if (query.isNull(columnIndexOrThrow13)) {
                        downloadInfo2.statusMsg = null;
                    } else {
                        downloadInfo2.statusMsg = query.getString(columnIndexOrThrow13);
                    }
                    downloadInfo2.dateAdded = query.getLong(columnIndexOrThrow14);
                    downloadInfo2.visibility = query.getInt(columnIndexOrThrow15);
                    downloadInfo2.hasMetadata = query.getInt(columnIndexOrThrow16) != 0;
                    if (query.isNull(columnIndexOrThrow17)) {
                        downloadInfo2.userAgent = null;
                    } else {
                        downloadInfo2.userAgent = query.getString(columnIndexOrThrow17);
                    }
                    downloadInfo2.numFailed = query.getInt(columnIndexOrThrow18);
                    downloadInfo2.retryAfter = query.getInt(columnIndexOrThrow19);
                    downloadInfo2.lastModify = query.getLong(columnIndexOrThrow20);
                    if (query.isNull(columnIndexOrThrow21)) {
                        downloadInfo2.checksum = null;
                    } else {
                        downloadInfo2.checksum = query.getString(columnIndexOrThrow21);
                    }
                    downloadInfo2.uncompressArchive = query.getInt(columnIndexOrThrow22) != 0;
                    downloadInfo2.dateRemoved = query.getLong(query.getColumnIndexOrThrow("dateRemoved"));
                    downloadInfo = downloadInfo2;
                } else {
                    downloadInfo = null;
                }
                query.close();
                roomSQLiteQuery.release();
                return downloadInfo;
            } finally {
                query.close();
                roomSQLiteQuery.release();
            }
        } finally {
            acquire.release();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public Single<DownloadInfo> getInfoByIdSingle(final UUID id) {
        final RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadInfo WHERE id = ?", 1);
        String fromUUID = UUIDConverter.fromUUID(id);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        return RxRoom.createSingle(new Callable<DownloadInfo>() { // from class: com.tachibana.downloader.core.storage.dao.DownloadDao_Impl.12
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public DownloadInfo call() throws Exception {
                DownloadInfo downloadInfo;
                Cursor query = DBUtil.query(DownloadDao_Impl.this.__db, acquire, false, null);
                try {
                    int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
                    int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "dirPath");
                    int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, BrowserContextMenuDialog.TAG_URL);
                    int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "fileName");
                    int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "description");
                    int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "mimeType");
                    int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "totalBytes");
                    int columnIndexOrThrow8 = CursorUtil.getColumnIndexOrThrow(query, "numPieces");
                    int columnIndexOrThrow9 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
                    int columnIndexOrThrow10 = CursorUtil.getColumnIndexOrThrow(query, "unmeteredConnectionsOnly");
                    int columnIndexOrThrow11 = CursorUtil.getColumnIndexOrThrow(query, "retry");
                    int columnIndexOrThrow12 = CursorUtil.getColumnIndexOrThrow(query, "partialSupport");
                    int columnIndexOrThrow13 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
                    try {
                        int columnIndexOrThrow14 = CursorUtil.getColumnIndexOrThrow(query, "dateAdded");
                        int columnIndexOrThrow15 = CursorUtil.getColumnIndexOrThrow(query, "visibility");
                        int columnIndexOrThrow16 = CursorUtil.getColumnIndexOrThrow(query, "hasMetadata");
                        int columnIndexOrThrow17 = CursorUtil.getColumnIndexOrThrow(query, "userAgent");
                        int columnIndexOrThrow18 = CursorUtil.getColumnIndexOrThrow(query, "numFailed");
                        int columnIndexOrThrow19 = CursorUtil.getColumnIndexOrThrow(query, "retryAfter");
                        int columnIndexOrThrow20 = CursorUtil.getColumnIndexOrThrow(query, "lastModify");
                        int columnIndexOrThrow21 = CursorUtil.getColumnIndexOrThrow(query, "checksum");
                        int columnIndexOrThrow22 = CursorUtil.getColumnIndexOrThrow(query, "uncompressArchive");
                        if (query.moveToFirst()) {
                            DownloadInfo downloadInfo2 = new DownloadInfo(UriConverter.toUri(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.isNull(columnIndexOrThrow3) ? null : query.getString(columnIndexOrThrow3), query.isNull(columnIndexOrThrow4) ? null : query.getString(columnIndexOrThrow4));
                            downloadInfo2.id = UUIDConverter.toUUID(query.isNull(columnIndexOrThrow) ? null : query.getString(columnIndexOrThrow));
                            if (query.isNull(columnIndexOrThrow5)) {
                                downloadInfo2.description = null;
                            } else {
                                downloadInfo2.description = query.getString(columnIndexOrThrow5);
                            }
                            if (query.isNull(columnIndexOrThrow6)) {
                                downloadInfo2.mimeType = null;
                            } else {
                                downloadInfo2.mimeType = query.getString(columnIndexOrThrow6);
                            }
                            downloadInfo2.totalBytes = query.getLong(columnIndexOrThrow7);
                            downloadInfo2.setNumPieces(query.getInt(columnIndexOrThrow8));
                            downloadInfo2.statusCode = query.getInt(columnIndexOrThrow9);
                            downloadInfo2.unmeteredConnectionsOnly = query.getInt(columnIndexOrThrow10) != 0;
                            downloadInfo2.retry = query.getInt(columnIndexOrThrow11) != 0;
                            downloadInfo2.partialSupport = query.getInt(columnIndexOrThrow12) != 0;
                            if (query.isNull(columnIndexOrThrow13)) {
                                downloadInfo2.statusMsg = null;
                            } else {
                                downloadInfo2.statusMsg = query.getString(columnIndexOrThrow13);
                            }
                            downloadInfo2.dateAdded = query.getLong(columnIndexOrThrow14);
                            downloadInfo2.visibility = query.getInt(columnIndexOrThrow15);
                            downloadInfo2.hasMetadata = query.getInt(columnIndexOrThrow16) != 0;
                            if (query.isNull(columnIndexOrThrow17)) {
                                downloadInfo2.userAgent = null;
                            } else {
                                downloadInfo2.userAgent = query.getString(columnIndexOrThrow17);
                            }
                            downloadInfo2.numFailed = query.getInt(columnIndexOrThrow18);
                            downloadInfo2.retryAfter = query.getInt(columnIndexOrThrow19);
                            downloadInfo2.lastModify = query.getLong(columnIndexOrThrow20);
                            if (query.isNull(columnIndexOrThrow21)) {
                                downloadInfo2.checksum = null;
                            } else {
                                downloadInfo2.checksum = query.getString(columnIndexOrThrow21);
                            }
                            downloadInfo2.uncompressArchive = query.getInt(columnIndexOrThrow22) != 0;
                            downloadInfo2.dateRemoved = query.getLong(query.getColumnIndexOrThrow("dateRemoved"));
                            downloadInfo = downloadInfo2;
                        } else {
                            downloadInfo = null;
                        }
                        if (downloadInfo == null) {
                            StringBuilder sb = new StringBuilder("Query returned empty result set: ");
                            try {
                                throw new EmptyResultSetException(sb.toString());
                            } catch (Throwable th) {
                                query.close();
                                throw th;
                            }
                        }
                        query.close();
                        return downloadInfo;
                    } catch (Throwable th2) {
                    }
                } catch (Throwable th3) {
                }
                return null;
            }

            protected void finalize() {
                acquire.release();
            }
        });
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public List<DownloadPiece> getPiecesById(final UUID infoId) {
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadPiece WHERE infoId = ?", 1);
        String fromUUID = UUIDConverter.fromUUID(infoId);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        this.__db.assertNotSuspendingTransaction();
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "pieceIndex");
            int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "infoId");
            int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "size");
            int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "curBytes");
            int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
            int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
            int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "speed");
            ArrayList arrayList = new ArrayList(query.getCount());
            while (query.moveToNext()) {
                DownloadPiece downloadPiece = new DownloadPiece(UUIDConverter.toUUID(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.getInt(columnIndexOrThrow), query.getLong(columnIndexOrThrow3), query.getLong(columnIndexOrThrow4));
                downloadPiece.statusCode = query.getInt(columnIndexOrThrow5);
                if (query.isNull(columnIndexOrThrow6)) {
                    downloadPiece.statusMsg = null;
                } else {
                    downloadPiece.statusMsg = query.getString(columnIndexOrThrow6);
                }
                downloadPiece.speed = query.getLong(columnIndexOrThrow7);
                arrayList.add(downloadPiece);
            }
            return arrayList;
        } finally {
            query.close();
            acquire.release();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public List<DownloadPiece> getPiecesByIdSorted(final UUID infoId) {
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadPiece WHERE infoId = ? ORDER BY statusCode ASC", 1);
        String fromUUID = UUIDConverter.fromUUID(infoId);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        this.__db.assertNotSuspendingTransaction();
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "pieceIndex");
            int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "infoId");
            int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "size");
            int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "curBytes");
            int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
            int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
            int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "speed");
            ArrayList arrayList = new ArrayList(query.getCount());
            while (query.moveToNext()) {
                DownloadPiece downloadPiece = new DownloadPiece(UUIDConverter.toUUID(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.getInt(columnIndexOrThrow), query.getLong(columnIndexOrThrow3), query.getLong(columnIndexOrThrow4));
                downloadPiece.statusCode = query.getInt(columnIndexOrThrow5);
                if (query.isNull(columnIndexOrThrow6)) {
                    downloadPiece.statusMsg = null;
                } else {
                    downloadPiece.statusMsg = query.getString(columnIndexOrThrow6);
                }
                downloadPiece.speed = query.getLong(columnIndexOrThrow7);
                arrayList.add(downloadPiece);
            }
            return arrayList;
        } finally {
            query.close();
            acquire.release();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public DownloadPiece getPiece(final int index, final UUID infoId) {
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM DownloadPiece WHERE pieceIndex = ? AND infoId = ?", 2);
        acquire.bindLong(1, index);
        String fromUUID = UUIDConverter.fromUUID(infoId);
        if (fromUUID == null) {
            acquire.bindNull(2);
        } else {
            acquire.bindString(2, fromUUID);
        }
        this.__db.assertNotSuspendingTransaction();
        DownloadPiece downloadPiece = null;
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "pieceIndex");
            int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "infoId");
            int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "size");
            int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "curBytes");
            int columnIndexOrThrow5 = CursorUtil.getColumnIndexOrThrow(query, "statusCode");
            int columnIndexOrThrow6 = CursorUtil.getColumnIndexOrThrow(query, "statusMsg");
            int columnIndexOrThrow7 = CursorUtil.getColumnIndexOrThrow(query, "speed");
            if (query.moveToFirst()) {
                DownloadPiece downloadPiece2 = new DownloadPiece(UUIDConverter.toUUID(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.getInt(columnIndexOrThrow), query.getLong(columnIndexOrThrow3), query.getLong(columnIndexOrThrow4));
                downloadPiece2.statusCode = query.getInt(columnIndexOrThrow5);
                if (query.isNull(columnIndexOrThrow6)) {
                    downloadPiece2.statusMsg = null;
                } else {
                    downloadPiece2.statusMsg = query.getString(columnIndexOrThrow6);
                }
                downloadPiece2.speed = query.getLong(columnIndexOrThrow7);
                downloadPiece = downloadPiece2;
            }
            return downloadPiece;
        } finally {
            query.close();
            acquire.release();
        }
    }

    @Override // com.tachibana.downloader.core.storage.dao.DownloadDao
    public List<Header> getHeadersById(final UUID infoId) {
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire("SELECT * FROM download_info_headers WHERE infoId = ?", 1);
        String fromUUID = UUIDConverter.fromUUID(infoId);
        if (fromUUID == null) {
            acquire.bindNull(1);
        } else {
            acquire.bindString(1, fromUUID);
        }
        this.__db.assertNotSuspendingTransaction();
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndexOrThrow = CursorUtil.getColumnIndexOrThrow(query, "id");
            int columnIndexOrThrow2 = CursorUtil.getColumnIndexOrThrow(query, "infoId");
            int columnIndexOrThrow3 = CursorUtil.getColumnIndexOrThrow(query, "name");
            int columnIndexOrThrow4 = CursorUtil.getColumnIndexOrThrow(query, "value");
            ArrayList arrayList = new ArrayList(query.getCount());
            while (query.moveToNext()) {
                Header header = new Header(UUIDConverter.toUUID(query.isNull(columnIndexOrThrow2) ? null : query.getString(columnIndexOrThrow2)), query.isNull(columnIndexOrThrow3) ? null : query.getString(columnIndexOrThrow3), query.isNull(columnIndexOrThrow4) ? null : query.getString(columnIndexOrThrow4));
                header.id = query.getLong(columnIndexOrThrow);
                arrayList.add(header);
            }
            return arrayList;
        } finally {
            query.close();
            acquire.release();
        }
    }

    public static List<Class<?>> getRequiredConverters() {
        return Collections.EMPTY_LIST;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void __fetchRelationshipDownloadPieceAscomTachibanaDownloaderCoreModelDataEntityDownloadPiece(final ArrayMap<String, ArrayList<DownloadPiece>> _map) {
        int i;
        Set<String> keySet = _map.keySet();
        if (keySet.isEmpty()) {
            return;
        }
        if (_map.size() > 999) {
            ArrayMap<String, ArrayList<DownloadPiece>> arrayMap = new ArrayMap<>(RoomDatabase.MAX_BIND_PARAMETER_CNT);
            int size = _map.size();
            int i2 = 0;
            while (i2 < size) {
                i = 0;
                while (i2 < size) {
                    arrayMap.put(_map.keyAt(i2), _map.valueAt(i2));
                    i2++;
                    i++;
                    if (i == 999) {
                        break;
                    }
                }
                __fetchRelationshipDownloadPieceAscomTachibanaDownloaderCoreModelDataEntityDownloadPiece(arrayMap);
                arrayMap = new ArrayMap<>(RoomDatabase.MAX_BIND_PARAMETER_CNT);
            }
        }
        StringBuilder newStringBuilder = StringUtil.newStringBuilder();
        newStringBuilder.append("SELECT `pieceIndex`,`infoId`,`size`,`curBytes`,`statusCode`,`statusMsg`,`speed` FROM `DownloadPiece` WHERE `infoId` IN (");
        int size2 = keySet.size();
        StringUtil.appendPlaceholders(newStringBuilder, size2);
        newStringBuilder.append(")");
        RoomSQLiteQuery acquire = RoomSQLiteQuery.acquire(newStringBuilder.toString(), size2);
        int i3 = 1;
        for (String str : keySet) {
            if (str == null) {
                acquire.bindNull(i3);
            } else {
                acquire.bindString(i3, str);
            }
            i3++;
        }
        Cursor query = DBUtil.query(this.__db, acquire, false, null);
        try {
            int columnIndex = CursorUtil.getColumnIndex(query, "infoId");
            if (columnIndex == -1) {
                return;
            }
            while (query.moveToNext()) {
                ArrayList<DownloadPiece> arrayList = _map.get(query.getString(columnIndex));
                if (arrayList != null) {
                    DownloadPiece downloadPiece = new DownloadPiece(UUIDConverter.toUUID(query.isNull(1) ? null : query.getString(1)), query.getInt(0), query.getLong(2), query.getLong(3));
                    downloadPiece.statusCode = query.getInt(4);
                    if (query.isNull(5)) {
                        downloadPiece.statusMsg = null;
                    } else {
                        downloadPiece.statusMsg = query.getString(5);
                    }
                    downloadPiece.speed = query.getLong(6);
                    arrayList.add(downloadPiece);
                }
            }
        } finally {
            query.close();
        }
    }
    /* DM 2.0 (D2): адаптер условного UPDATE — строка, уже помеченная удалённой (199),
     * не перезаписывается. Именованный вложенный класс (не анонимный), чтобы не сдвигать
     * нумерацию анонимных классов сгенерированного Room-кода. */
    private static final class UpdateIfNotRemovedAdapter extends EntityDeletionOrUpdateAdapter<DownloadInfo> {
        UpdateIfNotRemovedAdapter(RoomDatabase __db) {
            super(__db);
        }

        @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
        public String createQuery() {
            return "UPDATE OR ABORT `DownloadInfo` SET `id` = ?,`dirPath` = ?,`url` = ?,`fileName` = ?,`description` = ?,`mimeType` = ?,`totalBytes` = ?,`numPieces` = ?,`statusCode` = ?,`unmeteredConnectionsOnly` = ?,`retry` = ?,`partialSupport` = ?,`statusMsg` = ?,`dateAdded` = ?,`visibility` = ?,`hasMetadata` = ?,`userAgent` = ?,`numFailed` = ?,`retryAfter` = ?,`lastModify` = ?,`checksum` = ?,`uncompressArchive` = ?,`dateRemoved` = ? WHERE `id` = ? AND `statusCode` != 199";
        }

        @Override // androidx.room.EntityDeletionOrUpdateAdapter
        public void bind(SupportSQLiteStatement supportSQLiteStatement, DownloadInfo downloadInfo) {
            String fromUUID = UUIDConverter.fromUUID(downloadInfo.id);
            if (fromUUID == null) {
                supportSQLiteStatement.bindNull(1);
            } else {
                supportSQLiteStatement.bindString(1, fromUUID);
            }
            String fromUri = UriConverter.fromUri(downloadInfo.dirPath);
            if (fromUri == null) {
                supportSQLiteStatement.bindNull(2);
            } else {
                supportSQLiteStatement.bindString(2, fromUri);
            }
            if (downloadInfo.url == null) {
                supportSQLiteStatement.bindNull(3);
            } else {
                supportSQLiteStatement.bindString(3, downloadInfo.url);
            }
            if (downloadInfo.fileName == null) {
                supportSQLiteStatement.bindNull(4);
            } else {
                supportSQLiteStatement.bindString(4, downloadInfo.fileName);
            }
            if (downloadInfo.description == null) {
                supportSQLiteStatement.bindNull(5);
            } else {
                supportSQLiteStatement.bindString(5, downloadInfo.description);
            }
            if (downloadInfo.mimeType == null) {
                supportSQLiteStatement.bindNull(6);
            } else {
                supportSQLiteStatement.bindString(6, downloadInfo.mimeType);
            }
            supportSQLiteStatement.bindLong(7, downloadInfo.totalBytes);
            supportSQLiteStatement.bindLong(8, downloadInfo.getNumPieces());
            supportSQLiteStatement.bindLong(9, downloadInfo.statusCode);
            supportSQLiteStatement.bindLong(10, downloadInfo.unmeteredConnectionsOnly ? 1L : 0L);
            supportSQLiteStatement.bindLong(11, downloadInfo.retry ? 1L : 0L);
            supportSQLiteStatement.bindLong(12, downloadInfo.partialSupport ? 1L : 0L);
            if (downloadInfo.statusMsg == null) {
                supportSQLiteStatement.bindNull(13);
            } else {
                supportSQLiteStatement.bindString(13, downloadInfo.statusMsg);
            }
            supportSQLiteStatement.bindLong(14, downloadInfo.dateAdded);
            supportSQLiteStatement.bindLong(15, downloadInfo.visibility);
            supportSQLiteStatement.bindLong(16, downloadInfo.hasMetadata ? 1L : 0L);
            if (downloadInfo.userAgent == null) {
                supportSQLiteStatement.bindNull(17);
            } else {
                supportSQLiteStatement.bindString(17, downloadInfo.userAgent);
            }
            supportSQLiteStatement.bindLong(18, downloadInfo.numFailed);
            supportSQLiteStatement.bindLong(19, downloadInfo.retryAfter);
            supportSQLiteStatement.bindLong(20, downloadInfo.lastModify);
            if (downloadInfo.checksum == null) {
                supportSQLiteStatement.bindNull(21);
            } else {
                supportSQLiteStatement.bindString(21, downloadInfo.checksum);
            }
            supportSQLiteStatement.bindLong(22, downloadInfo.uncompressArchive ? 1L : 0L);
            supportSQLiteStatement.bindLong(23, downloadInfo.dateRemoved);
            String fromUUID2 = UUIDConverter.fromUUID(downloadInfo.id);
            if (fromUUID2 == null) {
                supportSQLiteStatement.bindNull(24);
            } else {
                supportSQLiteStatement.bindString(24, fromUUID2);
            }
        }
    }

}
