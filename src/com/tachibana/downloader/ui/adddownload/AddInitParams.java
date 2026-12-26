package com.tachibana.downloader.ui.adddownload;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes3.dex */
public class AddInitParams implements Parcelable {
    public static final Parcelable.Creator<AddInitParams> CREATOR = new Parcelable.Creator<AddInitParams>() { // from class: com.tachibana.downloader.ui.adddownload.AddInitParams.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AddInitParams createFromParcel(Parcel source) {
            return new AddInitParams(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AddInitParams[] newArray(int size) {
            return new AddInitParams[size];
        }
    };
    public String description;
    public Uri dirPath;
    public String fileName;
    public Integer numPieces;
    public Boolean replaceFile;
    public Boolean retry;
    public Boolean uncompressArchive;
    public Boolean unmeteredConnectionsOnly;
    public String url;
    public String userAgent;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public AddInitParams() {
    }

    public AddInitParams(Parcel source) {
        this.dirPath = (Uri) source.readParcelable(Uri.class.getClassLoader());
        this.url = source.readString();
        this.fileName = source.readString();
        this.description = source.readString();
        this.userAgent = source.readString();
        byte readByte = source.readByte();
        if (readByte != -1) {
            this.unmeteredConnectionsOnly = Boolean.valueOf(readByte > 0);
        }
        byte readByte2 = source.readByte();
        if (readByte2 != -1) {
            this.retry = Boolean.valueOf(readByte2 > 0);
        }
        byte readByte3 = source.readByte();
        if (readByte3 != -1) {
            this.replaceFile = Boolean.valueOf(readByte3 > 0);
        }
        int readInt = source.readInt();
        if (readInt != -1) {
            this.numPieces = Integer.valueOf(readInt);
        }
        int readInt2 = source.readInt();
        if (readInt2 != -1) {
            this.uncompressArchive = Boolean.valueOf(readInt2 > 0);
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeParcelable(this.dirPath, i);
        parcel.writeString(this.url);
        parcel.writeString(this.fileName);
        parcel.writeString(this.description);
        parcel.writeString(this.userAgent);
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
        Boolean bool3 = this.replaceFile;
        if (bool3 == null) {
            parcel.writeByte((byte) -1);
        } else {
            parcel.writeByte(bool3.booleanValue() ? (byte) 1 : (byte) 0);
        }
        Integer num = this.numPieces;
        if (num == null) {
            parcel.writeInt(-1);
        } else {
            parcel.writeInt(num.intValue());
        }
        Boolean bool4 = this.uncompressArchive;
        if (bool4 == null) {
            parcel.writeByte((byte) -1);
        } else {
            parcel.writeByte(bool4.booleanValue() ? (byte) 1 : (byte) 0);
        }
    }

    public String toString() {
        return "AddInitParams{url='" + this.url + "', fileName='" + this.fileName + "', description='" + this.description + "', userAgent='" + this.userAgent + "', dirPath=" + this.dirPath + ", unmeteredConnectionsOnly=" + this.unmeteredConnectionsOnly + ", retry=" + this.retry + ", replaceFile=" + this.replaceFile + ", numPieces=" + this.numPieces + ", uncompressArchive=" + this.uncompressArchive + '}';
    }
}
