package com.tachibana.downloader.core.system;

import android.net.Uri;
import com.tachibana.downloader.core.exception.FileAlreadyExistsException;
import java.io.Closeable;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes3.dex */
public interface FileSystemFacade {
    void allocate(FileDescriptor fd, long length) throws IOException;

    String appendExtension(String fileName, String mimeType);

    String buildValidFatFilename(String name);

    void closeQuietly(Closeable closeable);

    long copy(final InputStream input, final OutputStream output) throws IOException;

    long copy(final InputStream input, final OutputStream output, final int buffersize) throws IOException;

    void copyFile(Uri srcFile, Uri destFile, boolean truncateDestFile) throws IOException;

    Uri createFile(Uri dir, String fileName, boolean replace) throws IOException;

    Uri createFile(String relativePath, Uri dir, boolean replace) throws IOException;

    File createTmpFile(String suffix) throws IOException;

    boolean deleteFile(Uri path) throws FileNotFoundException;

    boolean exists(Uri filePath);

    String getDefaultDownloadPath();

    long getDirAvailableBytes(Uri dir);

    String getDirName(Uri dir);

    String getDirPath(Uri dir);

    String getExtension(String fileName);

    String getExtensionSeparator();

    FileDescriptorWrapper getFD(Uri path);

    long getFileSize(Uri filePath);

    Uri getFileUri(Uri dir, String fileName);

    Uri getFileUri(String relativePath, Uri dir);

    String getNameWithoutExtension(String fileName);

    String getUserDirPath();

    boolean isValidFatFilename(String name);

    String makeFilename(Uri dir, String desiredFileName);

    boolean mkdirs(Uri dir, String relativePath);

    void moveFile(Uri srcDir, String srcFileName, Uri destDir, String destFileName, boolean replace) throws IOException, FileAlreadyExistsException;

    void seek(FileOutputStream fout, long offset) throws IOException;

    void takePermissions(Uri path);

    void truncate(Uri filePath, long newSize) throws IOException;
}
