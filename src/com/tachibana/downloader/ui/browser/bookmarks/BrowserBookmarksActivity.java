package com.tachibana.downloader.ui.browser.bookmarks;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.selection.MutableSelection;
import androidx.recyclerview.selection.SelectionPredicates;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.selection.StorageStrategy;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.snackbar.Snackbar;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.databinding.ActivityBrowserBookmarksBinding;
import com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.SingleSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* loaded from: classes3.dex */
public class BrowserBookmarksActivity extends AppCompatActivity implements BrowserBookmarksAdapter.ClickListener {
    private static final String SELECTION_TRACKER_ID = "selection_tracker_0";
    private static final String TAG = "BrowserBookmarksActivity";
    public static final String TAG_ACTION_OPEN_BOOKMARK = "action_open_bookmark";
    public static final String TAG_BOOKMARK = "bookmark";
    private static final String TAG_BOOKMARKS_LIST_STATE = "bookmarks_list_state";
    private ActionMode actionMode;
    private BrowserBookmarksAdapter adapter;
    private ActivityBrowserBookmarksBinding binding;
    private Parcelable bookmarksListState;
    private LinearLayoutManager layoutManager;
    private SelectionTracker<BrowserBookmarkItem> selectionTracker;
    private BrowserBookmarksViewModel viewModel;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final ActionMode.Callback actionModeCallback = new ActionMode.Callback() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity.2
        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            menu.findItem(R.id.edit_bookmark_menu).setVisible(BrowserBookmarksActivity.this.selectionTracker.getSelection().size() <= 1);
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.browser_bookmarks_action_mode, menu);
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            switch (item.getItemId()) {
                case R.id.delete_bookmark_menu /* 2131296443 */:
                    BrowserBookmarksActivity.this.deleteSelectedBookmarks();
                    mode.finish();
                    break;
                case R.id.edit_bookmark_menu /* 2131296489 */:
                    BrowserBookmarksActivity.this.editSelectedBookmark();
                    mode.finish();
                    break;
                case R.id.select_all_menu /* 2131296784 */:
                    BrowserBookmarksActivity.this.selectAllBookmarks();
                    break;
                case R.id.share_bookmark_menu /* 2131296795 */:
                    BrowserBookmarksActivity.this.shareSelectedBookmarks();
                    mode.finish();
                    break;
            }
            return true;
        }

        @Override // androidx.appcompat.view.ActionMode.Callback
        public void onDestroyActionMode(ActionMode mode) {
            BrowserBookmarksActivity.this.selectionTracker.clearSelection();
        }
    };
    final ActivityResultLauncher<Intent> editBookmark = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda9
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            BrowserBookmarksActivity.this.lambda$new$6((ActivityResult) obj);
        }
    });

    static /* synthetic */ BrowserBookmark lambda$deleteSelectedBookmarks$1(BrowserBookmarkItem browserBookmarkItem) throws Exception {
        return browserBookmarkItem;
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Utils.getAppTheme(getApplicationContext()));
        super.onCreate(savedInstanceState);
        this.viewModel = (BrowserBookmarksViewModel) new ViewModelProvider(this).get(BrowserBookmarksViewModel.class);
        ActivityBrowserBookmarksBinding activityBrowserBookmarksBinding = (ActivityBrowserBookmarksBinding) DataBindingUtil.setContentView(this, R.layout.activity_browser_bookmarks);
        this.binding = activityBrowserBookmarksBinding;
        setSupportActionBar(activityBrowserBookmarksBinding.toolbar);
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        this.adapter = new BrowserBookmarksAdapter(this);
        this.layoutManager = new LinearLayoutManager(this);
        this.binding.bookmarksList.setLayoutManager(this.layoutManager);
        this.binding.bookmarksList.setEmptyView(this.binding.emptyViewBookmarksList);
        this.binding.bookmarksList.setAdapter(this.adapter);
        SelectionTracker<BrowserBookmarkItem> build = new SelectionTracker.Builder(SELECTION_TRACKER_ID, this.binding.bookmarksList, new BrowserBookmarksAdapter.KeyProvider(this.adapter), new BrowserBookmarksAdapter.ItemLookup(this.binding.bookmarksList), StorageStrategy.createParcelableStorage(BrowserBookmarkItem.class)).withSelectionPredicate(SelectionPredicates.createSelectAnything()).build();
        this.selectionTracker = build;
        build.addObserver(new SelectionTracker.SelectionObserver<BrowserBookmarkItem>() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity.1
            @Override // androidx.recyclerview.selection.SelectionTracker.SelectionObserver
            public void onSelectionChanged() {
                super.onSelectionChanged();
                if (BrowserBookmarksActivity.this.selectionTracker.hasSelection() && BrowserBookmarksActivity.this.actionMode == null) {
                    BrowserBookmarksActivity browserBookmarksActivity = BrowserBookmarksActivity.this;
                    browserBookmarksActivity.actionMode = browserBookmarksActivity.startSupportActionMode(browserBookmarksActivity.actionModeCallback);
                    BrowserBookmarksActivity browserBookmarksActivity2 = BrowserBookmarksActivity.this;
                    browserBookmarksActivity2.setActionModeTitle(browserBookmarksActivity2.selectionTracker.getSelection().size());
                    return;
                }
                if (!BrowserBookmarksActivity.this.selectionTracker.hasSelection()) {
                    if (BrowserBookmarksActivity.this.actionMode != null) {
                        BrowserBookmarksActivity.this.actionMode.finish();
                    }
                    BrowserBookmarksActivity.this.actionMode = null;
                    return;
                }
                BrowserBookmarksActivity browserBookmarksActivity3 = BrowserBookmarksActivity.this;
                browserBookmarksActivity3.setActionModeTitle(browserBookmarksActivity3.selectionTracker.getSelection().size());
                int size = BrowserBookmarksActivity.this.selectionTracker.getSelection().size();
                if (size == 1 || size == 2) {
                    BrowserBookmarksActivity.this.actionMode.invalidate();
                }
            }

            @Override // androidx.recyclerview.selection.SelectionTracker.SelectionObserver
            public void onSelectionRestored() {
                super.onSelectionRestored();
                BrowserBookmarksActivity browserBookmarksActivity = BrowserBookmarksActivity.this;
                browserBookmarksActivity.actionMode = browserBookmarksActivity.startSupportActionMode(browserBookmarksActivity.actionModeCallback);
                BrowserBookmarksActivity browserBookmarksActivity2 = BrowserBookmarksActivity.this;
                browserBookmarksActivity2.setActionModeTitle(browserBookmarksActivity2.selectionTracker.getSelection().size());
            }
        });
        if (savedInstanceState != null) {
            this.selectionTracker.onRestoreInstanceState(savedInstanceState);
        }
        this.adapter.setSelectionTracker(this.selectionTracker);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            this.bookmarksListState = savedInstanceState.getParcelable(TAG_BOOKMARKS_LIST_STATE);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Parcelable parcelable = this.bookmarksListState;
        if (parcelable != null) {
            this.layoutManager.onRestoreInstanceState(parcelable);
        }
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        Parcelable onSaveInstanceState = this.layoutManager.onSaveInstanceState();
        this.bookmarksListState = onSaveInstanceState;
        outState.putParcelable(TAG_BOOKMARKS_LIST_STATE, onSaveInstanceState);
        this.selectionTracker.onSaveInstanceState(outState);
        super.onSaveInstanceState(outState);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        observeBookmarks();
    }

    private void observeBookmarks() {
        CompositeDisposable compositeDisposable = this.disposables;
        Flowable observeOn = this.viewModel.observeBookmarks().subscribeOn(Schedulers.io()).flatMapSingle(new Function() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                SingleSource list;
                list = Flowable.fromIterable((List) obj).map(new Function() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda2
                    @Override // io.reactivex.functions.Function
                    public final Object apply(Object obj2) {
                        return new BrowserBookmarkItem((BrowserBookmark) obj2);
                    }
                }).toList();
                return list;
            }
        }).observeOn(AndroidSchedulers.mainThread());
        final BrowserBookmarksAdapter browserBookmarksAdapter = this.adapter;
        Objects.requireNonNull(browserBookmarksAdapter);
        compositeDisposable.add(observeOn.subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                browserBookmarksAdapter.submitList((List) obj);
            }
        }));
    }

    @Override // com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter.ClickListener
    public void onItemClicked(BrowserBookmarkItem item) {
        Intent intent = new Intent(TAG_ACTION_OPEN_BOOKMARK);
        intent.putExtra("bookmark", item);
        setResult(-1, intent);
        finish();
    }

    @Override // com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter.ClickListener
    public void onItemMenuClicked(int menuId, BrowserBookmarkItem item) {
        if (menuId == R.id.delete_bookmark_menu) {
            delete(Collections.singletonList(item));
        } else if (menuId == R.id.edit_bookmark_menu) {
            showEditDialog(item);
        } else {
            if (menuId != R.id.share_bookmark_menu) {
                return;
            }
            shareBookmark(item);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setActionModeTitle(int itemCount) {
        this.actionMode.setTitle(String.valueOf(itemCount));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editSelectedBookmark() {
        MutableSelection<BrowserBookmarkItem> mutableSelection = new MutableSelection<>();
        this.selectionTracker.copySelection(mutableSelection);
        Iterator<BrowserBookmarkItem> it = mutableSelection.iterator();
        if (it.hasNext()) {
            showEditDialog(it.next());
        }
    }

    private void showEditDialog(BrowserBookmark bookmark) {
        Intent intent = new Intent(this, (Class<?>) EditBookmarkActivity.class);
        intent.putExtra("bookmark", bookmark);
        this.editBookmark.launch(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteSelectedBookmarks() {
        MutableSelection<BrowserBookmarkItem> mutableSelection = new MutableSelection<>();
        this.selectionTracker.copySelection(mutableSelection);
        this.disposables.add(Observable.fromIterable(mutableSelection).map(new Function() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                return BrowserBookmarksActivity.lambda$deleteSelectedBookmarks$1((BrowserBookmarkItem) obj);
            }
        }).toList().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                BrowserBookmarksActivity.this.delete((List) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void delete(final List<BrowserBookmark> bookmarks) {
        this.disposables.add(this.viewModel.deleteBookmarks(bookmarks).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda3
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BrowserBookmarksActivity.this.lambda$delete$2(bookmarks, (Integer) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda4
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                BrowserBookmarksActivity.this.lambda$delete$3(bookmarks, (Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$delete$2(List list, Integer num) throws Exception {
        onBookmarksDeleted(list);
    }

    private void onBookmarksDeleted(List<BrowserBookmark> bookmarks) {
        Snackbar.make(this.binding.coordinatorLayout, getResources().getQuantityString(R.plurals.browser_bookmark_deleted, bookmarks.size()), -1).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: onBookmarksDeleteFailed, reason: merged with bridge method [inline-methods] */
    public void lambda$delete$3(List<BrowserBookmark> bookmarks, Throwable e) {
        Log.e(TAG, Log.getStackTraceString(e));
        Snackbar.make(this.binding.coordinatorLayout, getResources().getQuantityString(R.plurals.browser_bookmark_delete_failed, bookmarks.size()), -1).show();
    }

    private void shareBookmark(BrowserBookmark bookmark) {
        startActivity(Intent.createChooser(Utils.makeShareUrlIntent(bookmark.url), getString(R.string.share_via)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareSelectedBookmarks() {
        MutableSelection<BrowserBookmarkItem> mutableSelection = new MutableSelection<>();
        this.selectionTracker.copySelection(mutableSelection);
        this.disposables.add(Observable.fromIterable(mutableSelection).map(new Function() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda7
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                String str;
                str = ((BrowserBookmarkItem) obj).url;
                return str;
            }
        }).toList().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity$$ExternalSyntheticLambda8
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BrowserBookmarksActivity.this.lambda$shareSelectedBookmarks$5((List) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shareSelectedBookmarks$5(List list) throws Exception {
        startActivity(Intent.createChooser(Utils.makeShareUrlIntent((List<String>) list), getString(R.string.share_via)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectAllBookmarks() {
        if (this.adapter.getItemCount() > 0) {
            this.selectionTracker.startRange(0);
            this.selectionTracker.extendRange(this.adapter.getItemCount() - 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public /* synthetic */ void lambda$new$6(ActivityResult activityResult) {
        String action;
        char c;
        String quantityString;
        Intent data = activityResult.getData();
        if (activityResult.getResultCode() != -1 || data == null || (action = data.getAction()) == null) {
            return;
        }
        action.hashCode();
        switch (action.hashCode()) {
            case -774843303:
                if (action.equals(EditBookmarkActivity.TAG_RESULT_ACTION_DELETE_BOOKMARK_FAILED)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -151380111:
                if (action.equals(EditBookmarkActivity.TAG_RESULT_ACTION_APPLY_CHANGES_FAILED)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1925869475:
                if (action.equals(EditBookmarkActivity.TAG_RESULT_ACTION_DELETE_BOOKMARK)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                quantityString = getResources().getQuantityString(R.plurals.browser_bookmark_delete_failed, 1);
                break;
            case 1:
                quantityString = getString(R.string.browser_bookmark_change_failed);
                break;
            case 2:
                quantityString = getResources().getQuantityString(R.plurals.browser_bookmark_deleted, 1);
                break;
            default:
                quantityString = null;
                break;
        }
        if (quantityString != null) {
            Snackbar.make(this.binding.coordinatorLayout, quantityString, -1).show();
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return true;
        }
        finish();
        return true;
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        finish();
    }
}
