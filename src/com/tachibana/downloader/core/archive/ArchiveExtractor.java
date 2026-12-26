package com.tachibana.downloader.core.archive;

import android.net.Uri;
import android.util.Log;
import com.tachibana.downloader.core.exception.UnknownArchiveFormatException;
import com.tachibana.downloader.core.system.FileDescriptorWrapper;
import com.tachibana.downloader.core.system.FileSystemFacade;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.StreamingNotSupportedException;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.sevenz.SevenZFileOptions;
import org.apache.commons.compress.compressors.CompressorException;
import org.apache.commons.compress.compressors.CompressorStreamFactory;

/* loaded from: classes3.dex */
public class ArchiveExtractor {
    private static final int FILE_COPY_BUFFER_SIZE = 31457280;
    private static final int SEVEN_Z_MAX_MEMORY_LIMIT_KB = 10240;
    private static final String TAG = "ArchiveExtractor";
    String fileName;
    private final FileSystemFacade fs;
    String mimeType;
    private final SevenZFileOptions sevenZOptions = new SevenZFileOptions.Builder().withMaxMemoryLimitInKb(10240).withUseDefaultNameForUnnamedEntries(true).withTryToRecoverBrokenArchives(true).build();
    private final FileInputStream source;

    /* JADX INFO: Access modifiers changed from: private */
    interface OnSaveFileEntryListener {
        void save(Uri filePath) throws IOException;
    }

    public ArchiveExtractor(FileSystemFacade fs, FileInputStream source, String fileName, String mimeType) {
        this.fs = fs;
        this.source = source;
        this.fileName = fileName;
        this.mimeType = mimeType;
    }

