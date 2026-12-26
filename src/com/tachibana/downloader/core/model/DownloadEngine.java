package com.tachibana.downloader.core.model;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.DownloadNotifier;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.archive.ArchiveExtractor;
import com.tachibana.downloader.core.exception.FileAlreadyExistsException;
import com.tachibana.downloader.core.exception.UnknownArchiveFormatException;
import com.tachibana.downloader.core.model.DownloadThreadImpl;
import com.tachibana.downloader.core.model.data.DownloadResult;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.system.FileDescriptorWrapper;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.utils.DigestUtils;
import com.tachibana.downloader.core.utils.MimeTypeUtils;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.receiver.ConnectionReceiver;
import com.tachibana.downloader.receiver.PowerReceiver;
import com.tachibana.downloader.service.DeleteDownloadsWorker;
import com.tachibana.downloader.service.DownloadService;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Predicate;
import io.reactivex.schedulers.Schedulers;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/* loaded from: classes3.dex */
public class DownloadEngine {
    private static volatile DownloadEngine INSTANCE = null;
    private static final String TAG = "DownloadEngine";
    private final HashMap<UUID, DownloadThread> activeDownloads;
    private final Context appContext;
    private final ConnectionReceiver connectionReceiver;
    private final CompositeDisposable disposables;
    private final ConcurrentHashMap<UUID, ChangeableParams> duringChange;
    private final FileSystemFacade fs;
    private final ConcurrentLinkedQueue<DownloadEngineListener> listeners;
    private DownloadNotifier notifier;
    private final PowerReceiver powerReceiver;
    private final SettingsRepository pref;
    private final DownloadQueue queue;
    private final DataRepository repo;

    /* JADX INFO: Access modifiers changed from: private */
    interface CallListener {
        void apply(DownloadEngineListener listener);
    }

    static /* synthetic */ boolean lambda$doRunDownload$6(DownloadResult downloadResult) throws Exception {
        return downloadResult != null;
    }

    static /* synthetic */ boolean lambda$getInfoByIdSingle$19(DownloadInfo downloadInfo) throws Exception {
        return downloadInfo != null;
    }

    static /* synthetic */ boolean lambda$pauseResumeDownload$0(DownloadInfo downloadInfo) throws Exception {
        return downloadInfo != null;
    }

    static /* synthetic */ boolean lambda$resumeIfError$3(DownloadInfo downloadInfo) throws Exception {
        return downloadInfo != null;
    }

