package com.tachibana.downloader.ui.main;

import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;

/* loaded from: classes3.dex */
public class DownloadItem extends InfoAndPieces {
    public DownloadItem(InfoAndPieces infoAndPieces) {
        this.info = infoAndPieces.info;
        this.pieces = infoAndPieces.pieces;
    }

    public boolean equalsContent(DownloadItem item) {
        return super.equals(item);
    }

    @Override // com.tachibana.downloader.core.model.data.entity.InfoAndPieces
    public boolean equals(Object o) {
        if (!(o instanceof DownloadItem)) {
            return false;
        }
        if (o == this) {
            return true;
        }
        return this.info.id.equals(((DownloadItem) o).info.id);
    }
}
