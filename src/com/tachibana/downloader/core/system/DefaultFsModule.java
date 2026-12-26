package com.tachibana.downloader.core.system;

import android.content.Context;
import android.net.Uri;
import android.os.StatFs;
import java.io.File;
import java.io.IOException;

/* loaded from: classes3.dex */
class DefaultFsModule implements FsModule {
    private final Context appContext;

    @Override // com.tachibana.downloader.core.system.FsModule
    public void takePermissions(Uri path) {
    }

    public DefaultFsModule(Context appContext) {
        this.appContext = appContext;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public String getName(Uri filePath) {
        return new File(filePath.getPath()).getName();
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public String getDirName(Uri dir) {
        return dir.getPath();
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public Uri getFileUri(Uri dir, String fileName, boolean create) throws IOException {
        File file = new File(dir.getPath());
        File file2 = new File(file, fileName);
        if (create) {
            file.mkdirs();
            file2.createNewFile();
        }
        if (file2.exists()) {
            return Uri.fromFile(file2);
        }
        return null;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public Uri getFileUri(String relativePath, Uri dir, boolean create) throws IOException {
        int i;
        if (!relativePath.startsWith(File.separator)) {
            relativePath = File.separator + relativePath;
        }
        int lastIndexOf = relativePath.lastIndexOf(File.separator);
        if (lastIndexOf >= 0 && (i = lastIndexOf + 1) <= relativePath.length()) {
            String substring = relativePath.substring(i);
            File file = new File(dir.getPath() + relativePath.substring(0, lastIndexOf));
            File file2 = new File(file, substring);
            if (create) {
                file.mkdirs();
                file2.createNewFile();
            }
            if (file2.exists()) {
                return Uri.fromFile(file2);
            }
        }
        return null;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public boolean delete(Uri filePath) {
        return new File(filePath.getPath()).delete();
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public boolean exists(Uri filePath) {
        return new File(filePath.getPath()).exists();
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public FileDescriptorWrapper openFD(Uri path) {
        return new FileDescriptorWrapperImpl(this.appContext, path);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public long getDirAvailableBytes(Uri dir) {
        try {
            return new File(dir.getPath()).getUsableSpace();
        } catch (Exception unused) {
            return new StatFs(dir.getPath()).getAvailableBytes();
        }
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public long getFileSize(Uri filePath) {
        return new File(filePath.getPath()).length();
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public String getDirPath(Uri dir) {
        return dir.getPath();
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public boolean mkdirs(Uri dir, String relativePath) {
        return new File(dir.getPath(), relativePath).mkdirs();
    }
}
