package com.tachibana.downloader.core;

import android.content.Context;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.settings.SettingsRepositoryImpl;
import com.tachibana.downloader.core.storage.AppDatabase;
import com.tachibana.downloader.core.storage.BrowserRepository;
import com.tachibana.downloader.core.storage.BrowserRepositoryImpl;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.storage.DataRepositoryImpl;

/* loaded from: classes3.dex */
public class RepositoryHelper {
    private static BrowserRepository browserRepository;
    private static DataRepositoryImpl dataRepo;
    private static SettingsRepositoryImpl settingsRepo;

    public static synchronized DataRepository getDataRepository(Context appContext) {
        DataRepositoryImpl dataRepositoryImpl;
        synchronized (RepositoryHelper.class) {
            if (dataRepo == null) {
                dataRepo = new DataRepositoryImpl(appContext, AppDatabase.getInstance(appContext));
            }
            dataRepositoryImpl = dataRepo;
        }
        return dataRepositoryImpl;
    }

    public static synchronized SettingsRepository getSettingsRepository(Context appContext) {
        SettingsRepositoryImpl settingsRepositoryImpl;
        synchronized (RepositoryHelper.class) {
            if (settingsRepo == null) {
                settingsRepo = new SettingsRepositoryImpl(appContext);
            }
            settingsRepositoryImpl = settingsRepo;
        }
        return settingsRepositoryImpl;
    }

    public static synchronized BrowserRepository getBrowserRepository(Context appContext) {
        BrowserRepository browserRepository2;
        synchronized (RepositoryHelper.class) {
            if (browserRepository == null) {
                browserRepository = new BrowserRepositoryImpl(AppDatabase.getInstance(appContext));
            }
            browserRepository2 = browserRepository;
        }
        return browserRepository2;
    }
}
