package com.tachibana.downloader.databinding;

import android.content.res.Resources;
import android.util.SparseIntArray;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.core.widget.NestedScrollView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.InverseBindingListener;
import androidx.databinding.ObservableBoolean;
import androidx.databinding.ObservableInt;
import androidx.databinding.ViewDataBinding;
import androidx.databinding.adapters.CompoundButtonBindingAdapter;
import androidx.databinding.adapters.SeekBarBindingAdapter;
import androidx.databinding.adapters.TextViewBindingAdapter;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.utils.BindingAdapterUtils;
import com.tachibana.downloader.ui.adddownload.AddDownloadParams;
import com.tachibana.downloader.ui.adddownload.AddDownloadViewModel;
import com.tachibana.downloader.ui.customview.ExpansionHeader;
import com.tachibana.downloader.ui.customview.FixHintTextInputEditText;
import net.cachapa.expandablelayout.ExpandableLayout;

/* loaded from: classes3.dex */
public class DialogAddDownloadBindingImpl extends DialogAddDownloadBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    private static final SparseIntArray sViewsWithIds;
    private InverseBindingListener checksumandroidTextAttrChanged;
    private InverseBindingListener descriptionandroidTextAttrChanged;
    private InverseBindingListener linkandroidTextAttrChanged;
    private long mDirtyFlags;
    private final NestedScrollView mboundView0;
    private InverseBindingListener nameandroidTextAttrChanged;
    private InverseBindingListener refererandroidTextAttrChanged;
    private InverseBindingListener replaceFileandroidCheckedAttrChanged;
    private InverseBindingListener retryandroidCheckedAttrChanged;
    private InverseBindingListener uncompressArchiveandroidCheckedAttrChanged;
    private InverseBindingListener unmeteredConnectionsOnlyandroidCheckedAttrChanged;

    static {
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.layout_link, 18);
        sparseIntArray.put(R.id.fetch_progress, 19);
        sparseIntArray.put(R.id.layout_name, 20);
        sparseIntArray.put(R.id.layout_save_path, 21);
        sparseIntArray.put(R.id.folder_chooser_button, 22);
        sparseIntArray.put(R.id.after_fetch_layout, 23);
        sparseIntArray.put(R.id.partial_support_warning, 24);
        sparseIntArray.put(R.id.partial_support_warning_img, 25);
        sparseIntArray.put(R.id.expansion_header, 26);
        sparseIntArray.put(R.id.advanced_layout, 27);
        sparseIntArray.put(R.id.layout_description, 28);
        sparseIntArray.put(R.id.pieces_number, 29);
        sparseIntArray.put(R.id.user_agent_title, 30);
        sparseIntArray.put(R.id.user_agent, 31);
        sparseIntArray.put(R.id.add_user_agent, 32);
        sparseIntArray.put(R.id.checksum_title, 33);
        sparseIntArray.put(R.id.layout_checksum, 34);
        sparseIntArray.put(R.id.referer_title, 35);
        sparseIntArray.put(R.id.layout_referer, 36);
    }

    public DialogAddDownloadBindingImpl(DataBindingComponent bindingComponent, View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 37, sIncludes, sViewsWithIds));
    }

    private DialogAddDownloadBindingImpl(DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 4, (ImageButton) bindings[32], (ExpandableLayout) bindings[27], (LinearLayout) bindings[23], (FixHintTextInputEditText) bindings[14], (ImageButton) bindings[15], (TextView) bindings[33], (TextInputEditText) bindings[11], (ExpansionHeader) bindings[26], (ContentLoadingProgressBar) bindings[19], (ImageButton) bindings[22], (TextView) bindings[5], (TextInputLayout) bindings[34], (TextInputLayout) bindings[28], (TextInputLayout) bindings[18], (TextInputLayout) bindings[20], (TextInputLayout) bindings[36], (TextInputLayout) bindings[21], (TextInputEditText) bindings[1], (TextInputEditText) bindings[3], (RelativeLayout) bindings[24], (ImageView) bindings[25], (TextView) bindings[29], (AppCompatSeekBar) bindings[12], (TextInputEditText) bindings[13], (FixHintTextInputEditText) bindings[16], (ImageButton) bindings[17], (TextView) bindings[35], (CheckBox) bindings[8], (CheckBox) bindings[7], (TextInputEditText) bindings[4], (TextView) bindings[6], (CheckBox) bindings[9], (CheckBox) bindings[10], (ImageButton) bindings[2], (Spinner) bindings[31], (TextView) bindings[30]);
        this.checksumandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.1
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                String textString = TextViewBindingAdapter.getTextString(DialogAddDownloadBindingImpl.this.checksum);
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setChecksum(textString);
            }
        };
        this.descriptionandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.2
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                String textString = TextViewBindingAdapter.getTextString(DialogAddDownloadBindingImpl.this.description);
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setDescription(textString);
            }
        };
        this.linkandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.3
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                String textString = TextViewBindingAdapter.getTextString(DialogAddDownloadBindingImpl.this.link);
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setUrl(textString);
            }
        };
        this.nameandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.4
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                String textString = TextViewBindingAdapter.getTextString(DialogAddDownloadBindingImpl.this.name);
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setFileName(textString);
            }
        };
        this.refererandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.5
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                String textString = TextViewBindingAdapter.getTextString(DialogAddDownloadBindingImpl.this.referer);
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setReferer(textString);
            }
        };
        this.replaceFileandroidCheckedAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.6
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                boolean isChecked = DialogAddDownloadBindingImpl.this.replaceFile.isChecked();
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setReplaceFile(isChecked);
            }
        };
        this.retryandroidCheckedAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.7
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                boolean isChecked = DialogAddDownloadBindingImpl.this.retry.isChecked();
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setRetry(isChecked);
            }
        };
        this.uncompressArchiveandroidCheckedAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.8
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                boolean isChecked = DialogAddDownloadBindingImpl.this.uncompressArchive.isChecked();
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setUncompressArchive(isChecked);
            }
        };
        this.unmeteredConnectionsOnlyandroidCheckedAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogAddDownloadBindingImpl.9
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                AddDownloadParams addDownloadParams;
                boolean isChecked = DialogAddDownloadBindingImpl.this.unmeteredConnectionsOnly.isChecked();
                AddDownloadViewModel addDownloadViewModel = DialogAddDownloadBindingImpl.this.mViewModel;
                if (addDownloadViewModel == null || (addDownloadParams = addDownloadViewModel.params) == null) {
                    return;
                }
                addDownloadParams.setUnmeteredConnectionsOnly(isChecked);
            }
        };
        this.mDirtyFlags = -1L;
        this.checksum.setTag(null);
        this.checksumClipboardButton.setTag(null);
        this.description.setTag(null);
        this.freeSpace.setTag(null);
        this.link.setTag(null);
        NestedScrollView nestedScrollView = (NestedScrollView) bindings[0];
        this.mboundView0 = nestedScrollView;
        nestedScrollView.setTag(null);
        this.name.setTag(null);
        this.piecesNumberSelect.setTag(null);
        this.piecesNumberValue.setTag(null);
        this.referer.setTag(null);
        this.refererClipboardButton.setTag(null);
        this.replaceFile.setTag(null);
        this.retry.setTag(null);
        this.savePath.setTag(null);
        this.size.setTag(null);
        this.uncompressArchive.setTag(null);
        this.unmeteredConnectionsOnly.setTag(null);
        this.urlClipboardButton.setTag(null);
        setRootTag(root);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 262144L;
        }
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            return this.mDirtyFlags != 0;
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int variableId, Object variable) {
        if (22 != variableId) {
            return false;
        }
        setViewModel((AddDownloadViewModel) variable);
        return true;
    }

    @Override // com.tachibana.downloader.databinding.DialogAddDownloadBinding
    public void setViewModel(AddDownloadViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        notifyPropertyChanged(22);
        super.requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        if (localFieldId == 0) {
            return onChangeViewModelParams((AddDownloadParams) object, fieldId);
        }
        if (localFieldId == 1) {
            return onChangeViewModelShowClipboardButton((ObservableBoolean) object, fieldId);
        }
        if (localFieldId == 2) {
            return onChangeViewModelEnableUncompressArchive((ObservableBoolean) object, fieldId);
        }
        if (localFieldId != 3) {
            return false;
        }
        return onChangeViewModelMaxNumPieces((ObservableInt) object, fieldId);
    }

    private boolean onChangeViewModelParams(AddDownloadParams ViewModelParams, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 1;
            }
            return true;
        }
        if (fieldId == 21) {
            synchronized (this) {
                this.mDirtyFlags |= 32;
            }
            return true;
        }
        if (fieldId == 8) {
            synchronized (this) {
                this.mDirtyFlags |= 64;
            }
            return true;
        }
        if (fieldId == 4) {
            synchronized (this) {
                this.mDirtyFlags |= 128;
            }
            return true;
        }
        if (fieldId == 17) {
            synchronized (this) {
                this.mDirtyFlags |= 256;
            }
            return true;
        }
        if (fieldId == 18) {
            synchronized (this) {
                this.mDirtyFlags |= 512;
            }
            return true;
        }
        if (fieldId == 14) {
            synchronized (this) {
                this.mDirtyFlags |= 1024;
            }
            return true;
        }
        if (fieldId == 13) {
            synchronized (this) {
                this.mDirtyFlags |= 2048;
            }
            return true;
        }
        if (fieldId == 19) {
            synchronized (this) {
                this.mDirtyFlags |= 4096;
            }
            return true;
        }
        if (fieldId == 20) {
            synchronized (this) {
                this.mDirtyFlags |= 8192;
            }
            return true;
        }
        if (fieldId == 2) {
            synchronized (this) {
                this.mDirtyFlags |= 16384;
            }
            return true;
        }
        if (fieldId == 11) {
            synchronized (this) {
                this.mDirtyFlags |= 32768;
            }
            return true;
        }
        if (fieldId == 1) {
            synchronized (this) {
                this.mDirtyFlags |= 65536;
            }
            return true;
        }
        if (fieldId != 12) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 131072;
        }
        return true;
    }

    private boolean onChangeViewModelShowClipboardButton(ObservableBoolean ViewModelShowClipboardButton, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelEnableUncompressArchive(ObservableBoolean ViewModelEnableUncompressArchive, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelMaxNumPieces(ObservableInt ViewModelMaxNumPieces, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    /* JADX WARN: Code restructure failed: missing block: B:91:0x0193, code lost:
    
        if (r10 != false) goto L114;
     */
    /* JADX WARN: Removed duplicated region for block: B:158:0x01c3  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x0174  */
    /* JADX WARN: Removed duplicated region for block: B:94:0x019d  */
    @Override // androidx.databinding.ViewDataBinding
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void executeBindings() {
        long j = 0L;
        long j2 = 266257;
        char c = 0;
        String str = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        String str6 = null;
        long j3 = 393233;
        long j4 = 262673;
        long j5 = 0;
        long j6 = 0;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        boolean z4 = false;
        int i4 = 0;
        String str7 = null;
        long j7 = 0L;
        String str8 = null;
        String str9 = null;
        String str10 = null;
        String str11 = null;
        String str12 = null;
        long j8 = 0;
        long j9 = 0;
        boolean z5 = false;
        boolean z6 = false;
        boolean z7 = false;
        boolean z8 = false;
        long j10 = 0L;
        synchronized (this) {
            j = this.mDirtyFlags;
            this.mDirtyFlags = 0L;
        }
        AddDownloadViewModel addDownloadViewModel = this.mViewModel;
        if ((524287 & j) != 0) {
            if ((524273 & j) != 0) {
                AddDownloadParams addDownloadParams = addDownloadViewModel != null ? addDownloadViewModel.params : null;
                updateRegistration(0, addDownloadParams);
                str = ((j & 262193) == 0 || addDownloadParams == null) ? null : addDownloadParams.getUrl();
                str2 = ((j & 327697) == 0 || addDownloadParams == null) ? null : addDownloadParams.getChecksum();
                str8 = ((j & 262289) == 0 || addDownloadParams == null) ? null : addDownloadParams.getDirName();
                z5 = ((j & 263185) == 0 || addDownloadParams == null) ? false : addDownloadParams.isRetry();
                z6 = ((j & 270353) == 0 || addDownloadParams == null) ? false : addDownloadParams.isUnmeteredConnectionsOnly();
                str9 = ((j & 262225) == 0 || addDownloadParams == null) ? null : addDownloadParams.getFileName();
                j8 = ((j & 262673) == 0 || addDownloadParams == null) ? 0L : addDownloadParams.getTotalBytes();
                z7 = ((j & 266257) == 0 || addDownloadParams == null) ? false : addDownloadParams.isUncompressArchive();
                j9 = ((j & 262417) == 0 || addDownloadParams == null) ? 0L : addDownloadParams.getStorageFreeSpace();
                str10 = ((j & 278545) == 0 || addDownloadParams == null) ? null : addDownloadParams.getDescription();
                z8 = ((j & 264209) == 0 || addDownloadParams == null) ? false : addDownloadParams.isReplaceFile();
                str11 = ((j & 393233) == 0 || addDownloadParams == null) ? null : addDownloadParams.getReferer();
                if ((j & 294929) != 0) {
                    int numPieces = addDownloadParams != null ? addDownloadParams.getNumPieces() : 0;
                    str12 = String.valueOf(numPieces);
                    i2 = numPieces - 1;
                } else {
                    str12 = null;
                    i2 = 0;
                }
            } else {
                str = null;
                str2 = null;
                str8 = null;
                str9 = null;
                str10 = null;
                str11 = null;
                str12 = null;
                j8 = 0;
                j9 = 0;
                i2 = 0;
                z5 = false;
                z6 = false;
                z7 = false;
                z8 = false;
            }
            long j11 = j & 262162;
            int i5 = 8;
            c = 0;
            if (j11 != 0) {
                ObservableBoolean observableBoolean = addDownloadViewModel != null ? addDownloadViewModel.showClipboardButton : null;
                updateRegistration(1, observableBoolean);
                boolean z9 = observableBoolean != null ? observableBoolean.get() : false;
                if (j11 != 0) {
                    j |= z9 ? 4194304L : 2097152L;
                }
                if (!z9) {
                    i3 = 8;
                    j10 = j & 262164;
                    j2 = 266257;
                    if (j10 != 0) {
                        ObservableBoolean observableBoolean2 = addDownloadViewModel != null ? addDownloadViewModel.enableUncompressArchive : null;
                        updateRegistration(2, observableBoolean2);
                        boolean z10 = observableBoolean2 != null ? observableBoolean2.get() : false;
                        if (j10 != 0) {
                            j |= z10 ? 1048576L : 524288L;
                        }
                    }
                    i5 = 0;
                    if ((j & 262168) == 0) {
                        ObservableInt observableInt = addDownloadViewModel != null ? addDownloadViewModel.maxNumPieces : null;
                        updateRegistration(3, observableInt);
                        i = (observableInt != null ? observableInt.get() : 0) - 1;
                        str3 = str8;
                        z = z5;
                        z3 = z7;
                        j6 = j9;
                        str4 = str10;
                        z4 = z8;
                        str5 = str11;
                        str6 = str12;
                        i4 = i5;
                    } else {
                        str3 = str8;
                        z = z5;
                        z3 = z7;
                        j6 = j9;
                        str4 = str10;
                        z4 = z8;
                        str5 = str11;
                        str6 = str12;
                        i4 = i5;
                        i = 0;
                    }
                    j3 = 393233;
                    z2 = z6;
                    str7 = str9;
                    j4 = 262673;
                    j5 = j8;
                }
            }
            i3 = 0;
            j10 = j & 262164;
            j2 = 266257;
            if (j10 != 0) {
            }
            i5 = 0;
            if ((j & 262168) == 0) {
            }
            j3 = 393233;
            z2 = z6;
            str7 = str9;
            j4 = 262673;
            j5 = j8;
        } else {
            j2 = 266257;
            c = 0;
            str = null;
            str2 = null;
            str3 = null;
            str4 = null;
            str5 = null;
            str6 = null;
            j3 = 393233;
            j4 = 262673;
            j5 = 0;
            j6 = 0;
            i = 0;
            i2 = 0;
            i3 = 0;
            z = false;
            z2 = false;
            z3 = false;
            z4 = false;
            i4 = 0;
            str7 = null;
        }
        if ((j & 327697) != 0) {
            TextViewBindingAdapter.setText(this.checksum, str2);
        }
        if ((j & 262144) != 0) {
            TextViewBindingAdapter.setTextWatcher(this.checksum, null, null, null, this.checksumandroidTextAttrChanged);
            TextViewBindingAdapter.setTextWatcher(this.description, null, null, null, this.descriptionandroidTextAttrChanged);
            TextViewBindingAdapter.setTextWatcher(this.link, null, null, null, this.linkandroidTextAttrChanged);
            TextViewBindingAdapter.setTextWatcher(this.name, null, null, null, this.nameandroidTextAttrChanged);
            FixHintTextInputEditText fixHintTextInputEditText = this.referer;
            Resources resources = this.referer.getResources();
            j7 = j;
            Object[] objArr = new Object[1];
            objArr[c] = this.referer.getResources().getString(R.string.referer);
            fixHintTextInputEditText.setHint(resources.getString(R.string.referer_description, objArr));
            TextViewBindingAdapter.setTextWatcher(this.referer, null, null, null, this.refererandroidTextAttrChanged);
            CompoundButtonBindingAdapter.setListeners(this.replaceFile, null, this.replaceFileandroidCheckedAttrChanged);
            CompoundButtonBindingAdapter.setListeners(this.retry, null, this.retryandroidCheckedAttrChanged);
            CompoundButtonBindingAdapter.setListeners(this.uncompressArchive, null, this.uncompressArchiveandroidCheckedAttrChanged);
            CompoundButtonBindingAdapter.setListeners(this.unmeteredConnectionsOnly, null, this.unmeteredConnectionsOnlyandroidCheckedAttrChanged);
        } else {
            j7 = j;
        }
        if ((j7 & 262162) != 0) {
            this.checksumClipboardButton.setVisibility(i3);
            this.refererClipboardButton.setVisibility(i3);
            this.urlClipboardButton.setVisibility(i3);
        }
        if ((j7 & 278545) != 0) {
            TextViewBindingAdapter.setText(this.description, str4);
        }
        if ((j7 & 262417) != 0) {
            BindingAdapterUtils.formatFileSize(this.freeSpace, j6, this.freeSpace.getResources().getString(R.string.storage_free_space));
        }
        if ((j7 & 262193) != 0) {
            TextViewBindingAdapter.setText(this.link, str);
        }
        if ((j7 & 262225) != 0) {
            TextViewBindingAdapter.setText(this.name, str7);
        }
        if ((j7 & 294929) != 0) {
            SeekBarBindingAdapter.setProgress(this.piecesNumberSelect, i2);
            TextViewBindingAdapter.setText(this.piecesNumberValue, str6);
        }
        if ((j7 & 262168) != 0) {
            this.piecesNumberSelect.setMax(i);
        }
        if ((j7 & j3) != 0) {
            TextViewBindingAdapter.setText(this.referer, str5);
        }
        if ((j7 & 264209) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.replaceFile, z4);
        }
        if ((j7 & 263185) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.retry, z);
        }
        if ((j7 & 262289) != 0) {
            TextViewBindingAdapter.setText(this.savePath, str3);
        }
        if ((j7 & j4) != 0) {
            BindingAdapterUtils.formatFileSize(this.size, j5, this.size.getResources().getString(R.string.download_size));
        }
        if ((j7 & 262164) != 0) {
            this.uncompressArchive.setVisibility(i4);
        }
        if ((j7 & j2) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.uncompressArchive, z3);
        }
        if ((j7 & 270353) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.unmeteredConnectionsOnly, z2);
        }
    }
}
