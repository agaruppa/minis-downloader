package com.tachibana.downloader.ui.main;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.selection.MutableSelection;
import androidx.recyclerview.selection.SelectionPredicates;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.selection.StorageStrategy;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.filter.DownloadFilter;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.databinding.FragmentDownloadListBinding;
import com.tachibana.downloader.ui.BaseAlertDialog;
import com.tachibana.downloader.ui.details.DownloadDetailsDialog;
import com.tachibana.downloader.ui.main.DownloadListAdapter;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.functions.Predicate;
import io.reactivex.schedulers.Schedulers;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/* loaded from: classes3.dex */
public abstract class DownloadsFragment extends Fragment implements DownloadListAdapter.ClickListener {
    private static final String SELECTION_TRACKER_ID = "selection_tracker_0";
    private static final String TAG = "DownloadsFragment";
    private static final String TAG_DELETE_DOWNLOADS_DIALOG = "delete_downloads_dialog";
    private static final String TAG_DOWNLOAD_DETAILS = "download_details";
    private static final String TAG_DOWNLOAD_LIST_STATE = "download_list_state";
    private ActionMode actionMode;
    protected AppCompatActivity activity;
    protected DownloadListAdapter adapter;
    protected FragmentDownloadListBinding binding;
    private BaseAlertDialog deleteDownloadsDialog;
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    private Parcelable downloadListState;
    private final DownloadFilter fragmentDownloadsFilter;
    protected LinearLayoutManager layoutManager;
    private SelectionTracker<DownloadItem> selectionTracker;
    protected DownloadsViewModel viewModel;
    protected CompositeDisposable disposables = new CompositeDisposable();
    private final ActionMode.Callback actionModeCallback = new ActionMode.Callback() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment.3
        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.download_list_action_mode, menu);
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            switch (item.getItemId()) {
                case R.id.delete_menu /* 2131296444 */:
                    DownloadsFragment.this.deleteDownloadsDialog();
                    break;
                case R.id.select_all_menu /* 2131296784 */:
                    DownloadsFragment.this.selectAllDownloads();
                    break;
                case R.id.share_menu /* 2131296796 */:
                    DownloadsFragment.this.shareDownloads();
                    mode.finish();
                    break;
                case R.id.share_url_menu /* 2131296797 */:
                    DownloadsFragment.this.shareUrl();
                    mode.finish();
                    break;
            }
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public void onDestroyActionMode(ActionMode mode) {
            DownloadsFragment.this.selectionTracker.clearSelection();
        }
    };

    @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.ClickListener
    public abstract void onItemClicked(DownloadItem item);

    public DownloadsFragment(DownloadFilter fragmentDownloadsFilter) {
        this.fragmentDownloadsFilter = fragmentDownloadsFilter;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.binding = (FragmentDownloadListBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_download_list, container, false);
        this.adapter = new DownloadListAdapter(this);
        DefaultItemAnimator defaultItemAnimator = new DefaultItemAnimator() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment.1
            @Override // androidx.recyclerview.widget.SimpleItemAnimator, androidx.recyclerview.widget.RecyclerView.ItemAnimator
            public boolean canReuseUpdatedViewHolder(RecyclerView.ViewHolder viewHolder) {
                return true;
            }
        };
        this.layoutManager = new LinearLayoutManager(this.activity);
        this.binding.downloadList.setLayoutManager(this.layoutManager);
        this.binding.downloadList.setItemAnimator(defaultItemAnimator);
        this.binding.downloadList.setEmptyView(this.binding.emptyViewDownloadList);
        this.binding.downloadList.setAdapter(this.adapter);
        SelectionTracker<DownloadItem> build = new SelectionTracker.Builder(SELECTION_TRACKER_ID, this.binding.downloadList, new DownloadListAdapter.KeyProvider(this.adapter), new DownloadListAdapter.ItemLookup(this.binding.downloadList), StorageStrategy.createParcelableStorage(DownloadItem.class)).withSelectionPredicate(SelectionPredicates.createSelectAnything()).build();
        this.selectionTracker = build;
        build.addObserver(new SelectionTracker.SelectionObserver<DownloadItem>() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment.2
            @Override // androidx.recyclerview.selection.SelectionTracker.SelectionObserver
            public void onSelectionChanged() {
                super.onSelectionChanged();
                if (DownloadsFragment.this.selectionTracker.hasSelection() && DownloadsFragment.this.actionMode == null) {
                    DownloadsFragment downloadsFragment = DownloadsFragment.this;
                    downloadsFragment.actionMode = downloadsFragment.activity.startSupportActionMode(DownloadsFragment.this.actionModeCallback);
                    DownloadsFragment downloadsFragment2 = DownloadsFragment.this;
                    downloadsFragment2.setActionModeTitle(downloadsFragment2.selectionTracker.getSelection().size());
                    return;
                }
                if (!DownloadsFragment.this.selectionTracker.hasSelection()) {
                    if (DownloadsFragment.this.actionMode != null) {
                        DownloadsFragment.this.actionMode.finish();
                    }
                    DownloadsFragment.this.actionMode = null;
                } else {
                    DownloadsFragment downloadsFragment3 = DownloadsFragment.this;
                    downloadsFragment3.setActionModeTitle(downloadsFragment3.selectionTracker.getSelection().size());
                }
            }

            @Override // androidx.recyclerview.selection.SelectionTracker.SelectionObserver
            public void onSelectionRestored() {
                super.onSelectionRestored();
                DownloadsFragment downloadsFragment = DownloadsFragment.this;
                downloadsFragment.actionMode = downloadsFragment.activity.startSupportActionMode(DownloadsFragment.this.actionModeCallback);
                DownloadsFragment downloadsFragment2 = DownloadsFragment.this;
                downloadsFragment2.setActionModeTitle(downloadsFragment2.selectionTracker.getSelection().size());
            }
        });
        if (savedInstanceState != null) {
            this.selectionTracker.onRestoreInstanceState(savedInstanceState);
        }
        this.adapter.setSelectionTracker(this.selectionTracker);
        return this.binding.getRoot();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity) {
            this.activity = (AppCompatActivity) context;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        subscribeAlertDialog();
        subscribeForceSortAndFilter();
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadsFragment.this.lambda$subscribeAlertDialog$0((BaseAlertDialog.Event) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeAlertDialog$0(BaseAlertDialog.Event event) throws Exception {
        if (event.dialogTag == null || !event.dialogTag.equals(TAG_DELETE_DOWNLOADS_DIALOG) || this.deleteDownloadsDialog == null) {
            return;
        }
        int i = AnonymousClass4.$SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[event.type.ordinal()];
        if (i == 1) {
            Dialog dialog = this.deleteDownloadsDialog.getDialog();
            if (dialog != null) {
                deleteDownloads(((CheckBox) dialog.findViewById(R.id.delete_with_file)).isChecked());
            }
            ActionMode actionMode = this.actionMode;
            if (actionMode != null) {
                actionMode.finish();
            }
        } else if (i != 2) {
            return;
        }
        this.deleteDownloadsDialog.dismiss();
    }

    /* renamed from: com.tachibana.downloader.ui.main.DownloadsFragment$4, reason: invalid class name */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType;

        static {
            int[] iArr = new int[BaseAlertDialog.EventType.values().length];
            $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType = iArr;
            try {
                iArr[BaseAlertDialog.EventType.POSITIVE_BUTTON_CLICKED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[BaseAlertDialog.EventType.NEGATIVE_BUTTON_CLICKED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    private void subscribeForceSortAndFilter() {
        this.disposables.add(this.viewModel.onForceSortAndFilter().filter(new Predicate() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda10
            @Override // io.reactivex.functions.Predicate
            public final boolean test(Object obj) {
                boolean booleanValue;
                booleanValue = ((Boolean) obj).booleanValue();
                return booleanValue;
            }
        }).observeOn(Schedulers.io()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda11
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadsFragment.this.lambda$subscribeForceSortAndFilter$2((Boolean) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeForceSortAndFilter$2(Boolean bool) throws Exception {
        this.disposables.add(getDownloadSingle());
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (this.activity == null) {
            this.activity = (AppCompatActivity) getActivity();
        }
        ViewModelProvider viewModelProvider = new ViewModelProvider(this.activity);
        this.viewModel = (DownloadsViewModel) viewModelProvider.get(DownloadsViewModel.class);
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) viewModelProvider.get(BaseAlertDialog.SharedViewModel.class);
        this.deleteDownloadsDialog = (BaseAlertDialog) getChildFragmentManager().findFragmentByTag(TAG_DELETE_DOWNLOADS_DIALOG);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        Parcelable parcelable = this.downloadListState;
        if (parcelable != null) {
            this.layoutManager.onRestoreInstanceState(parcelable);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewStateRestored(Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (savedInstanceState != null) {
            this.downloadListState = savedInstanceState.getParcelable(TAG_DOWNLOAD_LIST_STATE);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        Parcelable onSaveInstanceState = this.layoutManager.onSaveInstanceState();
        this.downloadListState = onSaveInstanceState;
        outState.putParcelable(TAG_DOWNLOAD_LIST_STATE, onSaveInstanceState);
        this.selectionTracker.onSaveInstanceState(outState);
        super.onSaveInstanceState(outState);
    }

    protected void subscribeAdapter() {
        this.disposables.add(observeDownloads());
    }

    public Disposable observeDownloads() {
        Flowable observeOn = this.viewModel.observerAllInfoAndPieces().subscribeOn(Schedulers.io()).flatMapSingle(new Function() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                SingleSource lambda$observeDownloads$3;
                lambda$observeDownloads$3 = DownloadsFragment.this.lambda$observeDownloads$3((List) obj);
                return lambda$observeDownloads$3;
            }
        }).observeOn(AndroidSchedulers.mainThread());
        DownloadListAdapter downloadListAdapter = this.adapter;
        Objects.requireNonNull(downloadListAdapter);
        return observeOn.subscribe(new DownloadsFragment$$ExternalSyntheticLambda7(downloadListAdapter), new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda8
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                Log.e(DownloadsFragment.TAG, "Getting info and pieces error: " + Log.getStackTraceString((Throwable) obj));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ SingleSource lambda$observeDownloads$3(List list) throws Exception {
        return Flowable.fromIterable(list).filter(this.fragmentDownloadsFilter).filter(this.viewModel.getDownloadFilter()).map(new DownloadsFragment$$ExternalSyntheticLambda5()).sorted(this.viewModel.getSorting()).toList();
    }

    public Disposable getDownloadSingle() {
        Single observeOn = this.viewModel.getAllInfoAndPiecesSingle().subscribeOn(Schedulers.io()).flatMap(new Function() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                SingleSource lambda$getDownloadSingle$5;
                lambda$getDownloadSingle$5 = DownloadsFragment.this.lambda$getDownloadSingle$5((List) obj);
                return lambda$getDownloadSingle$5;
            }
        }).observeOn(AndroidSchedulers.mainThread());
        DownloadListAdapter downloadListAdapter = this.adapter;
        Objects.requireNonNull(downloadListAdapter);
        return observeOn.subscribe(new DownloadsFragment$$ExternalSyntheticLambda7(downloadListAdapter), new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda2
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                Log.e(DownloadsFragment.TAG, "Getting info and pieces error: " + Log.getStackTraceString((Throwable) obj));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ SingleSource lambda$getDownloadSingle$5(List list) throws Exception {
        return Observable.fromIterable(list).filter(this.fragmentDownloadsFilter).filter(this.viewModel.getDownloadFilter()).map(new DownloadsFragment$$ExternalSyntheticLambda5()).sorted(this.viewModel.getSorting()).toList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setActionModeTitle(int itemCount) {
        this.actionMode.setTitle(String.valueOf(itemCount));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteDownloadsDialog() {
        String string;
        if (isAdded()) {
            FragmentManager childFragmentManager = getChildFragmentManager();
            if (childFragmentManager.findFragmentByTag(TAG_DELETE_DOWNLOADS_DIALOG) == null) {
                String string2 = getString(R.string.deleting);
                if (this.selectionTracker.getSelection().size() > 1) {
                    string = getString(R.string.delete_selected_downloads);
                } else {
                    string = getString(R.string.delete_selected_download);
                }
                BaseAlertDialog newInstance = BaseAlertDialog.newInstance(string2, string, R.layout.dialog_delete_downloads, getString(R.string.ok), getString(R.string.cancel), null, false);
                this.deleteDownloadsDialog = newInstance;
                newInstance.show(childFragmentManager, TAG_DELETE_DOWNLOADS_DIALOG);
            }
        }
    }

    private void deleteDownloads(final boolean withFile) {
        MutableSelection<DownloadItem> mutableSelection = new MutableSelection<>();
        this.selectionTracker.copySelection(mutableSelection);
        this.disposables.add(Observable.fromIterable(mutableSelection).map(new Function() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda12
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                DownloadInfo downloadInfo;
                downloadInfo = ((DownloadItem) obj).info;
                return downloadInfo;
            }
        }).toList().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda13
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadsFragment.this.lambda$deleteDownloads$8(withFile, (List) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deleteDownloads$8(boolean z, List list) throws Exception {
        this.viewModel.deleteDownloads(list, z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareDownloads() {
        MutableSelection<DownloadItem> mutableSelection = new MutableSelection<>();
        this.selectionTracker.copySelection(mutableSelection);
        this.disposables.add(Observable.fromIterable(mutableSelection).toList().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda9
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadsFragment.this.lambda$shareDownloads$9((List) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shareDownloads$9(List list) throws Exception {
        Intent makeFileShareIntent = Utils.makeFileShareIntent(this.activity.getApplicationContext(), list);
        if (makeFileShareIntent != null) {
            startActivity(Intent.createChooser(makeFileShareIntent, getString(R.string.share_via)));
        } else {
            Toast.makeText(this.activity.getApplicationContext(), getResources().getQuantityString(R.plurals.unable_sharing, list.size()), 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectAllDownloads() {
        if (this.adapter.getItemCount() > 0) {
            this.selectionTracker.startRange(0);
            this.selectionTracker.extendRange(this.adapter.getItemCount() - 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareUrl() {
        MutableSelection<DownloadItem> mutableSelection = new MutableSelection<>();
        this.selectionTracker.copySelection(mutableSelection);
        this.disposables.add(Observable.fromIterable(mutableSelection).map(new Function() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda3
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                String str;
                str = ((DownloadItem) obj).info.url;
                return str;
            }
        }).toList().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.DownloadsFragment$$ExternalSyntheticLambda4
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                DownloadsFragment.this.lambda$shareUrl$11((List) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shareUrl$11(List list) throws Exception {
        startActivity(Intent.createChooser(Utils.makeShareUrlIntent((List<String>) list), getString(R.string.share_via)));
    }

    protected void showDetailsDialog(UUID id) {
        if (isAdded()) {
            FragmentManager childFragmentManager = getChildFragmentManager();
            if (childFragmentManager.findFragmentByTag(TAG_DOWNLOAD_DETAILS) == null) {
                DownloadDetailsDialog.newInstance(id).show(childFragmentManager, TAG_DOWNLOAD_DETAILS);
            }
        }
    }
}
