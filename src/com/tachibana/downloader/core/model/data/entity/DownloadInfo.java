package com.tachibana.downloader.core.model.data.entity;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import com.tachibana.downloader.core.model.data.StatusCode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/* loaded from: classes3.dex */
public class DownloadInfo implements Parcelable, Comparable<DownloadInfo> {
    public static final Parcelable.Creator<DownloadInfo> CREATOR = new Parcelable.Creator<DownloadInfo>() { // from class: com.tachibana.downloader.core.model.data.entity.DownloadInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DownloadInfo createFromParcel(Parcel source) {
            return new DownloadInfo(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DownloadInfo[] newArray(int size) {
            return new DownloadInfo[size];
        }
    };
    public static final int MAX_PIECES = 256;
    public static final int MAX_RETRY_AFTER = 86400;
    public static final int MIN_PIECES = 1;
    public static final int MIN_RETRY_AFTER = 30;
    public static final int VISIBILITY_HIDDEN = 2;
    public static final int VISIBILITY_VISIBLE = 0;
    public static final int VISIBILITY_VISIBLE_NOTIFY_COMPLETED = 1;
    public static final int VISIBILITY_VISIBLE_NOTIFY_ONLY_COMPLETION = 3;
    public String checksum;
    public long dateAdded;
    public long dateRemoved;
    public String description;
    public Uri dirPath;
    public String fileName;
    public boolean hasMetadata;
    public UUID id;
    public long lastModify;
    public String mimeType;
    public int numFailed;
    private int numPieces;
    public boolean partialSupport;
    public boolean retry;
    public int retryAfter;
    public int statusCode;
    public String statusMsg;
    public long totalBytes;
    public boolean uncompressArchive;
    public boolean unmeteredConnectionsOnly;
    public String url;
    public String userAgent;
    public int visibility;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public DownloadInfo(Uri dirPath, String url, String fileName) {
        this.mimeType = "application/octet-stream";
        this.totalBytes = -1L;
        this.numPieces = 1;
        this.statusCode = StatusCode.STATUS_PENDING;
        this.unmeteredConnectionsOnly = false;
        this.retry = true;
        this.partialSupport = true;
        this.visibility = 1;
        this.hasMetadata = true;
        this.numFailed = 0;
        this.uncompressArchive = false;
        this.id = UUID.randomUUID();
        this.dirPath = dirPath;
        this.url = url;
        this.fileName = fileName;
    }

    public DownloadInfo(DownloadInfo other) {
        this.mimeType = "application/octet-stream";
        this.totalBytes = -1L;
        this.numPieces = 1;
        this.statusCode = StatusCode.STATUS_PENDING;
        this.unmeteredConnectionsOnly = false;
        this.retry = true;
        this.partialSupport = true;
        this.visibility = 1;
        this.hasMetadata = true;
        this.numFailed = 0;
        this.uncompressArchive = false;
        this.id = other.id;
        this.dirPath = other.dirPath;
        this.url = other.url;
        this.fileName = other.fileName;
        this.description = other.description;
        this.mimeType = other.mimeType;
        this.totalBytes = other.totalBytes;
        this.statusCode = other.statusCode;
        this.unmeteredConnectionsOnly = other.unmeteredConnectionsOnly;
        this.numPieces = other.numPieces;
        this.retry = other.retry;
        this.statusMsg = other.statusMsg;
        this.dateAdded = other.dateAdded;
        this.dateRemoved = other.dateRemoved;
        this.visibility = other.visibility;
        this.hasMetadata = other.hasMetadata;
        this.userAgent = other.userAgent;
        this.numFailed = other.numFailed;
        this.retryAfter = other.retryAfter;
        this.lastModify = other.lastModify;
        this.checksum = other.checksum;
        this.uncompressArchive = other.uncompressArchive;
        this.partialSupport = other.partialSupport;
    }

    public DownloadInfo(Parcel source) {
        this.mimeType = "application/octet-stream";
        this.totalBytes = -1L;
        this.numPieces = 1;
        this.statusCode = StatusCode.STATUS_PENDING;
        this.unmeteredConnectionsOnly = false;
        this.retry = true;
        this.partialSupport = true;
        this.visibility = 1;
        this.hasMetadata = true;
        this.numFailed = 0;
        this.uncompressArchive = false;
        this.id = (UUID) source.readSerializable();
        this.dirPath = (Uri) source.readParcelable(Uri.class.getClassLoader());
        this.url = source.readString();
        this.fileName = source.readString();
        this.description = source.readString();
        this.mimeType = source.readString();
        this.totalBytes = source.readLong();
        this.statusCode = source.readInt();
        this.unmeteredConnectionsOnly = source.readByte() > 0;
        this.numPieces = source.readInt();
        this.retry = source.readByte() > 0;
        this.statusMsg = source.readString();
        this.dateAdded = source.readLong();
        this.dateRemoved = source.readLong();
        this.visibility = source.readInt();
        this.hasMetadata = source.readByte() > 0;
        this.userAgent = source.readString();
        this.numFailed = source.readInt();
        this.retryAfter = source.readInt();
        this.lastModify = source.readLong();
        this.checksum = source.readString();
        this.uncompressArchive = source.readByte() > 0;
        this.partialSupport = source.readByte() > 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeSerializable(this.id);
        parcel.writeParcelable(this.dirPath, i);
        parcel.writeString(this.url);
        parcel.writeString(this.fileName);
        parcel.writeString(this.description);
        parcel.writeString(this.mimeType);
        parcel.writeLong(this.totalBytes);
        parcel.writeInt(this.statusCode);
        parcel.writeByte(this.unmeteredConnectionsOnly ? (byte) 1 : (byte) 0);
        parcel.writeInt(this.numPieces);
        parcel.writeByte(this.retry ? (byte) 1 : (byte) 0);
        parcel.writeString(this.statusMsg);
        parcel.writeLong(this.dateAdded);
        parcel.writeLong(this.dateRemoved);
        parcel.writeInt(this.visibility);
        parcel.writeByte(this.hasMetadata ? (byte) 1 : (byte) 0);
        parcel.writeString(this.userAgent);
        parcel.writeInt(this.numFailed);
        parcel.writeInt(this.retryAfter);
        parcel.writeLong(this.lastModify);
        parcel.writeString(this.checksum);
        parcel.writeByte(this.uncompressArchive ? (byte) 1 : (byte) 0);
        parcel.writeByte(this.partialSupport ? (byte) 1 : (byte) 0);
    }

    public void setNumPieces(int numPieces) {
        if (numPieces <= 0) {
            throw new IllegalArgumentException("Piece number can't be less or equal zero");
        }
        if (!this.partialSupport && numPieces > 1) {
            throw new IllegalStateException("The download doesn't support partial download");
        }
        long j = this.totalBytes;
        if ((j <= 0 && numPieces != 1) || (j > 0 && j < numPieces)) {
            throw new IllegalStateException("The number of pieces can't be more than the number of total bytes");
        }
        this.numPieces = numPieces;
    }

    public int getNumPieces() {
        return this.numPieces;
    }

    public List<DownloadPiece> makePieces() {
        long j;
        ArrayList arrayList = new ArrayList();
        long j2 = this.totalBytes;
        long j3 = -1;
        if (j2 != -1) {
            int i = this.numPieces;
            long j4 = j2 / i;
            j = (j2 % i) + j4;
            j3 = j4;
        } else {
            j = -1;
        }
        long j5 = 0;
        int i2 = 0;
        while (true) {
            int i3 = this.numPieces;
            if (i2 >= i3) {
                return arrayList;
            }
            long j6 = i2 == i3 + (-1) ? j : j3;
            arrayList.add(new DownloadPiece(this.id, i2, j6, j5));
            j5 += j6;
            i2++;
        }
    }

    public long pieceStartPos(DownloadPiece piece) {
        long j = this.totalBytes;
        if (j <= 0) {
            return 0L;
        }
        return piece.index * (j / this.numPieces);
    }

    public long pieceEndPos(DownloadPiece piece) {
        if (piece.size <= 0) {
            return -1L;
        }
        return (pieceStartPos(piece) + piece.size) - 1;
    }

    public long getDownloadedBytes(DownloadPiece piece) {
        return piece.curBytes - pieceStartPos(piece);
    }

    @Override // java.lang.Comparable
    public int compareTo(DownloadInfo another) {
        return this.fileName.compareTo(another.fileName);
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public boolean equals(Object o) {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        if (!(o instanceof DownloadInfo)) {
            return false;
        }
        if (o == this) {
            return true;
        }
        DownloadInfo downloadInfo = (DownloadInfo) o;
        return this.id.equals(downloadInfo.id) && this.dirPath.equals(downloadInfo.dirPath) && this.url.equals(downloadInfo.url) && this.fileName.equals(downloadInfo.fileName) && ((str = this.description) == null || str.equals(downloadInfo.description)) && (((str2 = this.mimeType) == null || str2.equals(downloadInfo.mimeType)) && this.totalBytes == downloadInfo.totalBytes && this.numPieces == downloadInfo.numPieces && this.statusCode == downloadInfo.statusCode && this.unmeteredConnectionsOnly == downloadInfo.unmeteredConnectionsOnly && this.retry == downloadInfo.retry && this.partialSupport == downloadInfo.partialSupport && (((str3 = this.statusMsg) == null || str3.equals(downloadInfo.statusMsg)) && this.dateAdded == downloadInfo.dateAdded && this.visibility == downloadInfo.visibility && (((str4 = this.userAgent) == null || str4.equals(downloadInfo.userAgent)) && this.numFailed == downloadInfo.numFailed && this.retryAfter == downloadInfo.retryAfter && this.lastModify == downloadInfo.lastModify && (((str5 = this.checksum) == null || str5.equals(downloadInfo.checksum)) && this.uncompressArchive == downloadInfo.uncompressArchive))));
    }

    public String toString() {
        return "DownloadInfo{id=" + this.id + ", dirPath=" + this.dirPath + ", url='" + this.url + "', fileName='" + this.fileName + "', description='" + this.description + "', mimeType='" + this.mimeType + "', totalBytes=" + this.totalBytes + ", numPieces=" + this.numPieces + ", statusCode=" + this.statusCode + ", unmeteredConnectionsOnly=" + this.unmeteredConnectionsOnly + ", retry=" + this.retry + ", partialSupport=" + this.partialSupport + ", statusMsg='" + this.statusMsg + "', dateAdded=" + SimpleDateFormat.getDateTimeInstance().format(new Date(this.dateAdded)) + ", visibility=" + this.visibility + ", hasMetadata=" + this.hasMetadata + ", userAgent=" + this.userAgent + ", numFailed=" + this.numFailed + ", retryAfter=" + this.retryAfter + ", lastModify=" + this.lastModify + ", checksum=" + this.checksum + ", uncompressArchive=" + this.uncompressArchive + '}';
    }
}
