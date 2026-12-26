package com.tachibana.downloader.core;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.text.format.Formatter;
import android.util.ArrayMap;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.utils.DateUtils;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.core.utils.Utils$$ExternalSyntheticApiModelOutline0;
import com.tachibana.downloader.receiver.NotificationReceiver;
import com.tachibana.downloader.ui.main.MainActivity;
import io.reactivex.Completable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/* loaded from: classes3.dex */
public class DownloadNotifier {
    public static final String ACTIVE_DOWNLOADS_NOTIFY_CHAN_ID = "com.tachibana.downloader.CTIVE_DOWNLOADS_NOTIFY_CHAN";
    public static final String COMPLETED_DOWNLOADS_NOTIFY_CHAN_ID = "com.tachibana.downloader.COMPLETED_DOWNLOADS_NOTIFY_CHAN";
    public static final String DEFAULT_NOTIFY_CHAN_ID = "com.tachibana.downloader.DEFAULT_NOTIFY_CHAN";
    public static final String FOREGROUND_NOTIFY_CHAN_ID = "com.tachibana.downloader.FOREGROUND_NOTIFY_CHAN";
    private static volatile DownloadNotifier INSTANCE = null;
    private static final long MIN_PROGRESS_TIME = 500;
    private static final String MOVE_ERROR_TAG = "move_error";
    public static final String PENDING_DOWNLOADS_NOTIFY_CHAN_ID = "com.tachibana.downloader.PENDING_DOWNLOADS_NOTIFY_CHAN";
    private static final String TAG = "DownloadNotifier";
    private static final int TYPE_ACTIVE = 1;
    private static final int TYPE_COMPLETE = 3;
    private static final int TYPE_PENDING = 2;
    private static final String UNCOMPRESS_ARCHIVE_ERROR_TAG = "uncompress_archive_error";
    private final Context appContext;
    private final FileSystemFacade fs;
    private final NotificationManager notifyManager;
    private final SettingsRepository pref;
    private final DataRepository repo;
    private final ArrayMap<UUID, Notification> activeNotifs = new ArrayMap<>();
    private final CompositeDisposable disposables = new CompositeDisposable();

    private static boolean isActiveAndVisible(int statusCode, int visibility) {
        return (statusCode == 192 || statusCode == 197 || statusCode == 193) && (visibility == 0 || visibility == 1);
    }

    private static boolean isPendingAndVisible(int statusCode, int visibility) {
        return (statusCode == 190 || statusCode == 195 || statusCode == 194) && (visibility == 0 || visibility == 1);
    }

    private class Notification {
        public UUID downloadId;
        public long lastUpdateTime;
        public String tag;
        public long timestamp;

        public Notification(UUID downloadId, long lastUpdateTime) {
            this.downloadId = downloadId;
            this.lastUpdateTime = lastUpdateTime;
        }
    }

