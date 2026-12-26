package com.tachibana.downloader.core.model;

import com.tachibana.downloader.core.model.data.StatusCode;

/* loaded from: classes3.dex */
class StopRequest {
    private final int finalStatus;
    private String message;
    private Throwable t;

    public StopRequest(int finalStatus) {
        this.finalStatus = finalStatus;
    }

    public StopRequest(int finalStatus, String message) {
        this.message = message;
        this.finalStatus = finalStatus;
    }

    public StopRequest(int finalStatus, Throwable t) {
        this(finalStatus, t.getMessage());
        this.t = t;
    }

    public StopRequest(int finalStatus, String message, Throwable t) {
        this(finalStatus, message);
        this.t = t;
    }

    public int getFinalStatus() {
        return this.finalStatus;
    }

    public String getMessage() {
        return this.message;
    }

    public Throwable getException() {
        return this.t;
    }

    public static StopRequest getUnhandledHttpError(int code, String message) {
        String str = "Unhandled HTTP response: " + code + " " + message;
        if (code >= 400 && code < 600) {
            return new StopRequest(code, str);
        }
        if (code >= 300 && code < 400) {
            return new StopRequest(493, str);
        }
        return new StopRequest(StatusCode.STATUS_UNHANDLED_HTTP_CODE, str);
    }

    public String toString() {
        return "StopRequest{message='" + this.message + "', finalStatus=" + this.finalStatus + ", t=" + this.t + '}';
    }
}
