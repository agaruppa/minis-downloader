package com.tachibana.downloader.core.system;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.activity.result.contract.ActivityResultContracts;
import com.tachibana.downloader.ui.filemanager.FileManagerConfig;
import com.tachibana.downloader.ui.filemanager.FileManagerDialog;

/* loaded from: classes3.dex */
public final class FileSystemContracts {
    private FileSystemContracts() {
    }

    /* 29: выбор папки идёт ТОЛЬКО через системный SAF-диалог (ACTION_OPEN_DOCUMENT_TREE).
       Раньше здесь подменялся intent на встроенный FileManagerDialog, который ходит по
       /storage/emulated/0 и требует доступ «ко всем файлам». */
    public static class OpenDirectory extends ActivityResultContracts.OpenDocumentTree {
    }

    public static class OpenFile extends ActivityResultContracts.OpenDocument {
        @Override // androidx.activity.result.contract.ActivityResultContracts.OpenDocument, androidx.activity.result.ActivityResultContract
        public Intent createIntent(Context context, String[] input) {
            super.createIntent(context, input);
            Intent intent = new Intent(context, (Class<?>) FileManagerDialog.class);
            FileManagerConfig fileManagerConfig = new FileManagerConfig(null, null, 0);
            fileManagerConfig.mimeType = input.length > 0 ? input[0] : null;
            intent.putExtra("config", fileManagerConfig);
            return intent;
        }
    }
}
