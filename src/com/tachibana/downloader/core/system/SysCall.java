package com.tachibana.downloader.core.system;

import java.io.FileDescriptor;
import java.io.IOException;

/* loaded from: classes3.dex */
interface SysCall {
    long availableBytes(FileDescriptor fd) throws IOException;

    void fallocate(FileDescriptor fd, long length) throws IOException;

    void lseek(FileDescriptor fd, long offset) throws IOException, UnsupportedOperationException;
}
