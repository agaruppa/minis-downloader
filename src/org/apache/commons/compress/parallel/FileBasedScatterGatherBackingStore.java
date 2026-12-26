package org.apache.commons.compress.parallel;

import com.google.common.io.MoreFiles$$ExternalSyntheticApiModelOutline0;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;

/* loaded from: classes3.dex */
public class FileBasedScatterGatherBackingStore implements ScatterGatherBackingStore {
    private boolean closed;
    private final OutputStream outputStream;
    private final Path target;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public FileBasedScatterGatherBackingStore(File file) throws FileNotFoundException {
        this(r1);
        Path path;
        path = file.toPath();
    }

    public FileBasedScatterGatherBackingStore(Path path) throws FileNotFoundException {
        OutputStream newOutputStream;
        this.target = path;
        try {
            newOutputStream = Files.newOutputStream(path, new OpenOption[0]);
            this.outputStream = newOutputStream;
        } catch (FileNotFoundException e) {
            throw e;
        } catch (IOException e2) {
            throw MoreFiles$$ExternalSyntheticApiModelOutline0.m(e2);
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        try {
            closeForWriting();
        } finally {
            Files.deleteIfExists(this.target);
        }
    }

    @Override // org.apache.commons.compress.parallel.ScatterGatherBackingStore
    public void closeForWriting() throws IOException {
        if (this.closed) {
            return;
        }
        this.outputStream.close();
        this.closed = true;
    }

    @Override // org.apache.commons.compress.parallel.ScatterGatherBackingStore
    public InputStream getInputStream() throws IOException {
        InputStream newInputStream;
        newInputStream = Files.newInputStream(this.target, new OpenOption[0]);
        return newInputStream;
    }

    @Override // org.apache.commons.compress.parallel.ScatterGatherBackingStore
    public void writeOut(byte[] bArr, int i, int i2) throws IOException {
        this.outputStream.write(bArr, i, i2);
    }
}
