package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.customview.EmptyRecyclerView;

/* loaded from: classes3.dex */
public abstract class FragmentDownloadListBinding extends ViewDataBinding {
    public final EmptyRecyclerView downloadList;
    public final LinearLayout emptyViewDownloadList;
    public final TextView emptyViewDownloadListHint;
    public final TextView emptyViewDownloadListTitle;

    protected FragmentDownloadListBinding(Object _bindingComponent, View _root, int _localFieldCount, EmptyRecyclerView downloadList, LinearLayout emptyViewDownloadList, TextView emptyViewDownloadListHint, TextView emptyViewDownloadListTitle) {
        super(_bindingComponent, _root, _localFieldCount);
        this.downloadList = downloadList;
        this.emptyViewDownloadList = emptyViewDownloadList;
        this.emptyViewDownloadListHint = emptyViewDownloadListHint;
        this.emptyViewDownloadListTitle = emptyViewDownloadListTitle;
    }

    public static FragmentDownloadListBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentDownloadListBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (FragmentDownloadListBinding) ViewDataBinding.inflateInternal(inflater, R.layout.fragment_download_list, root, attachToRoot, component);
    }

    public static FragmentDownloadListBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentDownloadListBinding inflate(LayoutInflater inflater, Object component) {
        return (FragmentDownloadListBinding) ViewDataBinding.inflateInternal(inflater, R.layout.fragment_download_list, null, false, component);
    }

    public static FragmentDownloadListBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentDownloadListBinding bind(View view, Object component) {
        return (FragmentDownloadListBinding) bind(component, view, R.layout.fragment_download_list);
    }
}
