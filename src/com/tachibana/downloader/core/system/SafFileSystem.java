package com.tachibana.downloader.core.system;

import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.util.Log;
import android.util.LruCache;
import androidx.documentfile.provider.DocumentFile;
import java.io.File;
import java.io.FileNotFoundException;

/* loaded from: classes3.dex */
public class SafFileSystem {
    private static final LruCache<String, DocumentFile> CACHE = new LruCache<>(1000);
    private static final int CACHE_MAX_SIZE = 1000;
    private static volatile SafFileSystem INSTANCE = null;
    private static final String TAG = "SafFileSystem";
    private final Context appContext;

    public static SafFileSystem getInstance(Context appContext) {
        if (INSTANCE == null) {
            synchronized (SafFileSystem.class) {
                if (INSTANCE == null) {
                    INSTANCE = new SafFileSystem(appContext);
                }
            }
        }
        return INSTANCE;
    }

    private SafFileSystem(Context appContext) {
        this.appContext = appContext;
    }

    public static class FakePath {
        private static final String SAF_ROOT_TAG_CLOSE = ");";
        private static final String SAF_ROOT_TAG_OPEN = "saf_root(";
        private static final String SCHEME = "content://";
        private final String relativePath;
        private final Uri safRoot;

        public FakePath(Uri safRoot, String relativePath) {
            this.safRoot = safRoot;
            this.relativePath = normalizeRelativePath(relativePath);
        }

        private String normalizeRelativePath(String path) {
            return (path.equals(File.separator) || !path.startsWith(File.separator)) ? path : path.substring(1);
        }

        public static FakePath deserialize(String fakePath) {
            int lastIndexOf = fakePath.lastIndexOf(SAF_ROOT_TAG_OPEN);
            int lastIndexOf2 = fakePath.lastIndexOf(SAF_ROOT_TAG_CLOSE);
            if (lastIndexOf < 0 || lastIndexOf2 < 0 || lastIndexOf2 <= lastIndexOf) {
                return null;
            }
            return new FakePath(Uri.parse(SCHEME + fakePath.substring(lastIndexOf + 9, lastIndexOf2)), fakePath.substring(lastIndexOf2 + 2));
        }

        private String serialize() {
            return SAF_ROOT_TAG_OPEN + this.safRoot.toString().substring(10) + SAF_ROOT_TAG_CLOSE + this.relativePath;
        }

        public String[] makeRelativePathNodes() {
            if (TextUtils.isEmpty(this.relativePath)) {
                return new String[0];
            }
            return this.relativePath.split(File.separator);
        }

        public Uri safRoot() {
            return this.safRoot;
        }

        public String relativePath() {
            return this.relativePath;
        }

        public static boolean isFakePath(String path) {
            return path.startsWith("/saf_root(") || path.startsWith(SAF_ROOT_TAG_OPEN);
        }

        public String toString() {
            return serialize();
        }
    }

    public static class Stat {
        public boolean isDir;
        public long lastModified;
        public long length;
        public String name;

        public Stat(String name, boolean isDir, long length, long lastModified) {
            this.name = name;
            this.isDir = isDir;
            this.length = length;
            this.lastModified = lastModified;
        }
    }

    public boolean isSafPath(Uri path) {
        String scheme = path.getScheme();
        if (scheme == null) {
            throw new IllegalArgumentException("Scheme of " + path + " is null");
        }
        return scheme.equals("content");
    }

    public Uri getFileUri(Uri safRoot, String fileName, boolean create) {
        String str = safRoot.toString() + File.separator + fileName;
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(str);
        if (documentFile == null) {
            DocumentFile fromTreeUri = DocumentFile.fromTreeUri(this.appContext, safRoot);
            if (fromTreeUri == null) {
                return null;
            }
            documentFile = getFile(fromTreeUri, fileName, create);
            if (documentFile != null) {
                lruCache.put(str, documentFile);
            }
        }
        if (documentFile == null) {
            return null;
        }
        return documentFile.getUri();
    }

    public Uri getFileUri(FakePath path, boolean create) {
        String fakePath = path.toString();
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(fakePath);
        if (documentFile == null && (documentFile = getFile(path, create)) != null) {
            lruCache.put(fakePath, documentFile);
        }
        if (documentFile == null) {
            return null;
        }
        return documentFile.getUri();
    }

    private DocumentFile getFile(DocumentFile tree, String fileName, boolean create) {
        try {
            DocumentFile findFile = tree.findFile(fileName);
            if (findFile == null && create) {
                findFile = tree.createFile("application/octet-stream", fileName);
            }
            if (findFile != null) {
                if (findFile.isFile()) {
                    return findFile;
                }
            }
        } catch (UnsupportedOperationException unused) {
        }
        return null;
    }

    private DocumentFile getFile(FakePath path, boolean create) {
        DocumentFile fromTreeUri = DocumentFile.fromTreeUri(this.appContext, path.safRoot());
        if (fromTreeUri == null) {
            return null;
        }
        String[] makeRelativePathNodes = path.makeRelativePathNodes();
        int i = 0;
        while (i < makeRelativePathNodes.length) {
            String str = makeRelativePathNodes[i];
            i++;
            if (i == makeRelativePathNodes.length) {
                DocumentFile file = getFile(fromTreeUri, str, create);
                fromTreeUri = file == null ? getDir(fromTreeUri, str, create) : file;
            } else {
                fromTreeUri = getDir(fromTreeUri, str, create);
            }
            if (fromTreeUri == null) {
                return null;
            }
        }
        return fromTreeUri;
    }

