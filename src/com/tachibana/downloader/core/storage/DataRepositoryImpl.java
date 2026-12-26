package com.tachibana.downloader.core.storage;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Observer;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.model.data.entity.Header;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.model.data.entity.UserAgent;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import io.reactivex.Flowable;
import io.reactivex.Single;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.UUID;

/* loaded from: classes3.dex */
public class DataRepositoryImpl implements DataRepository {
    private static final String TAG = "DataRepositoryImpl";
    private final Context appContext;
    private final AppDatabase db;
    private final FileSystemFacade fs;
    private final MediatorLiveData<List<UserAgent>> userAgents;

    public DataRepositoryImpl(Context appContext, final AppDatabase db) {
        this.appContext = appContext;
        this.db = db;
        this.fs = SystemFacadeHelper.getFileSystemFacade(appContext);
        MediatorLiveData<List<UserAgent>> mediatorLiveData = new MediatorLiveData<>();
        this.userAgents = mediatorLiveData;
        mediatorLiveData.addSource(db.userAgentDao().observeAll(), new Observer() { // from class: com.tachibana.downloader.core.storage.DataRepositoryImpl$$ExternalSyntheticLambda0
            @Override // androidx.lifecycle.Observer
            public final void onChanged(Object obj) {
                DataRepositoryImpl.this.lambda$new$0(db, (List) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(AppDatabase appDatabase, List list) {
        if (appDatabase.getDatabaseCreated().getValue() != null) {
            this.userAgents.postValue(list);
        }
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void addInfo(DownloadInfo info, List<Header> headers) {
        this.db.downloadDao().addInfo(info, headers);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void replaceInfoByUrl(DownloadInfo info, List<Header> headers) {
        this.db.downloadDao().replaceInfoByUrl(info, headers);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void updateInfo(DownloadInfo info, boolean filePathChanged, boolean rebuildPieces) {
        if (filePathChanged && this.db.downloadDao().getInfoById(info.id) == null) {
            return;
        }
        if (rebuildPieces) {
            this.db.downloadDao().updateInfoWithPieces(info);
        } else {
            this.db.downloadDao().updateInfo(info);
        }
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public boolean updateInfoIfNotRemoved(DownloadInfo info, boolean rebuildPieces) {
        /* DM 2.0 (D2): запись только если строка ещё не удалена (199) — проверка в самом UPDATE */
        boolean updated = this.db.downloadDao().updateInfoIfNotRemoved(info);
        if (updated && rebuildPieces) {
            this.db.downloadDao().deletePieces(info.id);
            this.db.downloadDao().addPieces(info.makePieces());
        }
        return updated;
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void deleteInfo(DownloadInfo info, boolean withFile) {
        if (info == null) {
            return;
        }
        if (StatusCode.isStatusRemoved(info.statusCode)) {
            /* DM 2.0: запись уже в «Удалённых» — убираем окончательно */
            this.db.downloadDao().deleteInfo(info);
        } else {
            /* DM 2.0: мягкое удаление — запись остаётся в БД для вкладки «Удалённые» */
            info.statusCode = StatusCode.STATUS_REMOVED;
            info.dateRemoved = System.currentTimeMillis();
            this.db.downloadDao().updateInfo(info);
        }
        if (withFile) {
            try {
                Uri fileUri = this.fs.getFileUri(info.dirPath, info.fileName);
                if (fileUri == null) {
                    return;
                }
                this.fs.deleteFile(fileUri);
            } catch (FileNotFoundException | SecurityException e) {
                Log.w(TAG, Log.getStackTraceString(e));
            }
        }
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public Flowable<List<InfoAndPieces>> observeAllInfoAndPieces() {
        return this.db.downloadDao().observeAllInfoAndPieces();
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public Flowable<InfoAndPieces> observeInfoAndPiecesById(UUID id) {
        return this.db.downloadDao().observeInfoAndPiecesById(id);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public Single<List<InfoAndPieces>> getAllInfoAndPiecesSingle() {
        return this.db.downloadDao().getAllInfoAndPiecesSingle();
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public List<DownloadInfo> getAllInfo() {
        return this.db.downloadDao().getAllInfo();
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public DownloadInfo getInfoById(UUID id) {
        return this.db.downloadDao().getInfoById(id);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public Single<DownloadInfo> getInfoByIdSingle(UUID id) {
        return this.db.downloadDao().getInfoByIdSingle(id);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public int updatePiece(DownloadPiece piece) {
        return this.db.downloadDao().updatePiece(piece);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public List<DownloadPiece> getPiecesById(UUID infoId) {
        return this.db.downloadDao().getPiecesById(infoId);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public List<DownloadPiece> getPiecesByIdSorted(UUID infoId) {
        return this.db.downloadDao().getPiecesByIdSorted(infoId);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public DownloadPiece getPiece(int index, UUID infoId) {
        return this.db.downloadDao().getPiece(index, infoId);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public List<Header> getHeadersById(UUID infoId) {
        return this.db.downloadDao().getHeadersById(infoId);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void addHeader(Header header) {
        this.db.downloadDao().addHeader(header);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void addUserAgent(UserAgent agent) {
        this.db.userAgentDao().add(agent);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public void deleteUserAgent(UserAgent agent) {
        this.db.userAgentDao().delete(agent);
    }

    @Override // com.tachibana.downloader.core.storage.DataRepository
    public LiveData<List<UserAgent>> observeUserAgents() {
        return this.db.userAgentDao().observeAll();
    }
}
