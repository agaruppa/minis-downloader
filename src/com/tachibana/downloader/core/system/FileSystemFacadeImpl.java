package com.tachibana.downloader.core.system;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.MimeTypeMap;
import com.tachibana.downloader.core.exception.FileAlreadyExistsException;
import com.tachibana.downloader.ui.filemanager.FileManagerNode;
import java.io.Closeable;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/* loaded from: classes3.dex */
class FileSystemFacadeImpl implements FileSystemFacade {
    private static final int COPY_BUF_SIZE = 8024;
    private static final String EXTENSION_SEPARATOR = ".";
    private static final long FILE_COPY_BUFFER_SIZE = 31457280;
    private static final String TAG = "FileSystemFacadeImpl";
    private Context appContext;
    private final FsModuleResolver fsResolver;
    private final SysCall sysCall;

    private boolean isValidFatFilenameChar(char c) {
        return ((c >= 0 && c <= 31) || c == '\"' || c == '*' || c == '/' || c == ':' || c == '<' || c == '\\' || c == '|' || c == 127 || c == '>' || c == '?') ? false : true;
    }

    public FileSystemFacadeImpl(SysCall sysCall, FsModuleResolver fsResolver, Context appContext) {
        this.sysCall = sysCall;
        this.fsResolver = fsResolver;
        this.appContext = appContext;
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public void seek(FileOutputStream fout, long offset) throws IOException {
        try {
            this.sysCall.lseek(fout.getFD(), offset);
        } catch (UnsupportedOperationException unused) {
            fout.getChannel().position(offset);
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public void allocate(FileDescriptor fd, long length) throws IOException {
        this.sysCall.fallocate(fd, length);
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException unused) {
            }
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String makeFilename(Uri dir, String desiredFileName) {
        while (true) {
            Uri fileUri = getFileUri(dir, desiredFileName);
            if (fileUri == null) {
                return desiredFileName;
            }
            String name = this.fsResolver.resolveFsByUri(fileUri).getName(fileUri);
            if (name != null) {
                desiredFileName = name;
            }
            int lastIndexOf = desiredFileName.lastIndexOf("(");
            int lastIndexOf2 = desiredFileName.lastIndexOf(")");
            if (lastIndexOf > 0 && lastIndexOf2 > 0) {
                int i = lastIndexOf + 1;
                try {
                    desiredFileName = desiredFileName.substring(0, i) + (Integer.parseInt(desiredFileName.substring(i, lastIndexOf2)) + 1) + desiredFileName.substring(lastIndexOf2);
                } catch (NumberFormatException unused) {
                }
            }
            int lastIndexOf3 = desiredFileName.lastIndexOf(EXTENSION_SEPARATOR);
            StringBuilder sb = new StringBuilder((lastIndexOf3 < 0 ? desiredFileName : desiredFileName.substring(0, lastIndexOf3)) + " (1)");
            if (lastIndexOf3 > 0) {
                sb.append(EXTENSION_SEPARATOR);
                sb.append(getExtension(desiredFileName));
            }
            desiredFileName = sb.toString();
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public void moveFile(Uri srcDir, String srcFileName, Uri destDir, String destFileName, boolean replace) throws IOException, FileAlreadyExistsException {
        Uri fileUri = this.fsResolver.resolveFsByUri(srcDir).getFileUri(srcDir, srcFileName, false);
        if (fileUri == null) {
            throw new FileNotFoundException("Source '" + srcFileName + "' from " + srcDir + " does not exists");
        }
        Uri fileUri2 = this.fsResolver.resolveFsByUri(destDir).getFileUri(destDir, destFileName, replace);
        if (!replace && fileUri2 != null) {
            throw new FileAlreadyExistsException("Destination '" + fileUri2 + "' already exists");
        }
        Uri createFile = createFile(destDir, destFileName, false);
        if (createFile == null) {
            throw new IOException("Cannot create destination file '" + destFileName + "'");
        }
        copyFile(fileUri, createFile, replace);
        deleteFile(fileUri);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:108:0x00f4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:115:? A[Catch: all -> 0x00fd, SYNTHETIC, TRY_LEAVE, TryCatch #15 {all -> 0x00fd, blocks: (B:42:0x0077, B:114:0x00fc, B:113:0x00f9, B:109:0x00f4), top: B:4:0x000e, inners: #12 }] */
    /* JADX WARN: Removed duplicated region for block: B:122:0x0104 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:129:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:70:0x00c8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:77:? A[Catch: all -> 0x00d1, SYNTHETIC, TRY_LEAVE, TryCatch #8 {all -> 0x00d1, blocks: (B:38:0x006c, B:76:0x00d0, B:75:0x00cd, B:71:0x00c8), top: B:15:0x002d, inners: #5 }] */
    /* JADX WARN: Type inference failed for: r3v0, types: [com.tachibana.downloader.core.system.FileDescriptorWrapper] */
    /* JADX WARN: Type inference failed for: r6v0 */
    /* JADX WARN: Type inference failed for: r6v1, types: [com.tachibana.downloader.core.system.FileDescriptorWrapper] */
    /* JADX WARN: Type inference failed for: r6v10 */
    /* JADX WARN: Type inference failed for: r6v11, types: [java.io.FileDescriptor] */
    /* JADX WARN: Type inference failed for: r6v12 */
    /* JADX WARN: Type inference failed for: r6v13 */
    /* JADX WARN: Type inference failed for: r6v14 */
    /* JADX WARN: Type inference failed for: r6v15 */
    /* JADX WARN: Type inference failed for: r6v16 */
    /* JADX WARN: Type inference failed for: r6v17 */
    /* JADX WARN: Type inference failed for: r6v18 */
    /* JADX WARN: Type inference failed for: r6v19 */
    /* JADX WARN: Type inference failed for: r6v21 */
    /* JADX WARN: Type inference failed for: r6v22 */
    /* JADX WARN: Type inference failed for: r6v23, types: [com.tachibana.downloader.core.system.FileDescriptorWrapper] */
    /* JADX WARN: Type inference failed for: r6v24 */
    /* JADX WARN: Type inference failed for: r6v26 */
    /* JADX WARN: Type inference failed for: r6v27 */
    /* JADX WARN: Type inference failed for: r6v28 */
    /* JADX WARN: Type inference failed for: r6v3 */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v6 */
    /* JADX WARN: Type inference failed for: r6v7 */
    /* JADX WARN: Type inference failed for: r6v9, types: [java.lang.String] */
    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void copyFile(Uri uri, Uri uri2, boolean z) throws IOException {
        if (uri.equals(uri2)) {
            throw new IllegalArgumentException("Uri points to the same file");
        }
        FileDescriptorWrapper fd = getFD(uri);
        FileDescriptorWrapper fd2 = getFD(uri2);
        try {
            FileInputStream fileInputStream = new FileInputStream(fd.open("r"));
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(fd2.open(z ? "rwt" : "rw"));
                try {
                    FileChannel channel = fileInputStream.getChannel();
                    FileChannel channel2 = fileOutputStream.getChannel();
                    long size = channel.size();
                    long j = 0;
                    while (j < size) {
                        long transferFrom = channel2.transferFrom(channel, j, size - j);
                        if (transferFrom == 0) {
                            break;
                        }
                        j += transferFrom;
                    }
                    long size2 = channel.size();
                    long size3 = channel2.size();
                    if (size2 != size3) {
                        throw new IOException("Failed to copy full contents from " + uri + " to " + uri2);
                    }
                } finally {
                    fileOutputStream.close();
                }
            } finally {
                fileInputStream.close();
            }
        } finally {
            if (fd2 != null) {
                fd2.close();
            }
            if (fd != null) {
                fd.close();
            }
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public FileDescriptorWrapper getFD(Uri path) {
        return this.fsResolver.resolveFsByUri(path).openFD(path);
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String getExtensionSeparator() {
        return EXTENSION_SEPARATOR;
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String appendExtension(String fileName, String mimeType) {
        MimeTypeMap singleton = MimeTypeMap.getSingleton();
        String extension = getExtension(fileName);
        if (TextUtils.isEmpty(extension)) {
            extension = singleton.getExtensionFromMimeType(mimeType);
        } else {
            String mimeTypeFromExtension = singleton.getMimeTypeFromExtension(extension);
            if (mimeTypeFromExtension == null || !mimeTypeFromExtension.equals(mimeType)) {
                extension = singleton.getExtensionFromMimeType(mimeType);
            }
        }
        if (extension == null || fileName.endsWith(extension)) {
            return fileName;
        }
        return fileName + getExtensionSeparator() + extension;
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String getDefaultDownloadPath() {
        String absolutePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath();
        File file = new File(absolutePath);
        if ((file.exists() && file.isDirectory()) || file.mkdirs()) {
            return absolutePath;
        }
        return null;
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String getUserDirPath() {
        String absolutePath = Environment.getExternalStorageDirectory().getAbsolutePath();
        File file = new File(absolutePath);
        if ((file.exists() && file.isDirectory()) || file.mkdirs()) {
            return absolutePath;
        }
        return null;
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public boolean deleteFile(Uri path) throws FileNotFoundException {
        try {
            return this.fsResolver.resolveFsByUri(path).delete(path);
        } catch (RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            throw new FileNotFoundException("Cannot delete " + path + ": " + e);
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public Uri getFileUri(Uri dir, String fileName) {
        try {
            return this.fsResolver.resolveFsByUri(dir).getFileUri(dir, fileName, false);
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return null;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public Uri getFileUri(String relativePath, Uri dir) {
        try {
            return this.fsResolver.resolveFsByUri(dir).getFileUri(relativePath, dir, false);
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return null;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public Uri createFile(Uri dir, String fileName, boolean replace) throws IOException {
        FsModule resolveFsByUri = this.fsResolver.resolveFsByUri(dir);
        try {
            Uri fileUri = resolveFsByUri.getFileUri(dir, fileName, false);
            if (fileUri != null) {
                if (!replace) {
                    return fileUri;
                }
                if (!resolveFsByUri.delete(fileUri)) {
                    return null;
                }
            }
            return resolveFsByUri.getFileUri(dir, fileName, true);
        } catch (SecurityException e) {
            throw new IOException(e);
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public Uri createFile(String relativePath, Uri dir, boolean replace) throws IOException {
        FsModule resolveFsByUri = this.fsResolver.resolveFsByUri(dir);
        try {
            Uri fileUri = resolveFsByUri.getFileUri(relativePath, dir, false);
            if (fileUri != null) {
                if (!replace) {
                    return fileUri;
                }
                if (!resolveFsByUri.delete(fileUri)) {
                    return null;
                }
            }
            return resolveFsByUri.getFileUri(relativePath, dir, true);
        } catch (SecurityException e) {
            throw new IOException(e);
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public long getDirAvailableBytes(Uri dir) {
        try {
            return this.fsResolver.resolveFsByUri(dir).getDirAvailableBytes(dir);
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return -1L;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String getExtension(String fileName) {
        if (fileName == null) {
            return null;
        }
        int lastIndexOf = fileName.lastIndexOf(EXTENSION_SEPARATOR);
        if (fileName.lastIndexOf(File.separator) > lastIndexOf) {
            lastIndexOf = -1;
        }
        if (lastIndexOf == -1) {
            return "";
        }
        return fileName.substring(lastIndexOf + 1);
    }

    /*  JADX ERROR: JadxRuntimeException in pass: SimplifyVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't remove SSA var: r1v1 int, still in use, count: 1, list:
          (r1v1 int) from 0x001b: IF  (r1v1 int) > (wrap:int:0x0017: INVOKE (r5v1 'fileName' java.lang.String) VIRTUAL call: java.lang.String.length():int A[MD:():int (c), WRAPPED] (LINE:466))  -> B:15:0x0029 A[HIDDEN] (LINE:466)
        	at jadx.core.utils.InsnRemover.removeSsaVar(InsnRemover.java:162)
        	at jadx.core.utils.InsnRemover.unbindResult(InsnRemover.java:127)
        	at jadx.core.utils.InsnRemover.unbindInsn(InsnRemover.java:91)
        	at jadx.core.utils.InsnRemover.unbindArgUsage(InsnRemover.java:174)
        	at jadx.core.utils.InsnRemover.unbindAllArgs(InsnRemover.java:106)
        	at jadx.core.utils.InsnRemover.unbindInsn(InsnRemover.java:90)
        	at jadx.core.utils.InsnRemover.unbindArgUsage(InsnRemover.java:174)
        	at jadx.core.dex.instructions.args.InsnArg.wrapInstruction(InsnArg.java:141)
        	at jadx.core.dex.visitors.SimplifyVisitor.simplifyArgs(SimplifyVisitor.java:116)
        	at jadx.core.dex.visitors.SimplifyVisitor.simplifyInsn(SimplifyVisitor.java:132)
        	at jadx.core.dex.visitors.SimplifyVisitor.simplifyBlock(SimplifyVisitor.java:86)
        	at jadx.core.dex.visitors.SimplifyVisitor.visit(SimplifyVisitor.java:71)
        */
    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public java.lang.String getNameWithoutExtension(java.lang.String r5) {
        /*
            r4 = this;
            if (r5 != 0) goto L4
            r5 = 0
            return r5
        L4:
            java.lang.String r0 = r4.getExtension(r5)
            java.lang.String r1 = com.tachibana.downloader.core.utils.MimeTypeUtils.getMimeTypeFromExtension(r0)
            if (r1 != 0) goto Lf
            goto L29
        Lf:
            int r1 = r5.lastIndexOf(r0)
            int r2 = r1 + (-1)
            if (r2 < 0) goto L29
            int r3 = r5.length()
            if (r1 <= r3) goto L1e
            goto L29
        L1e:
            r1 = 0
            java.lang.String r5 = r5.substring(r1, r2)
            boolean r0 = android.text.TextUtils.isEmpty(r0)
            if (r0 == 0) goto L4
        L29:
            return r5
        */
        throw new UnsupportedOperationException("Method not decompiled: com.tachibana.downloader.core.system.FileSystemFacadeImpl.getNameWithoutExtension(java.lang.String):java.lang.String");
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public boolean isValidFatFilename(String name) {
        return name != null && name.equals(buildValidFatFilename(name));
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String buildValidFatFilename(String name) {
        if (TextUtils.isEmpty(name) || EXTENSION_SEPARATOR.equals(name) || FileManagerNode.PARENT_DIR.equals(name)) {
            return "(invalid)";
        }
        StringBuilder sb = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char charAt = name.charAt(i);
            if (isValidFatFilenameChar(charAt)) {
                sb.append(charAt);
            } else {
                sb.append('_');
            }
        }
        trimFilename(sb, 255);
        return sb.toString();
    }

    private void trimFilename(StringBuilder res, int maxBytes) {
        byte[] bytes = res.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > maxBytes) {
            int i = maxBytes - 3;
            while (bytes.length > i) {
                res.deleteCharAt(res.length() / 2);
                bytes = res.toString().getBytes(StandardCharsets.UTF_8);
            }
            res.insert(res.length() / 2, "...");
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String getDirName(Uri dir) {
        try {
            return this.fsResolver.resolveFsByUri(dir).getDirName(dir);
        } catch (RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return null;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public long getFileSize(Uri filePath) {
        try {
            return this.fsResolver.resolveFsByUri(filePath).getFileSize(filePath);
        } catch (RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return -1L;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public void truncate(Uri filePath, long newSize) throws IOException {
        FileDescriptorWrapper fd = getFD(filePath);
        try {
            FileChannel channel = new FileOutputStream(fd.open("rw")).getChannel();
            try {
                channel.truncate(newSize);
                if (channel != null) {
                    channel.close();
                }
                if (fd != null) {
                    fd.close();
                }
            } finally {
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

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public void takePermissions(Uri path) {
        try {
            this.fsResolver.resolveFsByUri(path).takePermissions(path);
        } catch (RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public String getDirPath(Uri dir) {
        return this.fsResolver.resolveFsByUri(dir).getDirPath(dir);
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public boolean exists(Uri filePath) {
        try {
            return this.fsResolver.resolveFsByUri(filePath).exists(filePath);
        } catch (RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return false;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public boolean mkdirs(Uri dir, String relativePath) {
        try {
            return this.fsResolver.resolveFsByUri(dir).mkdirs(dir, relativePath);
        } catch (RuntimeException e) {
            Log.e(TAG, Log.getStackTraceString(e));
            return false;
        }
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public File createTmpFile(String suffix) throws IOException {
        return File.createTempFile(UUID.randomUUID().toString(), suffix, this.appContext.getCacheDir());
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public long copy(final InputStream input, final OutputStream output) throws IOException {
        return copy(input, output, COPY_BUF_SIZE);
    }

    @Override // com.tachibana.downloader.core.system.FileSystemFacade
    public long copy(final InputStream input, final OutputStream output, final int buffersize) throws IOException {
        if (buffersize < 1) {
            throw new IllegalArgumentException("Buffer size must be bigger than 0");
        }
        byte[] bArr = new byte[buffersize];
        long j = 0;
        while (true) {
            int read = input.read(bArr);
            if (read == -1) {
                return j;
            }
            output.write(bArr, 0, read);
            j += read;
        }
    }
}
