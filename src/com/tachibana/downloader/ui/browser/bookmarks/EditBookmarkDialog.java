package com.tachibana.downloader.ui.browser.bookmarks;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.databinding.DialogEditBookmarkBinding;
import com.tachibana.downloader.ui.FragmentCallback;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;

/* loaded from: classes3.dex */
public class EditBookmarkDialog extends DialogFragment {
    private static final String TAG = "EditBookmarkDialog";
    private AppCompatActivity activity;
    private AlertDialog alert;
    private DialogEditBookmarkBinding binding;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private EditBookmarkViewModel viewModel;

    public static EditBookmarkDialog newInstance(BrowserBookmark bookmark) {
        EditBookmarkDialog editBookmarkDialog = new EditBookmarkDialog();
        Bundle bundle = new Bundle();
        bundle.putParcelable("bookmark", bookmark);
        editBookmarkDialog.setArguments(bundle);
        return editBookmarkDialog;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity) {
            this.activity = (AppCompatActivity) context;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        getDialog().setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnKeyListener
            public final boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                boolean lambda$onResume$0;
                lambda$onResume$0 = EditBookmarkDialog.this.lambda$onResume$0(dialogInterface, i, keyEvent);
                return lambda$onResume$0;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onResume$0(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        if (keyEvent.getAction() != 0) {
            return true;
        }
        onBackPressed();
        return true;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    @Override // androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (this.activity == null) {
            this.activity = (AppCompatActivity) getActivity();
        }
        this.viewModel = (EditBookmarkViewModel) new ViewModelProvider(this).get(EditBookmarkViewModel.class);
        this.binding = (DialogEditBookmarkBinding) DataBindingUtil.inflate(LayoutInflater.from(this.activity), R.layout.dialog_edit_bookmark, null, false);
        BrowserBookmark browserBookmark = (BrowserBookmark) getArguments().getParcelable("bookmark");
        if (browserBookmark != null) {
            this.binding.name.setText(browserBookmark.name);
            this.binding.url.setText(browserBookmark.url);
        }
        this.binding.url.addTextChangedListener(new TextWatcher() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                EditBookmarkDialog.this.binding.layoutUrl.setErrorEnabled(false);
                EditBookmarkDialog.this.binding.layoutUrl.setError(null);
            }
        });
        this.binding.name.addTextChangedListener(new TextWatcher() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                EditBookmarkDialog.this.binding.layoutName.setErrorEnabled(false);
                EditBookmarkDialog.this.binding.layoutName.setError(null);
            }
        });
        AlertDialog create = new AlertDialog.Builder(this.activity).setTitle(R.string.browser_edit_bookmark).setPositiveButton(R.string.apply, (DialogInterface.OnClickListener) null).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setNeutralButton(R.string.delete, (DialogInterface.OnClickListener) null).setView(this.binding.getRoot()).create();
        this.alert = create;
        create.setCanceledOnTouchOutside(false);
        this.alert.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                EditBookmarkDialog.this.lambda$onCreateDialog$4(dialogInterface);
            }
        });
        return this.alert;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreateDialog$4(DialogInterface dialogInterface) {
        Button button = this.alert.getButton(-1);
        Button button2 = this.alert.getButton(-2);
        Button button3 = this.alert.getButton(-3);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditBookmarkDialog.this.lambda$onCreateDialog$1(view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditBookmarkDialog.this.lambda$onCreateDialog$2(view);
            }
        });
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditBookmarkDialog.this.lambda$onCreateDialog$3(view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreateDialog$1(View view) {
        applyChanges();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreateDialog$2(View view) {
        finish(new Intent(), FragmentCallback.ResultCode.CANCEL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreateDialog$3(View view) {
        deleteBookmark();
    }

    private boolean checkUrlField() {
        if (TextUtils.isEmpty(this.binding.url.getText())) {
            this.binding.layoutUrl.setErrorEnabled(true);
            this.binding.layoutUrl.setError(getString(R.string.browser_bookmark_error_empty_url));
            this.binding.layoutUrl.requestFocus();
            return false;
        }
        this.binding.layoutUrl.setErrorEnabled(false);
        this.binding.layoutUrl.setError(null);
        return true;
    }

    private boolean checkNameField() {
        if (TextUtils.isEmpty(this.binding.name.getText())) {
            this.binding.layoutName.setErrorEnabled(true);
            this.binding.layoutName.setError(getString(R.string.browser_bookmark_error_empty_name));
            this.binding.layoutName.requestFocus();
            return false;
        }
        this.binding.layoutName.setErrorEnabled(false);
        this.binding.layoutName.setError(null);
        return true;
    }

    private void applyChanges() {
        BrowserBookmark browserBookmark;
        if ((checkNameField() && checkUrlField()) && (browserBookmark = (BrowserBookmark) getArguments().getParcelable("bookmark")) != null) {
            final BrowserBookmark browserBookmark2 = new BrowserBookmark(browserBookmark);
            Editable text = this.binding.name.getText();
            if (text != null) {
                browserBookmark2.name = text.toString();
            }
            Editable text2 = this.binding.url.getText();
            if (text2 != null) {
                browserBookmark2.url = text2.toString();
            }
            this.disposables.add(this.viewModel.applyChanges(browserBookmark, browserBookmark2).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Action() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda0
                @Override // io.reactivex.functions.Action
                public final void run() {
                    EditBookmarkDialog.this.lambda$applyChanges$5(browserBookmark2);
                }
            }, new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda1
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    EditBookmarkDialog.this.lambda$applyChanges$6(browserBookmark2, (Throwable) obj);
                }
            }));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onChangesApplied, reason: merged with bridge method [inline-methods] */
    public void lambda$applyChanges$5(BrowserBookmark bookmark) {
        Intent intent = new Intent(EditBookmarkActivity.TAG_RESULT_ACTION_APPLY_CHANGES);
        intent.putExtra("bookmark", bookmark);
        finish(intent, FragmentCallback.ResultCode.OK);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onApplyChangesFailed, reason: merged with bridge method [inline-methods] */
    public void lambda$applyChanges$6(BrowserBookmark bookmark, Throwable e) {
        Log.e(TAG, Log.getStackTraceString(e));
        Intent intent = new Intent(EditBookmarkActivity.TAG_RESULT_ACTION_APPLY_CHANGES_FAILED);
        intent.putExtra("bookmark", bookmark);
        finish(intent, FragmentCallback.ResultCode.OK);
    }

    private void deleteBookmark() {
        final BrowserBookmark browserBookmark = (BrowserBookmark) getArguments().getParcelable("bookmark");
        if (browserBookmark == null) {
            return;
        }
        this.disposables.add(this.viewModel.deleteBookmark(browserBookmark).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                EditBookmarkDialog.this.lambda$deleteBookmark$7(browserBookmark, (Integer) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkDialog$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                EditBookmarkDialog.this.lambda$deleteBookmark$8(browserBookmark, (Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deleteBookmark$7(BrowserBookmark browserBookmark, Integer num) throws Exception {
        onBookmarkDeleted(browserBookmark);
    }

    private void onBookmarkDeleted(BrowserBookmark bookmark) {
        Intent intent = new Intent(EditBookmarkActivity.TAG_RESULT_ACTION_DELETE_BOOKMARK);
        intent.putExtra("bookmark", bookmark);
        finish(intent, FragmentCallback.ResultCode.OK);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onBookmarkDeleteFailed, reason: merged with bridge method [inline-methods] */
    public void lambda$deleteBookmark$8(BrowserBookmark bookmark, Throwable e) {
        Log.e(TAG, Log.getStackTraceString(e));
        Intent intent = new Intent(EditBookmarkActivity.TAG_RESULT_ACTION_DELETE_BOOKMARK_FAILED);
        intent.putExtra("bookmark", bookmark);
        finish(intent, FragmentCallback.ResultCode.OK);
    }

    public void onBackPressed() {
        finish(new Intent(), FragmentCallback.ResultCode.BACK);
    }

    private void finish(Intent intent, FragmentCallback.ResultCode code) {
        this.alert.dismiss();
        ((FragmentCallback) this.activity).fragmentFinished(intent, code);
    }
}
