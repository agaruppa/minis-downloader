package com.tachibana.downloader.ui.details;

import android.app.Application;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import androidx.databinding.Observable;
import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.AndroidViewModel;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.exception.FileAlreadyExistsException;
import com.tachibana.downloader.core.exception.FreeSpaceException;
import com.tachibana.downloader.core.model.ChangeableParams;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.system.FileDescriptorWrapper;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.utils.DigestUtils;
import com.tachibana.downloader.ui.details.DownloadDetailsInfo;
import io.reactivex.Completable;
import io.reactivex.Flowable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.Callable;

/* loaded from: classes3.dex */
public class DownloadDetailsViewModel extends AndroidViewModel {
    private static final String TAG = "DownloadDetailsViewModel";
    private final CompositeDisposable disposables;
    private final DownloadEngine engine;
    public FileSystemFacade fs;
    public DownloadDetailsInfo info;
    public DownloadDetailsMutableParams mutableParams;
    private final Observable.OnPropertyChangedCallback mutableParamsCallback;
    private final DataRepository repo;
    public ObservableBoolean showClipboardButton;

    @Override // androidx.lifecycle.ViewModel
    protected void onCleared() {
        super.onCleared();
        this.disposables.clear();
        this.mutableParams.removeOnPropertyChangedCallback(this.mutableParamsCallback);
    }

    public DownloadDetailsViewModel(Application application) {
        super(application);
        this.disposables = new CompositeDisposable();
        this.info = new DownloadDetailsInfo();
        this.mutableParams = new DownloadDetailsMutableParams();
        this.showClipboardButton = new ObservableBoolean(false);
        AnonymousClass1 anonymousClass1 = new AnonymousClass1();
        this.mutableParamsCallback = anonymousClass1;
        this.repo = RepositoryHelper.getDataRepository(application);
        this.fs = SystemFacadeHelper.getFileSystemFacade(application);
        this.engine = DownloadEngine.getInstance(application);
        this.mutableParams.addOnPropertyChangedCallback(anonymousClass1);
    }

    public Flowable<InfoAndPieces> observeInfoAndPieces(UUID id) {
        return this.repo.observeInfoAndPiecesById(id);
    }

    public void updateInfo(InfoAndPieces infoAndPieces) {
        boolean z = this.info.getDownloadInfo() == null;
        this.info.setDownloadInfo(infoAndPieces.info);
        Iterator<DownloadPiece> it = infoAndPieces.pieces.iterator();
        long j = 0;
        while (it.hasNext()) {
            j += infoAndPieces.info.getDownloadedBytes(it.next());
        }
        this.info.setDownloadedBytes(j);
        if (z) {
            initMutableParams();
        }
    }

    private void initMutableParams() {
        DownloadInfo downloadInfo = this.info.getDownloadInfo();
        if (downloadInfo == null) {
            return;
        }
        this.mutableParams.setUrl(downloadInfo.url);
        this.mutableParams.setFileName(downloadInfo.fileName);
        this.mutableParams.setDescription(downloadInfo.description);
        this.mutableParams.setDirPath(downloadInfo.dirPath);
        this.mutableParams.setUnmeteredConnectionsOnly(downloadInfo.unmeteredConnectionsOnly);
        this.mutableParams.setRetry(downloadInfo.retry);
        this.mutableParams.setChecksum(downloadInfo.checksum);
    }

    /* renamed from: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$1, reason: invalid class name */
    class AnonymousClass1 extends Observable.OnPropertyChangedCallback {
        AnonymousClass1() {
        }

