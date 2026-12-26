package org.apache.commons.compress.archivers.examples;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Enumeration;
import java.util.Iterator;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarFile;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.utils.IOUtils;

/* loaded from: classes3.dex */
public class Expander {

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    interface ArchiveEntryBiConsumer<T extends ArchiveEntry> {
        void accept(T t, OutputStream outputStream) throws IOException;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    interface ArchiveEntrySupplier<T extends ArchiveEntry> {
        T get() throws IOException;
    }

    private <T extends ArchiveEntry> void expand(ArchiveEntrySupplier<T> archiveEntrySupplier, ArchiveEntryBiConsumer<T> archiveEntryBiConsumer, Path path) throws IOException {
        OutputStream newOutputStream;
        boolean isDirectory;
        Path createDirectories;
        boolean isDirectory2;
        Path createDirectories2;
        Path normalize;
        boolean startsWith;
        boolean isSameFile;
        boolean z = path == null;
        Path normalize2 = z ? null : path.normalize();
        T t = archiveEntrySupplier.get();
        while (t != null) {
            Path resolve = z ? null : path.resolve(t.getName());
            if (!z) {
                normalize = resolve.normalize();
                startsWith = normalize.startsWith(normalize2);
                if (!startsWith) {
                    isSameFile = Files.isSameFile(path, resolve);
                    if (!isSameFile) {
                        throw new IOException("Expanding " + t.getName() + " would create file outside of " + path);
                    }
                }
            }
            if (!t.isDirectory()) {
                Path parent = z ? null : resolve.getParent();
                if (!z) {
                    isDirectory = Files.isDirectory(parent, new LinkOption[0]);
                    if (!isDirectory) {
                        createDirectories = Files.createDirectories(parent, new FileAttribute[0]);
                        if (createDirectories == null) {
                            throw new IOException("Failed to create directory " + parent);
                        }
                    }
                }
                if (z) {
                    archiveEntryBiConsumer.accept(t, null);
                } else {
                    newOutputStream = Files.newOutputStream(resolve, new OpenOption[0]);
                    try {
                        archiveEntryBiConsumer.accept(t, newOutputStream);
                        if (newOutputStream != null) {
                            newOutputStream.close();
                        }
                    } finally {
                    }
                }
            } else if (z) {
                continue;
            } else {
                isDirectory2 = Files.isDirectory(resolve, new LinkOption[0]);
                if (isDirectory2) {
                    continue;
                } else {
                    createDirectories2 = Files.createDirectories(resolve, new FileAttribute[0]);
                    if (createDirectories2 == null) {
                        throw new IOException("Failed to create directory " + resolve);
                    }
                }
            }
            t = archiveEntrySupplier.get();
        }
    }

    public void expand(ArchiveInputStream archiveInputStream, File file) throws IOException {
        expand(archiveInputStream, toPath(file));
    }

    public void expand(final ArchiveInputStream archiveInputStream, Path path) throws IOException {
        expand(new ArchiveEntrySupplier() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda5
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntrySupplier
            public final ArchiveEntry get() {
                return Expander.lambda$expand$0(ArchiveInputStream.this);
            }
        }, new ArchiveEntryBiConsumer() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda6
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntryBiConsumer
            public final void accept(ArchiveEntry archiveEntry, OutputStream outputStream) {
                IOUtils.copy(ArchiveInputStream.this, outputStream);
            }
        }, path);
    }

    static /* synthetic */ ArchiveEntry lambda$expand$0(ArchiveInputStream archiveInputStream) throws IOException {
        ArchiveEntry nextEntry = archiveInputStream.getNextEntry();
        while (nextEntry != null && !archiveInputStream.canReadEntryData(nextEntry)) {
            nextEntry = archiveInputStream.getNextEntry();
        }
        return nextEntry;
    }

    public void expand(File file, File file2) throws IOException, ArchiveException {
        Path path;
        path = file.toPath();
        expand(path, toPath(file2));
    }

    @Deprecated
    public void expand(InputStream inputStream, File file) throws IOException, ArchiveException {
        expand(inputStream, file, CloseableConsumer.NULL_CONSUMER);
    }

    public void expand(InputStream inputStream, File file, CloseableConsumer closeableConsumer) throws IOException, ArchiveException {
        CloseableConsumerAdapter closeableConsumerAdapter = new CloseableConsumerAdapter(closeableConsumer);
        try {
            expand((ArchiveInputStream) closeableConsumerAdapter.track(ArchiveStreamFactory.DEFAULT.createArchiveInputStream(inputStream)), file);
            closeableConsumerAdapter.close();
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                try {
                    closeableConsumerAdapter.close();
                } catch (Throwable th3) {
                    th3.addSuppressed(th3);
                }
                throw th2;
            }
        }
    }

    public void expand(Path path, Path path2) throws IOException, ArchiveException {
        InputStream newInputStream;
        newInputStream = Files.newInputStream(path, new OpenOption[0]);
        BufferedInputStream bufferedInputStream = new BufferedInputStream(newInputStream);
        try {
            String detect = ArchiveStreamFactory.detect(bufferedInputStream);
            bufferedInputStream.close();
            expand(detect, path, path2);
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                try {
                    bufferedInputStream.close();
                } catch (Throwable th3) {
                    th3.addSuppressed(th3);
                }
                throw th2;
            }
        }
    }

    public void expand(SevenZFile sevenZFile, File file) throws IOException {
        expand(sevenZFile, toPath(file));
    }

    public void expand(final SevenZFile sevenZFile, Path path) throws IOException {
        sevenZFile.getClass();
        expand(new ArchiveEntrySupplier() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda1
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntrySupplier
            public final ArchiveEntry get() {
                return SevenZFile.this.getNextEntry();
            }
        }, new ArchiveEntryBiConsumer() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda2
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntryBiConsumer
            public final void accept(ArchiveEntry archiveEntry, OutputStream outputStream) {
                Expander.lambda$expand$2(SevenZFile.this, (SevenZArchiveEntry) archiveEntry, outputStream);
            }
        }, path);
    }

    static /* synthetic */ void lambda$expand$2(SevenZFile sevenZFile, SevenZArchiveEntry sevenZArchiveEntry, OutputStream outputStream) throws IOException {
        byte[] bArr = new byte[8192];
        while (true) {
            int read = sevenZFile.read(bArr);
            if (-1 == read) {
                return;
            }
            if (outputStream != null) {
                outputStream.write(bArr, 0, read);
            }
        }
    }

    public void expand(String str, File file, File file2) throws IOException, ArchiveException {
        Path path;
        path = file.toPath();
        expand(str, path, toPath(file2));
    }

    @Deprecated
    public void expand(String str, InputStream inputStream, File file) throws IOException, ArchiveException {
        expand(str, inputStream, file, CloseableConsumer.NULL_CONSUMER);
    }

    public void expand(String str, InputStream inputStream, File file, CloseableConsumer closeableConsumer) throws IOException, ArchiveException {
        expand(str, inputStream, toPath(file), closeableConsumer);
    }

    public void expand(String str, InputStream inputStream, Path path, CloseableConsumer closeableConsumer) throws IOException, ArchiveException {
        CloseableConsumerAdapter closeableConsumerAdapter = new CloseableConsumerAdapter(closeableConsumer);
        try {
            expand((ArchiveInputStream) closeableConsumerAdapter.track(ArchiveStreamFactory.DEFAULT.createArchiveInputStream(str, inputStream)), path);
            closeableConsumerAdapter.close();
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                try {
                    closeableConsumerAdapter.close();
                } catch (Throwable th3) {
                    th3.addSuppressed(th3);
                }
                throw th2;
            }
        }
    }

    public void expand(String str, Path path, Path path2) throws IOException, ArchiveException {
        InputStream newInputStream;
        StandardOpenOption standardOpenOption;
        FileChannel open;
        if (prefersSeekableByteChannel(str)) {
            standardOpenOption = StandardOpenOption.READ;
            open = FileChannel.open(path, standardOpenOption);
            try {
                expand(str, open, path2, CloseableConsumer.CLOSING_CONSUMER);
                if (open != null) {
                    open.close();
                    return;
                }
                return;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    if (open != null) {
                        try {
                            open.close();
                        } catch (Throwable th3) {
                            th3.addSuppressed(th3);
                        }
                    }
                    throw th2;
                }
            }
        }
        newInputStream = Files.newInputStream(path, new OpenOption[0]);
        BufferedInputStream bufferedInputStream = new BufferedInputStream(newInputStream);
        try {
            expand(str, bufferedInputStream, path2, CloseableConsumer.CLOSING_CONSUMER);
            bufferedInputStream.close();
        } catch (Throwable th4) {
            try {
                throw th4;
            } catch (Throwable th5) {
                try {
                    bufferedInputStream.close();
                } catch (Throwable th6) {
                    th4.addSuppressed(th6);
                }
                throw th5;
            }
        }
    }

    @Deprecated
    public void expand(String str, SeekableByteChannel seekableByteChannel, File file) throws IOException, ArchiveException {
        expand(str, seekableByteChannel, file, CloseableConsumer.NULL_CONSUMER);
    }

    public void expand(String str, SeekableByteChannel seekableByteChannel, File file, CloseableConsumer closeableConsumer) throws IOException, ArchiveException {
        expand(str, seekableByteChannel, toPath(file), closeableConsumer);
    }

    public void expand(String str, SeekableByteChannel seekableByteChannel, Path path, CloseableConsumer closeableConsumer) throws IOException, ArchiveException {
        CloseableConsumerAdapter closeableConsumerAdapter = new CloseableConsumerAdapter(closeableConsumer);
        try {
            if (!prefersSeekableByteChannel(str)) {
                expand(str, (InputStream) closeableConsumerAdapter.track(Channels.newInputStream(seekableByteChannel)), path, CloseableConsumer.NULL_CONSUMER);
            } else if (ArchiveStreamFactory.TAR.equalsIgnoreCase(str)) {
                expand((TarFile) closeableConsumerAdapter.track(new TarFile(seekableByteChannel)), path);
            } else if (ArchiveStreamFactory.ZIP.equalsIgnoreCase(str)) {
                expand((ZipFile) closeableConsumerAdapter.track(new ZipFile(seekableByteChannel)), path);
            } else if (ArchiveStreamFactory.SEVEN_Z.equalsIgnoreCase(str)) {
                expand((SevenZFile) closeableConsumerAdapter.track(new SevenZFile(seekableByteChannel)), path);
            } else {
                throw new ArchiveException("Don't know how to handle format " + str);
            }
            closeableConsumerAdapter.close();
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                try {
                    closeableConsumerAdapter.close();
                } catch (Throwable th3) {
                    th3.addSuppressed(th3);
                }
                throw th2;
            }
        }
    }

    public void expand(TarFile tarFile, File file) throws IOException {
        expand(tarFile, toPath(file));
    }

    public void expand(final TarFile tarFile, Path path) throws IOException {
        final Iterator<TarArchiveEntry> it = tarFile.getEntries().iterator();
        expand(new ArchiveEntrySupplier() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda3
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntrySupplier
            public final ArchiveEntry get() {
                return Expander.lambda$expand$3(it);
            }
        }, new ArchiveEntryBiConsumer() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda4
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntryBiConsumer
            public final void accept(ArchiveEntry archiveEntry, OutputStream outputStream) {
                Expander.lambda$expand$4(TarFile.this, (TarArchiveEntry) archiveEntry, outputStream);
            }
        }, path);
    }

    static /* synthetic */ TarArchiveEntry lambda$expand$3(Iterator it) throws IOException {
        if (it.hasNext()) {
            return (TarArchiveEntry) it.next();
        }
        return null;
    }

    static /* synthetic */ void lambda$expand$4(TarFile tarFile, TarArchiveEntry tarArchiveEntry, OutputStream outputStream) throws IOException {
        InputStream inputStream = tarFile.getInputStream(tarArchiveEntry);
        try {
            IOUtils.copy(inputStream, outputStream);
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th3) {
                        th3.addSuppressed(th3);
                    }
                }
                throw th2;
            }
        }
    }

    public void expand(ZipFile zipFile, File file) throws IOException {
        expand(zipFile, toPath(file));
    }

    public void expand(final ZipFile zipFile, Path path) throws IOException {
        final Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
        expand(new ArchiveEntrySupplier() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda7
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntrySupplier
            public final ArchiveEntry get() {
                return Expander.lambda$expand$5(entries, zipFile);
            }
        }, new ArchiveEntryBiConsumer() { // from class: org.apache.commons.compress.archivers.examples.Expander$$ExternalSyntheticLambda8
            @Override // org.apache.commons.compress.archivers.examples.Expander.ArchiveEntryBiConsumer
            public final void accept(ArchiveEntry archiveEntry, OutputStream outputStream) {
                Expander.lambda$expand$6(ZipFile.this, (ZipArchiveEntry) archiveEntry, outputStream);
            }
        }, path);
    }

    /* JADX WARN: Code restructure failed: missing block: B:21:0x000f, code lost:
    
        r0 = null;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static /* synthetic */ ZipArchiveEntry lambda$expand$5(Enumeration enumeration, ZipFile zipFile) throws IOException {
        ZipArchiveEntry zipArchiveEntry;
        if (enumeration.hasMoreElements()) {
            zipArchiveEntry = (ZipArchiveEntry) enumeration.nextElement();
            while (zipArchiveEntry != null && !zipFile.canReadEntryData(zipArchiveEntry)) {
                if (enumeration.hasMoreElements()) {
                    zipArchiveEntry = (ZipArchiveEntry) enumeration.nextElement();
                }
            }
            return zipArchiveEntry;
        }
        zipArchiveEntry = null;
    }

    static /* synthetic */ void lambda$expand$6(ZipFile zipFile, ZipArchiveEntry zipArchiveEntry, OutputStream outputStream) throws IOException {
        InputStream inputStream = zipFile.getInputStream(zipArchiveEntry);
        try {
            IOUtils.copy(inputStream, outputStream);
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th3) {
                        th3.addSuppressed(th3);
                    }
                }
                throw th2;
            }
        }
    }

    private boolean prefersSeekableByteChannel(String str) {
        return ArchiveStreamFactory.TAR.equalsIgnoreCase(str) || ArchiveStreamFactory.ZIP.equalsIgnoreCase(str) || ArchiveStreamFactory.SEVEN_Z.equalsIgnoreCase(str);
    }

    private Path toPath(File file) {
        Path path;
        if (file == null) {
            return null;
        }
        path = file.toPath();
        return path;
    }
}
