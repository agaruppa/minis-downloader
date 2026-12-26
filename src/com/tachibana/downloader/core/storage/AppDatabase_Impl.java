package com.tachibana.downloader.core.storage;

import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomMasterTable;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao;
import com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao_Impl;
import com.tachibana.downloader.core.storage.dao.DownloadDao;
import com.tachibana.downloader.core.storage.dao.DownloadDao_Impl;
import com.tachibana.downloader.core.storage.dao.UserAgentDao;
import com.tachibana.downloader.core.storage.dao.UserAgentDao_Impl;
import com.tachibana.downloader.ui.browser.BrowserContextMenuDialog;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* loaded from: classes3.dex */
public final class AppDatabase_Impl extends AppDatabase {
    private volatile BrowserBookmarksDao _browserBookmarksDao;
    private volatile DownloadDao _downloadDao;
    private volatile UserAgentDao _userAgentDao;

    @Override // androidx.room.RoomDatabase
    protected SupportSQLiteOpenHelper createOpenHelper(DatabaseConfiguration configuration) {
        return configuration.sqliteOpenHelperFactory.create(SupportSQLiteOpenHelper.Configuration.builder(configuration.context).name(configuration.name).callback(new RoomOpenHelper(configuration, new RoomOpenHelper.Delegate(7) { // from class: com.tachibana.downloader.core.storage.AppDatabase_Impl.1
            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onPostMigrate(SupportSQLiteDatabase _db) {
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void createAllTables(SupportSQLiteDatabase _db) {
                _db.execSQL("CREATE TABLE IF NOT EXISTS `DownloadInfo` (`id` TEXT NOT NULL, `dirPath` TEXT NOT NULL, `url` TEXT NOT NULL, `fileName` TEXT NOT NULL, `description` TEXT, `mimeType` TEXT, `totalBytes` INTEGER NOT NULL, `numPieces` INTEGER NOT NULL, `statusCode` INTEGER NOT NULL, `unmeteredConnectionsOnly` INTEGER NOT NULL, `retry` INTEGER NOT NULL, `partialSupport` INTEGER NOT NULL, `statusMsg` TEXT, `dateAdded` INTEGER NOT NULL, `visibility` INTEGER NOT NULL, `hasMetadata` INTEGER NOT NULL, `userAgent` TEXT, `numFailed` INTEGER NOT NULL, `retryAfter` INTEGER NOT NULL, `lastModify` INTEGER NOT NULL, `checksum` TEXT, `uncompressArchive` INTEGER NOT NULL,`dateRemoved` INTEGER NOT NULL, PRIMARY KEY(`id`))");
                _db.execSQL("CREATE TABLE IF NOT EXISTS `DownloadPiece` (`pieceIndex` INTEGER NOT NULL, `infoId` TEXT NOT NULL, `size` INTEGER NOT NULL, `curBytes` INTEGER NOT NULL, `statusCode` INTEGER NOT NULL, `statusMsg` TEXT, `speed` INTEGER NOT NULL, PRIMARY KEY(`pieceIndex`, `infoId`), FOREIGN KEY(`infoId`) REFERENCES `DownloadInfo`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                _db.execSQL("CREATE INDEX IF NOT EXISTS `index_DownloadPiece_infoId` ON `DownloadPiece` (`infoId`)");
                _db.execSQL("CREATE TABLE IF NOT EXISTS `download_info_headers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `infoId` TEXT NOT NULL, `name` TEXT, `value` TEXT, FOREIGN KEY(`infoId`) REFERENCES `DownloadInfo`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                _db.execSQL("CREATE INDEX IF NOT EXISTS `index_download_info_headers_infoId` ON `download_info_headers` (`infoId`)");
                _db.execSQL("CREATE TABLE IF NOT EXISTS `UserAgent` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userAgent` TEXT NOT NULL, `readOnly` INTEGER NOT NULL)");
                _db.execSQL("CREATE TABLE IF NOT EXISTS `BrowserBookmark` (`url` TEXT NOT NULL, `name` TEXT NOT NULL, `dateAdded` INTEGER NOT NULL, PRIMARY KEY(`url`))");
                _db.execSQL(RoomMasterTable.CREATE_QUERY);
                _db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '77d96137e46cc4315ecfa01223d429cf')");
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void dropAllTables(SupportSQLiteDatabase _db) {
                _db.execSQL("DROP TABLE IF EXISTS `DownloadInfo`");
                _db.execSQL("DROP TABLE IF EXISTS `DownloadPiece`");
                _db.execSQL("DROP TABLE IF EXISTS `download_info_headers`");
                _db.execSQL("DROP TABLE IF EXISTS `UserAgent`");
                _db.execSQL("DROP TABLE IF EXISTS `BrowserBookmark`");
                if (AppDatabase_Impl.this.mCallbacks != null) {
                    int size = AppDatabase_Impl.this.mCallbacks.size();
                    for (int i = 0; i < size; i++) {
                        ((RoomDatabase.Callback) AppDatabase_Impl.this.mCallbacks.get(i)).onDestructiveMigration(_db);
                    }
                }
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onCreate(SupportSQLiteDatabase _db) {
                if (AppDatabase_Impl.this.mCallbacks != null) {
                    int size = AppDatabase_Impl.this.mCallbacks.size();
                    for (int i = 0; i < size; i++) {
                        ((RoomDatabase.Callback) AppDatabase_Impl.this.mCallbacks.get(i)).onCreate(_db);
                    }
                }
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onOpen(SupportSQLiteDatabase _db) {
                AppDatabase_Impl.this.mDatabase = _db;
                _db.execSQL("PRAGMA foreign_keys = ON");
                AppDatabase_Impl.this.internalInitInvalidationTracker(_db);
                if (AppDatabase_Impl.this.mCallbacks != null) {
                    int size = AppDatabase_Impl.this.mCallbacks.size();
                    for (int i = 0; i < size; i++) {
                        ((RoomDatabase.Callback) AppDatabase_Impl.this.mCallbacks.get(i)).onOpen(_db);
                    }
                }
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onPreMigrate(SupportSQLiteDatabase _db) {
                DBUtil.dropFtsSyncTriggers(_db);
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public RoomOpenHelper.ValidationResult onValidateSchema(SupportSQLiteDatabase _db) {
                HashMap hashMap = new HashMap(22);
                hashMap.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, 1));
                hashMap.put("dirPath", new TableInfo.Column("dirPath", "TEXT", true, 0, null, 1));
                hashMap.put(BrowserContextMenuDialog.TAG_URL, new TableInfo.Column(BrowserContextMenuDialog.TAG_URL, "TEXT", true, 0, null, 1));
                hashMap.put("fileName", new TableInfo.Column("fileName", "TEXT", true, 0, null, 1));
                hashMap.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, 1));
                hashMap.put("mimeType", new TableInfo.Column("mimeType", "TEXT", false, 0, null, 1));
                hashMap.put("totalBytes", new TableInfo.Column("totalBytes", "INTEGER", true, 0, null, 1));
                hashMap.put("numPieces", new TableInfo.Column("numPieces", "INTEGER", true, 0, null, 1));
                hashMap.put("statusCode", new TableInfo.Column("statusCode", "INTEGER", true, 0, null, 1));
                hashMap.put("unmeteredConnectionsOnly", new TableInfo.Column("unmeteredConnectionsOnly", "INTEGER", true, 0, null, 1));
                hashMap.put("retry", new TableInfo.Column("retry", "INTEGER", true, 0, null, 1));
                hashMap.put("partialSupport", new TableInfo.Column("partialSupport", "INTEGER", true, 0, null, 1));
                hashMap.put("statusMsg", new TableInfo.Column("statusMsg", "TEXT", false, 0, null, 1));
                hashMap.put("dateAdded", new TableInfo.Column("dateAdded", "INTEGER", true, 0, null, 1));
                hashMap.put("visibility", new TableInfo.Column("visibility", "INTEGER", true, 0, null, 1));
                hashMap.put("hasMetadata", new TableInfo.Column("hasMetadata", "INTEGER", true, 0, null, 1));
                hashMap.put("userAgent", new TableInfo.Column("userAgent", "TEXT", false, 0, null, 1));
                hashMap.put("numFailed", new TableInfo.Column("numFailed", "INTEGER", true, 0, null, 1));
                hashMap.put("retryAfter", new TableInfo.Column("retryAfter", "INTEGER", true, 0, null, 1));
                hashMap.put("lastModify", new TableInfo.Column("lastModify", "INTEGER", true, 0, null, 1));
                hashMap.put("checksum", new TableInfo.Column("checksum", "TEXT", false, 0, null, 1));
                hashMap.put("uncompressArchive", new TableInfo.Column("uncompressArchive", "INTEGER", true, 0, null, 1));
                hashMap.put("dateRemoved", new TableInfo.Column("dateRemoved", "INTEGER", true, 0, null, 1));
                TableInfo tableInfo = new TableInfo("DownloadInfo", hashMap, new HashSet(0), new HashSet(0));
                TableInfo read = TableInfo.read(_db, "DownloadInfo");
                if (!tableInfo.equals(read)) {
                    return new RoomOpenHelper.ValidationResult(false, "DownloadInfo(com.tachibana.downloader.core.model.data.entity.DownloadInfo).\n Expected:\n" + tableInfo + "\n Found:\n" + read);
                }
                HashMap hashMap2 = new HashMap(7);
                hashMap2.put("pieceIndex", new TableInfo.Column("pieceIndex", "INTEGER", true, 1, null, 1));
                hashMap2.put("infoId", new TableInfo.Column("infoId", "TEXT", true, 2, null, 1));
                hashMap2.put("size", new TableInfo.Column("size", "INTEGER", true, 0, null, 1));
                hashMap2.put("curBytes", new TableInfo.Column("curBytes", "INTEGER", true, 0, null, 1));
                hashMap2.put("statusCode", new TableInfo.Column("statusCode", "INTEGER", true, 0, null, 1));
                hashMap2.put("statusMsg", new TableInfo.Column("statusMsg", "TEXT", false, 0, null, 1));
                hashMap2.put("speed", new TableInfo.Column("speed", "INTEGER", true, 0, null, 1));
                HashSet hashSet = new HashSet(1);
                hashSet.add(new TableInfo.ForeignKey("DownloadInfo", "CASCADE", "NO ACTION", Arrays.asList("infoId"), Arrays.asList("id")));
                HashSet hashSet2 = new HashSet(1);
                hashSet2.add(new TableInfo.Index("index_DownloadPiece_infoId", false, Arrays.asList("infoId"), Arrays.asList("ASC")));
                TableInfo tableInfo2 = new TableInfo("DownloadPiece", hashMap2, hashSet, hashSet2);
                TableInfo read2 = TableInfo.read(_db, "DownloadPiece");
                if (!tableInfo2.equals(read2)) {
                    return new RoomOpenHelper.ValidationResult(false, "DownloadPiece(com.tachibana.downloader.core.model.data.entity.DownloadPiece).\n Expected:\n" + tableInfo2 + "\n Found:\n" + read2);
                }
                HashMap hashMap3 = new HashMap(4);
                hashMap3.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, 1));
                hashMap3.put("infoId", new TableInfo.Column("infoId", "TEXT", true, 0, null, 1));
                hashMap3.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, 1));
                hashMap3.put("value", new TableInfo.Column("value", "TEXT", false, 0, null, 1));
                HashSet hashSet3 = new HashSet(1);
                hashSet3.add(new TableInfo.ForeignKey("DownloadInfo", "CASCADE", "NO ACTION", Arrays.asList("infoId"), Arrays.asList("id")));
                HashSet hashSet4 = new HashSet(1);
                hashSet4.add(new TableInfo.Index("index_download_info_headers_infoId", false, Arrays.asList("infoId"), Arrays.asList("ASC")));
                TableInfo tableInfo3 = new TableInfo("download_info_headers", hashMap3, hashSet3, hashSet4);
                TableInfo read3 = TableInfo.read(_db, "download_info_headers");
                if (!tableInfo3.equals(read3)) {
                    return new RoomOpenHelper.ValidationResult(false, "download_info_headers(com.tachibana.downloader.core.model.data.entity.Header).\n Expected:\n" + tableInfo3 + "\n Found:\n" + read3);
                }
                HashMap hashMap4 = new HashMap(3);
                hashMap4.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, 1));
                hashMap4.put("userAgent", new TableInfo.Column("userAgent", "TEXT", true, 0, null, 1));
                hashMap4.put("readOnly", new TableInfo.Column("readOnly", "INTEGER", true, 0, null, 1));
                TableInfo tableInfo4 = new TableInfo("UserAgent", hashMap4, new HashSet(0), new HashSet(0));
                TableInfo read4 = TableInfo.read(_db, "UserAgent");
                if (!tableInfo4.equals(read4)) {
                    return new RoomOpenHelper.ValidationResult(false, "UserAgent(com.tachibana.downloader.core.model.data.entity.UserAgent).\n Expected:\n" + tableInfo4 + "\n Found:\n" + read4);
                }
                HashMap hashMap5 = new HashMap(3);
                hashMap5.put(BrowserContextMenuDialog.TAG_URL, new TableInfo.Column(BrowserContextMenuDialog.TAG_URL, "TEXT", true, 1, null, 1));
                hashMap5.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, 1));
                hashMap5.put("dateAdded", new TableInfo.Column("dateAdded", "INTEGER", true, 0, null, 1));
                TableInfo tableInfo5 = new TableInfo("BrowserBookmark", hashMap5, new HashSet(0), new HashSet(0));
                TableInfo read5 = TableInfo.read(_db, "BrowserBookmark");
                if (!tableInfo5.equals(read5)) {
                    return new RoomOpenHelper.ValidationResult(false, "BrowserBookmark(com.tachibana.downloader.core.model.data.entity.BrowserBookmark).\n Expected:\n" + tableInfo5 + "\n Found:\n" + read5);
                }
                return new RoomOpenHelper.ValidationResult(true, null);
            }
        }, "77d96137e46cc4315ecfa01223d429cf", "9ba18f0603d438d1dfbf07b7d248fc42")).build());
    }

    @Override // androidx.room.RoomDatabase
    protected InvalidationTracker createInvalidationTracker() {
        return new InvalidationTracker(this, new HashMap(0), new HashMap(0), "DownloadInfo", "DownloadPiece", "download_info_headers", "UserAgent", "BrowserBookmark");
    }

    @Override // androidx.room.RoomDatabase
    public void clearAllTables() {
        super.assertNotMainThread();
        SupportSQLiteDatabase writableDatabase = super.getOpenHelper().getWritableDatabase();
        try {
            super.beginTransaction();
            writableDatabase.execSQL("PRAGMA defer_foreign_keys = TRUE");
            writableDatabase.execSQL("DELETE FROM `DownloadInfo`");
            writableDatabase.execSQL("DELETE FROM `DownloadPiece`");
            writableDatabase.execSQL("DELETE FROM `download_info_headers`");
            writableDatabase.execSQL("DELETE FROM `UserAgent`");
            writableDatabase.execSQL("DELETE FROM `BrowserBookmark`");
            super.setTransactionSuccessful();
        } finally {
            super.endTransaction();
            writableDatabase.query("PRAGMA wal_checkpoint(FULL)").close();
            if (!writableDatabase.inTransaction()) {
                writableDatabase.execSQL("VACUUM");
            }
        }
    }

    @Override // androidx.room.RoomDatabase
    protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
        HashMap hashMap = new HashMap();
        hashMap.put(DownloadDao.class, DownloadDao_Impl.getRequiredConverters());
        hashMap.put(UserAgentDao.class, UserAgentDao_Impl.getRequiredConverters());
        hashMap.put(BrowserBookmarksDao.class, BrowserBookmarksDao_Impl.getRequiredConverters());
        return hashMap;
    }

    @Override // androidx.room.RoomDatabase
    public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
        return new HashSet();
    }

    @Override // androidx.room.RoomDatabase
    public List<Migration> getAutoMigrations(Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecsMap) {
        return Arrays.asList(new Migration[0]);
    }

    @Override // com.tachibana.downloader.core.storage.AppDatabase
    public DownloadDao downloadDao() {
        DownloadDao downloadDao;
        if (this._downloadDao != null) {
            return this._downloadDao;
        }
        synchronized (this) {
            if (this._downloadDao == null) {
                this._downloadDao = new DownloadDao_Impl(this);
            }
            downloadDao = this._downloadDao;
        }
        return downloadDao;
    }

    @Override // com.tachibana.downloader.core.storage.AppDatabase
    public UserAgentDao userAgentDao() {
        UserAgentDao userAgentDao;
        if (this._userAgentDao != null) {
            return this._userAgentDao;
        }
        synchronized (this) {
            if (this._userAgentDao == null) {
                this._userAgentDao = new UserAgentDao_Impl(this);
            }
            userAgentDao = this._userAgentDao;
        }
        return userAgentDao;
    }

    @Override // com.tachibana.downloader.core.storage.AppDatabase
    public BrowserBookmarksDao browserBookmarksDao() {
        BrowserBookmarksDao browserBookmarksDao;
        if (this._browserBookmarksDao != null) {
            return this._browserBookmarksDao;
        }
        synchronized (this) {
            if (this._browserBookmarksDao == null) {
                this._browserBookmarksDao = new BrowserBookmarksDao_Impl(this);
            }
            browserBookmarksDao = this._browserBookmarksDao;
        }
        return browserBookmarksDao;
    }
}
