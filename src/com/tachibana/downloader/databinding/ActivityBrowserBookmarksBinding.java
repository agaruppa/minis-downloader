package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.customview.EmptyRecyclerView;

/* loaded from: classes3.dex */
public abstract class ActivityBrowserBookmarksBinding extends ViewDataBinding {
    public final EmptyRecyclerView bookmarksList;
    public final CoordinatorLayout coordinatorLayout;
    public final TextView emptyViewBookmarksList;
    public final Toolbar toolbar;

    protected ActivityBrowserBookmarksBinding(Object _bindingComponent, View _root, int _localFieldCount, EmptyRecyclerView bookmarksList, CoordinatorLayout coordinatorLayout, TextView emptyViewBookmarksList, Toolbar toolbar) {
        super(_bindingComponent, _root, _localFieldCount);
        this.bookmarksList = bookmarksList;
        this.coordinatorLayout = coordinatorLayout;
        this.emptyViewBookmarksList = emptyViewBookmarksList;
        this.toolbar = toolbar;
    }

    public static ActivityBrowserBookmarksBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserBookmarksBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (ActivityBrowserBookmarksBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_browser_bookmarks, root, attachToRoot, component);
    }

    public static ActivityBrowserBookmarksBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserBookmarksBinding inflate(LayoutInflater inflater, Object component) {
        return (ActivityBrowserBookmarksBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_browser_bookmarks, null, false, component);
    }

    public static ActivityBrowserBookmarksBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBrowserBookmarksBinding bind(View view, Object component) {
        return (ActivityBrowserBookmarksBinding) bind(component, view, R.layout.activity_browser_bookmarks);
    }
}
