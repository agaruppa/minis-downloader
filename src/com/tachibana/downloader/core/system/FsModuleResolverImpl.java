package com.tachibana.downloader.core.system;

import android.content.Context;
import android.net.Uri;
import com.tachibana.downloader.core.utils.Utils;

/* loaded from: classes3.dex */
class FsModuleResolverImpl implements FsModuleResolver {
    private final Context appContext;
    private final DefaultFsModule defaultModule;
    private final SafFsModule safModule;

    public FsModuleResolverImpl(Context appContext) {
        this.appContext = appContext;
        this.safModule = new SafFsModule(appContext);
        this.defaultModule = new DefaultFsModule(appContext);
    }

    @Override // com.tachibana.downloader.core.system.FsModuleResolver
    public FsModule resolveFsByUri(Uri uri) {
        if (Utils.isSafPath(this.appContext, uri)) {
            return this.safModule;
        }
        if (Utils.isFileSystemPath(uri)) {
            return this.defaultModule;
        }
        throw new IllegalArgumentException("Cannot resolve file system for the given uri: " + uri);
    }
}
