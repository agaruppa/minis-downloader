package com.tachibana.downloader.core.model;

import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.net.HttpHeaders;
import com.tachibana.downloader.core.HttpConnection;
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
import com.tachibana.downloader.core.utils.DateUtils;
import com.tachibana.downloader.core.utils.Utils;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.security.GeneralSecurityException;
import java.util.UUID;

/* loaded from: classes3.dex */
class PieceThreadImpl extends Thread implements PieceThread {
    private static final int DEFAULT_BUFFER_SIZE = 8192;
    private static final int DEFAULT_MIN_PROGRESS_STEP = 65536;
    private static final long MILLIS_IN_SEC = 1000;
    private static final long MIN_PROGRESS_TIME = 2000;
    private static final String TAG = "PieceThreadImpl";
    private long endPos;
    private FileDescriptorWrapper fdWrapper;
    private FileOutputStream fout;
    private final FileSystemFacade fs;
    private InputStream in;
    private final UUID infoId;
    private FileDescriptor outFd;
    private DownloadPiece piece;
    private final int pieceIndex;
    private final SettingsRepository pref;
    private final DataRepository repo;
    private final PieceResult result;
    private long speedSampleBytes;
    private long speedSampleStart;
    private long startPos;
    private final SystemFacade systemFacade;
    private long lastUpdateBytes = 0;
    private long lastUpdateTime = 0;
    private long bytesReadBandwidth = 0;
    private long lastBandwidthUpdateTime = 0;

