package com.tachibana.downloader.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ObservableField;
import androidx.databinding.ViewDataBinding;
import androidx.databinding.adapters.TextViewBindingAdapter;
import androidx.databinding.adapters.ViewBindingAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.customview.ThemedSwipeRefreshLayout;
import com.tachibana.downloader.ui.filemanager.FileManagerConfig;
import com.tachibana.downloader.ui.filemanager.FileManagerViewModel;

/* loaded from: classes3.dex */
public class ActivityFilemanagerDialogBindingImpl extends ActivityFilemanagerDialogBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final FrameLayout mboundView4;

    static {
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.app_bar, 5);
        sparseIntArray.put(R.id.toolbar, 6);
        sparseIntArray.put(R.id.swipe_container, 7);
        sparseIntArray.put(R.id.open_system_filemanager_fab, 8);
        sparseIntArray.put(R.id.bottom_bar, 9);
        sparseIntArray.put(R.id.layout_file_name, 10);
        sparseIntArray.put(R.id.file_name, 11);
    }

    private ObservableField observableField;
    private String r11;

    public ActivityFilemanagerDialogBindingImpl(DataBindingComponent bindingComponent, View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 12, sIncludes, sViewsWithIds));
    }

    private ActivityFilemanagerDialogBindingImpl(DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 1, (FloatingActionButton) bindings[3], (AppBarLayout) bindings[5], (FrameLayout) bindings[9], (CoordinatorLayout) bindings[0], (RecyclerView) bindings[2], (TextInputEditText) bindings[11], (TextInputLayout) bindings[10], (MaterialButton) bindings[8], (ThemedSwipeRefreshLayout) bindings[7], (TextView) bindings[1], (Toolbar) bindings[6]);
        this.mDirtyFlags = -1L;
        this.addFab.setTag(null);
        this.coordinatorLayout.setTag(null);
        this.fileList.setTag(null);
        FrameLayout frameLayout = (FrameLayout) bindings[4];
        this.mboundView4 = frameLayout;
        frameLayout.setTag(null);
        this.titleCurFolderPath.setTag(null);
        setRootTag(root);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 4L;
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
        setViewModel((FileManagerViewModel) variable);
        return true;
    }

    @Override // com.tachibana.downloader.databinding.ActivityFilemanagerDialogBinding
    public void setViewModel(FileManagerViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        notifyPropertyChanged(22);
        super.requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        if (localFieldId != 0) {
            return false;
        }
        return onChangeViewModelCurDir((ObservableField) object, fieldId);
    }

    private boolean onChangeViewModelCurDir(ObservableField<String> ViewModelCurDir, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:33:0x005e  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0067  */
    /* JADX WARN: Removed duplicated region for block: B:62:0x0061  */
    @Override // androidx.databinding.ViewDataBinding
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void executeBindings() {
        observableField = null;
        String r11 = null;
        long j;
        int i;
        boolean z;
        boolean z2;
        int i2;
        synchronized (this) {
            j = this.mDirtyFlags;
            this.mDirtyFlags = 0L;
        }
        FileManagerViewModel fileManagerViewModel = this.mViewModel;
        int i3 = 0;
        if ((j & 7) != 0) {
            long j2 = j & 6;
            if (j2 != 0) {
                FileManagerConfig fileManagerConfig = fileManagerViewModel != null ? fileManagerViewModel.config : null;
                int i4 = fileManagerConfig != null ? fileManagerConfig.showMode : 0;
                z2 = i4 == 2;
                z = i4 == 1;
                if (j2 != 0) {
                    j |= z2 ? 256L : 128L;
                }
                if ((j & 6) != 0) {
                    j |= z ? 16L : 8L;
                }
                if (!z2) {
                    i2 = 8;
                    observableField = fileManagerViewModel == null ? fileManagerViewModel.curDir : null;
                    updateRegistration(0, observableField);
                    r11 = observableField != null ? (String) observableField.get() : null;
                    i = i2;
                }
            } else {
                z = false;
                z2 = false;
            }
            i2 = 0;
            if (fileManagerViewModel == null) {
            }
            updateRegistration(0, observableField);
            if (observableField != null) {
            }
            i = i2;
        } else {
            i = 0;
            z = false;
            z2 = false;
        }
        long j3 = j & 6;
        if (j3 != 0) {
            boolean z3 = z ? true : z2;
            if (j3 != 0) {
                j |= z3 ? 64L : 32L;
            }
            i3 = z3 ? 0 : 8;
        }
        if ((j & 6) != 0) {
            this.addFab.setVisibility(i3);
            this.mboundView4.setVisibility(i);
        }
        if ((4 & j) != 0) {
            ViewBindingAdapter.setPaddingTop(this.fileList, this.fileList.getResources().getDimension(R.dimen.fab_size) + this.fileList.getResources().getDimension(R.dimen.fab_margin));
            ViewBindingAdapter.setPaddingBottom(this.fileList, this.fileList.getResources().getDimension(R.dimen.fab_size) + this.fileList.getResources().getDimension(R.dimen.fab_margin));
        }
        if ((j & 7) != 0) {
            TextViewBindingAdapter.setText(this.titleCurFolderPath, r11);
        }
    }
}
