package com.tachibana.downloader.core.model.data.entity;

import android.os.Parcel;
import android.os.Parcelable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/* loaded from: classes3.dex */
public class BrowserBookmark implements Parcelable {
    public static final Parcelable.Creator<BrowserBookmark> CREATOR = new Parcelable.Creator<BrowserBookmark>() { // from class: com.tachibana.downloader.core.model.data.entity.BrowserBookmark.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BrowserBookmark createFromParcel(Parcel source) {
            return new BrowserBookmark(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BrowserBookmark[] newArray(int size) {
            return new BrowserBookmark[size];
        }
    };
    public long dateAdded;
    public String name;
    public String url;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public BrowserBookmark(String url, String name, long dateAdded) {
        this.url = url;
        this.name = name;
        this.dateAdded = dateAdded;
    }

    public BrowserBookmark(BrowserBookmark bookmark) {
        this.url = bookmark.url;
        this.name = bookmark.name;
        this.dateAdded = bookmark.dateAdded;
    }

    public BrowserBookmark(Parcel source) {
        this.url = (String) Objects.requireNonNull(source.readString());
        this.name = (String) Objects.requireNonNull(source.readString());
        this.dateAdded = source.readLong();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.url);
        dest.writeString(this.name);
        dest.writeLong(this.dateAdded);
    }

    public int hashCode() {
        return this.url.hashCode();
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return this.url.equals(((BrowserBookmark) o).url);
    }

    public String toString() {
        return "BrowserBookmark{url='" + this.url + "', name='" + this.name + "', dateAdded=" + SimpleDateFormat.getDateTimeInstance().format(new Date(this.dateAdded)) + '}';
    }
}
