package com.tachibana.downloader.ui.filemanager;

import android.content.Context;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

/* loaded from: classes3.dex */
public class FileManagerViewModelFactory extends ViewModelProvider.NewInstanceFactory {
    private final FileManagerConfig config;
    private final Context context;
    private final String startDir;

    public FileManagerViewModelFactory(Context context, FileManagerConfig config, String startDir) {
        this.context = context;
        this.config = config;
        this.startDir = startDir;
    }

    @Override // androidx.lifecycle.ViewModelProvider.NewInstanceFactory, androidx.lifecycle.ViewModelProvider.Factory
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(FileManagerViewModel.class)) {
            return (T) new FileManagerViewModel(this.context, this.config, this.startDir);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
