package com.tachibana.downloader.databinding;

import android.util.SparseIntArray;
import android.view.View;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LifecycleOwner;
import com.google.android.material.appbar.AppBarLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.browser.BrowserViewModel;
import com.tachibana.downloader.ui.customview.NestedWebView;

/* loaded from: classes3.dex */
public class ActivityBrowserTopAppBarBindingImpl extends ActivityBrowserTopAppBarBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(6);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(1, new String[]{"browser_progress_bar"}, new int[]{4}, new int[]{R.layout.browser_progress_bar});
        includedLayouts.setIncludes(2, new String[]{"browser_address_bar"}, new int[]{3}, new int[]{R.layout.browser_address_bar});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.web_view, 5);
    }

    public ActivityBrowserTopAppBarBindingImpl(DataBindingComponent bindingComponent, View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds));
    }

    private ActivityBrowserTopAppBarBindingImpl(DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 2, (BrowserAddressBarBinding) bindings[3], (AppBarLayout) bindings[1], (CoordinatorLayout) bindings[0], (BrowserProgressBarBinding) bindings[4], (Toolbar) bindings[2], (NestedWebView) bindings[5]);
        this.mDirtyFlags = -1L;
        setContainedBinding(this.addressBar);
        this.appBar.setTag(null);
        this.coordinatorLayout.setTag(null);
        setContainedBinding(this.progress);
        this.toolbar.setTag(null);
        setRootTag(root);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 8L;
        }
        this.addressBar.invalidateAll();
        this.progress.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.addressBar.hasPendingBindings() || this.progress.hasPendingBindings();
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

    @Override // com.tachibana.downloader.databinding.ActivityBrowserTopAppBarBinding
    public void setViewModel(BrowserViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        notifyPropertyChanged(22);
        super.requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.addressBar.setLifecycleOwner(lifecycleOwner);
        this.progress.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        if (localFieldId == 0) {
            return onChangeProgress((BrowserProgressBarBinding) object, fieldId);
        }
        if (localFieldId != 1) {
            return false;
        }
        return onChangeAddressBar((BrowserAddressBarBinding) object, fieldId);
    }

    private boolean onChangeProgress(BrowserProgressBarBinding Progress, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeAddressBar(BrowserAddressBarBinding AddressBar, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    @Override // androidx.databinding.ViewDataBinding
    protected void executeBindings() {
        long j;
        synchronized (this) {
            j = this.mDirtyFlags;
            this.mDirtyFlags = 0L;
        }
        BrowserViewModel browserViewModel = this.mViewModel;
        if ((j & 12) != 0) {
            this.addressBar.setViewModel(browserViewModel);
            this.progress.setViewModel(browserViewModel);
        }
        executeBindingsOn(this.addressBar);
        executeBindingsOn(this.progress);
    }
}
