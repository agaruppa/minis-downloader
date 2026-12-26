package com.tachibana.downloader.core.system;

import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.system.Os;
import android.system.StructStatVfs;
import com.tachibana.downloader.core.system.SafFileSystem;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.IOException;

/* loaded from: classes3.dex */
class SafFsModule implements FsModule {
    private final Context appContext;

    public SafFsModule(Context appContext) {
        this.appContext = appContext;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public String getName(Uri filePath) {
        SafFileSystem.Stat stat = SafFileSystem.getInstance(this.appContext).stat(filePath);
        if (stat == null) {
            return null;
        }
        return stat.name;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public String getDirName(Uri dir) {
        SafFileSystem.Stat statSafRoot = SafFileSystem.getInstance(this.appContext).statSafRoot(dir);
        return (statSafRoot == null || statSafRoot.name == null) ? dir.getPath() : statSafRoot.name;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public Uri getFileUri(Uri dir, String fileName, boolean create) {
        return SafFileSystem.getInstance(this.appContext).getFileUri(dir, fileName, create);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public Uri getFileUri(String relativePath, Uri dir, boolean create) {
        return SafFileSystem.getInstance(this.appContext).getFileUri(new SafFileSystem.FakePath(dir, relativePath), create);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public boolean delete(Uri filePath) throws FileNotFoundException {
        return SafFileSystem.getInstance(this.appContext).delete(filePath);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public boolean exists(Uri filePath) {
        return SafFileSystem.getInstance(this.appContext).exists(filePath);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public FileDescriptorWrapper openFD(Uri path) {
        return new FileDescriptorWrapperImpl(this.appContext, path);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public long getDirAvailableBytes(Uri dir) throws IOException {
        ParcelFileDescriptor openFileDescriptor = this.appContext.getContentResolver().openFileDescriptor(SafFileSystem.getInstance(this.appContext).makeSafRootDir(dir), "r");
        if (openFileDescriptor == null) {
            if (openFileDescriptor != null) {
                openFileDescriptor.close();
            }
            return -1L;
        }
        try {
            long availableBytes = getAvailableBytes(openFileDescriptor.getFileDescriptor());
            if (openFileDescriptor != null) {
                openFileDescriptor.close();
            }
            return availableBytes;
        } catch (Throwable th) {
            if (openFileDescriptor != null) {
                try {
                    openFileDescriptor.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public long getFileSize(Uri filePath) {
        SafFileSystem.Stat stat = SafFileSystem.getInstance(this.appContext).stat(filePath);
        if (stat == null) {
            return -1L;
        }
        return stat.length;
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public void takePermissions(Uri path) {
        this.appContext.getContentResolver().takePersistableUriPermission(path, 3);
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public String getDirPath(Uri dir) {
        SafFileSystem.Stat statSafRoot = SafFileSystem.getInstance(this.appContext).statSafRoot(dir);
        return (statSafRoot == null || statSafRoot.name == null) ? dir.getPath() : statSafRoot.name;
    }

    private long getAvailableBytes(FileDescriptor fd) throws IOException {
        try {
            StructStatVfs fstatvfs = Os.fstatvfs(fd);
            return fstatvfs.f_bavail * fstatvfs.f_bsize;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override // com.tachibana.downloader.core.system.FsModule
    public boolean mkdirs(Uri dir, String relativePath) {
        return SafFileSystem.getInstance(this.appContext).mkdirs(new SafFileSystem.FakePath(dir, relativePath));
    }
}
