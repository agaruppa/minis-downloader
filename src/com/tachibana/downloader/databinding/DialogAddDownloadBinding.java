package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.adddownload.AddDownloadViewModel;
import com.tachibana.downloader.ui.customview.ExpansionHeader;
import com.tachibana.downloader.ui.customview.FixHintTextInputEditText;
import net.cachapa.expandablelayout.ExpandableLayout;

/* loaded from: classes3.dex */
public abstract class DialogAddDownloadBinding extends ViewDataBinding {
    public final ImageButton addUserAgent;
    public final ExpandableLayout advancedLayout;
    public final LinearLayout afterFetchLayout;
    public final FixHintTextInputEditText checksum;
    public final ImageButton checksumClipboardButton;
    public final TextView checksumTitle;
    public final TextInputEditText description;
    public final ExpansionHeader expansionHeader;
    public final ContentLoadingProgressBar fetchProgress;
    public final ImageButton folderChooserButton;
    public final TextView freeSpace;
    public final TextInputLayout layoutChecksum;
    public final TextInputLayout layoutDescription;
    public final TextInputLayout layoutLink;
    public final TextInputLayout layoutName;
    public final TextInputLayout layoutReferer;
    public final TextInputLayout layoutSavePath;
    public final TextInputEditText link;

    @Bindable
    protected AddDownloadViewModel mViewModel;
    public final TextInputEditText name;
    public final RelativeLayout partialSupportWarning;
    public final ImageView partialSupportWarningImg;
    public final TextView piecesNumber;
    public final AppCompatSeekBar piecesNumberSelect;
    public final TextInputEditText piecesNumberValue;
    public final FixHintTextInputEditText referer;
    public final ImageButton refererClipboardButton;
    public final TextView refererTitle;
    public final CheckBox replaceFile;
    public final CheckBox retry;
    public final TextInputEditText savePath;
    public final TextView size;
    public final CheckBox uncompressArchive;
    public final CheckBox unmeteredConnectionsOnly;
    public final ImageButton urlClipboardButton;
    public final Spinner userAgent;
    public final TextView userAgentTitle;

    public abstract void setViewModel(AddDownloadViewModel viewModel);

    protected DialogAddDownloadBinding(Object _bindingComponent, View _root, int _localFieldCount, ImageButton addUserAgent, ExpandableLayout advancedLayout, LinearLayout afterFetchLayout, FixHintTextInputEditText checksum, ImageButton checksumClipboardButton, TextView checksumTitle, TextInputEditText description, ExpansionHeader expansionHeader, ContentLoadingProgressBar fetchProgress, ImageButton folderChooserButton, TextView freeSpace, TextInputLayout layoutChecksum, TextInputLayout layoutDescription, TextInputLayout layoutLink, TextInputLayout layoutName, TextInputLayout layoutReferer, TextInputLayout layoutSavePath, TextInputEditText link, TextInputEditText name, RelativeLayout partialSupportWarning, ImageView partialSupportWarningImg, TextView piecesNumber, AppCompatSeekBar piecesNumberSelect, TextInputEditText piecesNumberValue, FixHintTextInputEditText referer, ImageButton refererClipboardButton, TextView refererTitle, CheckBox replaceFile, CheckBox retry, TextInputEditText savePath, TextView size, CheckBox uncompressArchive, CheckBox unmeteredConnectionsOnly, ImageButton urlClipboardButton, Spinner userAgent, TextView userAgentTitle) {
        super(_bindingComponent, _root, _localFieldCount);
        this.addUserAgent = addUserAgent;
        this.advancedLayout = advancedLayout;
        this.afterFetchLayout = afterFetchLayout;
        this.checksum = checksum;
        this.checksumClipboardButton = checksumClipboardButton;
        this.checksumTitle = checksumTitle;
        this.description = description;
        this.expansionHeader = expansionHeader;
        this.fetchProgress = fetchProgress;
        this.folderChooserButton = folderChooserButton;
        this.freeSpace = freeSpace;
        this.layoutChecksum = layoutChecksum;
        this.layoutDescription = layoutDescription;
        this.layoutLink = layoutLink;
        this.layoutName = layoutName;
        this.layoutReferer = layoutReferer;
        this.layoutSavePath = layoutSavePath;
        this.link = link;
        this.name = name;
        this.partialSupportWarning = partialSupportWarning;
        this.partialSupportWarningImg = partialSupportWarningImg;
        this.piecesNumber = piecesNumber;
        this.piecesNumberSelect = piecesNumberSelect;
        this.piecesNumberValue = piecesNumberValue;
        this.referer = referer;
        this.refererClipboardButton = refererClipboardButton;
        this.refererTitle = refererTitle;
        this.replaceFile = replaceFile;
        this.retry = retry;
        this.savePath = savePath;
        this.size = size;
        this.uncompressArchive = uncompressArchive;
        this.unmeteredConnectionsOnly = unmeteredConnectionsOnly;
        this.urlClipboardButton = urlClipboardButton;
        this.userAgent = userAgent;
        this.userAgentTitle = userAgentTitle;
    }

    public AddDownloadViewModel getViewModel() {
        return this.mViewModel;
    }

    public static DialogAddDownloadBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogAddDownloadBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (DialogAddDownloadBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_add_download, root, attachToRoot, component);
    }

    public static DialogAddDownloadBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogAddDownloadBinding inflate(LayoutInflater inflater, Object component) {
        return (DialogAddDownloadBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_add_download, null, false, component);
    }

    public static DialogAddDownloadBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogAddDownloadBinding bind(View view, Object component) {
        return (DialogAddDownloadBinding) bind(component, view, R.layout.dialog_add_download);
    }
}
