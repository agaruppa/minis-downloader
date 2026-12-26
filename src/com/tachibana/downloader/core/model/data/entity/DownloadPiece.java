package com.tachibana.downloader.core.model.data.entity;

import android.os.Parcel;
import android.os.Parcelable;
import com.tachibana.downloader.core.model.data.StatusCode;
import java.util.UUID;

/* loaded from: classes3.dex */
public class DownloadPiece implements Parcelable {
    public static final Parcelable.Creator<DownloadPiece> CREATOR = new Parcelable.Creator<DownloadPiece>() { // from class: com.tachibana.downloader.core.model.data.entity.DownloadPiece.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DownloadPiece createFromParcel(Parcel source) {
            return new DownloadPiece(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DownloadPiece[] newArray(int size) {
            return new DownloadPiece[size];
        }
    };
    public long curBytes;
    public int index;
    public UUID infoId;
    public long size;
    public long speed;
    public int statusCode;
    public String statusMsg;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public DownloadPiece(UUID infoId, int index, long size, long curBytes) {
        this.statusCode = StatusCode.STATUS_PENDING;
        this.infoId = infoId;
        this.index = index;
        this.size = size;
        this.curBytes = curBytes;
    }

    public DownloadPiece(Parcel source) {
        this.statusCode = StatusCode.STATUS_PENDING;
        this.infoId = (UUID) source.readSerializable();
        this.size = source.readLong();
        this.index = source.readInt();
        this.curBytes = source.readLong();
        this.statusCode = source.readInt();
        this.statusMsg = source.readString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeSerializable(this.infoId);
        dest.writeLong(this.size);
        dest.writeInt(this.index);
        dest.writeLong(this.curBytes);
        dest.writeInt(this.statusCode);
        dest.writeString(this.statusMsg);
    }

    public int hashCode() {
        return ((this.index + 31) * 31) + this.infoId.hashCode();
    }

    public boolean equals(Object o) {
        String str;
        if (!(o instanceof DownloadPiece)) {
            return false;
        }
        if (o == this) {
            return true;
        }
        DownloadPiece downloadPiece = (DownloadPiece) o;
        return this.infoId.equals(downloadPiece.infoId) && this.index == downloadPiece.index && this.size == downloadPiece.size && this.curBytes == downloadPiece.curBytes && this.speed == downloadPiece.speed && this.statusCode == downloadPiece.statusCode && ((str = this.statusMsg) == null || str.equals(downloadPiece.statusMsg));
    }

    public String toString() {
        return "DownloadPiece{index=" + this.index + ", infoId=" + this.infoId + ", size=" + this.size + ", curBytes=" + this.curBytes + ", statusCode=" + this.statusCode + ", statusMsg='" + this.statusMsg + "', speed=" + this.speed + '}';
    }
}