    public static DownloadEngine getInstance(Context appContext) {
        if (INSTANCE == null) {
            synchronized (DownloadEngine.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DownloadEngine(appContext);
                }
            }
        }
        return INSTANCE;
    }

    private DownloadEngine(Context appContext) {
        CompositeDisposable compositeDisposable = new CompositeDisposable();
        this.disposables = compositeDisposable;
        this.activeDownloads = new HashMap<>();
        this.listeners = new ConcurrentLinkedQueue<>();
        this.duringChange = new ConcurrentHashMap<>();
        this.queue = new DownloadQueue();
        this.powerReceiver = new PowerReceiver();
        this.connectionReceiver = new ConnectionReceiver();
        this.appContext = appContext;
        this.repo = RepositoryHelper.getDataRepository(appContext);
        SettingsRepository settingsRepository = RepositoryHelper.getSettingsRepository(appContext);
        this.pref = settingsRepository;
        this.fs = SystemFacadeHelper.getFileSystemFacade(appContext);
        this.notifier = DownloadNotifier.getInstance(appContext);
        switchConnectionReceiver();
        switchPowerReceiver();
        compositeDisposable.add(settingsRepository.observeSettingsChanged().subscribe(new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda4
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                DownloadEngine.this.handleSettingsChanged((String) obj);
            }
        }));
    }

    public void addListener(DownloadEngineListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(DownloadEngineListener listener) {
        this.listeners.remove(listener);
    }

    public void runDownload(DownloadInfo info) {
        DownloadScheduler.run(this.appContext, info);
    }

    public void runDownload(UUID id) {
        DownloadScheduler.run(this.appContext, id);
    }

    public void reschedulePendingDownloads() {
        DownloadScheduler.rescheduleAll(this.appContext);
    }

    public void rescheduleDownloads() {
        if (checkStopDownloads()) {
            stopDownloads();
        } else {
            resumeDownloads(true);
        }
    }

    public void pauseResumeDownload(final UUID id) {
        this.disposables.add(this.repo.getInfoByIdSingle(id).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).filter(new Predicate() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda18
            @Override // io.reactivex.functions.Predicate
            public final boolean test(Object obj) throws Exception {
                return DownloadEngine.lambda$pauseResumeDownload$0((DownloadInfo) obj);
            }
        }).subscribe(new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda19
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$pauseResumeDownload$1(id, (DownloadInfo) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda20
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$pauseResumeDownload$2(id, (Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$pauseResumeDownload$1(UUID uuid, DownloadInfo downloadInfo) throws Exception {
        if (StatusCode.isStatusStoppedOrPaused(downloadInfo.statusCode)) {
            runDownload(downloadInfo);
            return;
        }
        DownloadThread downloadThread = this.activeDownloads.get(uuid);
        if (downloadThread == null || this.duringChange.containsKey(uuid)) {
            return;
        }
        downloadThread.requestPause();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$pauseResumeDownload$2(UUID uuid, Throwable th) throws Exception {
        Log.e(TAG, "Getting info " + uuid + " error: " + Log.getStackTraceString(th));
        if (checkNoDownloads()) {
            notifyListeners(new DownloadEngine$$ExternalSyntheticLambda0());
        }
    }

    public void resumeIfError(final UUID id) {
        this.disposables.add(this.repo.getInfoByIdSingle(id).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).filter(new Predicate() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Predicate
            public final boolean test(Object obj) throws Exception {
                return DownloadEngine.lambda$resumeIfError$3((DownloadInfo) obj);
            }
        }).subscribe(new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$resumeIfError$4((DownloadInfo) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda7
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$resumeIfError$5(id, (Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$resumeIfError$4(DownloadInfo downloadInfo) throws Exception {
        if (StatusCode.isStatusError(downloadInfo.statusCode)) {
            runDownload(downloadInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$resumeIfError$5(UUID uuid, Throwable th) throws Exception {
        Log.e(TAG, "Getting info " + uuid + " error: " + Log.getStackTraceString(th));
        if (checkNoDownloads()) {
            notifyListeners(new DownloadEngine$$ExternalSyntheticLambda0());
        }
    }

    public synchronized void pauseAllDownloads() {
        DownloadThread value;
        for (Map.Entry<UUID, DownloadThread> entry : this.activeDownloads.entrySet()) {
            if (!this.duringChange.containsKey(entry.getKey()) && (value = entry.getValue()) != null) {
                value.requestPause();
            }
        }
    }

    public void resumeDownloads(boolean ignorePaused) {
        DownloadScheduler.runAll(this.appContext, ignorePaused);
    }

    public void restoreDownloads() {
        DownloadScheduler.restoreDownloads(this.appContext);
    }

    public synchronized void stopDownloads() {
        DownloadThread value;
        for (Map.Entry<UUID, DownloadThread> entry : this.activeDownloads.entrySet()) {
            if (!this.duringChange.containsKey(entry.getKey()) && (value = entry.getValue()) != null) {
                value.requestStop();
            }
        }
    }

    public void deleteDownloads(boolean withFile, UUID... idList) {
        String[] strArr = new String[idList.length];
        for (int i = 0; i < idList.length; i++) {
            UUID uuid = idList[i];
            if (uuid != null) {
                strArr[i] = uuid.toString();
            }
        }
        runDeleteDownloadsWorker(strArr, withFile);
    }

    public void deleteDownloads(boolean withFile, DownloadInfo... infoList) {
        String[] strArr = new String[infoList.length];
        for (int i = 0; i < infoList.length; i++) {
            DownloadInfo downloadInfo = infoList[i];
            if (downloadInfo != null) {
                strArr[i] = downloadInfo.id.toString();
            }
        }
        runDeleteDownloadsWorker(strArr, withFile);
    }

    public boolean hasActiveDownloads() {
        return !this.activeDownloads.isEmpty();
    }

    public void changeParams(UUID id, ChangeableParams params) {
        Intent intent = new Intent(this.appContext, (Class<?>) DownloadService.class);
        intent.setAction(DownloadService.ACTION_CHANGE_PARAMS);
        intent.putExtra(DownloadService.TAG_DOWNLOAD_ID, id);
        intent.putExtra(DownloadService.TAG_PARAMS, params);
        this.appContext.startService(intent);
    }

    private boolean verifyChecksum(DownloadInfo info) {
        if (doVerifyChecksum(info)) {
            info.statusCode = 200;
            info.statusMsg = null;
        } else {
            info.statusCode = StatusCode.STATUS_CHECKSUM_ERROR;
            info.statusMsg = this.appContext.getString(R.string.error_verify_checksum);
        }
        return info.statusCode == 200;
    }

    private boolean doVerifyChecksum(DownloadInfo info) {
        String calcHashSum;
        if (TextUtils.isEmpty(info.checksum)) {
            return true;
        }
        try {
            if (DigestUtils.isMd5Hash(info.checksum)) {
                calcHashSum = calcHashSum(info, false);
            } else if (DigestUtils.isSha256Hash(info.checksum)) {
                calcHashSum = calcHashSum(info, true);
            } else {
                throw new IllegalArgumentException("Unknown checksum type:" + info.checksum);
            }
            return calcHashSum != null && calcHashSum.equalsIgnoreCase(info.checksum);
        } catch (IOException unused) {
            return false;
        }
    }

    private String calcHashSum(DownloadInfo info, boolean sha256Hash) throws IOException {
        Uri fileUri = this.fs.getFileUri(info.dirPath, info.fileName);
        if (fileUri == null) {
            return null;
        }
        FileDescriptorWrapper fd = this.fs.getFD(fileUri);
        try {
            FileInputStream fileInputStream = new FileInputStream(fd.open("r"));
            String makeSha256Hash;
            try {
                makeSha256Hash = sha256Hash ? DigestUtils.makeSha256Hash(fileInputStream) : DigestUtils.makeMd5Hash(fileInputStream);
            } finally {
                fileInputStream.close();
            }
            if (fd != null) {
                fd.close();
            }
            return makeSha256Hash;
        } catch (Throwable th) {
            if (fd != null) {
                try {
                    fd.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public synchronized void doRunDownload(final UUID id) {
        if (this.duringChange.containsKey(id)) {
            return;
        }
        if (isMaxActiveDownloads()) {
            this.queue.push(id);
            return;
        }
        DownloadThread downloadThread = this.activeDownloads.get(id);
        if (downloadThread == null || !downloadThread.isRunning()) {
            DownloadThreadImpl downloadThreadImpl = new DownloadThreadImpl(id, this.repo, this.pref, this.fs, SystemFacadeHelper.getSystemFacade(this.appContext), new DownloadThreadImpl.OnBeforeFinishedCallback() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda23
                @Override // com.tachibana.downloader.core.model.DownloadThreadImpl.OnBeforeFinishedCallback
                public final DownloadInfo onBeforeFinished(DownloadInfo downloadInfo) {
                    try {
                        return DownloadEngine.this.onBeforeFinished(downloadInfo);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            this.activeDownloads.put(id, downloadThreadImpl);
            this.disposables.add(Observable.fromCallable(downloadThreadImpl).subscribeOn(Schedulers.io()).filter(new Predicate() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda1
                @Override // io.reactivex.functions.Predicate
                public final boolean test(Object obj) throws Exception {
                    return DownloadEngine.lambda$doRunDownload$6((DownloadResult) obj);
                }
            }).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda2
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    DownloadEngine.this.lambda$doRunDownload$7((DownloadResult) obj);
                }
            }, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda3
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    DownloadEngine.this.lambda$doRunDownload$8(id, (Throwable) obj);
                }
            }));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$doRunDownload$7(DownloadResult downloadResult) throws Exception {
        onDownloadCompleted(downloadResult.infoId);
    }

    public synchronized void doDeleteDownload(DownloadInfo info, boolean withFile) {
        if (this.duringChange.containsKey(info.id)) {
            return;
        }
        DownloadScheduler.undone(this.appContext, info);
        DownloadThread downloadThread = this.activeDownloads.get(info.id);
        if (downloadThread != null) {
            /* DM 2.0 (B1): сначала останавливаем поток, только потом помечаем запись удалённой */
            downloadThread.requestStop();
        }
        this.repo.deleteInfo(info, withFile);
        if (downloadThread == null && checkNoDownloads()) {
            notifyListeners(new DownloadEngine$$ExternalSyntheticLambda0());
        }
    }

    private void runDeleteDownloadsWorker(String[] idList, boolean withFile) {
        WorkManager.getInstance(this.appContext).enqueue(new OneTimeWorkRequest.Builder(DeleteDownloadsWorker.class).setInputData(new Data.Builder().putStringArray(DeleteDownloadsWorker.TAG_ID_LIST, idList).putBoolean(DeleteDownloadsWorker.TAG_WITH_FILE, withFile).build()).build());
    }

    public synchronized void doChangeParams(final UUID id, ChangeableParams params) {
        if (this.duringChange.containsKey(id)) {
            return;
        }
        this.duringChange.put(id, params);
        notifyListeners(new CallListener() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda10
            @Override // com.tachibana.downloader.core.model.DownloadEngine.CallListener
            public final void apply(DownloadEngineListener downloadEngineListener) {
                downloadEngineListener.onApplyingParams(id);
            }
        });
        DownloadThread downloadThread = this.activeDownloads.get(id);
        if (downloadThread != null && downloadThread.isRunning()) {
            downloadThread.requestStop();
        } else {
            applyParams(id, params, false);
        }
    }

    private void applyParams(final UUID id, final ChangeableParams params, final boolean runAfter) {
        this.disposables.add(this.repo.getInfoByIdSingle(id).subscribeOn(Schedulers.io()).subscribe(new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda11
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$applyParams$11(params, id, runAfter, (DownloadInfo) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda16
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$applyParams$13(id, (Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$applyParams$11(ChangeableParams changeableParams, final UUID uuid, boolean z, DownloadInfo downloadInfo) throws Exception {
        final Throwable[] thArr = new Throwable[1];
        try {
            if (downloadInfo == null) {
                throw new NullPointerException();
            }
            boolean doApplyParams = doApplyParams(downloadInfo, changeableParams);
            this.duringChange.remove(uuid);
            final String r2 = downloadInfo != null ? downloadInfo.fileName : null;
            notifyListeners(new CallListener() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda21
                @Override // com.tachibana.downloader.core.model.DownloadEngine.CallListener
                public final void apply(DownloadEngineListener downloadEngineListener) {
                    downloadEngineListener.onParamsApplied(uuid, r2, thArr[0]);
                }
            });
            if (z || doApplyParams) {
                runDownload(uuid);
            }
        } catch (Throwable th) {
            try {
                thArr[0] = th;
            } finally {
                this.duringChange.remove(uuid);
                final String r2 = downloadInfo != null ? downloadInfo.fileName : null;
                notifyListeners(new CallListener() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda21
                    @Override // com.tachibana.downloader.core.model.DownloadEngine.CallListener
                    public final void apply(DownloadEngineListener downloadEngineListener) {
                        downloadEngineListener.onParamsApplied(uuid, r2, thArr[0]);
                    }
                });
                if (z) {
                    runDownload(uuid);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$applyParams$13(final UUID uuid, final Throwable th) throws Exception {
        Log.e(TAG, "Getting info " + uuid + " error: " + Log.getStackTraceString(th));
        this.duringChange.remove(uuid);
        notifyListeners(new CallListener() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda17
            @Override // com.tachibana.downloader.core.model.DownloadEngine.CallListener
            public final void apply(DownloadEngineListener downloadEngineListener) {
                downloadEngineListener.onParamsApplied(uuid, null, th);
            }
        });
        if (checkNoDownloads()) {
            notifyListeners(new DownloadEngine$$ExternalSyntheticLambda0());
        }
    }

    private boolean doApplyParams(DownloadInfo info, ChangeableParams params) throws IOException, FileAlreadyExistsException {
        boolean z;
        if (params.url != null) {
            info.url = params.url;
            z = true;
        } else {
            z = false;
        }
        if (params.description != null) {
            info.description = params.description;
            z = true;
        }
        if (params.unmeteredConnectionsOnly != null) {
            info.unmeteredConnectionsOnly = params.unmeteredConnectionsOnly.booleanValue();
            z = true;
        }
        if (params.retry != null) {
            info.retry = params.retry.booleanValue();
            z = true;
        }
        if (params.checksum != null) {
            info.checksum = params.checksum;
            z = true;
        }
        boolean z2 = params.fileName != null;
        boolean z3 = params.dirPath != null;
        boolean z4 = params.url != null;
        if (params.checksum != null) {
            if (doVerifyChecksum(info)) {
                info.statusCode = 200;
                info.statusMsg = null;
            } else {
                info.statusCode = StatusCode.STATUS_CHECKSUM_ERROR;
                info.statusMsg = this.appContext.getString(R.string.error_verify_checksum);
            }
        }
        if (z2 || z3) {
            this.fs.moveFile(info.dirPath, info.fileName, z3 ? params.dirPath : info.dirPath, z2 ? params.fileName : info.fileName, true);
            if (z2) {
                info.fileName = params.fileName;
            }
            if (z3) {
                info.dirPath = params.dirPath;
            }
            z = true;
        }
        if (z) {
            /* DM 2.0 (D2, п.4.1 приёмки): атомарная запись — строка с 199 (удалённая) не воскрешается */
            this.repo.updateInfoIfNotRemoved(info, false);
        }
        return z4;
    }

    private void notifyListeners(CallListener l) {
        Iterator<DownloadEngineListener> it = this.listeners.iterator();
        while (it.hasNext()) {
            DownloadEngineListener next = it.next();
            if (next != null) {
                l.apply(next);
            }
        }
    }

    private boolean checkNoDownloads() {
        return this.activeDownloads.isEmpty();
    }

    private void onDownloadCompleted(UUID infoId) {
        handleStatusCode(infoId);
        this.activeDownloads.remove(infoId);
        scheduleWaitingDownload();
        ChangeableParams changeableParams = this.duringChange.get(infoId);
        if (changeableParams == null) {
            if (checkNoDownloads()) {
                notifyListeners(new DownloadEngine$$ExternalSyntheticLambda0());
                return;
            }
            return;
        }
        applyParams(infoId, changeableParams, true);
    }

    private void handleStatusCode(UUID infoId) {
        getInfoByIdSingle(infoId, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda22
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadEngine.this.lambda$handleStatusCode$14((DownloadInfo) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleStatusCode$14(DownloadInfo downloadInfo) throws Exception {
        int i = downloadInfo.statusCode;
        if (i == 194 || i == 195) {
            runDownload(downloadInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: handleDownloadError, reason: merged with bridge method [inline-methods] */
    public void lambda$doRunDownload$8(final UUID id, Throwable t) {
        Log.e(TAG, "An error occurred while downloading", t);
        onDownloadCompleted(id);
        if (t instanceof MoveFileAlreadyExistsException) {
            getInfoByIdSingle(id, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda12
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    DownloadEngine.this.lambda$handleDownloadError$15(id, (DownloadInfo) obj);
                }
            });
            return;
        }
        if (t instanceof MoveException) {
            getInfoByIdSingle(id, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda13
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    DownloadEngine.this.lambda$handleDownloadError$16(id, (DownloadInfo) obj);
                }
            });
        } else if (t instanceof UncompressArchiveFormatException) {
            getInfoByIdSingle(id, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda14
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    DownloadEngine.this.lambda$handleDownloadError$17(id, (DownloadInfo) obj);
                }
            });
        } else if (t instanceof UncompressArchiveException) {
            getInfoByIdSingle(id, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda15
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    DownloadEngine.this.lambda$handleDownloadError$18(id, (DownloadInfo) obj);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleDownloadError$15(UUID uuid, DownloadInfo downloadInfo) throws Exception {
        this.notifier.makeMoveErrorAlreadyExistsNotify(uuid, downloadInfo.fileName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleDownloadError$16(UUID uuid, DownloadInfo downloadInfo) throws Exception {
        this.notifier.makeMoveErrorNotify(uuid, downloadInfo.fileName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleDownloadError$17(UUID uuid, DownloadInfo downloadInfo) throws Exception {
        this.notifier.makeUncompressArchiveUnknownTypeNotify(uuid, downloadInfo.fileName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleDownloadError$18(UUID uuid, DownloadInfo downloadInfo) throws Exception {
        this.notifier.makeUncompressArchiveErrorNotify(uuid, downloadInfo.fileName);
    }

    private void getInfoByIdSingle(final UUID id, Consumer<DownloadInfo> onSuccess) {
        this.disposables.add(this.repo.getInfoByIdSingle(id).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).filter(new Predicate() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda8
            @Override // io.reactivex.functions.Predicate
            public final boolean test(Object obj) throws Exception {
                return DownloadEngine.lambda$getInfoByIdSingle$19((DownloadInfo) obj);
            }
        }).subscribe(onSuccess, new Consumer() { // from class: com.tachibana.downloader.core.model.DownloadEngine$$ExternalSyntheticLambda9
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                Log.e(DownloadEngine.TAG, "Getting info " + id + " error", (Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public DownloadInfo onBeforeFinished(DownloadInfo info) throws MoveException, UncompressArchiveException {
        DownloadInfo downloadInfo = new DownloadInfo(info);
        if (!TextUtils.isEmpty(info.checksum) ? verifyChecksum(downloadInfo) : true) {
            checkMoveAfterDownload(downloadInfo);
            checkUncompressArchive(downloadInfo);
        }
        return downloadInfo;
    }

    private void checkMoveAfterDownload(DownloadInfo info) throws MoveException {
        Uri parse;
        if (!this.pref.moveAfterDownload()) {
            return;
        }
        /* 29: папка для перемещения не выбрана (или недоступна) — молча пропускаем */
        if (TextUtils.isEmpty(this.pref.moveAfterDownloadIn())) {
            return;
        }
        parse = Uri.parse(this.pref.moveAfterDownloadIn());
        if (parse == null || parse.getScheme() == null) {
            return;
        }
        try {
            this.fs.moveFile(info.dirPath, info.fileName, parse, info.fileName, true);
            info.dirPath = parse;
        } catch (FileAlreadyExistsException e) {
            throw new MoveFileAlreadyExistsException(e);
        } catch (IOException e2) {
            throw new MoveException(e2);
        }
    }

    private void checkUncompressArchive(DownloadInfo info) throws UncompressArchiveException {
        Uri fileUri;
        if (!info.uncompressArchive || Build.VERSION.SDK_INT < 26) {
            return;
        }
        if ((MimeTypeUtils.getCategory(info.mimeType) == MimeTypeUtils.Category.ARCHIVE || "application/octet-stream".equals(info.mimeType)) && (fileUri = this.fs.getFileUri(info.dirPath, info.fileName)) != null) {
            try {
                FileDescriptorWrapper fd = this.fs.getFD(fileUri);
                try {
                    try {
                        FileInputStream fileInputStream = new FileInputStream(fd.open("r"));
                        try {
                            new ArchiveExtractor(this.fs, fileInputStream, info.fileName, info.mimeType).uncompress(info.dirPath, true);
                            fileInputStream.close();
                            try {
                                this.fs.deleteFile(fileUri);
                            } catch (FileNotFoundException e) {
                                Log.e(TAG, "Unable to delete archive file", e);
                            }
                            if (fd != null) {
                                fd.close();
                            }
                        } catch (Throwable th) {
                            try {
                                fileInputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    } catch (UnknownArchiveFormatException e2) {
                        throw new UncompressArchiveFormatException(e2);
                    }
                } finally {
                }
            } catch (IOException e3) {
                throw new UncompressArchiveException(e3);
            }
        }
    }

    private boolean isMaxActiveDownloads() {
        return this.activeDownloads.size() >= this.pref.maxActiveDownloads();
    }

    private void scheduleWaitingDownload() {
        UUID pop;
        if (isMaxActiveDownloads() || (pop = this.queue.pop()) == null) {
            return;
        }
        runDownload(pop);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSettingsChanged(String key) {
        if (key.equals(this.appContext.getString(R.string.pref_key_umnetered_connections_only)) || key.equals(this.appContext.getString(R.string.pref_key_enable_roaming))) {
            switchConnectionReceiver();
        } else if (key.equals(this.appContext.getString(R.string.pref_key_download_only_when_charging)) || key.equals(this.appContext.getString(R.string.pref_key_battery_control))) {
            switchPowerReceiver();
        } else {
            if (key.equals(this.appContext.getString(R.string.pref_key_custom_battery_control))) {
                switchPowerReceiver();
                return;
            }
            return;
        }
        reschedulePendingDownloads();
        rescheduleDownloads();
    }

    private void switchPowerReceiver() {
        boolean batteryControl = this.pref.batteryControl();
        boolean customBatteryControl = this.pref.customBatteryControl();
        boolean onlyCharging = this.pref.onlyCharging();
        try {
            this.appContext.unregisterReceiver(this.powerReceiver);
        } catch (IllegalArgumentException unused) {
        }
        if (customBatteryControl) {
            this.appContext.registerReceiver(this.powerReceiver, PowerReceiver.getCustomFilter());
            rescheduleDownloads();
        } else if (batteryControl || onlyCharging) {
            this.appContext.registerReceiver(this.powerReceiver, PowerReceiver.getFilter());
        }
    }

    private void switchConnectionReceiver() {
        boolean unmeteredConnectionsOnly = this.pref.unmeteredConnectionsOnly();
        boolean enableRoaming = this.pref.enableRoaming();
        try {
            this.appContext.unregisterReceiver(this.connectionReceiver);
        } catch (IllegalArgumentException unused) {
        }
        if (unmeteredConnectionsOnly || enableRoaming) {
            this.appContext.registerReceiver(this.connectionReceiver, ConnectionReceiver.getFilter());
        }
    }

    private boolean checkStopDownloads() {
        boolean isBatteryLow;
        boolean batteryControl = this.pref.batteryControl();
        boolean customBatteryControl = this.pref.customBatteryControl();
        int customBatteryControlValue = this.pref.customBatteryControlValue();
        boolean onlyCharging = this.pref.onlyCharging();
        boolean unmeteredConnectionsOnly = this.pref.unmeteredConnectionsOnly();
        boolean enableRoaming = this.pref.enableRoaming();
        SystemFacade systemFacade = SystemFacadeHelper.getSystemFacade(this.appContext);
        boolean isRoaming = enableRoaming ? Utils.isRoaming(systemFacade) : false;
        if (unmeteredConnectionsOnly) {
            isRoaming = Utils.isMetered(systemFacade);
        }
        if (onlyCharging) {
            isRoaming |= !Utils.isBatteryCharging(this.appContext);
        }
        if (customBatteryControl) {
            isBatteryLow = Utils.isBatteryBelowThreshold(this.appContext, customBatteryControlValue);
        } else {
            if (!batteryControl) {
                return isRoaming;
            }
            isBatteryLow = Utils.isBatteryLow(this.appContext);
        }
        return isBatteryLow | isRoaming;
    }
}
