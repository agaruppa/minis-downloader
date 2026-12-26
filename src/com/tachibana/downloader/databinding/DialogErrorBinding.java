package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.customview.ExpansionHeader;
import net.cachapa.expandablelayout.ExpandableLayout;

/* loaded from: classes3.dex */
public abstract class DialogErrorBinding extends ViewDataBinding {
    public final TextInputEditText comment;
    public final TextView detailErrorText;
    public final View divider1;
    public final View divider2;
    public final ExpandableLayout expandableLayout;
    public final ExpansionHeader expansionHeader;
    public final TextInputLayout layoutComment;

    @Bindable
    protected String mDetailError;

    public abstract void setDetailError(String detailError);

    protected DialogErrorBinding(Object _bindingComponent, View _root, int _localFieldCount, TextInputEditText comment, TextView detailErrorText, View divider1, View divider2, ExpandableLayout expandableLayout, ExpansionHeader expansionHeader, TextInputLayout layoutComment) {
        super(_bindingComponent, _root, _localFieldCount);
        this.comment = comment;
        this.detailErrorText = detailErrorText;
        this.divider1 = divider1;
        this.divider2 = divider2;
        this.expandableLayout = expandableLayout;
        this.expansionHeader = expansionHeader;
        this.layoutComment = layoutComment;
    }

    public String getDetailError() {
        return this.mDetailError;
    }

    public static DialogErrorBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogErrorBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (DialogErrorBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_error, root, attachToRoot, component);
    }

    public static DialogErrorBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogErrorBinding inflate(LayoutInflater inflater, Object component) {
        return (DialogErrorBinding) ViewDataBinding.inflateInternal(inflater, R.layout.dialog_error, null, false, component);
    }

    public static DialogErrorBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogErrorBinding bind(View view, Object component) {
        return (DialogErrorBinding) bind(component, view, R.layout.dialog_error);
    }
}
