package org.apache.commons.compress.archivers.zip;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import kotlin.UByte$$ExternalSyntheticBackport0;
import org.apache.commons.compress.utils.FileNameUtils;

/* loaded from: classes3.dex */
class ZipSplitOutputStream extends OutputStream {
    private static final long ZIP_SEGMENT_MAX_SIZE = 4294967295L;
    private static final long ZIP_SEGMENT_MIN_SIZE = 65536;
    private long currentSplitSegmentBytesWritten;
    private int currentSplitSegmentIndex;
    private boolean finished;
    private OutputStream outputStream;
    private final byte[] singleByte;
    private final long splitSize;
    private Path zipFile;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public ZipSplitOutputStream(File file, long j) throws IllegalArgumentException, IOException {
        this(r1, j);
        Path path;
        path = file.toPath();
    }

    public ZipSplitOutputStream(Path path, long j) throws IllegalArgumentException, IOException {
        OutputStream newOutputStream;
        this.singleByte = new byte[1];
        if (j < ZIP_SEGMENT_MIN_SIZE || j > ZIP_SEGMENT_MAX_SIZE) {
            throw new IllegalArgumentException("Zip split segment size should between 64K and 4,294,967,295");
        }
        this.zipFile = path;
        this.splitSize = j;
        newOutputStream = Files.newOutputStream(path, new OpenOption[0]);
        this.outputStream = newOutputStream;
        writeZipSplitSignature();
    }

    @Override // java.io.OutputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        if (this.finished) {
            return;
        }
        finish();
    }

    private Path createNewSplitSegmentFile(Integer num) throws IOException {
        String str;
        Path parent;
        String str2;
        FileSystem fileSystem;
        Path path;
        boolean exists;
        Path absolutePath;
        int intValue = num == null ? this.currentSplitSegmentIndex + 2 : num.intValue();
        String baseName = FileNameUtils.getBaseName(this.zipFile);
        if (intValue <= 9) {
            str = ".z0" + intValue;
        } else {
            str = ".z" + intValue;
        }
        parent = this.zipFile.getParent();
        if (UByte$$ExternalSyntheticBackport0.m$1(parent)) {
            absolutePath = parent.toAbsolutePath();
            str2 = absolutePath.toString();
        } else {
            str2 = ".";
        }
        fileSystem = this.zipFile.getFileSystem();
        path = fileSystem.getPath(str2, baseName + str);
        exists = Files.exists(path, new LinkOption[0]);
        if (!exists) {
            return path;
        }
        throw new IOException("split ZIP segment " + baseName + str + " already exists");
    }

    private void finish() throws IOException {
        Path resolveSibling;
        StandardCopyOption standardCopyOption;
        if (this.finished) {
            throw new IOException("This archive has already been finished");
        }
        String baseName = FileNameUtils.getBaseName(this.zipFile);
        this.outputStream.close();
        Path path = this.zipFile;
        resolveSibling = path.resolveSibling(baseName + ".zip");
        standardCopyOption = StandardCopyOption.ATOMIC_MOVE;
        Files.move(path, resolveSibling, standardCopyOption);
        this.finished = true;
    }

    public long getCurrentSplitSegmentBytesWritten() {
        return this.currentSplitSegmentBytesWritten;
    }

    public int getCurrentSplitSegmentIndex() {
        return this.currentSplitSegmentIndex;
    }

    private void openNewSplitSegment() throws IOException {
        OutputStream newOutputStream;
        StandardCopyOption standardCopyOption;
        if (this.currentSplitSegmentIndex == 0) {
            this.outputStream.close();
            Path createNewSplitSegmentFile = createNewSplitSegmentFile(1);
            Path path = this.zipFile;
            standardCopyOption = StandardCopyOption.ATOMIC_MOVE;
            Files.move(path, createNewSplitSegmentFile, standardCopyOption);
        }
        Path createNewSplitSegmentFile2 = createNewSplitSegmentFile(null);
        this.outputStream.close();
        newOutputStream = Files.newOutputStream(createNewSplitSegmentFile2, new OpenOption[0]);
        this.outputStream = newOutputStream;
        this.currentSplitSegmentBytesWritten = 0L;
        this.zipFile = createNewSplitSegmentFile2;
        this.currentSplitSegmentIndex++;
    }

    public void prepareToWriteUnsplittableContent(long j) throws IllegalArgumentException, IOException {
        long j2 = this.splitSize;
        if (j > j2) {
            throw new IllegalArgumentException("The unsplittable content size is bigger than the split segment size");
        }
        if (j2 - this.currentSplitSegmentBytesWritten < j) {
            openNewSplitSegment();
        }
    }

    @Override // java.io.OutputStream
    public void write(byte[] bArr) throws IOException {
        write(bArr, 0, bArr.length);
    }

    @Override // java.io.OutputStream
    public void write(byte[] bArr, int i, int i2) throws IOException {
        if (i2 <= 0) {
            return;
        }
        long j = this.currentSplitSegmentBytesWritten;
        long j2 = this.splitSize;
        if (j >= j2) {
            openNewSplitSegment();
            write(bArr, i, i2);
            return;
        }
        long j3 = i2;
        if (j + j3 > j2) {
            int i3 = ((int) j2) - ((int) j);
            write(bArr, i, i3);
            openNewSplitSegment();
            write(bArr, i + i3, i2 - i3);
            return;
        }
        this.outputStream.write(bArr, i, i2);
        this.currentSplitSegmentBytesWritten += j3;
    }

    @Override // java.io.OutputStream
    public void write(int i) throws IOException {
        byte[] bArr = this.singleByte;
        bArr[0] = (byte) (i & 255);
        write(bArr);
    }

    private void writeZipSplitSignature() throws IOException {
        this.outputStream.write(ZipArchiveOutputStream.DD_SIG);
        this.currentSplitSegmentBytesWritten += ZipArchiveOutputStream.DD_SIG.length;
    }
}
