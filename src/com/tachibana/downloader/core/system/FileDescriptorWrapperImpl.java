package com.tachibana.downloader.core.system;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.IOException;

/* loaded from: classes3.dex */
class FileDescriptorWrapperImpl implements FileDescriptorWrapper {
    private final ContentResolver contentResolver;
    private final Uri path;
    private ParcelFileDescriptor pfd;

    public FileDescriptorWrapperImpl(Context appContext, Uri path) {
        this.contentResolver = appContext.getContentResolver();
        this.path = path;
    }

    @Override // com.tachibana.downloader.core.system.FileDescriptorWrapper
    public FileDescriptor open(String mode) throws FileNotFoundException {
        ParcelFileDescriptor openFileDescriptor = this.contentResolver.openFileDescriptor(this.path, mode);
        this.pfd = openFileDescriptor;
        if (openFileDescriptor == null) {
            return null;
        }
        return openFileDescriptor.getFileDescriptor();
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        ParcelFileDescriptor parcelFileDescriptor = this.pfd;
        if (parcelFileDescriptor != null) {
            parcelFileDescriptor.close();
        }
    }
}
