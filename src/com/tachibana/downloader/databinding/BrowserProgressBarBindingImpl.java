package com.tachibana.downloader.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.ProgressBar;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LiveData;
import com.tachibana.downloader.ui.browser.BrowserViewModel;

/* loaded from: classes3.dex */
public class BrowserProgressBarBindingImpl extends BrowserProgressBarBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    private static final SparseIntArray sViewsWithIds = null;
    private long mDirtyFlags;

    private int r9;

    public BrowserProgressBarBindingImpl(DataBindingComponent bindingComponent, View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 1, sIncludes, sViewsWithIds));
    }

    private BrowserProgressBarBindingImpl(DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 1, (ProgressBar) bindings[0]);
        this.mDirtyFlags = -1L;
        this.progress.setTag(null);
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
        setViewModel((BrowserViewModel) variable);
        return true;
    }

    @Override // com.tachibana.downloader.databinding.BrowserProgressBarBinding
    public void setViewModel(BrowserViewModel ViewModel) {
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
        return onChangeViewModelObserveUrlFetchState((LiveData) object, fieldId);
    }

    private boolean onChangeViewModelObserveUrlFetchState(LiveData<BrowserViewModel.UrlFetchState> ViewModelObserveUrlFetchState, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    @Override // androidx.databinding.ViewDataBinding
    protected void executeBindings() {
        int r9 = 0;
        long j;
        int i;
        synchronized (this) {
            j = this.mDirtyFlags;
            this.mDirtyFlags = 0L;
        }
        BrowserViewModel browserViewModel = this.mViewModel;
        long j2 = j & 7;
        if (j2 != 0) {
            LiveData<BrowserViewModel.UrlFetchState> observeUrlFetchState = browserViewModel != null ? browserViewModel.observeUrlFetchState() : null;
            updateLiveDataRegistration(0, observeUrlFetchState);
            BrowserViewModel.UrlFetchState value = observeUrlFetchState != null ? observeUrlFetchState.getValue() : null;
            boolean z = value == BrowserViewModel.UrlFetchState.FETCHING;
            if (j2 != 0) {
                j |= z ? 16L : 8L;
            }
            int progress = value != null ? value.progress() : 0;
            i = z ? 0 : 8;
            r9 = progress;
        } else {
            i = 0;
        }
        if ((j & 7) != 0) {
            this.progress.setProgress(r9);
            this.progress.setVisibility(i);
        }
    }
}
