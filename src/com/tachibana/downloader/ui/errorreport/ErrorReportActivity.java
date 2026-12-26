package com.tachibana.downloader.ui.errorreport;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.textfield.TextInputEditText;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.BaseAlertDialog;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import java.io.IOException;
import org.acra.ReportField;
import org.acra.dialog.CrashReportDialogHelper;

/* loaded from: classes3.dex */
public class ErrorReportActivity extends AppCompatActivity {
    private static final String TAG = "ErrorReportActivity";
    private static final String TAG_ERROR_DIALOG = "error_dialog";
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private ErrorReportDialog errDialog;
    private CrashReportDialogHelper helper;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.helper = new CrashReportDialogHelper(this, getIntent());
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) new ViewModelProvider(this).get(BaseAlertDialog.SharedViewModel.class);
        ErrorReportDialog errorReportDialog = (ErrorReportDialog) getSupportFragmentManager().findFragmentByTag(TAG_ERROR_DIALOG);
        this.errDialog = errorReportDialog;
        if (errorReportDialog == null) {
            ErrorReportDialog newInstance = ErrorReportDialog.newInstance(getString(R.string.error), getString(R.string.app_error_occurred), getStackTrace());
            this.errDialog = newInstance;
            newInstance.show(getSupportFragmentManager(), TAG_ERROR_DIALOG);
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        subscribeAlertDialog();
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.errorreport.ErrorReportActivity$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                ErrorReportActivity.this.handleAlertDialogEvent((BaseAlertDialog.Event) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAlertDialogEvent(BaseAlertDialog.Event event) {
        if (event.dialogTag == null || !event.dialogTag.equals(TAG_ERROR_DIALOG) || this.errDialog == null) {
            return;
        }
        int i = AnonymousClass1.$SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[event.type.ordinal()];
        if (i != 1) {
            if (i != 2) {
                return;
            }
            this.helper.cancelReports();
            finish();
            return;
        }
        Dialog dialog = this.errDialog.getDialog();
        if (dialog != null) {
            Editable text = ((TextInputEditText) dialog.findViewById(R.id.comment)).getText();
            this.helper.sendCrash(text == null ? null : text.toString(), null);
            finish();
        }
    }

    /* renamed from: com.tachibana.downloader.ui.errorreport.ErrorReportActivity$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType;

        static {
            int[] iArr = new int[BaseAlertDialog.EventType.values().length];
            $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType = iArr;
            try {
                iArr[BaseAlertDialog.EventType.POSITIVE_BUTTON_CLICKED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[BaseAlertDialog.EventType.NEGATIVE_BUTTON_CLICKED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    @Override // android.app.Activity
    public void finish() {
        ErrorReportDialog errorReportDialog = this.errDialog;
        if (errorReportDialog != null) {
            errorReportDialog.dismiss();
        }
        super.finish();
    }

    private String getStackTrace() {
        if (getIntent() == null) {
            return null;
        }
        try {
            return this.helper.getReportData().getString(ReportField.STACK_TRACE);
        } catch (IOException unused) {
            return null;
        }
    }
}
