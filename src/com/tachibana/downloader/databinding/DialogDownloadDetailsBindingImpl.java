package com.tachibana.downloader.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.core.widget.NestedScrollView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.InverseBindingListener;
import androidx.databinding.ObservableBoolean;
import androidx.databinding.ViewDataBinding;
import androidx.databinding.adapters.CompoundButtonBindingAdapter;
import androidx.databinding.adapters.TextViewBindingAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.utils.BindingAdapterUtils;
import com.tachibana.downloader.generated.callback.OnClickListener;
import com.tachibana.downloader.ui.customview.FixHintTextInputEditText;
import com.tachibana.downloader.ui.details.DownloadDetailsInfo;
import com.tachibana.downloader.ui.details.DownloadDetailsMutableParams;
import com.tachibana.downloader.ui.details.DownloadDetailsViewModel;
import org.tukaani.xz.common.Util;

/* loaded from: classes3.dex */
public class DialogDownloadDetailsBindingImpl extends DialogDownloadDetailsBinding implements OnClickListener.Listener {
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    private static final SparseIntArray sViewsWithIds;
    private InverseBindingListener checksumandroidTextAttrChanged;
    private InverseBindingListener descriptionandroidTextAttrChanged;
    private InverseBindingListener linkandroidTextAttrChanged;
    private final View.OnClickListener mCallback1;
    private final View.OnClickListener mCallback2;
    private long mDirtyFlags;
    private final NestedScrollView mboundView0;
    private final LinearLayout mboundView16;
    private final LinearLayout mboundView20;
    private InverseBindingListener nameandroidTextAttrChanged;
    private InverseBindingListener retryandroidCheckedAttrChanged;
    private InverseBindingListener unmeteredConnectionsOnlyandroidCheckedAttrChanged;

