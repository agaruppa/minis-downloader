package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.tachibana.downloader.R;

/* loaded from: classes3.dex */
public abstract class ItemBrowserBookmarksListBinding extends ViewDataBinding {
    public final ImageButton menu;
    public final TextView name;
    public final TextView url;

    protected ItemBrowserBookmarksListBinding(Object _bindingComponent, View _root, int _localFieldCount, ImageButton menu, TextView name, TextView url) {
        super(_bindingComponent, _root, _localFieldCount);
        this.menu = menu;
        this.name = name;
        this.url = url;
    }

    public static ItemBrowserBookmarksListBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ItemBrowserBookmarksListBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (ItemBrowserBookmarksListBinding) ViewDataBinding.inflateInternal(inflater, R.layout.item_browser_bookmarks_list, root, attachToRoot, component);
    }

    public static ItemBrowserBookmarksListBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ItemBrowserBookmarksListBinding inflate(LayoutInflater inflater, Object component) {
        return (ItemBrowserBookmarksListBinding) ViewDataBinding.inflateInternal(inflater, R.layout.item_browser_bookmarks_list, null, false, component);
    }

    public static ItemBrowserBookmarksListBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ItemBrowserBookmarksListBinding bind(View view, Object component) {
        return (ItemBrowserBookmarksListBinding) bind(component, view, R.layout.item_browser_bookmarks_list);
    }
}