    public static DownloadNotifier getInstance(Context appContext) {
        if (INSTANCE == null) {
            synchronized (DownloadNotifier.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DownloadNotifier(appContext);
                }
            }
        }
        return INSTANCE;
    }

    private DownloadNotifier(Context appContext) {
        this.appContext = appContext;
        this.notifyManager = (NotificationManager) appContext.getSystemService("notification");
        this.repo = RepositoryHelper.getDataRepository(appContext);
        this.pref = RepositoryHelper.getSettingsRepository(appContext);
        this.fs = SystemFacadeHelper.getFileSystemFacade(appContext);
    }

    public void makeNotifyChans() {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        Utils$$ExternalSyntheticApiModelOutline0.m();
        arrayList.add(Utils$$ExternalSyntheticApiModelOutline0.m(DEFAULT_NOTIFY_CHAN_ID, this.appContext.getText(R.string.Default), 3));
        Utils$$ExternalSyntheticApiModelOutline0.m();
        NotificationChannel m = Utils$$ExternalSyntheticApiModelOutline0.m(FOREGROUND_NOTIFY_CHAN_ID, this.appContext.getString(R.string.foreground_notification), 2);
        m.setShowBadge(false);
        arrayList.add(m);
        Utils$$ExternalSyntheticApiModelOutline0.m();
        arrayList.add(Utils$$ExternalSyntheticApiModelOutline0.m(ACTIVE_DOWNLOADS_NOTIFY_CHAN_ID, this.appContext.getText(R.string.download_running), 1));
        Utils$$ExternalSyntheticApiModelOutline0.m();
        arrayList.add(Utils$$ExternalSyntheticApiModelOutline0.m(PENDING_DOWNLOADS_NOTIFY_CHAN_ID, this.appContext.getText(R.string.pending), 2));
        Utils$$ExternalSyntheticApiModelOutline0.m();
        arrayList.add(Utils$$ExternalSyntheticApiModelOutline0.m(COMPLETED_DOWNLOADS_NOTIFY_CHAN_ID, this.appContext.getText(R.string.finished), 3));
        this.notifyManager.createNotificationChannels(arrayList);
    }

    public void startUpdate() {
        this.disposables.add(this.repo.observeAllInfoAndPieces().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.core.DownloadNotifier$$ExternalSyntheticLambda4
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                DownloadNotifier.this.update((List) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.core.DownloadNotifier$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                Log.e(DownloadNotifier.TAG, "Getting info and pieces error: " + Log.getStackTraceString((Throwable) obj));
            }
        }));
    }

    public void stopUpdate() {
        this.disposables.clear();
    }

    public void makeMoveErrorNotify(UUID id, String fileName) {
        NotificationCompat.Builder when = new NotificationCompat.Builder(this.appContext, DEFAULT_NOTIFY_CHAN_ID).setSmallIcon(R.drawable.ic_error_white_24dp).setColor(ContextCompat.getColor(this.appContext, R.color.primary)).setContentTitle(fileName).setTicker(this.appContext.getString(R.string.error)).setContentText(this.appContext.getString(R.string.move_file_error)).setAutoCancel(true).setWhen(System.currentTimeMillis());
        when.setCategory("err");
        this.notifyManager.notify(MOVE_ERROR_TAG, id.hashCode(), when.build());
    }

    public void makeMoveErrorAlreadyExistsNotify(UUID id, String fileName) {
        NotificationCompat.Builder when = new NotificationCompat.Builder(this.appContext, DEFAULT_NOTIFY_CHAN_ID).setSmallIcon(R.drawable.ic_error_white_24dp).setColor(ContextCompat.getColor(this.appContext, R.color.primary)).setContentTitle(fileName).setTicker(this.appContext.getString(R.string.error)).setContentText(this.appContext.getString(R.string.move_file_error_already_exists)).setAutoCancel(true).setWhen(System.currentTimeMillis());
        when.setCategory("err");
        this.notifyManager.notify(MOVE_ERROR_TAG, id.hashCode(), when.build());
    }

    public void makeUncompressArchiveErrorNotify(UUID id, String fileName) {
        NotificationCompat.Builder when = new NotificationCompat.Builder(this.appContext, DEFAULT_NOTIFY_CHAN_ID).setSmallIcon(R.drawable.ic_error_white_24dp).setColor(ContextCompat.getColor(this.appContext, R.color.primary)).setContentTitle(fileName).setTicker(this.appContext.getString(R.string.error)).setContentText(this.appContext.getString(R.string.uncompress_archive_error)).setAutoCancel(true).setWhen(System.currentTimeMillis());
        when.setCategory("err");
        this.notifyManager.notify(UNCOMPRESS_ARCHIVE_ERROR_TAG, id.hashCode(), when.build());
    }

    public void makeUncompressArchiveUnknownTypeNotify(UUID id, String fileName) {
        NotificationCompat.Builder when = new NotificationCompat.Builder(this.appContext, DEFAULT_NOTIFY_CHAN_ID).setSmallIcon(R.drawable.ic_error_white_24dp).setColor(ContextCompat.getColor(this.appContext, R.color.primary)).setContentTitle(fileName).setTicker(this.appContext.getString(R.string.error)).setContentText(this.appContext.getString(R.string.uncompress_archive_error_unknown_type)).setAutoCancel(true).setWhen(System.currentTimeMillis());
        when.setCategory("err");
        this.notifyManager.notify(UNCOMPRESS_ARCHIVE_ERROR_TAG, id.hashCode(), when.build());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update(List<InfoAndPieces> infoAndPiecesList) {
        synchronized (this.activeNotifs) {
            HashSet hashSet = new HashSet();
            for (InfoAndPieces infoAndPieces : infoAndPiecesList) {
                /* DM 2.0 (D1): удалённую запись (199) в hashSet не добавляем —
                 * тогда cleanNotifs снимает её прежнее уведомление */
                if (infoAndPieces.info.statusCode != 198 && !StatusCode.isStatusRemoved(infoAndPieces.info.statusCode)) {
                    hashSet.add(infoAndPieces.info.id);
                    String makeNotificationTag = makeNotificationTag(infoAndPieces.info);
                    if (makeNotificationTag != null) {
                        int notificationTagType = getNotificationTagType(makeNotificationTag);
                        if (checkShowNotification(notificationTagType)) {
                            Notification notification = this.activeNotifs.get(infoAndPieces.info.id);
                            if (notification != null && notificationTagType == getNotificationTagType(notification.tag) && !checkUpdateTime(infoAndPieces.info)) {
                                continue;
                            }
                            updateWithLocked(infoAndPieces, notification, makeNotificationTag, notificationTagType);
                        } else {
                            hashSet.remove(infoAndPieces.info.id);
                        }
                        if (notificationTagType == 3 && infoAndPieces.info.visibility != 2) {
                            markAsHidden(infoAndPieces.info);
                        }
                    }
                }
            }
            cleanNotifs(hashSet);
        }
    }

    private boolean checkShowNotification(int type) {
        if (type == 1) {
            return this.pref.progressNotify();
        }
        if (type == 2) {
            return this.pref.pendingNotify();
        }
        if (type != 3) {
            return false;
        }
        return this.pref.finishNotify();
    }

    private boolean checkUpdateTime(DownloadInfo info) {
        Notification notification = this.activeNotifs.get(info.id);
        return notification == null || SystemClock.elapsedRealtime() - notification.lastUpdateTime > MIN_PROGRESS_TIME;
    }

    /* JADX WARN: Removed duplicated region for block: B:52:0x025c  */
    /* JADX WARN: Removed duplicated region for block: B:58:0x0406  */
    /* JADX WARN: Removed duplicated region for block: B:73:0x041e  */
    /* JADX WARN: Removed duplicated region for block: B:89:0x0328  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void updateWithLocked(InfoAndPieces infoAndPieces, Notification notify, String tag, int type) {
        String str;
        long j;
        NotificationCompat.Builder builder;
        long j2;
        long j3;
        Notification notification;
        boolean z;
        int i;
        String string;
        int i2 = 0;
        int i3;
        String formatElapsedTime;
        int i4;
        String formatFileSize;
        String string2;
        Notification notification2 = notify;
        DownloadInfo downloadInfo = infoAndPieces.info;
        if (downloadInfo.statusCode == 198) {
            this.notifyManager.cancel(tag, 0);
            return;
        }
        if (notification2 == null) {
            notification2 = new Notification(downloadInfo.id, SystemClock.elapsedRealtime());
            this.activeNotifs.put(downloadInfo.id, notification2);
            str = null;
        } else {
            str = notification2.tag;
        }
        notification2.tag = tag;
        boolean isStatusError = StatusCode.isStatusError(downloadInfo.statusCode);
        if (notification2.timestamp == 0) {
            j = System.currentTimeMillis();
            notification2.timestamp = j;
            this.activeNotifs.put(downloadInfo.id, notification2);
        } else {
            j = notification2.timestamp;
        }
        if (type == 1) {
            builder = new NotificationCompat.Builder(this.appContext, ACTIVE_DOWNLOADS_NOTIFY_CHAN_ID);
        } else if (type == 2) {
            builder = new NotificationCompat.Builder(this.appContext, PENDING_DOWNLOADS_NOTIFY_CHAN_ID);
        } else if (type != 3) {
            return;
        } else {
            builder = new NotificationCompat.Builder(this.appContext, COMPLETED_DOWNLOADS_NOTIFY_CHAN_ID);
        }
        builder.setColor(ContextCompat.getColor(this.appContext, R.color.primary));
        builder.setWhen(j);
        if (type != 1) {
            if (type == 2) {
                builder.setSmallIcon(R.drawable.ic_warning_white_24dp);
            } else if (type == 3) {
                applyLegacyNotifySettings(builder);
                if (isStatusError) {
                    builder.setSmallIcon(R.drawable.ic_error_white_24dp);
                } else {
                    builder.setSmallIcon(android.R.drawable.stat_sys_download_done);
                }
            }
        } else if (StatusCode.isStatusStoppedOrPaused(downloadInfo.statusCode)) {
            builder.setSmallIcon(R.drawable.ic_pause_white_24dp);
        } else {
            builder.setSmallIcon(android.R.drawable.stat_sys_download);
        }
        Uri build = new Uri.Builder().scheme("active-dl").appendPath(tag).build();
        if (type == 1 || type == 2) {
            boolean isStatusStoppedOrPaused = StatusCode.isStatusStoppedOrPaused(downloadInfo.statusCode);
            if (isStatusStoppedOrPaused) {
                builder.setOngoing(false);
            } else if (type == 1) {
                builder.setOngoing(true);
            }
            Intent intent = new Intent(NotificationReceiver.NOTIFY_ACTION_PAUSE_RESUME, build, this.appContext, NotificationReceiver.class);
            intent.putExtra("id", downloadInfo.id);
            int i5 = isStatusStoppedOrPaused ? R.drawable.ic_play_arrow_white_24dp : R.drawable.ic_pause_white_24dp;
            String string3 = isStatusStoppedOrPaused ? this.appContext.getString(R.string.resume) : this.appContext.getString(R.string.pause);
            int i6 = Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728;
            builder.addAction(new NotificationCompat.Action.Builder(i5, string3, PendingIntent.getBroadcast(this.appContext, tag.hashCode(), intent, i6)).build());
            Intent intent2 = new Intent(NotificationReceiver.NOTIFY_ACTION_CANCEL, build, this.appContext, NotificationReceiver.class);
            intent2.putExtra("id", downloadInfo.id);
            builder.addAction(new NotificationCompat.Action.Builder(R.drawable.ic_stop_white_24dp, this.appContext.getString(R.string.stop), PendingIntent.getBroadcast(this.appContext, tag.hashCode(), intent2, i6)).build());
            Intent intent3 = new Intent(this.appContext, (Class<?>) MainActivity.class);
            intent3.setAction("android.intent.action.MAIN");
            intent3.addCategory("android.intent.category.LAUNCHER");
            intent3.addFlags(335544320);
            builder.setContentIntent(PendingIntent.getActivity(this.appContext, tag.hashCode(), intent3, i6));
        } else if (type == 3) {
            builder.setAutoCancel(true);
            if (!isStatusError) {
                Intent createChooser = Intent.createChooser(Utils.createOpenFileIntent(this.appContext, this.fs.getFileUri(downloadInfo.dirPath, downloadInfo.fileName), downloadInfo.mimeType), this.appContext.getString(R.string.open_using));
                createChooser.addFlags(268435456);
                builder.setContentIntent(PendingIntent.getActivity(this.appContext, tag.hashCode(), createChooser, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728));
            }
        }
        if (infoAndPieces.pieces.size() > 0) {
            long j4 = 0;
            long j5 = 0;
            for (DownloadPiece downloadPiece : infoAndPieces.pieces) {
                j4 += downloadInfo.getDownloadedBytes(downloadPiece);
                j5 += downloadPiece.speed;
            }
            j2 = j4;
            j3 = j5;
        } else {
            j2 = 0;
            j3 = 0;
        }
        long calcETA = Utils.calcETA(downloadInfo.totalBytes, j2, j3);
        long downloadedBytes = j2;
        long speedBytes = j3;
        if (type == 1) {
            if (downloadInfo.statusCode == 193) {
                builder.setProgress(100, 0, true);
            } else if (downloadInfo.totalBytes > 0) {
                int progress = (int) ((downloadedBytes * 100) / downloadInfo.totalBytes);
                if (StatusCode.isStatusStoppedOrPaused(downloadInfo.statusCode)) {
                    builder.setProgress(0, 0, false);
                } else {
                    builder.setProgress(100, progress, false);
                }
            } else {
                builder.setProgress(100, 0, true);
            }
        }
        if (type == 1) {
            builder.setContentTitle(downloadInfo.fileName);
            builder.setTicker(this.appContext.getString(R.string.download_ticker_notify, downloadInfo.fileName));
            NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle();
            if (downloadInfo.statusCode == 192) {
                String formatFileSize2 = Formatter.formatFileSize(this.appContext, downloadedBytes);
                String string4 = downloadInfo.totalBytes == -1 ? this.appContext.getString(R.string.not_available) : Formatter.formatFileSize(this.appContext, downloadInfo.totalBytes);
                String elapsed = calcETA == -1 ? Utils.INFINITY_SYMBOL : DateUtils.formatElapsedTime(this.appContext, calcETA);
                bigTextStyle.bigText(this.appContext.getString(R.string.download_queued_progress_template, formatFileSize2, string4, elapsed, Formatter.formatFileSize(this.appContext, speedBytes)));
            } else {
                int progressStatus = downloadInfo.statusCode;
                String statusText;
                if (progressStatus == 193) {
                    statusText = this.appContext.getString(R.string.downloading_metadata);
                } else if (progressStatus == 197) {
                    statusText = this.appContext.getString(R.string.pause);
                } else if (progressStatus == 198) {
                    statusText = this.appContext.getString(R.string.stopped);
                } else {
                    statusText = "";
                }
                String formatFileSize3 = Formatter.formatFileSize(this.appContext, downloadedBytes);
                String string5 = downloadInfo.totalBytes == -1 ? this.appContext.getString(R.string.not_available) : Formatter.formatFileSize(this.appContext, downloadInfo.totalBytes);
                bigTextStyle.bigText(this.appContext.getString(R.string.download_queued_template, formatFileSize3, string5, statusText));
            }
            builder.setStyle(bigTextStyle);
        } else if (type == 2) {
            builder.setContentTitle(downloadInfo.fileName);
            builder.setTicker(this.appContext.getString(R.string.download_in_queue_ticker_notify, downloadInfo.fileName));
            NotificationCompat.BigTextStyle bigTextStyle2 = new NotificationCompat.BigTextStyle();
            String formatFileSize4 = Formatter.formatFileSize(this.appContext, downloadedBytes);
            String formatFileSize5 = downloadInfo.totalBytes == -1 ? this.appContext.getString(R.string.not_available) : Formatter.formatFileSize(this.appContext, downloadInfo.totalBytes);
            int pendingStatus = downloadInfo.statusCode;
            String pendingText;
            if (pendingStatus == 194) {
                pendingText = this.appContext.getString(R.string.waiting_for_retry);
            } else if (pendingStatus == 195) {
                pendingText = this.appContext.getString(R.string.waiting_for_network);
            } else {
                pendingText = this.appContext.getString(R.string.pending);
            }
            bigTextStyle2.bigText(this.appContext.getString(R.string.download_queued_template, formatFileSize4, formatFileSize5, pendingText));
            builder.setStyle(bigTextStyle2);
        } else if (type == 3) {
            if (isStatusError) {
                builder.setContentTitle(downloadInfo.fileName);
                builder.setTicker(this.appContext.getString(R.string.download_error_notify_title));
                builder.setContentText(this.appContext.getString(R.string.error_template, downloadInfo.statusMsg));
            } else {
                builder.setContentTitle(this.appContext.getString(R.string.download_finished_notify));
                builder.setTicker(this.appContext.getString(R.string.download_finished_notify));
                builder.setContentText(downloadInfo.fileName);
            }
        }
        if (type == 1) {
            builder.setCategory("progress");
        } else if (type == 2) {
            builder.setCategory(NotificationCompat.CATEGORY_STATUS);
        } else if (type == 3) {
            builder.setCategory(isStatusError ? "err" : NotificationCompat.CATEGORY_STATUS);
        }
        if (str != null && !str.equals(notification2.tag)) {
            this.notifyManager.cancel(str, 0);
        }
        this.notifyManager.notify(notification2.tag, 0, builder.build());
    }

    private void markAsHidden(final DownloadInfo info) {
        info.visibility = 2;
        this.disposables.add(Completable.fromAction(new Action() { // from class: com.tachibana.downloader.core.DownloadNotifier$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Action
            public final void run() throws Exception {
                DownloadNotifier.this.lambda$markAsHidden$1(info);
            }
        }).subscribeOn(Schedulers.io()).subscribe());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$markAsHidden$1(DownloadInfo downloadInfo) throws Exception {
        this.repo.updateInfo(downloadInfo, false, false);
    }

    private void cleanNotifs(Set<UUID> excludedIds) {
        Notification remove;
        for (int i = 0; i < this.activeNotifs.size(); i++) {
            UUID keyAt = this.activeNotifs.keyAt(i);
            if (!excludedIds.contains(keyAt) && (remove = this.activeNotifs.remove(keyAt)) != null) {
                this.notifyManager.cancel(remove.tag, 0);
            }
        }
    }

    private static String makeNotificationTag(DownloadInfo info) {
        if (isActiveAndVisible(info.statusCode, info.visibility)) {
            return "1:" + info.id;
        }
        if (isPendingAndVisible(info.statusCode, info.visibility)) {
            return "2:" + info.id;
        }
        if (!isCompleteAndVisible(info.statusCode, info.visibility)) {
            return null;
        }
        return "3:" + info.id;
    }

    private static int getNotificationTagType(String tag) {
        if (tag == null) {
            return -1;
        }
        return Integer.parseInt(tag.substring(0, tag.indexOf(58)));
    }

    private static boolean isCompleteAndVisible(int statusCode, int visibility) {
        if (StatusCode.isStatusCompleted(statusCode)) {
            return visibility == 1 || visibility == 3;
        }
        return false;
    }

    private void applyLegacyNotifySettings(NotificationCompat.Builder builder) {
        if (Build.VERSION.SDK_INT >= 26) {
            return;
        }
        SettingsRepository settingsRepository = RepositoryHelper.getSettingsRepository(this.appContext);
        if (settingsRepository.playSoundNotify()) {
            builder.setSound(Uri.parse(settingsRepository.notifySound()));
        }
        if (settingsRepository.vibrationNotify()) {
            builder.setVibrate(new long[]{1000});
        }
        if (settingsRepository.ledIndicatorNotify()) {
            builder.setLights(settingsRepository.ledIndicatorColorNotify(), 1000, 1000);
        }
    }
}
