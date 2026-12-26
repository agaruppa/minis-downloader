package com.tachibana.downloader.core.model;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes3.dex */
public class ChangeableParams implements Parcelable {
    public static final Parcelable.Creator<ChangeableParams> CREATOR = new Parcelable.Creator<ChangeableParams>() { // from class: com.tachibana.downloader.core.model.ChangeableParams.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ChangeableParams createFromParcel(Parcel source) {
            return new ChangeableParams(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ChangeableParams[] newArray(int size) {
            return new ChangeableParams[size];
        }
    };
    public String checksum;
    public String description;
    public Uri dirPath;
    public String fileName;
    public Boolean retry;
    public Boolean unmeteredConnectionsOnly;
    public String url;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public ChangeableParams() {
    }

    public ChangeableParams(Parcel source) {
        this.url = source.readString();
        this.fileName = source.readString();
        this.description = source.readString();
        this.dirPath = (Uri) source.readParcelable(Uri.class.getClassLoader());
        byte readByte = source.readByte();
        if (readByte != -1) {
            this.unmeteredConnectionsOnly = Boolean.valueOf(readByte > 0);
        }
        byte readByte2 = source.readByte();
        if (readByte2 != -1) {
            this.retry = Boolean.valueOf(readByte2 > 0);
        }
        this.checksum = source.readString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.url);
        parcel.writeString(this.fileName);
        parcel.writeString(this.description);
        parcel.writeParcelable(this.dirPath, i);
        Boolean bool = this.unmeteredConnectionsOnly;
        if (bool == null) {
            parcel.writeByte((byte) -1);
        } else {
            parcel.writeByte(bool.booleanValue() ? (byte) 1 : (byte) 0);
        }
        Boolean bool2 = this.retry;
        if (bool2 == null) {
            parcel.writeByte((byte) -1);
        } else {
            parcel.writeByte(bool2.booleanValue() ? (byte) 1 : (byte) 0);
        }
        parcel.writeString(this.checksum);
    }

    public String toString() {
        return "ChangeableParams{url='" + this.url + "', fileName='" + this.fileName + "', description='" + this.description + "', dirPath=" + this.dirPath + ", unmeteredConnectionsOnly=" + this.unmeteredConnectionsOnly + ", retry=" + this.retry + ", checksum='" + this.checksum + "'}";
    }
}
