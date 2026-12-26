package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.appbar.AppBarLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.browser.BrowserViewModel;
import com.tachibana.downloader.ui.customview.NestedWebView;

/* loaded from: classes3.dex */
public abstract class ActivityBrowserTopAppBarBinding extends ViewDataBinding {
    public final BrowserAddressBarBinding addressBar;
    public final AppBarLayout appBar;
    public final CoordinatorLayout coordinatorLayout;

    @Bindable
    protected BrowserViewModel mViewModel;
    public final BrowserProgressBarBinding progress;
    public final Toolbar toolbar;
    public final NestedWebView webView;

    public abstract void setViewModel(BrowserViewModel viewModel);

    protected ActivityBrowserTopAppBarBinding(Object _bindingComponent, View _root, int _localFieldCount, BrowserAddressBarBinding addressBar, AppBarLayout appBar, CoordinatorLayout coordinatorLayout, BrowserProgressBarBinding progress, Toolbar toolbar, NestedWebView webView) {
        super(_bindingComponent, _root, _localFieldCount);
        this.addressBar = addressBar;
        this.appBar = appBar;
        this.coordinatorLayout = coordinatorLayout;
        this.progress = progress;
        this.toolbar = toolbar;
        this.webView = webView;
    }

    public BrowserViewModel getViewModel() {
        return this.mViewModel;
    }

    public static ActivityBrowserTopAppBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserTopAppBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (ActivityBrowserTopAppBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_browser_top_app_bar, root, attachToRoot, component);
    }

    public static ActivityBrowserTopAppBarBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserTopAppBarBinding inflate(LayoutInflater inflater, Object component) {
        return (ActivityBrowserTopAppBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_browser_top_app_bar, null, false, component);
    }

    public static ActivityBrowserTopAppBarBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserTopAppBarBinding bind(View view, Object component) {
        return (ActivityBrowserTopAppBarBinding) bind(component, view, R.layout.activity_browser_top_app_bar);
    }
}
