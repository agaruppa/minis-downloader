package com.tachibana.downloader.core.settings;

import io.reactivex.Flowable;

/* loaded from: classes3.dex */
public interface SettingsRepository {
    void askDisableBatteryOptimization(boolean val);

    boolean askDisableBatteryOptimization();

    void askNotificationPermission(boolean val);

    boolean askNotificationPermission();

    void autoConnect(boolean val);

    boolean autoConnect();

    void autostart(boolean val);

    boolean autostart();

    void batteryControl(boolean val);

    boolean batteryControl();

    void browserAllowJavaScript(boolean val);

    boolean browserAllowJavaScript();

    void browserAllowPopupWindows(boolean val);

    boolean browserAllowPopupWindows();

    void browserBottomAddressBar(boolean val);

    boolean browserBottomAddressBar();

    void browserDisableFromSystem(boolean val);

    boolean browserDisableFromSystem();

    void browserDoNotTrack(boolean val);

    boolean browserDoNotTrack();

    void browserEnableCaching(boolean val);

    boolean browserEnableCaching();

    void browserEnableCookies(boolean val);

    boolean browserEnableCookies();

    void browserHideMenuIcon(boolean val);

    boolean browserHideMenuIcon();

    void browserLauncherIcon(boolean val);

    boolean browserLauncherIcon();

    String browserSearchEngine();

    void browserSearchEngine(String val);

    String browserStartPage();

    void browserStartPage(String val);

    void cpuDoNotSleep(boolean val);

    boolean cpuDoNotSleep();

    void customBatteryControl(boolean val);

    boolean customBatteryControl();

    int customBatteryControlValue();

    void customBatteryControlValue(int val);

    void deleteFileIfError(boolean val);

    boolean deleteFileIfError();

    void enableRoaming(boolean val);

    boolean enableRoaming();

    void finishNotify(boolean val);

    boolean finishNotify();

    int ledIndicatorColorNotify();

    void ledIndicatorColorNotify(int val);

    void ledIndicatorNotify(boolean val);

    boolean ledIndicatorNotify();

    int maxActiveDownloads();

    void maxActiveDownloads(int val);

    int maxDownloadRetries();

    void maxDownloadRetries(int val);

    void moveAfterDownload(boolean val);

    boolean moveAfterDownload();

    String moveAfterDownloadIn();

    void moveAfterDownloadIn(String val);

    String notifySound();

    void notifySound(String val);

    Flowable<String> observeSettingsChanged();

    void onlyCharging(boolean val);

    boolean onlyCharging();

    void pendingNotify(boolean val);

    boolean pendingNotify();

    void playSoundNotify(boolean val);

    boolean playSoundNotify();

    void preallocateDiskSpace(boolean val);

    boolean preallocateDiskSpace();

    void progressNotify(boolean val);

    boolean progressNotify();

    void replaceDuplicateDownloads(boolean val);

    boolean replaceDuplicateDownloads();

    String saveDownloadsIn();

    void saveDownloadsIn(String val);

    int speedLimit();

    void speedLimit(int val);

    int theme();

    void theme(int val);

    int timeout();

    void timeout(int val);

    void unmeteredConnectionsOnly(boolean val);

    boolean unmeteredConnectionsOnly();

    String userAgent();

    void userAgent(String val);

    void vibrationNotify(boolean val);

    boolean vibrationNotify();
}