    public void uncompress(Uri outputDir, boolean extractToSubDir) throws IOException, UnknownArchiveFormatException {
        String str = (extractToSubDir ? getExtractSubDirName(outputDir, this.fileName) : "") + File.separator;
        int ordinal = ArchiveType.getByMimeType(this.mimeType).ordinal();
        if (ordinal != 0) {
            if (ordinal != 1) {
                return;
            }
            uncompress7z(this.source, outputDir, str);
            return;
        }
        BufferedInputStream bufferedInputStream = new BufferedInputStream(this.source);
        try {
            defaultUncompress(bufferedInputStream, outputDir, str);
            bufferedInputStream.close();
        } catch (Throwable th) {
            try {
                bufferedInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:35:0x007a  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x007f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void defaultUncompress(BufferedInputStream bufIs, Uri outputDir, String subDirName) throws IOException, UnknownArchiveFormatException {
        BufferedInputStream bufferedInputStream = null;
        ArchiveInputStream archiveInputStream = null;
        try {
            try {
                bufferedInputStream = new BufferedInputStream(new CompressorStreamFactory().createCompressorInputStream(bufIs));
            } catch (CompressorException unused) {
                bufferedInputStream = null;
            }
            try {
                archiveInputStream = new ArchiveStreamFactory().createArchiveInputStream(bufferedInputStream != null ? bufferedInputStream : bufIs);
            } catch (StreamingNotSupportedException e) {
                Log.e(TAG, "Unable to read format from stream", e);
            } catch (ArchiveException e2) {
                Log.e(TAG, "Unknown archive format", e2);
            }
            if (archiveInputStream == null) {
                throw new UnknownArchiveFormatException();
            }
            final ArchiveInputStream finalArchiveInputStream = archiveInputStream;
            while (true) {
                ArchiveEntry nextEntry = archiveInputStream.getNextEntry();
                if (nextEntry == null) {
                    break;
                }
                if (!archiveInputStream.canReadEntryData(nextEntry)) {
                    Log.e(TAG, "Unable to read archive entry: " + nextEntry.getName());
                } else {
                    uncompressEntry(nextEntry, outputDir, subDirName, new OnSaveFileEntryListener() { // from class: com.tachibana.downloader.core.archive.ArchiveExtractor$$ExternalSyntheticLambda1
                        @Override // com.tachibana.downloader.core.archive.ArchiveExtractor.OnSaveFileEntryListener
                        public final void save(Uri uri) throws IOException {
                            ArchiveExtractor.this.lambda$uncompress7z$1(finalArchiveInputStream, uri);
                        }
                    });
                }
            }
        } finally {
            if (archiveInputStream != null) {
                archiveInputStream.close();
            }
            if (bufferedInputStream != null) {
                bufferedInputStream.close();
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:40:0x005e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void uncompress7z(FileInputStream is, Uri outputDir, String subDirName) throws IOException, UnknownArchiveFormatException {
        SevenZFile sevenZFile = null;
        try {
            FileChannel channel = is.getChannel();
            try {
                try {
                    sevenZFile = new SevenZFile(channel, this.sevenZOptions);
                    while (true) {
                        SevenZArchiveEntry nextEntry = sevenZFile.getNextEntry();
                        if (nextEntry == null) {
                            break;
                        }
                        final InputStream inputStream = sevenZFile.getInputStream(nextEntry);
                        try {
                            uncompressEntry(nextEntry, outputDir, subDirName, new OnSaveFileEntryListener() { // from class: com.tachibana.downloader.core.archive.ArchiveExtractor$$ExternalSyntheticLambda0
                                @Override // com.tachibana.downloader.core.archive.ArchiveExtractor.OnSaveFileEntryListener
                                public final void save(Uri uri) throws IOException {
                                    ArchiveExtractor.this.lambda$uncompress7z$1(inputStream, uri);
                                }
                            });
                        } finally {
                            if (inputStream != null) {
                                inputStream.close();
                            }
                        }
                    }
                } catch (IOException e) {
                    Log.e(TAG, "Unable to read 7z archive", e);
                    throw new UnknownArchiveFormatException();
                }
            } finally {
                if (channel != null) {
                    channel.close();
                }
            }
        } finally {
            if (sevenZFile != null) {
                sevenZFile.close();
            }
        }
    }

    private void uncompressEntry(ArchiveEntry entry, Uri outputDir, String subDirName, OnSaveFileEntryListener listener) throws IOException {
        String name = entry.getName();
        if (name == null) {
            name = File.separator + this.fs.buildValidFatFilename(null);
        }
        String str = subDirName + name;
        if (entry.isDirectory() || str.endsWith(File.separator)) {
            this.fs.mkdirs(outputDir, str);
            return;
        }
        Uri createFile = this.fs.createFile(str, outputDir, true);
        if (createFile == null) {
            throw new FileNotFoundException(str);
        }
        listener.save(createFile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: saveStream, reason: merged with bridge method [inline-methods] and merged with bridge method [inline-methods] */
    public void lambda$uncompress7z$1(InputStream is, Uri filePath) throws IOException {
        FileDescriptorWrapper fd = this.fs.getFD(filePath);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(fd.open("rw"));
            try {
                this.fs.copy(is, fileOutputStream, FILE_COPY_BUFFER_SIZE);
            } finally {
                fileOutputStream.close();
            }
            if (fd != null) {
                fd.close();
            }
        } catch (Throwable th) {
            if (fd != null) {
                try {
                    fd.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private void copyToTmpFile(InputStream is, File tmpFile) throws IOException {
        FileOutputStream fileOutputStream = new FileOutputStream(tmpFile);
        try {
            this.fs.copy(is, fileOutputStream, FILE_COPY_BUFFER_SIZE);
            fileOutputStream.close();
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private String getExtractSubDirName(Uri dirPath, String fileName) {
        String nameWithoutExtension = this.fs.getNameWithoutExtension(fileName);
        return nameWithoutExtension.equals(fileName) ? this.fs.makeFilename(dirPath, fileName) : nameWithoutExtension;
    }

    private enum ArchiveType {
        other,
        sevenZ;

        static ArchiveType getByMimeType(String mimeType) {
            mimeType.hashCode();
            if (mimeType.equals("application/x-7z-compressed")) {
                return sevenZ;
            }
            return other;
        }
    }
}
