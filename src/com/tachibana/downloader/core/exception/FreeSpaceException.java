package com.tachibana.downloader.core.exception;

/* loaded from: classes3.dex */
public class FreeSpaceException extends Exception {
    public FreeSpaceException() {
    }

    public FreeSpaceException(String message) {
        super(message);
    }

    public FreeSpaceException(Exception e) {
        super(e.getMessage());
        super.setStackTrace(e.getStackTrace());
    }
}
