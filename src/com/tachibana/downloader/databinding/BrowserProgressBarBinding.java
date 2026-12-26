package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.browser.BrowserViewModel;

/* loaded from: classes3.dex */
public abstract class BrowserProgressBarBinding extends ViewDataBinding {

    @Bindable
    protected BrowserViewModel mViewModel;
    public final ProgressBar progress;

    public abstract void setViewModel(BrowserViewModel viewModel);

    protected BrowserProgressBarBinding(Object _bindingComponent, View _root, int _localFieldCount, ProgressBar progress) {
        super(_bindingComponent, _root, _localFieldCount);
        this.progress = progress;
    }

    public BrowserViewModel getViewModel() {
        return this.mViewModel;
    }

    public static BrowserProgressBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserProgressBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (BrowserProgressBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.browser_progress_bar, root, attachToRoot, component);
    }

    public static BrowserProgressBarBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserProgressBarBinding inflate(LayoutInflater inflater, Object component) {
        return (BrowserProgressBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.browser_progress_bar, null, false, component);
    }

    public static BrowserProgressBarBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserProgressBarBinding bind(View view, Object component) {
        return (BrowserProgressBarBinding) bind(component, view, R.layout.browser_progress_bar);
    }
}
