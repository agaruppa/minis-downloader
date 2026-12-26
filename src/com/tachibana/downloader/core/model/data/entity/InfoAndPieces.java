package com.tachibana.downloader.core.model.data.entity;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.List;

/* loaded from: classes3.dex */
public class InfoAndPieces implements Parcelable {
    public static final Parcelable.Creator<InfoAndPieces> CREATOR = new Parcelable.Creator<InfoAndPieces>() { // from class: com.tachibana.downloader.core.model.data.entity.InfoAndPieces.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InfoAndPieces createFromParcel(Parcel source) {
            return new InfoAndPieces(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InfoAndPieces[] newArray(int size) {
            return new InfoAndPieces[size];
        }
    };
    public DownloadInfo info;
    public List<DownloadPiece> pieces;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public InfoAndPieces() {
    }

    public InfoAndPieces(Parcel source) {
        this.info = (DownloadInfo) source.readParcelable(DownloadInfo.class.getClassLoader());
        this.pieces = source.createTypedArrayList(DownloadPiece.CREATOR);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(this.info, flags);
        dest.writeTypedList(this.pieces);
    }

    public int hashCode() {
        return this.info.id.hashCode();
    }

    public boolean equals(Object o) {
        if (!(o instanceof InfoAndPieces)) {
            return false;
        }
        if (o == this) {
            return true;
        }
        InfoAndPieces infoAndPieces = (InfoAndPieces) o;
        return this.pieces.size() == infoAndPieces.pieces.size() && this.info.equals(infoAndPieces.info) && this.pieces.containsAll(infoAndPieces.pieces);
    }

    public String toString() {
        return "InfoAndPieces{info=" + this.info + ", pieces=" + this.pieces + '}';
    }
}
