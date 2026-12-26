package com.tachibana.downloader.control;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.os.EnvironmentCompat;
import com.google.common.net.HttpHeaders;
import com.tachibana.downloader.BuildConfig;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.core.model.DownloadScheduler;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.model.data.entity.InfoAndPieces;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.storage.DataRepository;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.ui.browser.BrowserContextMenuDialog;
import com.tachibana.downloader.ui.main.MainActivity;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ControlApi {
    private static final int PROBE_TIMEOUT = 15000;
    private static final String TAG = "ControlApi";
    private final Context appContext;
    private final DownloadEngine engine;
    private final FileSystemFacade fs;
    private final SettingsRepository pref;
    private final DataRepository repo;

    private static boolean isActive(int statusCode) {
        return statusCode == 192 || statusCode == 193;
    }

    private static boolean isQueued(int statusCode) {
        return statusCode == 190 || statusCode == 194 || statusCode == 195;
    }

    public static class Response {
        public final String body;
        public final int code;

        public Response(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    public ControlApi(Context appContext) {
        Context applicationContext = appContext.getApplicationContext();
        this.appContext = applicationContext;
        this.engine = DownloadEngine.getInstance(applicationContext);
        this.repo = RepositoryHelper.getDataRepository(applicationContext);
        this.pref = RepositoryHelper.getSettingsRepository(applicationContext);
        this.fs = SystemFacadeHelper.getFileSystemFacade(applicationContext);
    }

    public Response handle(String method, String path, JSONObject body) {
        char c;
        try {
            switch (path.hashCode()) {
                case -2129481503:
                    if (path.equals("/status")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -955486822:
                    if (path.equals("/open_ui")) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 1496594:
                    if (path.equals("/add")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 46727501:
                    if (path.equals("/list")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1448546540:
                    if (path.equals("/limit")) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case 1452010279:
                    if (path.equals("/pause")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 2123356531:
                    if (path.equals("/remove")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 2123540764:
                    if (path.equals("/resume")) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    if (!"GET".equals(method)) {
                        return error(405, "use GET");
                    }
                    return ok(status());
                case 1:
                    if (!"GET".equals(method)) {
                        return error(405, "use GET");
                    }
                    return ok(list());
                case 2:
                    if (!"POST".equals(method)) {
                        return error(405, "use POST");
                    }
                    return add(body);
                case 3:
                    if (!"POST".equals(method)) {
                        return error(405, "use POST");
                    }
                    return pauseResume(body, true);
                case 4:
                    if (!"POST".equals(method)) {
                        return error(405, "use POST");
                    }
                    return pauseResume(body, false);
                case 5:
                    if (!"POST".equals(method)) {
                        return error(405, "use POST");
                    }
                    return remove(body);
                case 6:
                    if (!"POST".equals(method)) {
                        return error(405, "use POST");
                    }
                    return limit(body);
                case 7:
                    if (!"POST".equals(method)) {
                        return error(405, "use POST");
                    }
                    return openUi();
                default:
                    return error(404, "unknown endpoint");
            }
        } catch (Throwable th) {
            Log.e(TAG, "Endpoint " + path + " failed: " + Log.getStackTraceString(th));
            return error(500, String.valueOf(th.getMessage()));
        }
    }

    private JSONObject status() throws Exception {
        JSONArray jSONArray = new JSONArray();
        long j = 0;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        for (InfoAndPieces infoAndPieces : all()) {
            DownloadInfo downloadInfo = infoAndPieces.info;
            long speed = speed(infoAndPieces);
            if (isActive(downloadInfo.statusCode)) {
                i++;
                j += speed;
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("id", downloadInfo.id.toString());
                jSONObject.put("name", downloadInfo.fileName);
                jSONObject.put("speed", speed);
                jSONObject.put("progress", progress(downloadInfo, downloaded(infoAndPieces)));
                jSONObject.put("size", downloadInfo.totalBytes);
                jSONObject.put(NotificationCompat.CATEGORY_STATUS, statusName(downloadInfo.statusCode));
                jSONArray.put(jSONObject);
            } else if (StatusCode.isStatusStoppedOrPaused(downloadInfo.statusCode)) {
                i2++;
            } else if (isQueued(downloadInfo.statusCode)) {
                i3++;
            }
        }
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("ok", true);
        jSONObject2.put("version", BuildConfig.VERSION_NAME);
        jSONObject2.put("active", i);
        jSONObject2.put("paused", i2);
        jSONObject2.put("queued", i3);
        jSONObject2.put("speeds", jSONArray);
        jSONObject2.put("totalSpeed", j);
        return jSONObject2;
    }

    private JSONObject list() throws Exception {
        JSONArray jSONArray = new JSONArray();
        for (InfoAndPieces infoAndPieces : all()) {
            DownloadInfo downloadInfo = infoAndPieces.info;
            long downloaded = downloaded(infoAndPieces);
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("id", downloadInfo.id.toString());
            jSONObject.put(BrowserContextMenuDialog.TAG_URL, downloadInfo.url);
            jSONObject.put("name", downloadInfo.fileName);
            jSONObject.put("path", filePath(downloadInfo));
            jSONObject.put("size", downloadInfo.totalBytes);
            jSONObject.put("downloaded", downloaded);
            jSONObject.put("progress", progress(downloadInfo, downloaded));
            jSONObject.put(NotificationCompat.CATEGORY_STATUS, statusName(downloadInfo.statusCode));
            jSONObject.put("speed", speed(infoAndPieces));
            jSONObject.put("error", downloadInfo.statusMsg == null ? JSONObject.NULL : downloadInfo.statusMsg);
            jSONArray.put(jSONObject);
        }
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("ok", true);
        jSONObject2.put("count", jSONArray.length());
        jSONObject2.put("downloads", jSONArray);
        return jSONObject2;
    }

    private Response add(JSONObject body) throws Exception {
        Uri fromFile;
        String trim = body.optString(BrowserContextMenuDialog.TAG_URL, "").trim();
        if (TextUtils.isEmpty(trim)) {
            return error(StatusCode.STATUS_BAD_REQUEST, "url is required");
        }
        String trim2 = body.optString("dir", "").trim();
        if (TextUtils.isEmpty(trim2)) {
            fromFile = Uri.parse(this.pref.saveDownloadsIn());
        } else if (trim2.contains("://")) {
            fromFile = Uri.parse(trim2);
        } else {
            fromFile = Uri.fromFile(new File(trim2));
        }
        if (fromFile == null || fromFile.getScheme() == null) {
            return error(StatusCode.STATUS_BAD_REQUEST, "unable to resolve dir: download folder is not selected, pass \"dir\"");
        }
        /* 29: без доступа «ко всем файлам» обычный путь может быть недоступен на запись —
           отвечаем понятной ошибкой вместо EACCES на этапе создания файла. */
        if ("file".equals(fromFile.getScheme())) {
            java.io.File dirFile = new java.io.File(fromFile.getPath());
            if (!dirFile.isDirectory() || !dirFile.canWrite()) {
                return error(StatusCode.STATUS_BAD_REQUEST, "no write access to " + fromFile.getPath() + "; choose a folder in DM settings (SAF) and pass its tree uri as \"dir\" (content://...)");
            }
        }
        String trim3 = body.optString("filename", "").trim();
        if (TextUtils.isEmpty(trim3)) {
            trim3 = fileNameFromUrl(trim);
        }
        if (!this.fs.isValidFatFilename(trim3)) {
            trim3 = this.fs.buildValidFatFilename(trim3);
        }
        DownloadInfo downloadInfo = new DownloadInfo(fromFile, trim, this.fs.makeFilename(fromFile, trim3));
        downloadInfo.dateAdded = System.currentTimeMillis();
        downloadInfo.retry = true;
        downloadInfo.hasMetadata = false;
        downloadInfo.totalBytes = -1L;
        applyThreads(downloadInfo, body.optInt("threads", 1));
        this.repo.addInfo(downloadInfo, new ArrayList());
        this.engine.runDownload(downloadInfo);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("ok", true);
        jSONObject.put("id", downloadInfo.id.toString());
        jSONObject.put("name", downloadInfo.fileName);
        return ok(jSONObject);
    }

    private Response pauseResume(JSONObject body, boolean pause) throws Exception {
        if (body.optBoolean("all", false)) {
            for (DownloadInfo downloadInfo : this.repo.getAllInfo()) {
                if (downloadInfo != null) {
                    if (pause) {
                        pauseOne(downloadInfo);
                    } else {
                        resumeOne(downloadInfo);
                    }
                }
            }
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("ok", true);
            jSONObject.put("all", true);
            return ok(jSONObject);
        }
        String trim = body.optString("id", "").trim();
        if (TextUtils.isEmpty(trim)) {
            return error(StatusCode.STATUS_BAD_REQUEST, "id or all is required");
        }
        try {
            UUID fromString = UUID.fromString(trim);
            DownloadInfo infoById = this.repo.getInfoById(fromString);
            if (infoById == null) {
                return error(404, "download not found");
            }
            if (pause) {
                pauseOne(infoById);
            } else {
                resumeOne(infoById);
            }
            DownloadInfo infoById2 = this.repo.getInfoById(fromString);
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("ok", true);
            jSONObject2.put("id", fromString.toString());
            jSONObject2.put(NotificationCompat.CATEGORY_STATUS, infoById2 == null ? JSONObject.NULL : statusName(infoById2.statusCode));
            return ok(jSONObject2);
        } catch (IllegalArgumentException unused) {
            return error(StatusCode.STATUS_BAD_REQUEST, "bad id");
        }
    }

    private Response remove(JSONObject body) throws Exception {
        String trim = body.optString("id", "").trim();
        if (TextUtils.isEmpty(trim)) {
            return error(StatusCode.STATUS_BAD_REQUEST, "id is required");
        }
        try {
            UUID fromString = UUID.fromString(trim);
            if (this.repo.getInfoById(fromString) == null) {
                return error(404, "download not found");
            }
            boolean optBoolean = body.optBoolean("deleteFile", false);
            this.engine.deleteDownloads(optBoolean, fromString);
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("ok", true);
            jSONObject.put("id", fromString.toString());
            jSONObject.put("deleteFile", optBoolean);
            return ok(jSONObject);
        } catch (IllegalArgumentException unused) {
            return error(StatusCode.STATUS_BAD_REQUEST, "bad id");
        }
    }

    private Response limit(JSONObject body) throws Exception {
        if (!body.has("bytesPerSec")) {
            return error(StatusCode.STATUS_BAD_REQUEST, "bytesPerSec is required");
        }
        long optLong = body.optLong("bytesPerSec", 0L);
        if (optLong < 0) {
            return error(StatusCode.STATUS_BAD_REQUEST, "bytesPerSec must be >= 0");
        }
        int max = optLong > 0 ? (int) Math.max(1L, (optLong + 1023) / 1024) : 0;
        this.pref.speedLimit(max);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("ok", true);
        jSONObject.put("bytesPerSec", max * 1024);
        return ok(jSONObject);
    }

    private Response openUi() {
        try {
            Intent intent = new Intent(this.appContext, (Class<?>) MainActivity.class);
            intent.setAction("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.LAUNCHER");
            intent.addFlags(335544320);
            this.appContext.startActivity(intent);
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("ok", true);
            return ok(jSONObject);
        } catch (Throwable th) {
            return error(500, "unable to open UI: " + th.getMessage());
        }
    }

    private List<InfoAndPieces> all() {
        List<InfoAndPieces> blockingGet = this.repo.getAllInfoAndPiecesSingle().blockingGet();
        if (blockingGet == null) {
            return new ArrayList();
        }
        /* DM 2.0 (B3): мягко удалённые (199) в API-список не отдаём */
        List<InfoAndPieces> list = new ArrayList();
        for (InfoAndPieces infoAndPieces : blockingGet) {
            if (infoAndPieces != null && infoAndPieces.info != null && !StatusCode.isStatusRemoved(infoAndPieces.info.statusCode)) {
                list.add(infoAndPieces);
            }
        }
        return list;
    }

    private void pauseOne(DownloadInfo info) {
        if (StatusCode.isStatusRemoved(info.statusCode)) {
            /* DM 2.0 (B2): удалённую запись не переводим в 197 и не сохраняем */
            return;
        }
        if (StatusCode.isStatusStoppedOrPaused(info.statusCode)) {
            return;
        }
        if (info.statusCode == 192 || info.statusCode == 193) {
            this.engine.pauseResumeDownload(info.id);
            return;
        }
        DownloadScheduler.undone(this.appContext, info);
        info.statusCode = StatusCode.STATUS_PAUSED;
        info.statusMsg = null;
        this.repo.updateInfo(info, false, false);
    }

    private void resumeOne(DownloadInfo info) {
        if (StatusCode.isStatusError(info.statusCode)) {
            this.engine.resumeIfError(info.id);
        } else if (StatusCode.isStatusStoppedOrPaused(info.statusCode)) {
            this.engine.runDownload(info.id);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:41:0x008e, code lost:
    
        r3.disconnect();
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x0091, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void applyThreads(DownloadInfo info, int threads) {
        boolean z = true;
        if (threads <= 1) {
            return;
        }
        int min = Math.min(threads, 256);
        HttpURLConnection httpURLConnection = null;
        try {
            HttpURLConnection httpURLConnection2 = (HttpURLConnection) new URL(info.url).openConnection();
            try {
                httpURLConnection2.setRequestMethod("HEAD");
                httpURLConnection2.setConnectTimeout(PROBE_TIMEOUT);
                httpURLConnection2.setReadTimeout(PROBE_TIMEOUT);
                httpURLConnection2.setInstanceFollowRedirects(true);
                httpURLConnection2.connect();
                int responseCode = httpURLConnection2.getResponseCode();
                if (responseCode >= 200 && responseCode < 300) {
                    String headerField = httpURLConnection2.getHeaderField(HttpHeaders.CONTENT_LENGTH);
                    long j = -1;
                    if (headerField != null) {
                        try {
                            j = Long.parseLong(headerField.trim());
                        } catch (NumberFormatException unused) {
                        }
                    }
                    if (!"bytes".equalsIgnoreCase(httpURLConnection2.getHeaderField(HttpHeaders.ACCEPT_RANGES)) && httpURLConnection2.getHeaderField(HttpHeaders.CONTENT_RANGE) == null) {
                        z = false;
                    }
                    if (j > 0) {
                        info.totalBytes = j;
                    }
                    info.partialSupport = z;
                    String contentType = httpURLConnection2.getContentType();
                    if (!TextUtils.isEmpty(contentType)) {
                        info.mimeType = Intent.normalizeMimeType(contentType);
                    }
                    if (j > 0 && z) {
                        info.setNumPieces(min);
                    }
                    if (httpURLConnection2 != null) {
                        httpURLConnection2.disconnect();
                    }
                }
            } catch (Throwable th) {
                httpURLConnection = httpURLConnection2;
                try {
                    Log.w(TAG, "Metadata probe failed: " + th);
                } finally {
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                    }
                }
            }
        } catch (Throwable th2) {
        }
    }

    private static String fileNameFromUrl(String url) {
        try {
            String lastPathSegment = Uri.parse(url).getLastPathSegment();
            if (!TextUtils.isEmpty(lastPathSegment)) {
                int lastIndexOf = lastPathSegment.lastIndexOf(47);
                if (lastIndexOf >= 0) {
                    lastPathSegment = lastPathSegment.substring(lastIndexOf + 1);
                }
                return !TextUtils.isEmpty(lastPathSegment) ? lastPathSegment : "download";
            }
            return "download";
        } catch (Throwable unused) {
            return "download";
        }
    }

    private String filePath(DownloadInfo info) {
        String uri = info.dirPath == null ? "" : info.dirPath.toString();
        if (!uri.isEmpty() && !uri.endsWith("/")) {
            uri = uri + "/";
        }
        return uri + info.fileName;
    }

    private static long downloaded(InfoAndPieces item) {
        long j;
        if (item.pieces != null) {
            j = 0;
            for (int i = 0; i < item.pieces.size(); i++) {
                j += item.info.getDownloadedBytes(item.pieces.get(i));
            }
        } else {
            j = 0;
        }
        return Math.max(j, 0L);
    }

    private static long speed(InfoAndPieces item) {
        if (item.pieces == null) {
            return 0L;
        }
        long j = 0;
        for (int i = 0; i < item.pieces.size(); i++) {
            long j2 = item.pieces.get(i).speed;
            if (j2 > 0) {
                j += j2;
            }
        }
        return j;
    }

    private static double progress(DownloadInfo info, long downloaded) {
        if (info.totalBytes <= 0) {
            return 0.0d;
        }
        double d = downloaded / info.totalBytes;
        if (d < 0.0d) {
            return 0.0d;
        }
        if (d > 1.0d) {
            return 1.0d;
        }
        return Math.round(d * 10000.0d) / 10000.0d;
    }

    private static String statusName(int statusCode) {
        if (statusCode == 190) {
            return "pending";
        }
        if (statusCode == 200) {
            return "success";
        }
        if (statusCode == 400) {
            return "bad_request";
        }
        if (statusCode == 197) {
            return "paused";
        }
        if (statusCode == 198) {
            return "stopped";
        }
        if (statusCode == 497) {
            return "too_many_redirects";
        }
        if (statusCode != 498) {
            switch (statusCode) {
                case StatusCode.STATUS_RUNNING /* 192 */:
                    return "running";
                case StatusCode.STATUS_FETCH_METADATA /* 193 */:
                    return "fetch_metadata";
                case StatusCode.STATUS_WAITING_TO_RETRY /* 194 */:
                    return "waiting_to_retry";
                case StatusCode.STATUS_WAITING_FOR_NETWORK /* 195 */:
                    return "waiting_for_network";
                default:
                    switch (statusCode) {
                        case StatusCode.STATUS_CANNOT_RESUME /* 489 */:
                            return "cannot_resume";
                        case StatusCode.STATUS_CHECKSUM_ERROR /* 490 */:
                            return "checksum_error";
                        case StatusCode.STATUS_UNKNOWN_ERROR /* 491 */:
                            return "unknown_error";
                        case StatusCode.STATUS_FILE_ERROR /* 492 */:
                            return "file_error";
                        case 493:
                            return "unhandled_redirect";
                        case StatusCode.STATUS_UNHANDLED_HTTP_CODE /* 494 */:
                            return "unhandled_http_code";
                        case StatusCode.STATUS_HTTP_DATA_ERROR /* 495 */:
                            return "http_data_error";
                        default:
                            return EnvironmentCompat.MEDIA_UNKNOWN;
                    }
            }
        }
        return "insufficient_space_error";
    }

    private static Response ok(JSONObject obj) {
        return new Response(200, obj.toString());
    }

    private static Response error(int code, String message) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("ok", false);
            if (message == null) {
                message = "";
            }
            jSONObject.put("error", message);
            return new Response(code, jSONObject.toString());
        } catch (Exception unused) {
            return new Response(code, "{\"ok\":false}");
        }
    }
}
