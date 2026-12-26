package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;

/* loaded from: classes3.dex */
public abstract class DialogEditBookmarkBinding extends ViewDataBinding {
    public final TextInputLayout layoutName;
    public final TextInputLayout layoutUrl;
    public final TextInputEditText name;
    public final TextInputEditText url;

    protected DialogEditBookmarkBinding(Object _bindingComponent, View _root, int _localFieldCount, TextInputLayout layoutName, TextInputLayout layoutUrl, TextInputEditText name, TextInputEditText url) {
        super(_bindingComponent, _root, _localFieldCount);
        this.layoutName = layoutName;
        this.layoutUrl = layoutUrl;
        this.name = name;
        this.url = url;
    }

    public static DialogEditBookmarkBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogEditBookmarkBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (DialogEditBookmarkBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_edit_bookmark, root, attachToRoot, component);
    }

    public static DialogEditBookmarkBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogEditBookmarkBinding inflate(LayoutInflater inflater, Object component) {
        return (DialogEditBookmarkBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_edit_bookmark, null, false, component);
    }

    public static DialogEditBookmarkBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogEditBookmarkBinding bind(View view, Object component) {
        return (DialogEditBookmarkBinding) bind(component, view, R.layout.dialog_edit_bookmark);
    }
}
