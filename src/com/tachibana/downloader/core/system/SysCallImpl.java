package com.tachibana.downloader.core.system;

import android.system.Os;
import android.system.OsConstants;
import android.system.StructStatVfs;
import java.io.FileDescriptor;
import java.io.IOException;

/* loaded from: classes3.dex */
class SysCallImpl implements SysCall {
    SysCallImpl() {
    }

    @Override // com.tachibana.downloader.core.system.SysCall
    public void lseek(FileDescriptor fd, long offset) throws IOException, UnsupportedOperationException {
        try {
            Os.lseek(fd, offset, OsConstants.SEEK_SET);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override // com.tachibana.downloader.core.system.SysCall
    public void fallocate(FileDescriptor fd, long length) throws IOException {
        try {
            try {
                long j = length - Os.fstat(fd).st_size;
                long availableBytes = availableBytes(fd);
                if (availableBytes < j) {
                    throw new IOException("Not enough free space; " + j + " requested, " + availableBytes + " available");
                }
                Os.posix_fallocate(fd, 0L, length);
            } catch (Exception e) {
                throw new IOException(e);
            }
        } catch (Exception unused) {
            try {
                Os.ftruncate(fd, length);
            } catch (Exception e2) {
                throw new IOException(e2);
            }
        }
    }

    @Override // com.tachibana.downloader.core.system.SysCall
    public long availableBytes(FileDescriptor fd) throws IOException {
        try {
            StructStatVfs fstatvfs = Os.fstatvfs(fd);
            return fstatvfs.f_bavail * fstatvfs.f_bsize;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}
