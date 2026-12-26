package com.tachibana.downloader.core.storage;

import androidx.lifecycle.LiveData;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.Header;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.model.data.entity.UserAgent;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.util.List;
import java.util.UUID;

/* loaded from: classes3.dex */
public interface DataRepository {
    void addHeader(Header header);

    void addInfo(DownloadInfo info, List<Header> headers);

    void addUserAgent(UserAgent agent);

    void deleteInfo(DownloadInfo info, boolean withFile);

    void deleteUserAgent(UserAgent agent);

    List<DownloadInfo> getAllInfo();

    Single<List<InfoAndPieces>> getAllInfoAndPiecesSingle();

    List<Header> getHeadersById(UUID infoId);

    DownloadInfo getInfoById(UUID id);

    Single<DownloadInfo> getInfoByIdSingle(UUID id);

    DownloadPiece getPiece(int index, UUID infoId);

    List<DownloadPiece> getPiecesById(UUID infoId);

    List<DownloadPiece> getPiecesByIdSorted(UUID infoId);

    Flowable<List<InfoAndPieces>> observeAllInfoAndPieces();

    Flowable<InfoAndPieces> observeInfoAndPiecesById(UUID id);

    LiveData<List<UserAgent>> observeUserAgents();

    void replaceInfoByUrl(DownloadInfo info, List<Header> headers);

    void updateInfo(DownloadInfo info, boolean filePathChanged, boolean rebuildPieces);

    /* DM 2.0 (D2): атомарная запись из потока — 199 не воскрешается */
    boolean updateInfoIfNotRemoved(DownloadInfo info, boolean rebuildPieces);

    int updatePiece(DownloadPiece piece);
}
