package com.tachibana.downloader.ui.filemanager;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import androidx.databinding.ObservableField;
import androidx.lifecycle.ViewModel;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.ui.filemanager.FileNode;
import io.reactivex.subjects.BehaviorSubject;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes3.dex */
public class FileManagerViewModel extends ViewModel {
    private static final String TAG = "FileManagerViewModel";
    private final Context appContext;
    public FileManagerConfig config;
    public Exception errorReport;
    public FileSystemFacade fs;
    public String startDir;
    public ObservableField<String> curDir = new ObservableField<>();
    public BehaviorSubject<List<FileManagerNode>> childNodes = BehaviorSubject.create();

    public FileManagerViewModel(Context appContext, FileManagerConfig config, String startDir) {
        boolean canWrite;
        this.appContext = appContext;
        this.config = config;
        this.fs = SystemFacadeHelper.getFileSystemFacade(appContext);
        this.startDir = startDir;
        String str = config.path;
        if (TextUtils.isEmpty(str)) {
            if (startDir != null) {
                File file = new File(startDir);
                if (config.showMode == 0) {
                    canWrite = file.canRead();
                } else {
                    canWrite = file.canWrite();
                }
                str = (file.exists() && canWrite) ? startDir : this.fs.getDefaultDownloadPath();
            } else {
                str = this.fs.getDefaultDownloadPath();
            }
        }
        if (str != null) {
            try {
                str = new File(str).getCanonicalPath();
            } catch (IOException e) {
                Log.e(TAG, Log.getStackTraceString(e));
                return;
            }
        }
        updateCurDir(str);
    }

    public void refreshCurDirectory() {
        this.childNodes.onNext(getChildItems());
    }

    private void updateCurDir(String newPath) {
        if (newPath == null) {
            return;
        }
        this.curDir.set(newPath);
        this.childNodes.onNext(getChildItems());
    }

    private List<FileManagerNode> getChildItems() {
        ArrayList arrayList = new ArrayList();
        String str = this.curDir.get();
        if (str != null) {
            try {
                File file = new File(str);
                if (file.exists() && file.isDirectory()) {
                    if (!file.getPath().equals("/")) {
                        arrayList.add(0, new FileManagerNode(FileManagerNode.PARENT_DIR, FileNode.Type.DIR, true));
                    }
                    File[] listFiles = file.listFiles();
                    if (listFiles != null) {
                        for (File file2 : filterDirectories(listFiles)) {
                            if (file2.isDirectory()) {
                                arrayList.add(new FileManagerNode(file2.getName(), FileNode.Type.DIR, true));
                            } else {
                                arrayList.add(new FileManagerNode(file2.getName(), FileNode.Type.FILE, this.config.showMode == 0));
                            }
                        }
                    }
                }
            } catch (Exception unused) {
            }
        }
        return arrayList;
    }

    List<File> filterDirectories(File[] files) {
        if (Build.VERSION.SDK_INT < 30 || this.config.showMode == 0) {
            return Arrays.asList(files);
        }
        ArrayList arrayList = new ArrayList();
        for (File file : files) {
            if (file.isFile() || file.canWrite()) {
                arrayList.add(file);
            }
        }
        return arrayList;
    }

    public boolean createDirectory(String name) {
        if (TextUtils.isEmpty(name)) {
            return false;
        }
        File file = new File(this.curDir.get(), name);
        return !file.exists() && file.mkdir();
    }

    public void openDirectory(String name) throws IOException, SecurityException {
        File file = new File(this.curDir.get(), name);
        String canonicalPath = file.getCanonicalPath();
        if (!file.exists() || !file.isDirectory()) {
            canonicalPath = this.startDir;
        } else if (!file.canRead()) {
            throw new SecurityException("Permission denied");
        }
        updateCurDir(canonicalPath);
    }

    public void jumpToDirectory(String path) throws SecurityException {
        File file = new File(path);
        if (!file.exists() || !file.isDirectory()) {
            path = this.startDir;
        } else if (!file.canRead()) {
            throw new SecurityException("Permission denied");
        }
        updateCurDir(path);
    }

    public void upToParentDirectory() throws SecurityException {
        String str = this.curDir.get();
        if (str == null) {
            return;
        }
        File file = new File(str);
        File parentFile = file.getParentFile();
        if (parentFile != null && !parentFile.canRead()) {
            throw new SecurityException("Permission denied");
        }
        updateCurDir(file.getParent());
    }

    public boolean fileExists(String fileName) {
        if (fileName == null) {
            return false;
        }
        return new File(this.curDir.get(), this.fs.appendExtension(fileName, this.config.mimeType)).exists();
    }

    public Uri createFile(String fileName) throws SecurityException {
        if (TextUtils.isEmpty(fileName)) {
            fileName = this.config.fileName;
        }
        FileSystemFacade fileSystemFacade = this.fs;
        File file = new File(this.curDir.get(), fileSystemFacade.appendExtension(fileSystemFacade.buildValidFatFilename(fileName), this.config.mimeType));
        if (!file.getParentFile().canWrite()) {
            throw new SecurityException("Permission denied");
        }
        try {
            if (file.exists() && !file.delete()) {
                return null;
            }
            if (file.createNewFile()) {
                return Uri.fromFile(file);
            }
            return null;
        } catch (IOException unused) {
            return null;
        }
    }

    public Uri getCurDirectoryUri() throws SecurityException {
        String str = this.curDir.get();
        if (str == null) {
            return null;
        }
        File file = new File(str);
        if (!file.canWrite() || !file.canRead()) {
            throw new SecurityException("Permission denied");
        }
        return Uri.fromFile(file);
    }

    public Uri getFileUri(String fileName) throws SecurityException {
        String str = this.curDir.get();
        if (str == null) {
            return null;
        }
        File file = new File(str, fileName);
        if (!file.canRead()) {
            throw new SecurityException("Permission denied");
        }
        return Uri.fromFile(file);
    }

    public void takeSafPermissions(Intent data) {
        ContentResolver contentResolver = this.appContext.getContentResolver();
        int flags = data.getFlags() & 3;
        Uri data2 = data.getData();
        if (data2 != null) {
            contentResolver.takePersistableUriPermission(data2, flags);
        }
    }
}
