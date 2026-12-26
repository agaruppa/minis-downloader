package com.tachibana.downloader.core.exception;

/* loaded from: classes3.dex */
public class NormalizeUrlException extends Exception {
    public NormalizeUrlException(String message, Exception e) {
        super(message);
        initCause(e);
    }

    public NormalizeUrlException(String message) {
        super(message);
    }
}
