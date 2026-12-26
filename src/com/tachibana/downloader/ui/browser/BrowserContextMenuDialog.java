package com.tachibana.downloader.ui.browser;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.tachibana.downloader.R;
import com.tachibana.downloader.databinding.BrowserContextMenuDialogBinding;
import com.tachibana.downloader.ui.FragmentCallback;

/* loaded from: classes3.dex */
public class BrowserContextMenuDialog extends BottomSheetDialogFragment {
    private static final String TAG = "BrowserContextMenuDialog";
    public static final String TAG_ACTION_COPY = "action_copy";
    public static final String TAG_ACTION_DOWNLOAD = "action_download";
    public static final String TAG_ACTION_SHARE = "action_share";
    public static final String TAG_URL = "url";
    private AppCompatActivity activity;
    private BrowserContextMenuDialogBinding binding;
    private final View.OnClickListener onItemClickListener = new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.BrowserContextMenuDialog$$ExternalSyntheticLambda0
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            BrowserContextMenuDialog.this.lambda$new$0(view);
        }
    };

    public static BrowserContextMenuDialog newInstance(String url) {
        BrowserContextMenuDialog browserContextMenuDialog = new BrowserContextMenuDialog();
        Bundle bundle = new Bundle();
        bundle.putString(TAG_URL, url);
        browserContextMenuDialog.setArguments(bundle);
        return browserContextMenuDialog;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity) {
            this.activity = (AppCompatActivity) context;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        BrowserContextMenuDialogBinding browserContextMenuDialogBinding = (BrowserContextMenuDialogBinding) DataBindingUtil.inflate(inflater, R.layout.browser_context_menu_dialog, container, true);
        this.binding = browserContextMenuDialogBinding;
        return browserContextMenuDialogBinding.getRoot();
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(final View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (this.activity == null) {
            this.activity = (AppCompatActivity) getActivity();
        }
        view.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.tachibana.downloader.ui.browser.BrowserContextMenuDialog.1
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                BottomSheetBehavior from = BottomSheetBehavior.from((FrameLayout) ((BottomSheetDialog) BrowserContextMenuDialog.this.getDialog()).findViewById(R.id.design_bottom_sheet));
                from.setState(3);
                from.setPeekHeight(0);
            }
        });
        String string = getArguments().getString(TAG_URL);
        if (string != null) {
            this.binding.title.setText(string);
        }
        this.binding.share.setOnClickListener(this.onItemClickListener);
        this.binding.downloadFromLink.setOnClickListener(this.onItemClickListener);
        this.binding.copyLink.setOnClickListener(this.onItemClickListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(View view) {
        Intent intent = new Intent();
        intent.putExtra(TAG_URL, getArguments().getString(TAG_URL));
        int id = view.getId();
        if (id == R.id.copy_link) {
            intent.setAction(TAG_ACTION_COPY);
        } else if (id == R.id.download_from_link) {
            intent.setAction(TAG_ACTION_DOWNLOAD);
        } else if (id == R.id.share) {
            intent.setAction(TAG_ACTION_SHARE);
        }
        finish(intent, FragmentCallback.ResultCode.OK);
    }

    private void finish(Intent intent, FragmentCallback.ResultCode code) {
        dismiss();
        ((FragmentCallback) this.activity).fragmentFinished(intent, code);
    }
}