    public PieceThreadImpl(UUID infoId, int pieceIndex, DataRepository repo, FileSystemFacade fs, SystemFacade systemFacade, SettingsRepository pref) {
        this.infoId = infoId;
        this.pieceIndex = pieceIndex;
        this.repo = repo;
        this.fs = fs;
        this.systemFacade = systemFacade;
        this.pref = pref;
        this.result = new PieceResult(infoId, pieceIndex);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.concurrent.Callable
    public PieceResult call() {
        try {
            return callInternal();
        } finally {
            finalizeThread();
        }
    }

    private PieceResult callInternal() {
        DownloadPiece piece;
        DownloadPiece downloadPiece;
        piece = this.repo.getPiece(this.pieceIndex, this.infoId);
        this.piece = piece;
        if (piece == null) {
            Log.w(TAG, "Piece " + this.pieceIndex + " is null, skipping");
            return this.result;
        }
        if (piece.statusCode == 200) {
            Log.w(TAG, this.pieceIndex + " already finished, skipping");
            return this.result;
        }
        do {
            this.piece.statusCode = StatusCode.STATUS_RUNNING;
            this.piece.statusMsg = null;
            writeToDatabase();
            StopRequest execDownload = execDownload();
            if (execDownload != null) {
                handleRequest(execDownload);
            } else {
                this.piece.statusCode = 200;
            }
            downloadPiece = this.piece;
            if (downloadPiece == null) {
                break;
            }
        } while (downloadPiece.statusCode == 194);
        finalizeThread();
        return this.result;
    }

    private void handleRequest(StopRequest request) {
        if (request.getException() != null) {
            Log.e(TAG, "piece=" + this.pieceIndex + ", " + request + "\n" + Log.getStackTraceString(request.getException()));
        } else {
            Log.i(TAG, "piece=" + this.pieceIndex + ", " + request);
        }
        this.piece.statusCode = request.getFinalStatus();
        this.piece.statusMsg = request.getMessage();
        if (this.piece.statusCode == 194) {
            throw new IllegalStateException("Execution should always throw final error codes");
        }
        if (Utils.isStatusRetryable(this.piece.statusCode)) {
            this.piece.statusCode = StatusCode.STATUS_WAITING_TO_RETRY;
        }
    }

    private void finalizeThread() {
        if (this.piece != null) {
            writeToDatabase();
        }
    }

    private StopRequest execDownload() {
        this.lastBandwidthUpdateTime = DateUtils.elapsedRealtime();
        if (this.piece.size == 0) {
            return new StopRequest(200, "Length is zero; skipping");
        }
        DownloadInfo infoById = this.repo.getInfoById(this.infoId);
        if (infoById == null) {
            return new StopRequest(StatusCode.STATUS_STOPPED, "Download deleted or missing");
        }
        this.startPos = infoById.pieceStartPos(this.piece);
        this.endPos = infoById.pieceEndPos(this.piece);
        if (!infoById.partialSupport) {
            this.piece.curBytes = this.startPos;
            writeToDatabase();
        }
        try {
            HttpConnection httpConnection = new HttpConnection(infoById.url);
            httpConnection.setTimeout(this.pref.timeout());
            if (!Utils.checkConnectivity(this.pref, this.systemFacade)) {
                return new StopRequest(StatusCode.STATUS_WAITING_FOR_NETWORK);
            }
            final StopRequest[] stopRequestArr = new StopRequest[1];
            final boolean z = this.piece.curBytes != this.startPos;
            httpConnection.setListener(new HttpConnection.Listener() { // from class: com.tachibana.downloader.core.model.PieceThreadImpl.1
                @Override // com.tachibana.downloader.core.HttpConnection.Listener
                public void onMoved(String newUrl, boolean permanently) {
                }

                @Override // com.tachibana.downloader.core.HttpConnection.Listener
                public void onConnectionCreated(HttpURLConnection conn) {
                    stopRequestArr[0] = PieceThreadImpl.this.addRequestHeaders(conn, z);
                }

                @Override // com.tachibana.downloader.core.HttpConnection.Listener
                public void onResponseHandle(HttpURLConnection conn, int code, String message) {
                    if (code == 200) {
                        if (PieceThreadImpl.this.startPos != 0 || z) {
                            stopRequestArr[0] = new StopRequest(StatusCode.STATUS_CANNOT_RESUME, "Expected partial, but received OK");
                            return;
                        } else {
                            stopRequestArr[0] = PieceThreadImpl.this.transferData(conn);
                            return;
                        }
                    }
                    if (code == 206) {
                        stopRequestArr[0] = PieceThreadImpl.this.transferData(conn);
                        return;
                    }
                    if (code == 412) {
                        stopRequestArr[0] = new StopRequest(StatusCode.STATUS_CANNOT_RESUME, "Precondition failed");
                        return;
                    }
                    if (code == 500) {
                        stopRequestArr[0] = new StopRequest(500, message);
                    } else if (code == 503) {
                        PieceThreadImpl.this.parseUnavailableHeaders(conn);
                        stopRequestArr[0] = new StopRequest(TypedValues.PositionType.TYPE_PERCENT_WIDTH, message);
                    } else {
                        stopRequestArr[0] = StopRequest.getUnhandledHttpError(code, message);
                    }
                }

                @Override // com.tachibana.downloader.core.HttpConnection.Listener
                public void onIOException(IOException e) {
                    if ((e instanceof ProtocolException) && e.getMessage() != null && e.getMessage().startsWith("Unexpected status line")) {
                        stopRequestArr[0] = new StopRequest(StatusCode.STATUS_UNHANDLED_HTTP_CODE, e);
                    } else if (e instanceof SocketTimeoutException) {
                        stopRequestArr[0] = new StopRequest(504, "Download timeout");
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
            return stopRequestArr[0];
        } catch (MalformedURLException e) {
            return new StopRequest(StatusCode.STATUS_BAD_REQUEST, "bad url " + infoById.url, e);
        } catch (GeneralSecurityException unused) {
            return new StopRequest(StatusCode.STATUS_UNKNOWN_ERROR, "Unable to create SSLContext");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public StopRequest addRequestHeaders(HttpURLConnection conn, boolean resuming) {
        DownloadInfo infoById = this.repo.getInfoById(this.infoId);
        if (infoById == null) {
            return new StopRequest(StatusCode.STATUS_STOPPED, "Download deleted or missing");
        }
        String str = null;
        for (Header header : this.repo.getHeadersById(this.infoId)) {
            if (HttpHeaders.ETAG.equals(header.name)) {
                str = header.value;
            } else {
                conn.addRequestProperty(header.name, header.value);
            }
        }
        if (conn.getRequestProperty(HttpHeaders.USER_AGENT) == null && !TextUtils.isEmpty(infoById.userAgent)) {
            conn.addRequestProperty(HttpHeaders.USER_AGENT, infoById.userAgent);
        }
        conn.setRequestProperty(HttpHeaders.ACCEPT_ENCODING, "identity");
        conn.setRequestProperty(HttpHeaders.CONNECTION, "close");
        if (resuming && str != null) {
            conn.addRequestProperty(HttpHeaders.IF_MATCH, str);
        }
        String str2 = "bytes=" + this.piece.curBytes + "-";
        if (this.endPos >= 0) {
            str2 = str2 + this.endPos;
        }
        conn.addRequestProperty(HttpHeaders.RANGE, str2);
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public StopRequest transferData(HttpURLConnection httpURLConnection) {
        DownloadInfo infoById = this.repo.getInfoById(this.infoId);
        if (infoById == null) {
            return new StopRequest(StatusCode.STATUS_STOPPED, "Download deleted or missing");
        }
        StopRequest checkCancel = checkCancel();
        if (checkCancel != null) {
            return checkCancel;
        }
        boolean z = this.piece.size != -1;
        boolean equalsIgnoreCase = "close".equalsIgnoreCase(httpURLConnection.getHeaderField(HttpHeaders.CONNECTION));
        boolean equalsIgnoreCase2 = "chunked".equalsIgnoreCase(httpURLConnection.getHeaderField(HttpHeaders.TRANSFER_ENCODING));
        if (!z && !equalsIgnoreCase && !equalsIgnoreCase2) {
            try {
                long parseLong = Long.parseLong(httpURLConnection.getHeaderField(HttpHeaders.CONTENT_LENGTH));
                if (parseLong == -1 || this.pieceIndex != 0) {
                    return new StopRequest(StatusCode.STATUS_CANNOT_RESUME, "Can't know size of download, giving up");
                }
                this.piece.size = parseLong;
                writeToDatabase();
            } catch (NumberFormatException unused) {
                return new StopRequest(StatusCode.STATUS_CANNOT_RESUME, "Can't know size of download, giving up");
            }
        }
        try {
            try {
                this.in = httpURLConnection.getInputStream();
                try {
                    Uri fileUri = this.fs.getFileUri(infoById.dirPath, infoById.fileName);
                    if (fileUri == null) {
                        throw new IOException("Write error: file not found");
                    }
                    FileDescriptorWrapper fd = this.fs.getFD(fileUri);
                    this.fdWrapper = fd;
                    this.outFd = fd.open("rw");
                    FileOutputStream fileOutputStream = new FileOutputStream(this.outFd);
                    this.fout = fileOutputStream;
                    this.fs.seek(fileOutputStream, this.piece.curBytes);
                    StopRequest transferData = transferData(this.in, this.fout, this.outFd);
                    this.fs.closeQuietly(this.in);
                    try {
                        FileOutputStream fileOutputStream2 = this.fout;
                        if (fileOutputStream2 != null) {
                            fileOutputStream2.flush();
                        }
                        FileDescriptor fileDescriptor = this.outFd;
                        if (fileDescriptor != null) {
                            fileDescriptor.sync();
                        }
                        return transferData;
                    } catch (IOException unused2) {
                        return transferData;
                    } finally {
                        this.fs.closeQuietly(this.fout);
                        this.fout = null;
                        this.outFd = null;
                        this.in = null;
                        this.fdWrapper = null;
                    }
                } catch (IOException e) {
                    StopRequest stopRequest = new StopRequest(StatusCode.STATUS_FILE_ERROR, e);
                    this.fs.closeQuietly(this.in);
                    try {
                        FileOutputStream fileOutputStream3 = this.fout;
                        if (fileOutputStream3 != null) {
                            fileOutputStream3.flush();
                        }
                        FileDescriptor fileDescriptor2 = this.outFd;
                        if (fileDescriptor2 != null) {
                            fileDescriptor2.sync();
                        }
                    } catch (IOException unused3) {
                    } catch (Throwable th) {
                        throw th;
                    }
                    return stopRequest;
                }
            } catch (Throwable th2) {
                this.fs.closeQuietly(this.in);
                try {
                    FileOutputStream fileOutputStream4 = this.fout;
                    if (fileOutputStream4 != null) {
                        fileOutputStream4.flush();
                    }
                    FileDescriptor fileDescriptor3 = this.outFd;
                    if (fileDescriptor3 != null) {
                        fileDescriptor3.sync();
                    }
                } catch (IOException unused4) {
                } catch (Throwable th3) {
                    throw th3;
                }
                throw th2;
            }
        } catch (SocketTimeoutException unused5) {
            StopRequest stopRequest2 = new StopRequest(504, "Download timeout");
            this.fs.closeQuietly(this.in);
            try {
                FileOutputStream fileOutputStream5 = this.fout;
                if (fileOutputStream5 != null) {
                    fileOutputStream5.flush();
                }
                FileDescriptor fileDescriptor4 = this.outFd;
                if (fileDescriptor4 != null) {
                    fileDescriptor4.sync();
                }
            } catch (IOException unused6) {
            } catch (Throwable th4) {
                throw th4;
            }
            return stopRequest2;
        } catch (IOException e2) {
            StopRequest stopRequest3 = new StopRequest(StatusCode.STATUS_HTTP_DATA_ERROR, e2);
            this.fs.closeQuietly(this.in);
            try {
                FileOutputStream fileOutputStream6 = this.fout;
                if (fileOutputStream6 != null) {
                    fileOutputStream6.flush();
                }
                FileDescriptor fileDescriptor5 = this.outFd;
                if (fileDescriptor5 != null) {
                    fileDescriptor5.sync();
                }
            } catch (IOException unused7) {
            } catch (Throwable th5) {
                throw th5;
            }
            return stopRequest3;
        }
    }

    private StopRequest transferData(InputStream in, FileOutputStream fout, FileDescriptor outFd) {
        long j;
        long j2;
        byte[] bArr = new byte[8192];
        while (true) {
            StopRequest checkCancel = checkCancel();
            if (checkCancel != null) {
                return checkCancel;
            }
            int speedLimit = this.pref.speedLimit() * 1024;
            try {
                int read = in.read(bArr, 0, (speedLimit == 0 || speedLimit >= 8192) ? 8192 : speedLimit);
                if (read == -1) {
                    j = -1;
                    j2 = 1;
                    break;
                }
                try {
                    fout.write(bArr, 0, read);
                    j = -1;
                    long j3 = read;
                    this.piece.curBytes += j3;
                    StopRequest updateProgress = updateProgress(outFd, speedLimit);
                    if (updateProgress != null) {
                        return updateProgress;
                    }
                    if (this.piece.size != -1) {
                        j2 = 1;
                        if (this.piece.curBytes >= this.endPos + 1) {
                            break;
                        }
                    }
                    speedLimit(j3, speedLimit);
                } catch (IOException e) {
                    return new StopRequest(StatusCode.STATUS_FILE_ERROR, e);
                }
            } catch (IOException e2) {
                return new StopRequest(StatusCode.STATUS_HTTP_DATA_ERROR, "Failed reading response: " + e2, e2);
            }
        }
        if (this.piece.size == j || this.piece.curBytes == this.endPos + j2) {
            return null;
        }
        return new StopRequest(StatusCode.STATUS_HTTP_DATA_ERROR, "Piece length mismatch; found " + this.piece.curBytes + " instead of " + (this.endPos + j2));
    }

    private void speedLimit(long byteCount, int speedLimitBytes) {
        long j = this.bytesReadBandwidth + byteCount;
        this.bytesReadBandwidth = j;
        if (speedLimitBytes != 0 && j >= speedLimitBytes) {
            long elapsedRealtime = DateUtils.elapsedRealtime() - this.lastBandwidthUpdateTime;
            if (elapsedRealtime < 1000) {
                if (elapsedRealtime < 0) {
                    elapsedRealtime = 0;
                }
                try {
                    Thread.sleep(1000 - elapsedRealtime);
                } catch (InterruptedException unused) {
                }
            }
            this.lastBandwidthUpdateTime = DateUtils.elapsedRealtime();
            this.bytesReadBandwidth = 0L;
        }
    }

    private StopRequest updateProgress(FileDescriptor outFd, int speedLimitBytes) throws IOException {
        long elapsedRealtime = DateUtils.elapsedRealtime();
        long j = this.piece.curBytes;
        long j2 = elapsedRealtime - this.speedSampleStart;
        if (j2 > 500) {
            long j3 = ((j - this.speedSampleBytes) * 1000) / j2;
            if (this.piece.speed == 0) {
                this.piece.speed = j3;
            } else {
                DownloadPiece downloadPiece = this.piece;
                downloadPiece.speed = ((downloadPiece.speed * 3) + j3) / 4;
            }
            this.speedSampleStart = elapsedRealtime;
            this.speedSampleBytes = j;
        }
        long j4 = j - this.lastUpdateBytes;
        long j5 = elapsedRealtime - this.lastUpdateTime;
        if (speedLimitBytes == 0 || speedLimitBytes >= 65536) {
            speedLimitBytes = 65536;
        }
        if (j4 <= speedLimitBytes || j5 <= MIN_PROGRESS_TIME) {
            return null;
        }
        outFd.sync();
        StopRequest writeToDatabaseOrCancel = writeToDatabaseOrCancel();
        if (writeToDatabaseOrCancel != null) {
            return writeToDatabaseOrCancel;
        }
        this.lastUpdateBytes = j;
        this.lastUpdateTime = elapsedRealtime;
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void parseUnavailableHeaders(HttpURLConnection conn) {
        this.result.retryAfter = conn.getHeaderFieldInt(HttpHeaders.RETRY_AFTER, -1);
    }

    private StopRequest writeToDatabaseOrCancel() {
        if (this.repo.updatePiece(this.piece) > 0) {
            return null;
        }
        return new StopRequest(StatusCode.STATUS_STOPPED, "Download deleted or missing");
    }

    private void writeToDatabase() {
        this.repo.updatePiece(this.piece);
    }

    private StopRequest checkCancel() {
        if (Thread.currentThread().isInterrupted()) {
            return new StopRequest(StatusCode.STATUS_STOPPED, "Download cancelled");
        }
        return null;
    }
}