    static {
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.layout_link, 25);
        sparseIntArray.put(R.id.layout_name, 26);
        sparseIntArray.put(R.id.layout_description, 27);
        sparseIntArray.put(R.id.layout_save_path, 28);
        sparseIntArray.put(R.id.folder_chooser_button, 29);
        sparseIntArray.put(R.id.checksum_title, 30);
        sparseIntArray.put(R.id.layout_checksum, 31);
    }

    public DialogDownloadDetailsBindingImpl(DataBindingComponent bindingComponent, View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 32, sIncludes, sViewsWithIds));
    }

    private DialogDownloadDetailsBindingImpl(DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 3, (MaterialButton) bindings[17], (MaterialButton) bindings[21], (FixHintTextInputEditText) bindings[14], (ImageButton) bindings[15], (TextView) bindings[30], (LinearLayout) bindings[2], (TextView) bindings[13], (TextInputEditText) bindings[6], (TextView) bindings[11], (ImageButton) bindings[29], (TextView) bindings[8], (ContentLoadingProgressBar) bindings[1], (TextInputLayout) bindings[31], (TextInputLayout) bindings[27], (TextInputLayout) bindings[25], (TextInputLayout) bindings[26], (TextInputLayout) bindings[28], (TextInputEditText) bindings[3], (TextView) bindings[19], (ContentLoadingProgressBar) bindings[18], (TextInputEditText) bindings[5], (TextView) bindings[12], (CheckBox) bindings[10], (TextInputEditText) bindings[7], (TextView) bindings[23], (ContentLoadingProgressBar) bindings[22], (CheckBox) bindings[9], (ImageButton) bindings[4], (TextView) bindings[24]);
        this.checksumandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogDownloadDetailsBindingImpl.1
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                DownloadDetailsMutableParams downloadDetailsMutableParams;
                String textString = TextViewBindingAdapter.getTextString(DialogDownloadDetailsBindingImpl.this.checksum);
                DownloadDetailsViewModel downloadDetailsViewModel = DialogDownloadDetailsBindingImpl.this.mViewModel;
                if (downloadDetailsViewModel == null || (downloadDetailsMutableParams = downloadDetailsViewModel.mutableParams) == null) {
                    return;
                }
                downloadDetailsMutableParams.setChecksum(textString);
            }
        };
        this.descriptionandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogDownloadDetailsBindingImpl.2
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                DownloadDetailsMutableParams downloadDetailsMutableParams;
                String textString = TextViewBindingAdapter.getTextString(DialogDownloadDetailsBindingImpl.this.description);
                DownloadDetailsViewModel downloadDetailsViewModel = DialogDownloadDetailsBindingImpl.this.mViewModel;
                if (downloadDetailsViewModel == null || (downloadDetailsMutableParams = downloadDetailsViewModel.mutableParams) == null) {
                    return;
                }
                downloadDetailsMutableParams.setDescription(textString);
            }
        };
        this.linkandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogDownloadDetailsBindingImpl.3
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                DownloadDetailsMutableParams downloadDetailsMutableParams;
                String textString = TextViewBindingAdapter.getTextString(DialogDownloadDetailsBindingImpl.this.link);
                DownloadDetailsViewModel downloadDetailsViewModel = DialogDownloadDetailsBindingImpl.this.mViewModel;
                if (downloadDetailsViewModel == null || (downloadDetailsMutableParams = downloadDetailsViewModel.mutableParams) == null) {
                    return;
                }
                downloadDetailsMutableParams.setUrl(textString);
            }
        };
        this.nameandroidTextAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogDownloadDetailsBindingImpl.4
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                DownloadDetailsMutableParams downloadDetailsMutableParams;
                String textString = TextViewBindingAdapter.getTextString(DialogDownloadDetailsBindingImpl.this.name);
                DownloadDetailsViewModel downloadDetailsViewModel = DialogDownloadDetailsBindingImpl.this.mViewModel;
                if (downloadDetailsViewModel == null || (downloadDetailsMutableParams = downloadDetailsViewModel.mutableParams) == null) {
                    return;
                }
                downloadDetailsMutableParams.setFileName(textString);
            }
        };
        this.retryandroidCheckedAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogDownloadDetailsBindingImpl.5
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                DownloadDetailsMutableParams downloadDetailsMutableParams;
                boolean isChecked = DialogDownloadDetailsBindingImpl.this.retry.isChecked();
                DownloadDetailsViewModel downloadDetailsViewModel = DialogDownloadDetailsBindingImpl.this.mViewModel;
                if (downloadDetailsViewModel == null || (downloadDetailsMutableParams = downloadDetailsViewModel.mutableParams) == null) {
                    return;
                }
                downloadDetailsMutableParams.setRetry(isChecked);
            }
        };
        this.unmeteredConnectionsOnlyandroidCheckedAttrChanged = new InverseBindingListener() { // from class: com.tachibana.downloader.databinding.DialogDownloadDetailsBindingImpl.6
            @Override // androidx.databinding.InverseBindingListener
            public void onChange() {
                DownloadDetailsMutableParams downloadDetailsMutableParams;
                boolean isChecked = DialogDownloadDetailsBindingImpl.this.unmeteredConnectionsOnly.isChecked();
                DownloadDetailsViewModel downloadDetailsViewModel = DialogDownloadDetailsBindingImpl.this.mViewModel;
                if (downloadDetailsViewModel == null || (downloadDetailsMutableParams = downloadDetailsViewModel.mutableParams) == null) {
                    return;
                }
                downloadDetailsMutableParams.setUnmeteredConnectionsOnly(isChecked);
            }
        };
        this.mDirtyFlags = -1L;
        this.calculateMd5Hash.setTag(null);
        this.calculateSha256Hash.setTag(null);
        this.checksum.setTag(null);
        this.checksumClipboardButton.setTag(null);
        this.content.setTag(null);
        this.dateAdded.setTag(null);
        this.description.setTag(null);
        this.downloaded.setTag(null);
        this.freeSpace.setTag(null);
        this.initProgress.setTag(null);
        this.link.setTag(null);
        NestedScrollView nestedScrollView = (NestedScrollView) bindings[0];
        this.mboundView0 = nestedScrollView;
        nestedScrollView.setTag(null);
        LinearLayout linearLayout = (LinearLayout) bindings[16];
        this.mboundView16 = linearLayout;
        linearLayout.setTag(null);
        LinearLayout linearLayout2 = (LinearLayout) bindings[20];
        this.mboundView20 = linearLayout2;
        linearLayout2.setTag(null);
        this.md5Hash.setTag(null);
        this.md5HashProgress.setTag(null);
        this.name.setTag(null);
        this.numPieces.setTag(null);
        this.retry.setTag(null);
        this.savePath.setTag(null);
        this.sha256Hash.setTag(null);
        this.sha256HashProgress.setTag(null);
        this.unmeteredConnectionsOnly.setTag(null);
        this.urlClipboardButton.setTag(null);
        this.userAgent.setTag(null);
        setRootTag(root);
        this.mCallback2 = new OnClickListener(this, 2);
        this.mCallback1 = new OnClickListener(this, 1);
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
        setViewModel((DownloadDetailsViewModel) variable);
        return true;
    }

    @Override // com.tachibana.downloader.databinding.DialogDownloadDetailsBinding
    public void setViewModel(DownloadDetailsViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(22);
        super.requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        if (localFieldId == 0) {
            return onChangeViewModelShowClipboardButton((ObservableBoolean) object, fieldId);
        }
        if (localFieldId == 1) {
            return onChangeViewModelMutableParams((DownloadDetailsMutableParams) object, fieldId);
        }
        if (localFieldId != 2) {
            return false;
        }
        return onChangeViewModelInfo((DownloadDetailsInfo) object, fieldId);
    }

    private boolean onChangeViewModelShowClipboardButton(ObservableBoolean ViewModelShowClipboardButton, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelMutableParams(DownloadDetailsMutableParams ViewModelMutableParams, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 2;
            }
            return true;
        }
        if (fieldId == 21) {
            synchronized (this) {
                this.mDirtyFlags |= 16;
            }
            return true;
        }
        if (fieldId == 8) {
            synchronized (this) {
                this.mDirtyFlags |= 32;
            }
            return true;
        }
        if (fieldId == 2) {
            synchronized (this) {
                this.mDirtyFlags |= 64;
            }
            return true;
        }
        if (fieldId == 20) {
            synchronized (this) {
                this.mDirtyFlags |= 128;
            }
            return true;
        }
        if (fieldId == 14) {
            synchronized (this) {
                this.mDirtyFlags |= 256;
            }
            return true;
        }
        if (fieldId != 1) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 512;
        }
        return true;
    }

    private boolean onChangeViewModelInfo(DownloadDetailsInfo ViewModelInfo, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 4;
            }
            return true;
        }
        if (fieldId == 6) {
            synchronized (this) {
                this.mDirtyFlags |= 1024;
            }
            return true;
        }
        if (fieldId == 4) {
            synchronized (this) {
                this.mDirtyFlags |= 2048;
            }
            return true;
        }
        if (fieldId == 17) {
            synchronized (this) {
                this.mDirtyFlags |= 4096;
            }
            return true;
        }
        if (fieldId == 7) {
            synchronized (this) {
                this.mDirtyFlags |= 8192;
            }
            return true;
        }
        if (fieldId == 10) {
            synchronized (this) {
                this.mDirtyFlags |= 16384;
            }
            return true;
        }
        if (fieldId == 9) {
            synchronized (this) {
                this.mDirtyFlags |= 32768;
            }
            return true;
        }
        if (fieldId == 16) {
            synchronized (this) {
                this.mDirtyFlags |= 65536;
            }
            return true;
        }
        if (fieldId != 15) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 131072;
        }
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:24:0x007d  */
    /* JADX WARN: Removed duplicated region for block: B:306:0x0371  */
    /* JADX WARN: Removed duplicated region for block: B:314:0x00e0  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x00f4  */
    /* JADX WARN: Type inference failed for: r5v8, types: [android.widget.CompoundButton$OnCheckedChangeListener, androidx.databinding.adapters.TextViewBindingAdapter$AfterTextChanged, androidx.databinding.adapters.TextViewBindingAdapter$BeforeTextChanged, androidx.databinding.adapters.TextViewBindingAdapter$OnTextChanged] */
    @Override // androidx.databinding.ViewDataBinding
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void executeBindings() {
        long j = 0L;
        long j2 = 262186L;
        long j3 = 266252L;
        long j4 = 262282L;
        long j5 = 271372L;
        String str = null;
        long j6 = 0L;
        long j7 = 0L;
        long j8 = 0L;
        DownloadInfo downloadInfo = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        String str6 = null;
        String str7 = null;
        String str8 = null;
        String str9 = null;
        String str10 = null;
        String str11 = null;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        int i8 = 0;
        int i9 = 0;
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        boolean z4 = false;
        boolean z5 = false;
        boolean z6 = false;
        String str12 = null;
        String str13 = null;
        String str14 = null;
        int i10 = 0;
        String str15 = null;
        int i11 = 0;
        String str16 = null;
        int i12 = 0;
        String str17 = null;
        String str18 = null;
        String str19 = null;
        boolean z7 = false;
        String str20 = null;
        boolean z8 = false;
        int i13 = 0;
        int i14 = 0;
        int i15 = 0;
        int i16 = 0;
        int i17 = 0;
        int i18 = 0;
        long j9 = 0L;
        String str21 = null;
        long j10 = 0L;
        String str22 = null;
        String str23 = null;
        int i19 = 0;
        int i20 = 0;
        long j11 = 0L;
        long j12 = 0L;
        String str24 = null;
        int i21 = 0;
        DownloadDetailsInfo.HashSumState hashSumState = null;
        synchronized (this) {
            j = this.mDirtyFlags;
            this.mDirtyFlags = 0L;
        }
        DownloadDetailsViewModel downloadDetailsViewModel = this.mViewModel;
        if ((524287 & j) != 0) {
            long j13 = j & 262153;
            if (j13 != 0) {
                ObservableBoolean observableBoolean = downloadDetailsViewModel != null ? downloadDetailsViewModel.showClipboardButton : null;
                updateRegistration(0, observableBoolean);
                boolean z9 = observableBoolean != null ? observableBoolean.get() : false;
                if (j13 != 0) {
                    j |= z9 ? 67108864L : 33554432L;
                }
                if (!z9) {
                    i12 = 8;
                    if ((j & 263162) == 0) {
                        DownloadDetailsMutableParams downloadDetailsMutableParams = downloadDetailsViewModel != null ? downloadDetailsViewModel.mutableParams : null;
                        updateRegistration(1, downloadDetailsMutableParams);
                        str18 = ((j & 262170) == 0 || downloadDetailsMutableParams == null) ? null : downloadDetailsMutableParams.getUrl();
                        str19 = ((j & 262666) == 0 || downloadDetailsMutableParams == null) ? null : downloadDetailsMutableParams.getChecksum();
                        z7 = ((j & 262410) == 0 || downloadDetailsMutableParams == null) ? false : downloadDetailsMutableParams.isRetry();
                        str20 = ((j & 262218) == 0 || downloadDetailsMutableParams == null) ? null : downloadDetailsMutableParams.getDescription();
                        z8 = ((j & 262282) == 0 || downloadDetailsMutableParams == null) ? false : downloadDetailsMutableParams.isUnmeteredConnectionsOnly();
                        str17 = ((j & 262186) == 0 || downloadDetailsMutableParams == null) ? null : downloadDetailsMutableParams.getFileName();
                    } else {
                        str17 = null;
                        str18 = null;
                        str19 = null;
                        z7 = false;
                        str20 = null;
                        z8 = false;
                    }
                    if ((j & 523276) == 0) {
                        DownloadDetailsInfo downloadDetailsInfo = downloadDetailsViewModel != null ? downloadDetailsViewModel.info : null;
                        updateRegistration(2, downloadDetailsInfo);
                        String dirName = ((j & 264204) == 0 || downloadDetailsInfo == null) ? null : downloadDetailsInfo.getDirName();
                        long j14 = j & 294924;
                        if (j14 != 0) {
                            str9 = downloadDetailsInfo != null ? downloadDetailsInfo.getMd5Hash() : null;
                            z = str9 == null;
                            if (j14 != 0) {
                                j |= z ? 68719476736L : 34359738368L;
                            }
                        } else {
                            str9 = null;
                            z = false;
                        }
                        long j15 = j & 278540;
                        if (j15 != 0) {
                            DownloadDetailsInfo.HashSumState md5State = downloadDetailsInfo != null ? downloadDetailsInfo.getMd5State() : null;
                            j5 = 271372;
                            boolean z10 = md5State == DownloadDetailsInfo.HashSumState.CALCULATION;
                            j2 = 262186;
                            boolean z11 = md5State == DownloadDetailsInfo.HashSumState.CALCULATED;
                            boolean z12 = md5State == DownloadDetailsInfo.HashSumState.UNKNOWN;
                            if (j15 != 0) {
                                j |= z10 ? 1048576L : 524288L;
                            }
                            if ((j & 278540) != 0) {
                                j |= z11 ? 16777216L : 8388608L;
                            }
                            if ((j & 278540) != 0) {
                                j |= z12 ? 1099511627776L : 549755813888L;
                            }
                            i14 = z10 ? 0 : 8;
                            i15 = z11 ? 0 : 8;
                            i13 = z12 ? 0 : 8;
                        } else {
                            j2 = 262186;
                            j5 = 271372;
                            i13 = 0;
                            i14 = 0;
                            i15 = 0;
                        }
                        long j16 = j & 393228;
                        if (j16 != 0) {
                            str10 = downloadDetailsInfo != null ? downloadDetailsInfo.getSha256Hash() : null;
                            z2 = str10 == null;
                            if (j16 != 0) {
                                j |= z2 ? Util.BACKWARD_SIZE_MAX : 8589934592L;
                            }
                        } else {
                            str10 = null;
                            z2 = false;
                        }
                        long storageFreeSpace = ((j & 266252) == 0 || downloadDetailsInfo == null) ? 0L : downloadDetailsInfo.getStorageFreeSpace();
                        long j17 = j & 327692;
                        if (j17 != 0) {
                            if (downloadDetailsInfo != null) {
                                hashSumState = downloadDetailsInfo.getSha256State();
                                j3 = 266252;
                            } else {
                                j3 = 266252;
                                hashSumState = null;
                            }
                            boolean z13 = hashSumState == DownloadDetailsInfo.HashSumState.CALCULATION;
                            j4 = 262282;
                            boolean z14 = hashSumState == DownloadDetailsInfo.HashSumState.UNKNOWN;
                            boolean z15 = hashSumState == DownloadDetailsInfo.HashSumState.CALCULATED;
                            if (j17 != 0) {
                                j |= z13 ? 4194304L : 2097152L;
                            }
                            if ((j & 327692) != 0) {
                                j |= z14 ? 4294967296L : 2147483648L;
                            }
                            if ((j & 327692) != 0) {
                                j |= z15 ? 17592186044416L : 8796093022208L;
                            }
                            i16 = z13 ? 0 : 8;
                            i18 = z14 ? 0 : 8;
                            i17 = z15 ? 0 : 8;
                        } else {
                            j3 = 266252;
                            j4 = 262282;
                            i16 = 0;
                            i17 = 0;
                            i18 = 0;
                        }
                        if ((j & j5) != 0) {
                            if (downloadDetailsInfo != null) {
                                long downloadedBytes = downloadDetailsInfo.getDownloadedBytes();
                                downloadInfo = downloadDetailsInfo.getDownloadInfo();
                                j9 = downloadedBytes;
                            } else {
                                j9 = 0;
                                downloadInfo = null;
                            }
                            long j18 = j & 263180;
                            if (j18 != 0) {
                                boolean z16 = downloadInfo == null;
                                boolean z17 = downloadInfo != null;
                                if (j18 != 0) {
                                    j |= z16 ? 275146342400L : 137573171200L;
                                }
                                if ((j & 263180) != 0) {
                                    j = z17 ? j | 4398046511104L : j | 2199023255552L;
                                }
                                if (downloadInfo != null) {
                                    i21 = downloadInfo.getNumPieces();
                                    str21 = str17;
                                    str = null;
                                    j12 = downloadInfo.dateAdded;
                                    j11 = j;
                                    str24 = downloadInfo.userAgent;
                                } else {
                                    j11 = j;
                                    str21 = str17;
                                    str = null;
                                    j12 = 0;
                                    str24 = null;
                                    i21 = 0;
                                }
                                int i22 = z16 ? 8 : 0;
                                int i23 = z16 ? 0 : 8;
                                str23 = String.valueOf(i21);
                                z3 = z17;
                                i20 = i23;
                                j10 = j12;
                                str22 = str24;
                                i19 = i22;
                                j = j11;
                            } else {
                                str21 = str17;
                                str = null;
                                j10 = 0;
                                str22 = null;
                                str23 = null;
                                i19 = 0;
                                i20 = 0;
                                z3 = false;
                            }
                            long j19 = j;
                            int i24 = i20;
                            str8 = BindingAdapterUtils.formatProgress(getRoot().getContext(), j9, downloadInfo != null ? downloadInfo.totalBytes : 0L, this.downloaded.getResources().getString(R.string.detail_downloaded_format));
                            j7 = j10;
                            i8 = i17;
                            i6 = i15;
                            i4 = i13;
                            i3 = i12;
                            i2 = i19;
                            str2 = str22;
                            i = i24;
                            i9 = i18;
                            z4 = z7;
                            z5 = z8;
                            j8 = storageFreeSpace;
                            str5 = dirName;
                            i7 = i16;
                            str7 = str18;
                            str3 = str19;
                            str11 = str20;
                            str6 = str21;
                            j6 = j19;
                            i5 = i14;
                            str4 = str23;
                        } else {
                            String str25 = str17;
                            str = null;
                            i8 = i17;
                            i9 = i18;
                            z4 = z7;
                            z5 = z8;
                            j8 = storageFreeSpace;
                            downloadInfo = null;
                            str2 = null;
                            str8 = null;
                            i = 0;
                            z3 = false;
                            str5 = dirName;
                            i6 = i15;
                            i7 = i16;
                            str7 = str18;
                            str3 = str19;
                            str11 = str20;
                            str6 = str25;
                            j6 = j;
                            i4 = i13;
                            i5 = i14;
                            j7 = 0;
                            str4 = null;
                            i3 = i12;
                            i2 = 0;
                        }
                    } else {
                        String str26 = str17;
                        j2 = 262186;
                        j3 = 266252;
                        j4 = 262282;
                        j5 = 271372;
                        str = null;
                        i3 = i12;
                        j8 = 0;
                        str3 = str19;
                        z4 = z7;
                        str11 = str20;
                        z5 = z8;
                        downloadInfo = null;
                        str2 = null;
                        str4 = null;
                        str5 = null;
                        str8 = null;
                        str9 = null;
                        str10 = null;
                        str6 = str26;
                        i = 0;
                        i2 = 0;
                        i4 = 0;
                        i5 = 0;
                        i6 = 0;
                        i7 = 0;
                        i8 = 0;
                        i9 = 0;
                        z = false;
                        z2 = false;
                        z3 = false;
                        str7 = str18;
                        j6 = j;
                        j7 = 0;
                    }
                }
            }
            i12 = 0;
            if ((j & 263162) == 0) {
            }
            if ((j & 523276) == 0) {
            }
        } else {
            j2 = 262186;
            j3 = 266252;
            j4 = 262282;
            j5 = 271372;
            str = null;
            j6 = j;
            j7 = 0;
            j8 = 0;
            downloadInfo = null;
            str2 = null;
            str3 = null;
            str4 = null;
            str5 = null;
            str6 = null;
            str7 = null;
            str8 = null;
            str9 = null;
            str10 = null;
            str11 = null;
            i = 0;
            i2 = 0;
            i3 = 0;
            i4 = 0;
            i5 = 0;
            i6 = 0;
            i7 = 0;
            i8 = 0;
            i9 = 0;
            z = false;
            z2 = false;
            z3 = false;
            z4 = false;
            z5 = false;
        }
        if ((j6 & 4398046511104L) != 0) {
            z6 = StatusCode.isStatusSuccess(downloadInfo != null ? downloadInfo.statusCode : 0);
        } else {
            z6 = false;
        }
        boolean z18 = z6;
        String str27 = str2;
        if ((j6 & 393228) != 0) {
            if (z2) {
                str10 = this.sha256Hash.getResources().getString(R.string.not_available);
            }
            str12 = str10;
        } else {
            str12 = str;
        }
        if ((j6 & 294924) != 0) {
            str13 = str12;
            if (z) {
                str9 = this.md5Hash.getResources().getString(R.string.not_available);
            }
            str14 = str9;
        } else {
            str13 = str12;
            str14 = str;
        }
        long j20 = j6 & 263180;
        if (j20 != 0) {
            if (!z3) {
                z18 = false;
            }
            if (j20 != 0) {
                j6 |= z18 ? 1073741824L : 536870912L;
            }
            i10 = z18 ? 0 : 8;
        } else {
            i10 = 0;
        }
        if ((j6 & 262144) != 0) {
            str15 = str14;
            str16 = str4;
            this.calculateMd5Hash.setOnClickListener(this.mCallback1);
            this.calculateSha256Hash.setOnClickListener(this.mCallback2);
            i11 = i10;
                TextViewBindingAdapter.setTextWatcher(this.checksum, null, null, null, this.checksumandroidTextAttrChanged);
            TextViewBindingAdapter.setTextWatcher(this.description, null, null, null, this.descriptionandroidTextAttrChanged);
            TextViewBindingAdapter.setTextWatcher(this.link, null, null, null, this.linkandroidTextAttrChanged);
            TextViewBindingAdapter.setTextWatcher(this.name, null, null, null, this.nameandroidTextAttrChanged);
            CompoundButtonBindingAdapter.setListeners(this.retry, null, this.retryandroidCheckedAttrChanged);
            CompoundButtonBindingAdapter.setListeners(this.unmeteredConnectionsOnly, null, this.unmeteredConnectionsOnlyandroidCheckedAttrChanged);
        } else {
            str15 = str14;
            i11 = i10;
            str16 = str4;
        }
        if ((j6 & 278540) != 0) {
            this.calculateMd5Hash.setVisibility(i4);
            this.md5Hash.setVisibility(i6);
            this.md5HashProgress.setVisibility(i5);
        }
        if ((j6 & 327692) != 0) {
            this.calculateSha256Hash.setVisibility(i9);
            this.sha256Hash.setVisibility(i8);
            this.sha256HashProgress.setVisibility(i7);
        }
        if ((j6 & 262666) != 0) {
            TextViewBindingAdapter.setText(this.checksum, str3);
        }
        if ((j6 & 262153) != 0) {
            this.checksumClipboardButton.setVisibility(i3);
            this.urlClipboardButton.setVisibility(i3);
        }
        if ((j6 & 263180) != 0) {
            this.content.setVisibility(i2);
            BindingAdapterUtils.formatDate(this.dateAdded, j7);
            this.initProgress.setVisibility(i);
            int i25 = i11;
            this.mboundView16.setVisibility(i25);
            this.mboundView20.setVisibility(i25);
            TextViewBindingAdapter.setText(this.numPieces, str16);
            TextViewBindingAdapter.setText(this.userAgent, str27);
        }
        if ((j6 & 262218) != 0) {
            TextViewBindingAdapter.setText(this.description, str11);
        }
        if ((j6 & j5) != 0) {
            TextViewBindingAdapter.setText(this.downloaded, str8);
        }
        if ((j6 & j3) != 0) {
            BindingAdapterUtils.formatFileSize(this.freeSpace, j8, this.freeSpace.getResources().getString(R.string.storage_free_space));
        }
        if ((j6 & 262170) != 0) {
            TextViewBindingAdapter.setText(this.link, str7);
        }
        if ((j6 & 294924) != 0) {
            TextViewBindingAdapter.setText(this.md5Hash, str15);
        }
        if ((j6 & j2) != 0) {
            TextViewBindingAdapter.setText(this.name, str6);
        }
        if ((j6 & 262410) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.retry, z4);
        }
        if ((j6 & 264204) != 0) {
            TextViewBindingAdapter.setText(this.savePath, str5);
        }
        if ((j6 & 393228) != 0) {
            TextViewBindingAdapter.setText(this.sha256Hash, str13);
        }
        if ((j6 & j4) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.unmeteredConnectionsOnly, z5);
        }
    }

    @Override // com.tachibana.downloader.generated.callback.OnClickListener.Listener
    public final void _internalCallbackOnClick(int sourceId, View callbackArg_0) {
        DownloadDetailsViewModel downloadDetailsViewModel;
        if (sourceId != 1) {
            if (sourceId == 2 && (downloadDetailsViewModel = this.mViewModel) != null) {
                downloadDetailsViewModel.calcSha256Hash();
                return;
            }
            return;
        }
        DownloadDetailsViewModel downloadDetailsViewModel2 = this.mViewModel;
        if (downloadDetailsViewModel2 != null) {
            downloadDetailsViewModel2.calcMd5Hash();
        }
    }
}
