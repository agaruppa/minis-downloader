package com.tachibana.downloader.core.model;

import android.content.Intent;
import android.net.NetworkInfo;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.net.HttpHeaders;
import com.tachibana.downloader.core.HttpConnection;
import com.tachibana.downloader.core.model.data.DownloadResult;
import com.tachibana.downloader.core.model.data.PieceResult;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.Header;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.system.FileDescriptorWrapper;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacade;
import com.tachibana.downloader.core.utils.DownloadUtils;
import com.tachibana.downloader.core.utils.MimeTypeUtils;
import com.tachibana.downloader.core.utils.Utils;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/* loaded from: classes3.dex */
class DownloadThreadImpl implements DownloadThread {
    private static final String TAG = "DownloadThreadImpl";
    private volatile ExecutorService exec;
    private final FileSystemFacade fs;
    private final UUID id;
    private DownloadInfo info;
    private int networkType;
    private final OnBeforeFinishedCallback onBeforeFinishedCallback;
    private volatile boolean pause;
    private final SettingsRepository pref;
    private final DataRepository repo;
    private volatile boolean running;
    private volatile boolean stop;
    private final SystemFacade systemFacade;

    interface OnBeforeFinishedCallback {
        DownloadInfo onBeforeFinished(DownloadInfo info) throws Throwable;
    }

    private long constrain(long amount, long low, long high) {
        return amount < low ? low : amount > high ? high : amount;
    }

    private class ExecDownloadResult {
        List<Future<PieceResult>> pieceResultList;
        StopRequest stopRequest;

        public ExecDownloadResult(StopRequest stopRequest, List<Future<PieceResult>> pieceResultList) {
            this.stopRequest = stopRequest;
            this.pieceResultList = pieceResultList;
        }
    }

    public DownloadThreadImpl(UUID id, DataRepository repo, SettingsRepository pref, FileSystemFacade fs, SystemFacade systemFacade) {
        this(id, repo, pref, fs, systemFacade, null);
    }

    public DownloadThreadImpl(UUID id, DataRepository repo, SettingsRepository pref, FileSystemFacade fs, SystemFacade systemFacade, OnBeforeFinishedCallback onBeforeFinishedCallback) {
        this.id = id;
        this.repo = repo;
        this.pref = pref;
        this.fs = fs;
        this.systemFacade = systemFacade;
        this.onBeforeFinishedCallback = onBeforeFinishedCallback;
    }

