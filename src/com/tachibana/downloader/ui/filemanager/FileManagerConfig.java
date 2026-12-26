package com.tachibana.downloader.ui.filemanager;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class FileManagerConfig implements Parcelable {
    public static final Parcelable.Creator<FileManagerConfig> CREATOR = new Parcelable.Creator<FileManagerConfig>() { // from class: com.tachibana.downloader.ui.filemanager.FileManagerConfig.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FileManagerConfig createFromParcel(Parcel source) {
            return new FileManagerConfig(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FileManagerConfig[] newArray(int size) {
            return new FileManagerConfig[size];
        }
    };
    public static final int DIR_CHOOSER_MODE = 1;
    public static final int FILE_CHOOSER_MODE = 0;
    public static final int SAVE_FILE_MODE = 2;
    public boolean canReplace;
    public String fileName;
    public List<String> highlightFileTypes;
    public String mimeType;
    public String path;
    public int showMode;
    public String title;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public FileManagerConfig(String path, String title, int mode) {
        this.path = path;
        this.title = title;
        this.showMode = mode;
    }

    public FileManagerConfig(Parcel source) {
        this.path = source.readString();
        this.title = source.readString();
        ArrayList arrayList = new ArrayList();
        this.highlightFileTypes = arrayList;
        source.readStringList(arrayList);
        this.showMode = source.readInt();
        this.fileName = source.readString();
        this.canReplace = source.readByte() != 0;
        this.mimeType = source.readString();
    }

    public FileManagerConfig setFileName(String name) {
        this.fileName = name;
        return this;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.path);
        parcel.writeString(this.title);
        parcel.writeStringList(this.highlightFileTypes);
        parcel.writeInt(this.showMode);
        parcel.writeString(this.fileName);
        parcel.writeByte(this.canReplace ? (byte) 1 : (byte) 0);
        parcel.writeString(this.mimeType);
    }
}
