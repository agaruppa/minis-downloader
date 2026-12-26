package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.customview.FixHintTextInputEditText;
import com.tachibana.downloader.ui.details.DownloadDetailsViewModel;

/* loaded from: classes3.dex */
public abstract class DialogDownloadDetailsBinding extends ViewDataBinding {
    public final MaterialButton calculateMd5Hash;
    public final MaterialButton calculateSha256Hash;
    public final FixHintTextInputEditText checksum;
    public final ImageButton checksumClipboardButton;
    public final TextView checksumTitle;
    public final LinearLayout content;
    public final TextView dateAdded;
    public final TextInputEditText description;
    public final TextView downloaded;
    public final ImageButton folderChooserButton;
    public final TextView freeSpace;
    public final ContentLoadingProgressBar initProgress;
    public final TextInputLayout layoutChecksum;
    public final TextInputLayout layoutDescription;
    public final TextInputLayout layoutLink;
    public final TextInputLayout layoutName;
    public final TextInputLayout layoutSavePath;
    public final TextInputEditText link;

    @Bindable
    protected DownloadDetailsViewModel mViewModel;
    public final TextView md5Hash;
    public final ContentLoadingProgressBar md5HashProgress;
    public final TextInputEditText name;
    public final TextView numPieces;
    public final CheckBox retry;
    public final TextInputEditText savePath;
    public final TextView sha256Hash;
    public final ContentLoadingProgressBar sha256HashProgress;
    public final CheckBox unmeteredConnectionsOnly;
    public final ImageButton urlClipboardButton;
    public final TextView userAgent;

    public abstract void setViewModel(DownloadDetailsViewModel viewModel);

    protected DialogDownloadDetailsBinding(Object _bindingComponent, View _root, int _localFieldCount, MaterialButton calculateMd5Hash, MaterialButton calculateSha256Hash, FixHintTextInputEditText checksum, ImageButton checksumClipboardButton, TextView checksumTitle, LinearLayout content, TextView dateAdded, TextInputEditText description, TextView downloaded, ImageButton folderChooserButton, TextView freeSpace, ContentLoadingProgressBar initProgress, TextInputLayout layoutChecksum, TextInputLayout layoutDescription, TextInputLayout layoutLink, TextInputLayout layoutName, TextInputLayout layoutSavePath, TextInputEditText link, TextView md5Hash, ContentLoadingProgressBar md5HashProgress, TextInputEditText name, TextView numPieces, CheckBox retry, TextInputEditText savePath, TextView sha256Hash, ContentLoadingProgressBar sha256HashProgress, CheckBox unmeteredConnectionsOnly, ImageButton urlClipboardButton, TextView userAgent) {
        super(_bindingComponent, _root, _localFieldCount);
        this.calculateMd5Hash = calculateMd5Hash;
        this.calculateSha256Hash = calculateSha256Hash;
        this.checksum = checksum;
        this.checksumClipboardButton = checksumClipboardButton;
        this.checksumTitle = checksumTitle;
        this.content = content;
        this.dateAdded = dateAdded;
        this.description = description;
        this.downloaded = downloaded;
        this.folderChooserButton = folderChooserButton;
        this.freeSpace = freeSpace;
        this.initProgress = initProgress;
        this.layoutChecksum = layoutChecksum;
        this.layoutDescription = layoutDescription;
        this.layoutLink = layoutLink;
        this.layoutName = layoutName;
        this.layoutSavePath = layoutSavePath;
        this.link = link;
        this.md5Hash = md5Hash;
        this.md5HashProgress = md5HashProgress;
        this.name = name;
        this.numPieces = numPieces;
        this.retry = retry;
        this.savePath = savePath;
        this.sha256Hash = sha256Hash;
        this.sha256HashProgress = sha256HashProgress;
        this.unmeteredConnectionsOnly = unmeteredConnectionsOnly;
        this.urlClipboardButton = urlClipboardButton;
        this.userAgent = userAgent;
    }

    public DownloadDetailsViewModel getViewModel() {
        return this.mViewModel;
    }

    public static DialogDownloadDetailsBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogDownloadDetailsBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (DialogDownloadDetailsBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_download_details, root, attachToRoot, component);
    }

    public static DialogDownloadDetailsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogDownloadDetailsBinding inflate(LayoutInflater inflater, Object component) {
        return (DialogDownloadDetailsBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_download_details, null, false, component);
    }

    public static DialogDownloadDetailsBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogDownloadDetailsBinding bind(View view, Object component) {
        return (DialogDownloadDetailsBinding) bind(component, view, R.layout.dialog_download_details);
    }
}
