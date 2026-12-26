package com.tachibana.downloader.ui.adddownload;

import android.net.Uri;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;

/* loaded from: classes3.dex */
public class AddDownloadParams extends BaseObservable {
    private String checksum;
    private String description;
    private String dirName;
    private Uri dirPath;
    private String etag;
    private String fileName;
    private String referer;
    private boolean replaceFile;
    private boolean retry;
    private boolean uncompressArchive;
    private boolean unmeteredConnectionsOnly;
    private String url;
    private String userAgent;
    private long storageFreeSpace = -1;
    private String mimeType = "application/octet-stream";
    private int numPieces = 1;
    private long totalBytes = -1;
    private boolean partialSupport = true;

    @Bindable
    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
        notifyPropertyChanged(21);
    }

    @Bindable
    public Uri getDirPath() {
        return this.dirPath;
    }

    public void setDirPath(Uri dirPath) {
        this.dirPath = dirPath;
        notifyPropertyChanged(5);
    }

    @Bindable
    public String getDirName() {
        return this.dirName;
    }

    public void setDirName(String dirName) {
        this.dirName = dirName;
        notifyPropertyChanged(4);
    }

    @Bindable
    public long getStorageFreeSpace() {
        return this.storageFreeSpace;
    }

    public void setStorageFreeSpace(long storageFreeSpace) {
        this.storageFreeSpace = storageFreeSpace;
        notifyPropertyChanged(17);
    }

    @Bindable
    public String getFileName() {
        return this.fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
        notifyPropertyChanged(8);
    }

    @Bindable
    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
        notifyPropertyChanged(2);
    }

    public String getMimeType() {
        return this.mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getEtag() {
        return this.etag;
    }

    public void setEtag(String etag) {
        this.etag = etag;
    }

    @Bindable
    public String getReferer() {
        return this.referer;
    }

    public void setReferer(String referer) {
        this.referer = referer;
        notifyPropertyChanged(12);
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    @Bindable
    public int getNumPieces() {
        return this.numPieces;
    }

    public void setNumPieces(int numPieces) {
        this.numPieces = numPieces;
        notifyPropertyChanged(11);
    }

    @Bindable
    public long getTotalBytes() {
        return this.totalBytes;
    }

    public void setTotalBytes(long totalBytes) {
        this.totalBytes = totalBytes;
        notifyPropertyChanged(18);
    }

    @Bindable
    public boolean isUnmeteredConnectionsOnly() {
        return this.unmeteredConnectionsOnly;
    }

    public void setUnmeteredConnectionsOnly(boolean unmeteredConnectionsOnly) {
        this.unmeteredConnectionsOnly = unmeteredConnectionsOnly;
        notifyPropertyChanged(20);
    }

    public boolean isPartialSupport() {
        return this.partialSupport;
    }

    public void setPartialSupport(boolean partialSupport) {
        this.partialSupport = partialSupport;
    }

    @Bindable
    public boolean isRetry() {
        return this.retry;
    }

    public void setRetry(boolean retry) {
        this.retry = retry;
        notifyPropertyChanged(14);
    }

    @Bindable
    public boolean isReplaceFile() {
        return this.replaceFile;
    }

    public void setReplaceFile(boolean replaceFile) {
        this.replaceFile = replaceFile;
        notifyPropertyChanged(13);
    }

    @Bindable
    public String getChecksum() {
        return this.checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
        notifyPropertyChanged(1);
    }

    @Bindable
    public boolean isUncompressArchive() {
        return this.uncompressArchive;
    }

    public void setUncompressArchive(boolean uncompressArchive) {
        this.uncompressArchive = uncompressArchive;
        notifyPropertyChanged(19);
    }

    public String toString() {
        return "AddDownloadParams{url='" + this.url + "', dirPath=" + this.dirPath + ", dirName='" + this.dirName + "', storageFreeSpace=" + this.storageFreeSpace + ", fileName='" + this.fileName + "', description='" + this.description + "', mimeType='" + this.mimeType + "', etag='" + this.etag + "', referer='" + this.referer + "', userAgent='" + this.userAgent + "', numPieces=" + this.numPieces + ", totalBytes=" + this.totalBytes + ", unmeteredConnectionsOnly=" + this.unmeteredConnectionsOnly + ", partialSupport=" + this.partialSupport + ", retry=" + this.retry + ", replaceFile=" + this.replaceFile + ", checksum='" + this.checksum + "', uncompressArchive=" + this.uncompressArchive + '}';
    }
}
