package com.tachibana.downloader.ui.details;

import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;

/* loaded from: classes3.dex */
public class DownloadDetailsInfo extends BaseObservable {
    private String dirName;
    private DownloadInfo downloadInfo;
    private String md5Hash;
    private String sha256Hash;
    private long downloadedBytes = -1;
    private long storageFreeSpace = -1;
    private HashSumState md5State = HashSumState.UNKNOWN;
    private HashSumState sha256State = HashSumState.UNKNOWN;

    public enum HashSumState {
        UNKNOWN,
        CALCULATION,
        CALCULATED
    }

    @Bindable
    public DownloadInfo getDownloadInfo() {
        return this.downloadInfo;
    }

    public void setDownloadInfo(DownloadInfo downloadInfo) {
        this.downloadInfo = downloadInfo;
        notifyPropertyChanged(6);
    }

    @Bindable
    public long getDownloadedBytes() {
        return this.downloadedBytes;
    }

    public void setDownloadedBytes(long downloadedBytes) {
        this.downloadedBytes = downloadedBytes;
        notifyPropertyChanged(7);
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
    public String getMd5Hash() {
        return this.md5Hash;
    }

    public void setMd5Hash(String md5Hash) {
        this.md5Hash = md5Hash;
        notifyPropertyChanged(9);
    }

    @Bindable
    public String getSha256Hash() {
        return this.sha256Hash;
    }

    public void setSha256Hash(String sha256Hash) {
        this.sha256Hash = sha256Hash;
        notifyPropertyChanged(15);
    }

    @Bindable
    public HashSumState getMd5State() {
        return this.md5State;
    }

    public void setMd5State(HashSumState state) {
        this.md5State = state;
        notifyPropertyChanged(10);
    }

    @Bindable
    public HashSumState getSha256State() {
        return this.sha256State;
    }

    public void setSha256State(HashSumState state) {
        this.sha256State = state;
        notifyPropertyChanged(16);
    }

    @Bindable
    public long getStorageFreeSpace() {
        return this.storageFreeSpace;
    }

    public void setStorageFreeSpace(long storageFreeSpace) {
        this.storageFreeSpace = storageFreeSpace;
        notifyPropertyChanged(17);
    }

    public String toString() {
        return "DownloadDetailsInfo{downloadInfo=" + this.downloadInfo + ", downloadedBytes=" + this.downloadedBytes + ", dirName='" + this.dirName + "', md5Hash='" + this.md5Hash + "', sha256Hash='" + this.sha256Hash + "', storageFreeSpace=" + this.storageFreeSpace + ", md5State=" + this.md5State + ", sha256State=" + this.sha256State + '}';
    }
}
