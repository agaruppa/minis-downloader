package com.tachibana.downloader.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.Bindable;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.ui.customview.ThemedSwipeRefreshLayout;
import com.tachibana.downloader.ui.filemanager.FileManagerViewModel;

/* loaded from: classes3.dex */
public abstract class ActivityFilemanagerDialogBinding extends ViewDataBinding {
    public final FloatingActionButton addFab;
    public final AppBarLayout appBar;
    public final FrameLayout bottomBar;
    public final CoordinatorLayout coordinatorLayout;
    public final RecyclerView fileList;
    public final TextInputEditText fileName;
    public final TextInputLayout layoutFileName;

    @Bindable
    protected FileManagerViewModel mViewModel;
    public final MaterialButton openSystemFilemanagerFab;
    public final ThemedSwipeRefreshLayout swipeContainer;
    public final TextView titleCurFolderPath;
    public final Toolbar toolbar;

    public abstract void setViewModel(FileManagerViewModel viewModel);

    protected ActivityFilemanagerDialogBinding(Object _bindingComponent, View _root, int _localFieldCount, FloatingActionButton addFab, AppBarLayout appBar, FrameLayout bottomBar, CoordinatorLayout coordinatorLayout, RecyclerView fileList, TextInputEditText fileName, TextInputLayout layoutFileName, MaterialButton openSystemFilemanagerFab, ThemedSwipeRefreshLayout swipeContainer, TextView titleCurFolderPath, Toolbar toolbar) {
        super(_bindingComponent, _root, _localFieldCount);
        this.addFab = addFab;
        this.appBar = appBar;
        this.bottomBar = bottomBar;
        this.coordinatorLayout = coordinatorLayout;
        this.fileList = fileList;
        this.fileName = fileName;
        this.layoutFileName = layoutFileName;
        this.openSystemFilemanagerFab = openSystemFilemanagerFab;
        this.swipeContainer = swipeContainer;
        this.titleCurFolderPath = titleCurFolderPath;
        this.toolbar = toolbar;
    }

    public FileManagerViewModel getViewModel() {
        return this.mViewModel;
    }

    public static ActivityFilemanagerDialogBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFilemanagerDialogBinding inflate(LayoutInflater inflater, ViewGroup root, boolean attachToRoot, Object component) {
        return (ActivityFilemanagerDialogBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_filemanager_dialog, root, attachToRoot, component);
    }

    public static ActivityFilemanagerDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFilemanagerDialogBinding inflate(LayoutInflater inflater, Object component) {
        return (ActivityFilemanagerDialogBinding) ViewDataBinding.inflateInternal(inflater, R.layout.activity_filemanager_dialog, null, false, component);
    }

    public static ActivityFilemanagerDialogBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFilemanagerDialogBinding bind(View view, Object component) {
        return (ActivityFilemanagerDialogBinding) bind(component, view, R.layout.activity_filemanager_dialog);
    }
}
