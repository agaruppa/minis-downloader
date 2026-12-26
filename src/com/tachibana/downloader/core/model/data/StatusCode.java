package com.tachibana.downloader.core.model.data;

/* loaded from: classes3.dex */
public class StatusCode {
    public static final int STATUS_BAD_REQUEST = 400;
    public static final int STATUS_CANNOT_RESUME = 489;
    public static final int STATUS_CHECKSUM_ERROR = 490;
    public static final int STATUS_FETCH_METADATA = 193;
    public static final int STATUS_FILE_ERROR = 492;
    public static final int STATUS_HTTP_DATA_ERROR = 495;
    public static final int STATUS_INSUFFICIENT_SPACE_ERROR = 498;
    public static final int STATUS_PAUSED = 197;
    public static final int STATUS_PENDING = 190;
    public static final int STATUS_REMOVED = 199;
    public static final int STATUS_RUNNING = 192;
    public static final int STATUS_STOPPED = 198;
    public static final int STATUS_SUCCESS = 200;
    public static final int STATUS_TOO_MANY_REDIRECTS = 497;
    public static final int STATUS_UNHANDLED_HTTP_CODE = 494;
    public static final int STATUS_UNHANDLED_REDIRECT = 493;
    public static final int STATUS_UNKNOWN_ERROR = 491;
    public static final int STATUS_WAITING_FOR_NETWORK = 195;
    public static final int STATUS_WAITING_TO_RETRY = 194;

    public static boolean isStatusClientError(int statusCode) {
        return statusCode >= 400 && statusCode < 500;
    }

    public static boolean isStatusCompleted(int statusCode) {
        if (statusCode < 200 || statusCode >= 300) {
            return statusCode >= 400 && statusCode < 600;
        }
        return true;
    }

    public static boolean isStatusError(int statusCode) {
        return statusCode >= 400 && statusCode < 600;
    }

    public static boolean isStatusInformational(int statusCode) {
        return statusCode >= 100 && statusCode < 200;
    }

    public static boolean isStatusServerError(int statusCode) {
        return statusCode >= 500 && statusCode < 600;
    }

    public static boolean isStatusRemoved(int statusCode) {
        return statusCode == STATUS_REMOVED;
    }

    public static boolean isStatusStoppedOrPaused(int statusCode) {
        return statusCode == 197 || statusCode == 198;
    }

    public static boolean isStatusSuccess(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }
}