    private DocumentFile getDir(DocumentFile tree, String dirName, boolean create) {
        try {
            DocumentFile findFile = tree.findFile(dirName);
            if (findFile == null && create) {
                findFile = tree.createDirectory(dirName);
            }
            if (findFile != null) {
                if (findFile.isDirectory()) {
                    return findFile;
                }
            }
        } catch (UnsupportedOperationException unused) {
        }
        return null;
    }

    public boolean delete(Uri filePath) throws FileNotFoundException {
        return DocumentsContract.deleteDocument(this.appContext.getContentResolver(), filePath);
    }

    public boolean delete(FakePath path) throws FileNotFoundException {
        Uri fileUri = getFileUri(path, false);
        if (fileUri == null) {
            return false;
        }
        return DocumentsContract.deleteDocument(this.appContext.getContentResolver(), fileUri);
    }

    public boolean exists(Uri filePath) {
        String uri = filePath.toString();
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(uri);
        if (documentFile == null && (documentFile = DocumentFile.fromSingleUri(this.appContext, filePath)) != null) {
            lruCache.put(uri, documentFile);
        }
        return documentFile != null && documentFile.exists();
    }

    public boolean exists(FakePath path) {
        String fakePath = path.toString();
        DocumentFile documentFile = CACHE.get(fakePath);
        if (documentFile != null) {
            return documentFile.exists();
        }
        DocumentFile fromTreeUri = DocumentFile.fromTreeUri(this.appContext, path.safRoot());
        if (fromTreeUri == null) {
            return false;
        }
        for (String str : path.makeRelativePathNodes()) {
            fromTreeUri = fromTreeUri.findFile(str);
            if (fromTreeUri == null || !fromTreeUri.exists()) {
                return false;
            }
        }
        CACHE.put(fakePath, fromTreeUri);
        return true;
    }

    public Uri makeSafRootDir(Uri dir) {
        return DocumentsContract.buildDocumentUriUsingTree(dir, DocumentsContract.getTreeDocumentId(dir));
    }

    public int openFD(Uri dir, String fileName, String mode) {
        Uri fileUri = getFileUri(dir, fileName, true);
        if (fileUri == null) {
            return -1;
        }
        return openFD(fileUri, mode);
    }

    public int openFD(FakePath path, String mode) {
        Uri fileUri = getFileUri(path, true);
        if (fileUri == null) {
            return -1;
        }
        return openFD(fileUri, mode);
    }

    public int openFD(Uri filePath, String mode) {
        if (!"r".equals(mode) && !"w".equals(mode) && !"rw".equals(mode)) {
            Log.e(TAG, "Only r, w or rw modes supported");
            return -1;
        }
        try {
            ParcelFileDescriptor openFileDescriptor = this.appContext.getContentResolver().openFileDescriptor(filePath, mode);
            if (openFileDescriptor == null) {
                if (openFileDescriptor != null) {
                    openFileDescriptor.close();
                }
                return -1;
            }
            try {
                int detachFd = openFileDescriptor.detachFd();
                if (openFileDescriptor != null) {
                    openFileDescriptor.close();
                }
                return detachFd;
            } finally {
            }
        } catch (Throwable th) {
            Log.e(TAG, "Unable to get native fd", th);
            return -1;
        }
    }

    public Stat stat(Uri safRoot, String fileName) {
        String str = safRoot.toString() + File.separator + fileName;
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(str);
        if (documentFile == null) {
            DocumentFile fromTreeUri = DocumentFile.fromTreeUri(this.appContext, safRoot);
            if (fromTreeUri == null) {
                return null;
            }
            documentFile = getFile(fromTreeUri, fileName, false);
            if (documentFile != null) {
                lruCache.put(str, documentFile);
            }
        }
        return stat(documentFile);
    }

    public Stat statSafRoot(Uri safRoot) {
        String uri = safRoot.toString();
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(uri);
        if (documentFile == null && (documentFile = DocumentFile.fromTreeUri(this.appContext, safRoot)) != null) {
            lruCache.put(uri, documentFile);
        }
        return stat(documentFile);
    }

    public Stat stat(Uri filePath) {
        String uri = filePath.toString();
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(uri);
        if (documentFile == null && (documentFile = DocumentFile.fromSingleUri(this.appContext, filePath)) != null) {
            lruCache.put(uri, documentFile);
        }
        return stat(documentFile);
    }

    public Stat stat(FakePath path) {
        String fakePath = path.toString();
        LruCache<String, DocumentFile> lruCache = CACHE;
        DocumentFile documentFile = lruCache.get(fakePath);
        if (documentFile == null && (documentFile = getFile(path, true)) != null) {
            lruCache.put(fakePath, documentFile);
        }
        return stat(documentFile);
    }

    private Stat stat(DocumentFile f) {
        if (f == null) {
            return null;
        }
        return new Stat(f.getName(), f.isDirectory(), f.length(), f.lastModified());
    }

    public boolean mkdirs(FakePath path) {
        String fakePath = path.toString();
        DocumentFile documentFile = CACHE.get(fakePath);
        if (documentFile != null && documentFile.exists()) {
            return true;
        }
        DocumentFile fromTreeUri = DocumentFile.fromTreeUri(this.appContext, path.safRoot());
        if (fromTreeUri == null) {
            return false;
        }
        for (String str : path.makeRelativePathNodes()) {
            DocumentFile findFile = fromTreeUri.findFile(str);
            fromTreeUri = findFile == null ? fromTreeUri.createDirectory(str) : findFile;
            if (fromTreeUri == null) {
                return false;
            }
        }
        CACHE.put(fakePath, fromTreeUri);
        return true;
    }
}
