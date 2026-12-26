package com.tachibana.downloader.ui.details;

import android.net.Uri;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;

/* loaded from: classes3.dex */
public class DownloadDetailsMutableParams extends BaseObservable {
    private String checksum;
    private String description;
    private Uri dirPath;
    private String fileName;
    private String url;
    private boolean unmeteredConnectionsOnly = false;
    private boolean retry = false;

    @Bindable
    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
        notifyPropertyChanged(21);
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

    @Bindable
    public Uri getDirPath() {
        return this.dirPath;
    }

    public void setDirPath(Uri dirPath) {
        this.dirPath = dirPath;
        notifyPropertyChanged(5);
    }

    @Bindable
    public boolean isUnmeteredConnectionsOnly() {
        return this.unmeteredConnectionsOnly;
    }

    public void setUnmeteredConnectionsOnly(boolean unmeteredConnectionsOnly) {
        this.unmeteredConnectionsOnly = unmeteredConnectionsOnly;
        notifyPropertyChanged(20);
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
    public String getChecksum() {
        return this.checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
        notifyPropertyChanged(1);
    }

    public String toString() {
        return "DownloadDetailsMutableParams{url='" + this.url + "', fileName='" + this.fileName + "', description='" + this.description + "', dirPath=" + this.dirPath + ", unmeteredConnectionsOnly=" + this.unmeteredConnectionsOnly + ", retry=" + this.retry + ", checksum='" + this.checksum + "'}";
    }
}
