package com.tachibana.downloader.ui;

import android.app.Dialog;
import android.os.Bundle;
import com.tachibana.downloader.R;

/* loaded from: classes3.dex */
public class PermissionDeniedDialog extends BaseAlertDialog {
    public static PermissionDeniedDialog newInstance() {
        PermissionDeniedDialog permissionDeniedDialog = new PermissionDeniedDialog();
        permissionDeniedDialog.setArguments(new Bundle());
        return permissionDeniedDialog;
    }

    @Override // com.tachibana.downloader.ui.BaseAlertDialog, androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        return buildDialog(getString(R.string.perm_denied_title), getString(R.string.perm_denied_warning), null, getString(R.string.yes), getString(R.string.no), null, false);
    }
}
