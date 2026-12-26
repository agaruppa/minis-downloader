package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.appbar.AppBarLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.browser.BrowserViewModel;

/* loaded from: classes3.dex */
public abstract class ActivityBrowserBottomAppBarBinding extends ViewDataBinding {
    public final BrowserAddressBarBinding addressBar;
    public final AppBarLayout bottomBar;
    public final CoordinatorLayout coordinatorLayout;

    @Bindable
    protected BrowserViewModel mViewModel;
    public final BrowserProgressBarBinding progress;
    public final Toolbar toolbar;
    public final WebView webView;

    public abstract void setViewModel(BrowserViewModel viewModel);

    protected ActivityBrowserBottomAppBarBinding(Object _bindingComponent, View _root, int _localFieldCount, BrowserAddressBarBinding addressBar, AppBarLayout bottomBar, CoordinatorLayout coordinatorLayout, BrowserProgressBarBinding progress, Toolbar toolbar, WebView webView) {
        super(_bindingComponent, _root, _localFieldCount);
        this.addressBar = addressBar;
        this.bottomBar = bottomBar;
        this.coordinatorLayout = coordinatorLayout;
        this.progress = progress;
        this.toolbar = toolbar;
        this.webView = webView;
    }

    public BrowserViewModel getViewModel() {
        return this.mViewModel;
    }

    public static ActivityBrowserBottomAppBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserBottomAppBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (ActivityBrowserBottomAppBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_browser_bottom_app_bar, root, attachToRoot, component);
    }

    public static ActivityBrowserBottomAppBarBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserBottomAppBarBinding inflate(LayoutInflater inflater, Object component) {
        return (ActivityBrowserBottomAppBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_browser_bottom_app_bar, null, false, component);
    }

    public static ActivityBrowserBottomAppBarBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserBottomAppBarBinding bind(View view, Object component) {
        return (ActivityBrowserBottomAppBarBinding) bind(component, view, R.layout.activity_browser_bottom_app_bar);
    }
}
