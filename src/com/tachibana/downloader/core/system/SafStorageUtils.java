package com.tachibana.downloader.core.system;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import com.tachibana.downloader.R;
import java.io.File;
import java.util.List;

/* 29: помощники для папки загрузок, выбранной через SAF (ACTION_OPEN_DOCUMENT_TREE). */
public final class SafStorageUtils {
    private SafStorageUtils() {
    }

    public static String rawDownloadDir(Context context) {
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        return defaultSharedPreferences.getString(context.getString(R.string.pref_key_save_downloads_in), "");
    }

    public static boolean hasPersistedPermission(Context context, Uri uri) {
        if (uri == null) {
            return false;
        }
        if (!"content".equals(uri.getScheme())) {
            return true;
        }
        try {
            List<UriPermission> list = context.getContentResolver().getPersistedUriPermissions();
            for (int i = 0; i < list.size(); i++) {
                UriPermission uriPermission = list.get(i);
                if (uriPermission.getUri().equals(uri) && uriPermission.isWritePermission()) {
                    return true;
                }
            }
        } catch (Exception unused) {
        }
        return false;
    }

    public static boolean isUsableDir(Context context, Uri uri) {
        if (uri == null || TextUtils.isEmpty(uri.toString())) {
            return false;
        }
        try {
            String scheme = uri.getScheme();
            if (scheme == null) {
                return false;
            }
            if ("content".equals(scheme)) {
                if (!hasPersistedPermission(context, uri)) {
                    return false;
                }
                androidx.documentfile.provider.DocumentFile tree = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, uri);
                return tree != null && tree.isDirectory() && tree.canWrite();
            }
            if ("file".equals(scheme)) {
                File file = new File(uri.getPath());
                return file.isDirectory() && file.canWrite();
            }
        } catch (Exception unused) {
        }
        return false;
    }

    public static Uri resolveDownloadDir(Context context) {
        String raw = rawDownloadDir(context);
        if (TextUtils.isEmpty(raw)) {
            return null;
        }
        Uri uri = Uri.parse(raw);
        if (!isUsableDir(context, uri)) {
            return null;
        }
        return uri;
    }

    public static String describeDir(Context context, Uri uri) {
        if (uri == null || TextUtils.isEmpty(uri.toString())) {
            return null;
        }
        try {
            if ("content".equals(uri.getScheme())) {
                String id = null;
                try {
                    id = DocumentsContract.getTreeDocumentId(uri);
                } catch (Exception unused) {
                    id = null;
                }
                if (id == null) {
                    id = uri.getLastPathSegment();
                }
                if (id != null) {
                    String volume = "";
                    int i = id.indexOf(58);
                    if (i >= 0) {
                        volume = id.substring(0, i);
                        id = id.substring(i + 1);
                    }
                    id = id.replace("/", " / ");
                    if (TextUtils.isEmpty(id)) {
                        id = "/";
                    }
                    if (!TextUtils.isEmpty(volume) && !"primary".equalsIgnoreCase(volume)) {
                        return volume + ": " + id;
                    }
                    return id;
                }
            }
            return uri.getPath();
        } catch (Exception unused) {
            return uri.toString();
        }
    }
}