    @Override // com.tachibana.downloader.core.model.DownloadThread
    public void requestStop() {
        this.stop = true;
        ExecutorService executorService = this.exec;
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    @Override // com.tachibana.downloader.core.model.DownloadThread
    public void requestPause() {
        this.pause = true;
        ExecutorService executorService = this.exec;
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    @Override // com.tachibana.downloader.core.model.DownloadThread
    public boolean isRunning() {
        return this.running;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0118  */
    @Override // java.util.concurrent.Callable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public DownloadResult call() {
        DownloadInfo downloadInfo;
        DownloadInfo infoById;
        OnBeforeFinishedCallback onBeforeFinishedCallback;
        this.running = true;
        infoById = this.repo.getInfoById(this.id);
        this.info = infoById;
        if (infoById == null) {
            Log.w(TAG, "Info " + this.id + " is null, skipping");
            return new DownloadResult(this.id, DownloadResult.Status.STOPPED);
        }
        if (infoById.statusCode == 200) {
            Log.w(TAG, this.id + " already finished, skipping");
            return new DownloadResult(this.id, DownloadResult.Status.FINISHED);
        }
        if (this.info.hasMetadata) {
            this.info.statusCode = StatusCode.STATUS_RUNNING;
        } else {
            this.info.statusCode = StatusCode.STATUS_FETCH_METADATA;
        }
        this.info.statusMsg = null;
        this.info.visibility = 1;
        writeToDatabase(false);
        NetworkInfo activeNetworkInfo = this.systemFacade.getActiveNetworkInfo();
        if (activeNetworkInfo != null) {
            this.networkType = activeNetworkInfo.getType();
        }
        ExecDownloadResult execDownload = execDownload();
        if (execDownload.stopRequest != null) {
            this.info.statusCode = execDownload.stopRequest.getFinalStatus();
            this.info.statusMsg = execDownload.stopRequest.getMessage();
            Log.i(TAG, "id=" + this.id + ", code=" + this.info.statusCode + ", msg=" + this.info.statusMsg);
        } else {
            this.info.statusCode = 200;
        }
        checkPiecesStatus(execDownload.pieceResultList);
        if (checkPauseStop() == null && (onBeforeFinishedCallback = this.onBeforeFinishedCallback) != null) {
            try {
                this.info = onBeforeFinishedCallback.onBeforeFinished(this.info);
            } catch (Throwable th) {
                this.info.statusCode = StatusCode.STATUS_UNKNOWN_ERROR;
                this.info.statusMsg = th.getMessage();
                Log.e(TAG, "onBeforeFinished failed", th);
            }
        }
        DownloadResult.Status status2 = DownloadResult.Status.FINISHED;
        downloadInfo = this.info;
        if (downloadInfo != null) {
            int i = downloadInfo.statusCode;
            if (i == 197) {
                status2 = DownloadResult.Status.PAUSED;
            } else if (i == 198) {
                status2 = DownloadResult.Status.STOPPED;
            }
        }
        return new DownloadResult(this.id, status2);
    }

    private void finalizeThread() {
        Uri fileUri;
        if (this.info != null) {
            writeToDatabase(false);
            boolean deleteFileIfError = this.pref.deleteFileIfError();
            if (StatusCode.isStatusError(this.info.statusCode) && deleteFileIfError && (fileUri = this.fs.getFileUri(this.info.dirPath, this.info.fileName)) != null) {
                try {
                    this.fs.deleteFile(fileUri);
                } catch (Exception unused) {
                }
            }
        }
        this.running = false;
        this.stop = false;
        this.pause = false;
    }

    /* JADX WARN: Removed duplicated region for block: B:37:0x00d6  */
    /* JADX WARN: Removed duplicated region for block: B:39:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void checkPiecesStatus(List<Future<PieceResult>> resList) {
        if (this.info.statusCode == 503) {
            extractRetryAfter(resList);
        }
        List<DownloadPiece> piecesByIdSorted = this.repo.getPiecesByIdSorted(this.id);
        if (piecesByIdSorted == null || piecesByIdSorted.isEmpty()) {
            this.info.statusCode = StatusCode.STATUS_STOPPED;
            this.info.statusMsg = "Download deleted or missing";
            Log.i(TAG, "id=" + this.id + ", Download deleted or missing");
            return;
        }
        if (piecesByIdSorted.size() != this.info.getNumPieces()) {
            this.info.statusCode = StatusCode.STATUS_UNKNOWN_ERROR;
            this.info.statusMsg = "Some pieces are missing";
            Log.i(TAG, "id=" + this.id + ", Some pieces are missing");
            return;
        }
        if (piecesByIdSorted.size() == 1) {
            DownloadPiece downloadPiece = piecesByIdSorted.get(0);
            if (this.info.totalBytes == -1 && StatusCode.isStatusSuccess(downloadPiece.statusCode)) {
                this.info.totalBytes = downloadPiece.curBytes;
            }
        }
        StopRequest checkPauseStop = checkPauseStop();
        if (checkPauseStop != null) {
            this.info.statusCode = checkPauseStop.getFinalStatus();
            return;
        }
        boolean z = false;
        boolean z2 = false;
        for (DownloadPiece downloadPiece2 : piecesByIdSorted) {
            if (!Utils.isStatusRetryable(downloadPiece2.statusCode)) {
                if ((StatusCode.isStatusError(downloadPiece2.statusCode) && downloadPiece2.statusCode > this.info.statusCode) || downloadPiece2.statusCode == 195 || downloadPiece2.statusCode == 194) {
                    this.info.statusCode = downloadPiece2.statusCode;
                    this.info.statusMsg = downloadPiece2.statusMsg;
                    break;
                }
            } else {
                z = true;
                if (this.info.getDownloadedBytes(downloadPiece2) > 0) {
                    z2 = true;
                }
                break;
            }
        }
        if (z) {
            handleRetryableStatus(z2);
        }
    }

    private void extractRetryAfter(List<Future<PieceResult>> resList) {
        Iterator<Future<PieceResult>> it = resList.iterator();
        long j = 0;
        while (it.hasNext()) {
            try {
                PieceResult pieceResult = it.next().get();
                if (pieceResult != null) {
                    j = Math.max(pieceResult.retryAfter, j);
                }
            } catch (Exception unused) {
            }
        }
        if (j > 0) {
            this.info.retryAfter = constrainRetryAfter(j);
        }
    }

    private void handleRetryableStatus(boolean madeProgress) {
        this.info.numFailed++;
        if (this.info.numFailed < this.pref.maxDownloadRetries()) {
            NetworkInfo activeNetworkInfo = this.systemFacade.getActiveNetworkInfo();
            if (activeNetworkInfo != null && activeNetworkInfo.getType() == this.networkType && activeNetworkInfo.isConnected()) {
                this.info.statusCode = StatusCode.STATUS_WAITING_TO_RETRY;
            } else {
                this.info.statusCode = StatusCode.STATUS_WAITING_FOR_NETWORK;
            }
            if (getETag(this.repo.getHeadersById(this.id)) == null && madeProgress) {
                this.info.statusCode = StatusCode.STATUS_CANNOT_RESUME;
            }
        }
    }

    private Header getETag(List<Header> headers) {
        for (Header header : headers) {
            if (HttpHeaders.ETAG.equals(header.name)) {
                return header;
            }
        }
        return null;
    }

    private ExecDownloadResult execDownload() {
        StopRequest stopRequest;
        Uri createFile;
        ExecutorService newFixedThreadPool;
        List list = Collections.EMPTY_LIST;
        stopRequest = checkPauseStop();
        if (stopRequest != null) {
            return new ExecDownloadResult(stopRequest, list);
        }
        if (!this.info.hasMetadata && (stopRequest = fetchMetadata()) != null) {
            return new ExecDownloadResult(stopRequest, list);
        }
        StopRequest stopRequest2 = stopRequest;
        try {
            createFile = this.fs.createFile(this.info.dirPath, this.info.fileName, false);
            if (createFile == null) {
                return new ExecDownloadResult(new StopRequest(StatusCode.STATUS_FILE_ERROR, "Unable to create file"), list);
            }
            if (this.info.totalBytes == 0) {
                return new ExecDownloadResult(new StopRequest(200, "Length is zero; skipping"), list);
            }
            if (!Utils.checkConnectivity(this.pref, this.systemFacade)) {
                return new ExecDownloadResult(new StopRequest(StatusCode.STATUS_WAITING_FOR_NETWORK), list);
            }
            long fileSize = this.fs.getFileSize(createFile);
            long dirAvailableBytes = this.fs.getDirAvailableBytes(this.info.dirPath);
            if (dirAvailableBytes != -1 && dirAvailableBytes < this.info.totalBytes - fileSize) {
                return new ExecDownloadResult(new StopRequest(StatusCode.STATUS_INSUFFICIENT_SPACE_ERROR, "No space left on device"), list);
            }
            if (this.info.totalBytes <= 0 || !this.pref.preallocateDiskSpace()) {
                stopRequest = stopRequest2;
            } else {
                stopRequest = allocFileSpace(createFile);
                if (stopRequest != null) {
                    return new ExecDownloadResult(stopRequest, list);
                }
            }
            if (this.info.getNumPieces() == 1) {
                newFixedThreadPool = Executors.newSingleThreadExecutor();
            } else {
                newFixedThreadPool = Executors.newFixedThreadPool(this.info.getNumPieces());
            }
            this.exec = newFixedThreadPool;
            StopRequest stopRequestAfterPool = checkPauseStop();
            if (stopRequestAfterPool != null) {
                this.exec.shutdownNow();
                return new ExecDownloadResult(stopRequestAfterPool, list);
            }
            ArrayList arrayList = new ArrayList(this.info.getNumPieces());
            for (int i = 0; i < this.info.getNumPieces(); i++) {
                arrayList.add(new PieceThreadImpl(this.id, i, this.repo, this.fs, this.systemFacade, this.pref));
            }
            list = this.exec.invokeAll(arrayList);
            return new ExecDownloadResult(stopRequest, list);
        } catch (IOException e) {
            StopRequest stopRequest3 = new StopRequest(StatusCode.STATUS_FILE_ERROR, e);
            return new ExecDownloadResult(stopRequest3, list);
        } catch (InterruptedException unused3) {
            requestStop();
            return new ExecDownloadResult(stopRequest2, list);
        }
    }

    private StopRequest fetchMetadata() {
        final StopRequest[] stopRequestArr = new StopRequest[1];
        final boolean[] zArr = {false};
        do {
            try {
                HttpConnection httpConnection = new HttpConnection(this.info.url);
                httpConnection.setReferer(zArr[0] ? this.info.url : null);
                httpConnection.setTimeout(this.pref.timeout());
                httpConnection.contentRangeLength(true);
                httpConnection.setListener(new HttpConnection.Listener() { // from class: com.tachibana.downloader.core.model.DownloadThreadImpl.1
                    @Override // com.tachibana.downloader.core.HttpConnection.Listener
                    public void onConnectionCreated(HttpURLConnection conn) {
                        stopRequestArr[0] = DownloadThreadImpl.this.addRequestHeaders(conn);
                    }

                    @Override // com.tachibana.downloader.core.HttpConnection.Listener
                    public void onResponseHandle(HttpURLConnection conn, int code, String message) {
                        if (code == 200 || code == 206) {
                            boolean[] zArr2 = zArr;
                            zArr2[0] = DownloadThreadImpl.this.parseOkHeaders(conn, zArr2[0]);
                            StopRequest checkPauseStop = DownloadThreadImpl.this.checkPauseStop();
                            if (checkPauseStop != null) {
                                stopRequestArr[0] = checkPauseStop;
                                return;
                            }
                            return;
                        }
                        if (code == 412) {
                            stopRequestArr[0] = new StopRequest(StatusCode.STATUS_CANNOT_RESUME, "Precondition failed");
                            return;
                        }
                        if (code == 500) {
                            stopRequestArr[0] = new StopRequest(500, message);
                        } else if (code == 503) {
                            DownloadThreadImpl.this.parseUnavailableHeaders(conn);
                            stopRequestArr[0] = new StopRequest(TypedValues.PositionType.TYPE_PERCENT_WIDTH, message);
                        } else {
                            stopRequestArr[0] = StopRequest.getUnhandledHttpError(code, message);
                        }
                    }

                    @Override // com.tachibana.downloader.core.HttpConnection.Listener
                    public void onMoved(String newUrl, boolean permanently) {
                        DownloadThreadImpl.this.info.url = newUrl;
                    }

                    @Override // com.tachibana.downloader.core.HttpConnection.Listener
                    public void onIOException(IOException e) {
                        if ((e instanceof ProtocolException) && e.getMessage().startsWith("Unexpected status line")) {
                            stopRequestArr[0] = new StopRequest(StatusCode.STATUS_UNHANDLED_HTTP_CODE, e);
                        } else if (e instanceof InterruptedIOException) {
                            stopRequestArr[0] = new StopRequest(StatusCode.STATUS_STOPPED, "Download cancelled");
                        } else {
                            stopRequestArr[0] = new StopRequest(StatusCode.STATUS_HTTP_DATA_ERROR, e);
                        }
                    }

                    @Override // com.tachibana.downloader.core.HttpConnection.Listener
                    public void onTooManyRedirects() {
                        stopRequestArr[0] = new StopRequest(StatusCode.STATUS_TOO_MANY_REDIRECTS, "Too many redirects");
                    }
                });
                httpConnection.run();
            } catch (MalformedURLException e) {
                return new StopRequest(StatusCode.STATUS_BAD_REQUEST, "bad url " + this.info.url, e);
            } catch (GeneralSecurityException unused) {
                return new StopRequest(StatusCode.STATUS_UNKNOWN_ERROR, "Unable to create SSLContext");
            }
        } while (zArr[0]);
        return stopRequestArr[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public StopRequest addRequestHeaders(HttpURLConnection conn) {
        if (conn.getRequestProperty(HttpHeaders.USER_AGENT) == null && !TextUtils.isEmpty(this.info.userAgent)) {
            conn.addRequestProperty(HttpHeaders.USER_AGENT, this.info.userAgent);
        }
        for (Header header : this.repo.getHeadersById(this.id)) {
            conn.addRequestProperty(header.name, header.value);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean parseOkHeaders(HttpURLConnection conn, boolean needsRefererPrevValue) {
        String httpFileName;
        String normalizeMimeType = Intent.normalizeMimeType(conn.getContentType());
        Header header = null;
        if (normalizeMimeType == null || normalizeMimeType.equals("application/octet-stream")) {
            httpFileName = DownloadUtils.getHttpFileName(this.fs, conn.getURL().toString(), conn.getHeaderField(HttpHeaders.CONTENT_DISPOSITION), conn.getHeaderField(HttpHeaders.CONTENT_LOCATION), null);
            String extension = this.fs.getExtension(httpFileName);
            if (!TextUtils.isEmpty(extension)) {
                normalizeMimeType = MimeTypeUtils.getMimeTypeFromExtension(extension);
            }
        } else {
            httpFileName = null;
        }
        boolean isEmpty = TextUtils.isEmpty(conn.getHeaderField(HttpHeaders.REFERER));
        boolean z = isEmpty && Utils.needsReferer(normalizeMimeType, this.fs.getExtension(httpFileName));
        if (z && !needsRefererPrevValue) {
            return true;
        }
        String str = (!z && needsRefererPrevValue && isEmpty) ? this.info.url : null;
        if (normalizeMimeType != null && !normalizeMimeType.equals(this.info.mimeType)) {
            this.info.mimeType = normalizeMimeType;
            if (TextUtils.isEmpty(this.fs.getExtension(this.info.fileName))) {
                DownloadInfo downloadInfo = this.info;
                downloadInfo.fileName = this.fs.appendExtension(downloadInfo.fileName, this.info.mimeType);
            }
        }
        if (conn.getHeaderField(HttpHeaders.TRANSFER_ENCODING) == null) {
            try {
                this.info.totalBytes = Long.parseLong(conn.getHeaderField(HttpHeaders.CONTENT_LENGTH));
            } catch (NumberFormatException unused) {
                this.info.totalBytes = -1L;
            }
        } else {
            this.info.totalBytes = -1L;
        }
        if (this.info.totalBytes == -1) {
            this.info.totalBytes = DownloadUtils.parseContentRangeFullSize(conn.getHeaderField(HttpHeaders.CONTENT_RANGE));
        }
        this.info.partialSupport = "bytes".equalsIgnoreCase(conn.getHeaderField(HttpHeaders.ACCEPT_RANGES)) || conn.getHeaderField(HttpHeaders.CONTENT_RANGE) != null;
        Header header2 = null;
        for (Header header3 : this.repo.getHeadersById(this.id)) {
            if (HttpHeaders.REFERER.equals(header3.name)) {
                header = header3;
            } else if (HttpHeaders.ETAG.equals(header3.name)) {
                header2 = header3;
            }
            if (header != null && header2 != null) {
                break;
            }
        }
        if (header2 == null) {
            header2 = new Header(this.id, HttpHeaders.ETAG, conn.getHeaderField(HttpHeaders.ETAG));
        } else {
            header2.value = conn.getHeaderField(HttpHeaders.ETAG);
        }
        this.repo.addHeader(header2);
        if (header == null && str != null) {
            this.repo.addHeader(new Header(this.id, HttpHeaders.REFERER, str));
        }
        this.info.hasMetadata = true;
        this.info.statusCode = StatusCode.STATUS_RUNNING;
        writeToDatabase(true);
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void parseUnavailableHeaders(HttpURLConnection conn) {
        long headerFieldInt = conn.getHeaderFieldInt(HttpHeaders.RETRY_AFTER, -1);
        if (headerFieldInt > 0) {
            this.info.retryAfter = constrainRetryAfter(headerFieldInt);
        }
    }

    private int constrainRetryAfter(long retryAfter) {
        return (int) (constrain(retryAfter, 30L, 86400L) * 1000);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0039 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:44:0x005a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:52:0x0054 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r1v3, types: [com.tachibana.downloader.core.system.FileSystemFacade] */
    /* JADX WARN: Type inference failed for: r1v4 */
    /* JADX WARN: Type inference failed for: r1v5 */
    /* JADX WARN: Type inference failed for: r1v7 */
    /* JADX WARN: Type inference failed for: r1v9, types: [java.io.FileDescriptor] */
    /* JADX WARN: Type inference failed for: r2v1, types: [com.tachibana.downloader.core.system.FileSystemFacade] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private StopRequest allocFileSpace(Uri filePath) {
        FileDescriptor fileDescriptor = null;
        try {
            FileDescriptorWrapper fd = this.fs.getFD(filePath);
            try {
                fileDescriptor = fd.open("rw");
                try {
                    this.fs.allocate(fileDescriptor, this.info.totalBytes);
                } catch (InterruptedIOException e) {
                    requestStop();
                } catch (IOException e) {
                    // ignored: allocation failure is handled by the caller
                }
            } finally {
                if (fd != null) {
                    fd.close();
                }
                if (fileDescriptor != null) {
                    try {
                        fileDescriptor.sync();
                    } catch (IOException ignored) {
                    }
                }
            }
            return null;
        } catch (IOException e) {
            return new StopRequest(StatusCode.STATUS_FILE_ERROR, e);
        }
    }

    private void writeToDatabase(boolean withPieces) {
        /* DM 2.0 (D2): атомарный барьер — UPDATE в DAO выполняется только если строка не удалена (199) */
        this.info.lastModify = System.currentTimeMillis();
        this.repo.updateInfoIfNotRemoved(this.info, withPieces);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public StopRequest checkPauseStop() {
        if (this.pause) {
            return new StopRequest(StatusCode.STATUS_PAUSED, "Download paused");
        }
        if (this.stop || Thread.currentThread().isInterrupted()) {
            return new StopRequest(StatusCode.STATUS_STOPPED, "Download cancelled");
        }
        return null;
    }
}
