package com.tachibana.downloader.ui.settings;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes3.dex */
public class PreferenceActivityConfig implements Parcelable {
    public static final Parcelable.Creator<PreferenceActivityConfig> CREATOR = new Parcelable.Creator<PreferenceActivityConfig>() { // from class: com.tachibana.downloader.ui.settings.PreferenceActivityConfig.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PreferenceActivityConfig createFromParcel(Parcel source) {
            return new PreferenceActivityConfig(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PreferenceActivityConfig[] newArray(int size) {
            return new PreferenceActivityConfig[size];
        }
    };
    private String fragment;
    private String title;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public PreferenceActivityConfig(String fragment, String title) {
        this.fragment = fragment;
        this.title = title;
    }

    public PreferenceActivityConfig(Parcel source) {
        this.fragment = source.readString();
        this.title = source.readString();
    }

    public void setFragment(String fragment) {
        this.fragment = fragment;
    }

    public String getFragment() {
        return this.fragment;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitle() {
        return this.title;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.fragment);
        dest.writeString(this.title);
    }
}
