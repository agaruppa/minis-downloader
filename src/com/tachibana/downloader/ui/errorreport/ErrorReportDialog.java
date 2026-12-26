package com.tachibana.downloader.ui.errorreport;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import androidx.databinding.DataBindingUtil;
import com.tachibana.downloader.R;
import com.tachibana.downloader.databinding.DialogErrorBinding;
import com.tachibana.downloader.ui.BaseAlertDialog;

/* loaded from: classes3.dex */
public class ErrorReportDialog extends BaseAlertDialog {
    private static final String TAG = "ErrorReportDialog";
    protected static final String TAG_DETAIL_ERROR = "detail_error";

    public static ErrorReportDialog newInstance(String title, String message, String detailError) {
        ErrorReportDialog errorReportDialog = new ErrorReportDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        bundle.putString(TAG_DETAIL_ERROR, detailError);
        errorReportDialog.setArguments(bundle);
        return errorReportDialog;
    }

    @Override // com.tachibana.downloader.ui.BaseAlertDialog, androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        Bundle arguments = getArguments();
        String string = arguments.getString("title");
        String string2 = arguments.getString("message");
        String string3 = getString(R.string.report);
        String string4 = getString(R.string.cancel);
        String string5 = arguments.getString(TAG_DETAIL_ERROR);
        DialogErrorBinding dialogErrorBinding = (DialogErrorBinding) DataBindingUtil.inflate(LayoutInflater.from(getActivity()), R.layout.dialog_error, null, false);
        dialogErrorBinding.setDetailError(string5);
        initLayoutView(dialogErrorBinding);
        return buildDialog(string, string2, dialogErrorBinding.getRoot(), string3, string4, null, false);
    }

    private void initLayoutView(final DialogErrorBinding binding) {
        binding.expansionHeader.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.errorreport.ErrorReportDialog$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ErrorReportDialog.lambda$initLayoutView$0(binding, view);
            }
        });
    }

    static /* synthetic */ void lambda$initLayoutView$0(DialogErrorBinding dialogErrorBinding, View view) {
        dialogErrorBinding.expandableLayout.toggle();
        dialogErrorBinding.expansionHeader.toggleExpand();
    }
}
