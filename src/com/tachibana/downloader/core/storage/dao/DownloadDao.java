package com.tachibana.downloader.core.storage.dao;

import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.Header;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.List;
import java.util.UUID;

/* loaded from: classes3.dex */
public abstract class DownloadDao {
    private static final String QUERY_DELETE_INFO_BY_URL = "DELETE FROM DownloadInfo WHERE url = :url";
    private static final String QUERY_DELETE_PIECES = "DELETE FROM DownloadPiece WHERE infoId = :infoId";
    private static final String QUERY_GET_ALL_INFO = "SELECT * FROM DownloadInfo";
    private static final String QUERY_GET_HEADERS = "SELECT * FROM download_info_headers WHERE infoId = :infoId";
    private static final String QUERY_GET_INFO_BY_ID = "SELECT * FROM DownloadInfo WHERE id = :id";
    private static final String QUERY_GET_PIECE = "SELECT * FROM DownloadPiece WHERE pieceIndex = :index AND infoId = :infoId";
    private static final String QUERY_GET_PIECES_BY_ID = "SELECT * FROM DownloadPiece WHERE infoId = :infoId";
    private static final String QUERY_GET_PIECES_BY_ID_SORTED = "SELECT * FROM DownloadPiece WHERE infoId = :infoId ORDER BY statusCode ASC";

    public abstract void addHeader(Header header);

    public abstract void addHeaders(List<Header> headers);

    public abstract void addPieces(List<DownloadPiece> pieces);

    public abstract void add_info(DownloadInfo info);

    public abstract void deleteInfo(DownloadInfo info);

    public abstract void deleteInfoByUrl(String url);

    public abstract void deletePieces(UUID infoId);

    public abstract List<DownloadInfo> getAllInfo();

    public abstract Single<List<InfoAndPieces>> getAllInfoAndPiecesSingle();

    public abstract List<Header> getHeadersById(UUID infoId);

    public abstract DownloadInfo getInfoById(UUID id);

    public abstract Single<DownloadInfo> getInfoByIdSingle(UUID id);

    public abstract DownloadPiece getPiece(int index, UUID infoId);

    public abstract List<DownloadPiece> getPiecesById(UUID infoId);

    public abstract List<DownloadPiece> getPiecesByIdSorted(UUID infoId);

    public abstract Flowable<List<InfoAndPieces>> observeAllInfoAndPieces();

    public abstract Flowable<InfoAndPieces> observeInfoAndPiecesById(UUID id);

    public abstract void updateInfo(DownloadInfo info);

    /* DM 2.0 (D2): атомарная запись — строка, уже помеченная удалённой (199), не перезаписывается */
    public abstract boolean updateInfoIfNotRemoved(DownloadInfo info);

    public abstract int updatePiece(DownloadPiece piece);

    public void addInfo(DownloadInfo info) {
        add_info(info);
        addPieces(info.makePieces());
    }

    public void addInfo(DownloadInfo info, List<Header> headers) {
        addInfo(info);
        if (headers == null || headers.isEmpty()) {
            return;
        }
        addHeaders(headers);
    }

    public void replaceInfoByUrl(DownloadInfo info, List<Header> headers) {
        deleteInfoByUrl(info.url);
        addInfo(info, headers);
    }

    public void updateInfoWithPieces(DownloadInfo info) {
        updateInfo(info);
        deletePieces(info.id);
        addPieces(info.makePieces());
    }
}