        @Override // androidx.databinding.Observable.OnPropertyChangedCallback
        public void onPropertyChanged(Observable sender, int propertyId) {
            final Uri dirPath;
            if (propertyId != 5 || (dirPath = DownloadDetailsViewModel.this.mutableParams.getDirPath()) == null) {
                return;
            }
            DownloadDetailsViewModel.this.disposables.add(Completable.fromRunnable(new Runnable() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    lambda$onPropertyChanged$0(dirPath);
                }
            }).subscribeOn(Schedulers.io()).subscribe());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onPropertyChanged$0(Uri uri) {
            DownloadDetailsViewModel.this.info.setStorageFreeSpace(DownloadDetailsViewModel.this.fs.getDirAvailableBytes(uri));
            DownloadDetailsViewModel.this.info.setDirName(DownloadDetailsViewModel.this.fs.getDirName(uri));
        }
    }

    public void calcMd5Hash() {
        this.info.setMd5State(DownloadDetailsInfo.HashSumState.CALCULATION);
        this.disposables.add(io.reactivex.Observable.fromCallable(new Callable() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$$ExternalSyntheticLambda3
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                String lambda$calcMd5Hash$0;
                lambda$calcMd5Hash$0 = DownloadDetailsViewModel.this.lambda$calcMd5Hash$0();
                return lambda$calcMd5Hash$0;
            }
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$$ExternalSyntheticLambda4
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadDetailsViewModel.this.lambda$calcMd5Hash$1((String) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadDetailsViewModel.this.lambda$calcMd5Hash$2((Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ String lambda$calcMd5Hash$0() throws Exception {
        return calcHashSum(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$calcMd5Hash$1(String str) throws Exception {
        this.info.setMd5Hash(str);
        this.info.setMd5State(DownloadDetailsInfo.HashSumState.CALCULATED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$calcMd5Hash$2(Throwable th) throws Exception {
        Log.e(TAG, "md5 calculation error: " + Log.getStackTraceString(th));
        this.info.setMd5State(DownloadDetailsInfo.HashSumState.CALCULATED);
    }

    public void calcSha256Hash() {
        this.info.setSha256State(DownloadDetailsInfo.HashSumState.CALCULATION);
        this.disposables.add(io.reactivex.Observable.fromCallable(new Callable() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                String lambda$calcSha256Hash$3;
                lambda$calcSha256Hash$3 = DownloadDetailsViewModel.this.lambda$calcSha256Hash$3();
                return lambda$calcSha256Hash$3;
            }
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadDetailsViewModel.this.lambda$calcSha256Hash$4((String) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.details.DownloadDetailsViewModel$$ExternalSyntheticLambda2
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadDetailsViewModel.this.lambda$calcSha256Hash$5((Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ String lambda$calcSha256Hash$3() throws Exception {
        return calcHashSum(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$calcSha256Hash$4(String str) throws Exception {
        this.info.setSha256Hash(str);
        this.info.setSha256State(DownloadDetailsInfo.HashSumState.CALCULATED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$calcSha256Hash$5(Throwable th) throws Exception {
        Log.e(TAG, "sha256 calculation error: " + Log.getStackTraceString(th));
        this.info.setSha256State(DownloadDetailsInfo.HashSumState.CALCULATED);
    }

    private String calcHashSum(boolean sha256Hash) throws IOException {
        Uri fileUri;
        DownloadInfo downloadInfo = this.info.getDownloadInfo();
        if (downloadInfo == null || (fileUri = this.fs.getFileUri(downloadInfo.dirPath, downloadInfo.fileName)) == null) {
            return null;
        }
        FileDescriptorWrapper fd = this.fs.getFD(fileUri);
        try {
            FileInputStream fileInputStream = new FileInputStream(fd.open("r"));
            try {
                String makeSha256Hash = sha256Hash ? DigestUtils.makeSha256Hash(fileInputStream) : DigestUtils.makeMd5Hash(fileInputStream);
                fileInputStream.close();
                if (fd != null) {
                    fd.close();
                }
                return makeSha256Hash;
            } finally {
            }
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

    public boolean applyChangedParams(boolean checkFileExists) throws FreeSpaceException, FileAlreadyExistsException {
        if (!checkFreeSpace()) {
            throw new FreeSpaceException();
        }
        DownloadInfo downloadInfo = this.info.getDownloadInfo();
        if (downloadInfo == null) {
            return false;
        }
        ChangeableParams makeParams = makeParams(downloadInfo);
        if (!checkFileExists && ((makeParams.dirPath != null || makeParams.fileName != null) && checkFileExists(makeParams, downloadInfo))) {
            throw new FileAlreadyExistsException();
        }
        this.engine.changeParams(downloadInfo.id, makeParams);
        return true;
    }

    private ChangeableParams makeParams(DownloadInfo downloadInfo) {
        ChangeableParams changeableParams = new ChangeableParams();
        String url = this.mutableParams.getUrl();
        String fileName = this.mutableParams.getFileName();
        Uri dirPath = this.mutableParams.getDirPath();
        String description = this.mutableParams.getDescription();
        boolean isUnmeteredConnectionsOnly = this.mutableParams.isUnmeteredConnectionsOnly();
        boolean isRetry = this.mutableParams.isRetry();
        String checksum = this.mutableParams.getChecksum();
        if (!downloadInfo.url.equals(url)) {
            changeableParams.url = url;
        }
        if (!downloadInfo.fileName.equals(fileName)) {
            changeableParams.fileName = fileName;
        }
        if (!downloadInfo.dirPath.equals(dirPath)) {
            changeableParams.dirPath = dirPath;
        }
        if (TextUtils.isEmpty(description) || !description.equals(downloadInfo.description)) {
            changeableParams.description = description;
        }
        if (downloadInfo.unmeteredConnectionsOnly != isUnmeteredConnectionsOnly) {
            changeableParams.unmeteredConnectionsOnly = Boolean.valueOf(isUnmeteredConnectionsOnly);
        }
        if (downloadInfo.retry != isRetry) {
            changeableParams.retry = Boolean.valueOf(isRetry);
        }
        if (!TextUtils.isEmpty(checksum) && (!isChecksumValid(checksum) || checksum.equals(downloadInfo.checksum))) {
            return changeableParams;
        }
        changeableParams.checksum = checksum;
        return changeableParams;
    }

    public boolean isChecksumValid(String checksum) {
        if (checksum == null) {
            return false;
        }
        return DigestUtils.isMd5Hash(checksum) || DigestUtils.isSha256Hash(checksum);
    }

    private boolean checkFreeSpace() {
        long storageFreeSpace = this.info.getStorageFreeSpace();
        return storageFreeSpace == -1 || storageFreeSpace >= this.info.getDownloadInfo().totalBytes;
    }

    private boolean checkFileExists(ChangeableParams params, DownloadInfo downloadInfo) {
        return this.fs.getFileUri(params.dirPath == null ? downloadInfo.dirPath : params.dirPath, params.fileName == null ? downloadInfo.fileName : params.fileName) != null;
    }
}
