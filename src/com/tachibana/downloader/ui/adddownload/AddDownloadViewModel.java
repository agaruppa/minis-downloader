package com.tachibana.downloader.ui.adddownload;

import android.app.Application;
import android.content.Intent;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import androidx.databinding.Observable;
import androidx.databinding.ObservableBoolean;
import androidx.databinding.ObservableInt;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.common.net.HttpHeaders;
import com.tachibana.downloader.core.HttpConnection;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.exception.FreeSpaceException;
import com.tachibana.downloader.core.exception.HttpException;
import com.tachibana.downloader.core.exception.NormalizeUrlException;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.Header;
import com.tachibana.downloader.core.model.data.entity.UserAgent;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.urlnormalizer.NormalizeUrl;
import com.tachibana.downloader.core.utils.DigestUtils;
import com.tachibana.downloader.core.utils.DownloadUtils;
import com.tachibana.downloader.core.utils.MimeTypeUtils;
import com.tachibana.downloader.core.utils.Utils;
import io.reactivex.Completable;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Action;
import io.reactivex.schedulers.Schedulers;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class AddDownloadViewModel extends AndroidViewModel {
    private static final String TAG = "AddDownloadViewModel";
    private final CompositeDisposable disposables;
    public ObservableBoolean enableUncompressArchive;
    private final DownloadEngine engine;
    public MutableLiveData<FetchState> fetchState;
    private FetchLinkTask fetchTask;
    public FileSystemFacade fs;
    public ObservableInt maxNumPieces;
    public AddDownloadParams params;
    private final Observable.OnPropertyChangedCallback paramsCallback;
    public SettingsRepository pref;
    private final DataRepository repo;
    public ObservableBoolean showClipboardButton;
    public SystemFacade systemFacade;

    public enum Status {
        UNKNOWN,
        FETCHING,
        FETCHED,
        ERROR
    }

    public static class FetchState {
        public Throwable error;
        public Status status;

        public FetchState(Status status, Throwable error) {
            this.status = status;
            this.error = error;
        }

        public FetchState(Status status) {
            this(status, null);
        }
    }

    public AddDownloadViewModel(Application application) {
        super(application);
        this.params = new AddDownloadParams();
        this.fetchState = new MutableLiveData<>();
        this.maxNumPieces = new ObservableInt(256);
        this.showClipboardButton = new ObservableBoolean(false);
        this.disposables = new CompositeDisposable();
        this.enableUncompressArchive = new ObservableBoolean();
        AnonymousClass1 anonymousClass1 = new AnonymousClass1();
        this.paramsCallback = anonymousClass1;
        this.repo = RepositoryHelper.getDataRepository(application);
        this.pref = RepositoryHelper.getSettingsRepository(application);
        this.systemFacade = SystemFacadeHelper.getSystemFacade(application);
        this.fs = SystemFacadeHelper.getFileSystemFacade(application);
        this.engine = DownloadEngine.getInstance(application);
        this.fetchState.setValue(new FetchState(Status.UNKNOWN));
        this.enableUncompressArchive.set(Build.VERSION.SDK_INT >= 26);
        this.params.addOnPropertyChangedCallback(anonymousClass1);
    }

    @Override // androidx.lifecycle.ViewModel
    protected void onCleared() {
        super.onCleared();
        this.disposables.clear();
        this.params.removeOnPropertyChangedCallback(this.paramsCallback);
    }

    public void initParams(AddInitParams initParams) {
        String str;
        Uri uri;
        boolean z = false;
        if (TextUtils.isEmpty(initParams.url)) {
            List<CharSequence> clipboardText = Utils.getClipboardText(getApplication());
            if (!clipboardText.isEmpty()) {
                String charSequence = clipboardText.get(0).toString();
                if (charSequence.toLowerCase().startsWith(Utils.HTTP_PREFIX)) {
                    initParams.url = charSequence;
                }
            }
        }
        this.params.setUrl(initParams.url);
        this.params.setFileName(initParams.fileName);
        this.params.setDescription(initParams.description);
        AddDownloadParams addDownloadParams = this.params;
        if (initParams.userAgent == null) {
            str = getPrefUserAgent().userAgent;
        } else {
            str = initParams.userAgent;
        }
        addDownloadParams.setUserAgent(str);
        AddDownloadParams addDownloadParams2 = this.params;
        if (initParams.dirPath == null) {
            /* 29: папка по умолчанию — выбранная через SAF; если её нет, dirPath = null,
               диалог добавления попросит выбрать папку. */
            String saveDownloadsIn = this.pref.saveDownloadsIn();
            if (saveDownloadsIn != null && !saveDownloadsIn.isEmpty()) {
                uri = Uri.parse(saveDownloadsIn);
                if (uri.getScheme() == null) {
                    uri = null;
                }
            } else {
                uri = null;
            }
        } else {
            uri = initParams.dirPath;
        }
        addDownloadParams2.setDirPath(uri);
        this.params.setUnmeteredConnectionsOnly(initParams.unmeteredConnectionsOnly != null && initParams.unmeteredConnectionsOnly.booleanValue());
        this.params.setRetry(initParams.retry != null && initParams.retry.booleanValue());
        this.params.setReplaceFile(initParams.replaceFile != null && initParams.replaceFile.booleanValue());
        this.params.setNumPieces(initParams.numPieces == null ? 1 : initParams.numPieces.intValue());
        AddDownloadParams addDownloadParams3 = this.params;
        if (initParams.uncompressArchive != null && initParams.uncompressArchive.booleanValue()) {
            z = true;
        }
        addDownloadParams3.setUncompressArchive(z);
    }

    public LiveData<List<UserAgent>> observeUserAgents() {
        return this.repo.observeUserAgents();
    }

    public Completable deleteUserAgent(final UserAgent userAgent) {
        if (userAgent.userAgent.equals(this.params.getUserAgent())) {
            String systemUserAgent = this.systemFacade.getSystemUserAgent();
            if (systemUserAgent == null) {
                systemUserAgent = this.pref.userAgent();
            }
            this.params.setUserAgent(systemUserAgent);
        }
        return Completable.fromAction(new Action() { // from class: com.tachibana.downloader.ui.adddownload.AddDownloadViewModel$$ExternalSyntheticLambda2
            @Override // io.reactivex.functions.Action
            public final void run() throws Exception {
                AddDownloadViewModel.this.lambda$deleteUserAgent$0(userAgent);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deleteUserAgent$0(UserAgent userAgent) throws Exception {
        this.repo.deleteUserAgent(userAgent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addUserAgent$1(UserAgent userAgent) throws Exception {
        this.repo.addUserAgent(userAgent);
    }

    public Completable addUserAgent(final UserAgent userAgent) {
        return Completable.fromAction(new Action() { // from class: com.tachibana.downloader.ui.adddownload.AddDownloadViewModel$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Action
            public final void run() throws Exception {
                AddDownloadViewModel.this.lambda$addUserAgent$1(userAgent);
            }
        });
    }

    public UserAgent getPrefUserAgent() {
        return new UserAgent(this.pref.userAgent());
    }

    public void savePrefUserAgent(UserAgent userAgent) {
        if (userAgent == null) {
            return;
        }
        this.pref.userAgent(userAgent.userAgent);
    }

    public void startFetchTask() {
        if (TextUtils.isEmpty(this.params.getUrl())) {
            return;
        }
        FetchLinkTask fetchLinkTask = this.fetchTask;
        if (fetchLinkTask == null || fetchLinkTask.getStatus() == AsyncTask.Status.FINISHED) {
            try {
                AddDownloadParams addDownloadParams = this.params;
                addDownloadParams.setUrl(NormalizeUrl.normalize(addDownloadParams.getUrl()));
                FetchLinkTask fetchLinkTask2 = new FetchLinkTask(AddDownloadViewModel.this);
                this.fetchTask = fetchLinkTask2;
                fetchLinkTask2.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, this.params.getUrl(), this.params.getReferer());
            } catch (NormalizeUrlException e) {
                this.fetchState.setValue(new FetchState(AddDownloadViewModel.Status.ERROR, e));
            }
        }
    }

    private static class FetchLinkTask extends AsyncTask<String, Void, Throwable> {
        private final WeakReference<AddDownloadViewModel> viewModel;

        private FetchLinkTask(AddDownloadViewModel viewModel) {
            this.viewModel = new WeakReference<>(viewModel);
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            if (this.viewModel.get() != null) {
                this.viewModel.get().fetchState.setValue(new FetchState(AddDownloadViewModel.Status.FETCHING));
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Throwable doInBackground(String... params) {
            String str;
            if (this.viewModel.get() == null || isCancelled() || (str = params[0]) == null) {
                return null;
            }
            if (!str.startsWith(Utils.HTTP_PREFIX)) {
                return new MalformedURLException(Utils.getScheme(str));
            }
            final Exception[] excArr = new Exception[1];
            final boolean[] zArr = {false};
            do {
                try {
                    HttpConnection httpConnection = new HttpConnection(str);
                    httpConnection.setTimeout(this.viewModel.get().pref.timeout());
                    String str2 = params[1];
                    if (str2 == null && zArr[0]) {
                        str2 = params[0];
                    }
                    httpConnection.setReferer(str2);
                    httpConnection.contentRangeLength(true);
                    NetworkInfo activeNetworkInfo = this.viewModel.get().systemFacade.getActiveNetworkInfo();
                    if (activeNetworkInfo == null || !activeNetworkInfo.isConnected()) {
                        return new ConnectException("Network is disconnected");
                    }
                    httpConnection.setListener(new HttpConnection.Listener() { // from class: com.tachibana.downloader.ui.adddownload.AddDownloadViewModel.FetchLinkTask.1
                        @Override // com.tachibana.downloader.core.HttpConnection.Listener
                        public void onConnectionCreated(HttpURLConnection conn) {
                            String userAgent = ((AddDownloadViewModel) FetchLinkTask.this.viewModel.get()).params.getUserAgent();
                            if (conn.getRequestProperty(HttpHeaders.USER_AGENT) != null || TextUtils.isEmpty(userAgent)) {
                                return;
                            }
                            conn.addRequestProperty(HttpHeaders.USER_AGENT, userAgent);
                        }

                        @Override // com.tachibana.downloader.core.HttpConnection.Listener
                        public void onResponseHandle(HttpURLConnection conn, int code, String message) {
                            if (FetchLinkTask.this.viewModel.get() == null) {
                                return;
                            }
                            if (code == 200 || code == 206) {
                                zArr[0] = ((AddDownloadViewModel) FetchLinkTask.this.viewModel.get()).parseOkHeaders(conn, zArr[0]);
                                return;
                            }
                            excArr[0] = new HttpException("Failed to fetch link, response code: " + code, code);
                        }

                        @Override // com.tachibana.downloader.core.HttpConnection.Listener
                        public void onMoved(String newUrl, boolean permanently) {
                            if (FetchLinkTask.this.viewModel.get() == null) {
                                return;
                            }
                            try {
                                ((AddDownloadViewModel) FetchLinkTask.this.viewModel.get()).params.setUrl(NormalizeUrl.normalize(newUrl));
                            } catch (NormalizeUrlException e) {
                                excArr[0] = e;
                            }
                        }

                        @Override // com.tachibana.downloader.core.HttpConnection.Listener
                        public void onIOException(IOException e) {
                            excArr[0] = e;
                        }

                        @Override // com.tachibana.downloader.core.HttpConnection.Listener
                        public void onTooManyRedirects() {
                            excArr[0] = new HttpException("Too many redirects");
                        }
                    });
                    httpConnection.run();
                } catch (Exception e) {
                    return e;
                }
            } while (zArr[0]);
            return excArr[0];
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Throwable e) {
            if (this.viewModel.get() == null) {
                return;
            }
            if (e != null) {
                Log.e(AddDownloadViewModel.TAG, Log.getStackTraceString(e));
                this.viewModel.get().fetchState.setValue(new FetchState(AddDownloadViewModel.Status.ERROR, e));
            } else {
                this.viewModel.get().fetchState.setValue(new FetchState(AddDownloadViewModel.Status.FETCHED));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean parseOkHeaders(HttpURLConnection conn, boolean needsRefererPrevValue) {
        String headerField = conn.getHeaderField(HttpHeaders.CONTENT_DISPOSITION);
        String headerField2 = conn.getHeaderField(HttpHeaders.CONTENT_LOCATION);
        String url = conn.getURL().toString();
        String normalizeMimeType = Intent.normalizeMimeType(conn.getContentType());
        if ("application/octet-stream".equals(normalizeMimeType)) {
            normalizeMimeType = null;
        }
        String httpFileName = DownloadUtils.getHttpFileName(this.fs, url, headerField, headerField2, normalizeMimeType);
        if (normalizeMimeType == null) {
            String extension = this.fs.getExtension(httpFileName);
            if (!TextUtils.isEmpty(extension)) {
                normalizeMimeType = MimeTypeUtils.getMimeTypeFromExtension(extension);
            }
        }
        boolean isEmpty = TextUtils.isEmpty(this.params.getReferer());
        boolean z = true;
        boolean z2 = isEmpty && Utils.needsReferer(normalizeMimeType, this.fs.getExtension(httpFileName));
        if (z2 && !needsRefererPrevValue) {
            return true;
        }
        if (!z2 && needsRefererPrevValue && isEmpty) {
            AddDownloadParams addDownloadParams = this.params;
            addDownloadParams.setReferer(addDownloadParams.getUrl());
        }
        if (TextUtils.isEmpty(this.params.getFileName())) {
            this.params.setFileName(httpFileName);
        }
        if (normalizeMimeType != null) {
            this.params.setMimeType(normalizeMimeType);
        }
        this.params.setEtag(conn.getHeaderField(HttpHeaders.ETAG));
        if (conn.getHeaderField(HttpHeaders.TRANSFER_ENCODING) == null) {
            try {
                this.params.setTotalBytes(Long.parseLong(conn.getHeaderField(HttpHeaders.CONTENT_LENGTH)));
            } catch (NumberFormatException unused) {
                this.params.setTotalBytes(-1L);
            }
        } else {
            this.params.setTotalBytes(-1L);
        }
        if (this.params.getTotalBytes() == -1) {
            this.params.setTotalBytes(DownloadUtils.parseContentRangeFullSize(conn.getHeaderField(HttpHeaders.CONTENT_RANGE)));
        }
        AddDownloadParams addDownloadParams2 = this.params;
        if (!"bytes".equalsIgnoreCase(conn.getHeaderField(HttpHeaders.ACCEPT_RANGES)) && conn.getHeaderField(HttpHeaders.CONTENT_RANGE) == null) {
            z = false;
        }
        addDownloadParams2.setPartialSupport(z);
        long totalBytes = this.params.getTotalBytes();
        if (totalBytes > 0) {
            ObservableInt observableInt = this.maxNumPieces;
            observableInt.set(totalBytes < ((long) observableInt.get()) ? (int) totalBytes : 256);
        }
        return false;
    }

    public void addDownload() throws IOException, FreeSpaceException, NormalizeUrlException {
        if (TextUtils.isEmpty(this.params.getUrl()) || TextUtils.isEmpty(this.params.getFileName())) {
            return;
        }
        Uri dirPath = this.params.getDirPath();
        if (dirPath == null) {
            throw new FileNotFoundException();
        }
        if (!checkFreeSpace()) {
            throw new FreeSpaceException();
        }
        final DownloadInfo makeDownloadInfo = makeDownloadInfo(dirPath);
        final ArrayList arrayList = new ArrayList();
        arrayList.add(new Header(makeDownloadInfo.id, HttpHeaders.ETAG, this.params.getEtag()));
        if (!TextUtils.isEmpty(this.params.getReferer())) {
            arrayList.add(new Header(makeDownloadInfo.id, HttpHeaders.REFERER, this.params.getReferer()));
        }
        try {
            Thread thread = new Thread(new Runnable() { // from class: com.tachibana.downloader.ui.adddownload.AddDownloadViewModel$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AddDownloadViewModel.this.lambda$addDownload$2(makeDownloadInfo, arrayList);
                }
            });
            thread.start();
            thread.join();
            this.engine.runDownload(makeDownloadInfo);
        } catch (InterruptedException unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addDownload$2(DownloadInfo downloadInfo, ArrayList arrayList) {
        if (this.pref.replaceDuplicateDownloads()) {
            this.repo.replaceInfoByUrl(downloadInfo, arrayList);
        } else {
            this.repo.addInfo(downloadInfo, arrayList);
        }
    }

    private DownloadInfo makeDownloadInfo(Uri dirPath) throws NormalizeUrlException {
        FetchState value = this.fetchState.getValue();
        String url = this.params.getUrl();
        if (value != null && value.status != AddDownloadViewModel.Status.FETCHED) {
            url = NormalizeUrl.normalize(url);
        }
        Uri fileUri = this.fs.getFileUri(this.params.getDirPath(), this.params.getFileName());
        String fileName = this.params.getFileName();
        if (!this.fs.isValidFatFilename(fileName)) {
            fileName = this.fs.buildValidFatFilename(this.params.getFileName());
        }
        String mimeType = this.params.getMimeType();
        if (TextUtils.isEmpty(this.fs.getExtension(fileName)) && !"application/octet-stream".equals(mimeType)) {
            fileName = this.fs.appendExtension(fileName, mimeType);
        }
        if (fileUri != null && this.params.isReplaceFile()) {
            try {
                this.fs.truncate(fileUri, 0L);
            } catch (IOException e) {
                Log.w(TAG, "Unable to truncate file size: " + Log.getStackTraceString(e));
            }
        } else {
            fileName = this.fs.makeFilename(this.params.getDirPath(), fileName);
        }
        DownloadInfo downloadInfo = new DownloadInfo(dirPath, url, fileName);
        downloadInfo.mimeType = this.params.getMimeType();
        downloadInfo.totalBytes = this.params.getTotalBytes();
        downloadInfo.description = this.params.getDescription();
        downloadInfo.unmeteredConnectionsOnly = this.params.isUnmeteredConnectionsOnly();
        downloadInfo.partialSupport = this.params.isPartialSupport();
        downloadInfo.setNumPieces((!this.params.isPartialSupport() || this.params.getTotalBytes() <= 0) ? 1 : this.params.getNumPieces());
        downloadInfo.retry = this.params.isRetry();
        downloadInfo.userAgent = this.params.getUserAgent();
        downloadInfo.uncompressArchive = this.params.isUncompressArchive();
        String checksum = this.params.getChecksum();
        if (isChecksumValid(checksum)) {
            downloadInfo.checksum = checksum;
        }
        downloadInfo.dateAdded = System.currentTimeMillis();
        if (value != null) {
            downloadInfo.hasMetadata = value.status == AddDownloadViewModel.Status.FETCHED;
        }
        return downloadInfo;
    }

    private boolean checkFreeSpace() {
        long storageFreeSpace = this.params.getStorageFreeSpace();
        return storageFreeSpace == -1 || storageFreeSpace >= this.params.getTotalBytes();
    }

    public boolean isChecksumValid(String checksum) {
        if (checksum == null) {
            return false;
        }
        return DigestUtils.isMd5Hash(checksum) || DigestUtils.isSha256Hash(checksum);
    }

    /* renamed from: com.tachibana.downloader.ui.adddownload.AddDownloadViewModel$1, reason: invalid class name */
    class AnonymousClass1 extends Observable.OnPropertyChangedCallback {
        AnonymousClass1() {
        }

        @Override // androidx.databinding.Observable.OnPropertyChangedCallback
        public void onPropertyChanged(Observable sender, int propertyId) {
            final Uri dirPath;
            if (propertyId != 5 || (dirPath = AddDownloadViewModel.this.params.getDirPath()) == null) {
                return;
            }
            AddDownloadViewModel.this.disposables.add(Completable.fromRunnable(new Runnable() { // from class: com.tachibana.downloader.ui.adddownload.AddDownloadViewModel$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    lambda$onPropertyChanged$0(dirPath);
                }
            }).subscribeOn(Schedulers.io()).subscribe());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onPropertyChanged$0(Uri uri) {
            AddDownloadViewModel.this.params.setStorageFreeSpace(AddDownloadViewModel.this.fs.getDirAvailableBytes(uri));
            AddDownloadViewModel.this.params.setDirName(AddDownloadViewModel.this.fs.getDirName(uri));
        }
    }

    public void finish() {
        FetchLinkTask fetchLinkTask = this.fetchTask;
        if (fetchLinkTask != null) {
            fetchLinkTask.cancel(true);
        }
    }
}
