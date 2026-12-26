package com.tachibana.downloader.core.system;

import android.content.Context;

/* loaded from: classes3.dex */
public class SystemFacadeHelper {
    private static FileSystemFacade fileSystemFacade;
    private static SystemFacade systemFacade;

    public static synchronized SystemFacade getSystemFacade(Context appContext) {
        SystemFacade systemFacade2;
        synchronized (SystemFacadeHelper.class) {
            if (systemFacade == null) {
                systemFacade = new SystemFacadeImpl(appContext);
            }
            systemFacade2 = systemFacade;
        }
        return systemFacade2;
    }

    public static synchronized FileSystemFacade getFileSystemFacade(Context appContext) {
        FileSystemFacade fileSystemFacade2;
        synchronized (SystemFacadeHelper.class) {
            if (fileSystemFacade == null) {
                fileSystemFacade = new FileSystemFacadeImpl(new SysCallImpl(), new FsModuleResolverImpl(appContext), appContext);
            }
            fileSystemFacade2 = fileSystemFacade;
        }
        return fileSystemFacade2;
    }
}
