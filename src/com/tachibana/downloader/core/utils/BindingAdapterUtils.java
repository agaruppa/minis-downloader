package com.tachibana.downloader.core.utils;

import android.content.Context;
import android.text.format.Formatter;
import android.widget.TextView;
import com.tachibana.downloader.R;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes3.dex */
public class BindingAdapterUtils {
    public static void formatFileSize(TextView view, long fileSize, String formatFileSize) {
        String fileSize2 = getFileSize(view.getContext(), fileSize);
        if (formatFileSize != null) {
            fileSize2 = String.format(formatFileSize, fileSize2);
        }
        view.setText(fileSize2);
    }

    public static void formatDate(TextView view, long date) {
        view.setText(SimpleDateFormat.getDateTimeInstance().format(new Date(date)));
    }

    public static String getFileSize(Context context, long fileSize) {
        if (fileSize >= 0) {
            return Formatter.formatFileSize(context, fileSize);
        }
        return context.getString(R.string.not_available);
    }

    public static int getProgress(long downloaded, long total) {
        if (total == 0) {
            return 0;
        }
        return (int) ((downloaded * 100) / total);
    }

    public static String formatProgress(Context context, long downloaded, long total, String fmt) {
        return String.format(fmt, getFileSize(context, downloaded), getFileSize(context, total), Integer.valueOf(getProgress(downloaded, total)));
    }
}
