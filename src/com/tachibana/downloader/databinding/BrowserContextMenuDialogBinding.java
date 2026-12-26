package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.tachibana.downloader.R;

/* loaded from: classes3.dex */
public abstract class BrowserContextMenuDialogBinding extends ViewDataBinding {
    public final TextView copyLink;
    public final TextView downloadFromLink;
    public final TextView share;
    public final TextView title;

    protected BrowserContextMenuDialogBinding(Object _bindingComponent, View _root, int _localFieldCount, TextView copyLink, TextView downloadFromLink, TextView share, TextView title) {
        super(_bindingComponent, _root, _localFieldCount);
        this.copyLink = copyLink;
        this.downloadFromLink = downloadFromLink;
        this.share = share;
        this.title = title;
    }

    public static BrowserContextMenuDialogBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserContextMenuDialogBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (BrowserContextMenuDialogBinding) ViewDataBinding.inflateInternal(inflater, R.layout.browser_context_menu_dialog, root, attachToRoot, component);
    }

    public static BrowserContextMenuDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserContextMenuDialogBinding inflate(LayoutInflater inflater, Object component) {
        return (BrowserContextMenuDialogBinding) ViewDataBinding.inflateInternal(inflater, R.layout.browser_context_menu_dialog, null, false, component);
    }

    public static BrowserContextMenuDialogBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static BrowserContextMenuDialogBinding bind(View view, Object component) {
        return (BrowserContextMenuDialogBinding) bind(component, view, R.layout.browser_context_menu_dialog);
    }
}
