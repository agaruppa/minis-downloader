package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.browser.BrowserViewModel;

/* loaded from: classes3.dex */
public abstract class BrowserAddressBarBinding extends ViewDataBinding {
    public final TextInputEditText addressInput;
    public final TextInputLayout addressLayout;

    @Bindable
    protected BrowserViewModel mViewModel;

    public abstract void setViewModel(BrowserViewModel viewModel);

    protected BrowserAddressBarBinding(Object _bindingComponent, View _root, int _localFieldCount, TextInputEditText addressInput, TextInputLayout addressLayout) {
        super(_bindingComponent, _root, _localFieldCount);
        this.addressInput = addressInput;
        this.addressLayout = addressLayout;
    }

    public BrowserViewModel getViewModel() {
        return this.mViewModel;
    }

    public static BrowserAddressBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserAddressBarBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (BrowserAddressBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.browser_address_bar, root, attachToRoot, component);
    }

    public static BrowserAddressBarBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserAddressBarBinding inflate(LayoutInflater inflater, Object component) {
        return (BrowserAddressBarBinding) ViewDataBinding.inflateInternal(inflater, R.layout.browser_address_bar, null, false, component);
    }

    public static BrowserAddressBarBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserAddressBarBinding bind(View view, Object component) {
        return (BrowserAddressBarBinding) bind(component, view, R.layout.browser_address_bar);
    }
}
