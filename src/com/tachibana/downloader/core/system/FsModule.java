package com.tachibana.downloader.core.system;

import android.net.Uri;
import java.io.FileNotFoundException;
import java.io.IOException;

/* loaded from: classes3.dex */
interface FsModule {
    boolean delete(Uri filePath) throws FileNotFoundException;

    boolean exists(Uri filePath);

    long getDirAvailableBytes(Uri dir) throws IOException;

    String getDirName(Uri dir);

    String getDirPath(Uri dir);

    long getFileSize(Uri filePath);

    Uri getFileUri(Uri dir, String fileName, boolean create) throws IOException;

    Uri getFileUri(String relativePath, Uri dir, boolean create) throws IOException;

    String getName(Uri filePath);

    boolean mkdirs(Uri dir, String relativePath);

    FileDescriptorWrapper openFD(Uri path);

    void takePermissions(Uri path);
}
