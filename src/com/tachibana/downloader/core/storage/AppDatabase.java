package com.tachibana.downloader.core.storage;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.tachibana.downloader.core.model.data.entity.UserAgent;
import com.tachibana.downloader.core.storage.dao.BrowserBookmarksDao;
import com.tachibana.downloader.core.storage.dao.DownloadDao;
import com.tachibana.downloader.core.storage.dao.UserAgentDao;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.utils.UserAgentUtils;
import io.reactivex.Completable;
import io.reactivex.functions.Action;
import io.reactivex.schedulers.Schedulers;

/* loaded from: classes3.dex */
public abstract class AppDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "tachibana_downloader.db";
    private static volatile AppDatabase INSTANCE;
    private final MutableLiveData<Boolean> isDatabaseCreated = new MutableLiveData<>();

    public abstract BrowserBookmarksDao browserBookmarksDao();

    public abstract DownloadDao downloadDao();

    public abstract UserAgentDao userAgentDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = buildDatabase(context.getApplicationContext());
                    INSTANCE.updateDatabaseCreated(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    /* renamed from: com.tachibana.downloader.core.storage.AppDatabase$1, reason: invalid class name */
    static class AnonymousClass1 extends RoomDatabase.Callback {
        final /* synthetic */ Context val$appContext;

        AnonymousClass1(final Context val$appContext) {
            this.val$appContext = val$appContext;
        }

        @Override // androidx.room.RoomDatabase.Callback
        public void onCreate(SupportSQLiteDatabase db) {
            super.onCreate(db);
            final Context context = this.val$appContext;
            Completable.fromAction(new Action() { // from class: com.tachibana.downloader.core.storage.AppDatabase$1$$ExternalSyntheticLambda1
                @Override // io.reactivex.functions.Action
                public final void run() throws Exception {
                    AppDatabase.AnonymousClass1.lambda$onCreate$1(context);
                }
            }).subscribeOn(Schedulers.io()).subscribe();
        }

        static /* synthetic */ void lambda$onCreate$1(final Context context) throws Exception {
            final AppDatabase appDatabase = AppDatabase.getInstance(context);
            appDatabase.runInTransaction(new Runnable() { // from class: com.tachibana.downloader.core.storage.AppDatabase$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AppDatabase.AnonymousClass1.lambda$onCreate$0(context, appDatabase);
                }
            });
            appDatabase.setDatabaseCreated();
        }

        static /* synthetic */ void lambda$onCreate$0(Context context, AppDatabase appDatabase) {
            UserAgent userAgent;
            String systemUserAgent = SystemFacadeHelper.getSystemFacade(context).getSystemUserAgent();
            if (systemUserAgent == null) {
                userAgent = UserAgentUtils.defaultUserAgents[0];
            } else {
                userAgent = new UserAgent(systemUserAgent);
            }
            userAgent.readOnly = true;
            appDatabase.userAgentDao().add(userAgent);
            appDatabase.userAgentDao().add(UserAgentUtils.defaultUserAgents);
        }
    }

    private static AppDatabase buildDatabase(Context appContext) {
        return (AppDatabase) Room.databaseBuilder(appContext, AppDatabase.class, DATABASE_NAME).addCallback(new AnonymousClass1(appContext)).addMigrations(DatabaseMigration.getMigrations()).build();
    }

    private void updateDatabaseCreated(final Context context) {
        if (context.getDatabasePath(DATABASE_NAME).exists()) {
            setDatabaseCreated();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDatabaseCreated() {
        this.isDatabaseCreated.postValue(true);
    }

    public LiveData<Boolean> getDatabaseCreated() {
        return this.isDatabaseCreated;
    }
}
