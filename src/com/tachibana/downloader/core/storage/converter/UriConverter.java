package com.tachibana.downloader.core.storage.converter;

import android.net.Uri;

/* loaded from: classes3.dex */
public class UriConverter {
    public static Uri toUri(String uriStr) {
        return Uri.parse(uriStr);
    }

    public static String fromUri(Uri uri) {
        return uri.toString();
    }
}
