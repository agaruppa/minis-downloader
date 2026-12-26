package com.tachibana.downloader.ui.browser;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.databinding.ActivityBrowserBottomAppBarBinding;
import com.tachibana.downloader.databinding.ActivityBrowserTopAppBarBinding;
import com.tachibana.downloader.ui.FragmentCallback;
import com.tachibana.downloader.ui.SendTextToClipboard;
import com.tachibana.downloader.ui.adddownload.AddDownloadActivity;
import com.tachibana.downloader.ui.adddownload.AddInitParams;
import com.tachibana.downloader.ui.browser.BrowserViewModel;
import com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksActivity;
import com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkActivity;
import com.tachibana.downloader.ui.settings.SettingsActivity;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent;
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener;

/* loaded from: classes3.dex */
public class BrowserActivity extends AppCompatActivity implements FragmentCallback {
    private static final String TAG = "BrowserActivity";
    private static final String TAG_CONTEXT_MENU_DIALOG = "context_menu_dialog";
    private static final String TAG_DOUBLE_BACK_PRESSED = "double_back_pressed";
    private static final String TAG_IS_CURRENT_PAGE_BOOKMARKED = "is_current_page_bookmarked";
    private TextInputEditText addressInput;
    private TextInputLayout addressLayout;
    private CoordinatorLayout coordinatorLayout;
    private BrowserViewModel viewModel;
    private WebView webView;
    private boolean doubleBackPressed = false;
    private boolean hideMenuButtons = false;
    private boolean isCurrentPageBookmarked = false;
    private final CompositeDisposable disposables = new CompositeDisposable();
    final ActivityResultLauncher<Intent> settings = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda0
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            BrowserActivity.this.lambda$new$11((ActivityResult) obj);
        }
    });
    final ActivityResultLauncher<Intent> editBookmark = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda8
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            BrowserActivity.this.lambda$new$12((ActivityResult) obj);
        }
    });
    final ActivityResultLauncher<Intent> bookmarks = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda9
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            BrowserActivity.this.lambda$new$13((ActivityResult) obj);
        }
    });

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        if (!Utils.isWebViewAvailable(this)) {
            Toast.makeText(getApplicationContext(), R.string.webview_is_required, 0).show();
            finish();
        }
        setTheme(Utils.getAppTheme(getApplicationContext()));
        super.onCreate(savedInstanceState);
        BrowserViewModel browserViewModel = (BrowserViewModel) new ViewModelProvider(this).get(BrowserViewModel.class);
        this.viewModel = browserViewModel;
        browserViewModel.observeUrlFetchState().observe(this, new Observer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda4
            @Override // androidx.lifecycle.Observer
            public final void onChanged(Object obj) {
                BrowserActivity.this.handleUrlFetchState((BrowserViewModel.UrlFetchState) obj);
            }
        });
        initView();
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayShowTitleEnabled(false);
        }
        initAddressBar();
        initWebView();
        if (savedInstanceState != null) {
            this.doubleBackPressed = savedInstanceState.getBoolean(TAG_DOUBLE_BACK_PRESSED);
            this.isCurrentPageBookmarked = savedInstanceState.getBoolean(TAG_IS_CURRENT_PAGE_BOOKMARKED);
            this.webView.restoreState(savedInstanceState);
        } else {
            String urlFromIntent = getUrlFromIntent();
            if (urlFromIntent != null) {
                this.viewModel.url.set(urlFromIntent);
                this.viewModel.loadUrl(this.webView);
            } else {
                this.viewModel.loadStartPage(this.webView);
            }
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        observeDownloadRequests();
    }

    private void observeDownloadRequests() {
        this.disposables.add(this.viewModel.observeDownloadRequests().observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda3
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BrowserActivity.this.lambda$observeDownloadRequests$0((BrowserViewModel.DownloadRequest) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$observeDownloadRequests$0(BrowserViewModel.DownloadRequest downloadRequest) throws Exception {
        this.viewModel.stopLoading(this.webView);
        showAddDownloadDialog(downloadRequest.getUrl());
    }

    private void showAddDownloadDialog(String url) {
        if (url == null) {
            return;
        }
        AddInitParams addInitParams = new AddInitParams();
        addInitParams.url = url;
        Intent intent = new Intent(this, (Class<?>) AddDownloadActivity.class);
        intent.putExtra(AddDownloadActivity.TAG_INIT_PARAMS, addInitParams);
        startActivityForResult(intent, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUrlFetchState(BrowserViewModel.UrlFetchState fetchState) {
        this.isCurrentPageBookmarked = false;
        invalidateOptionsMenu();
        if (fetchState == BrowserViewModel.UrlFetchState.PAGE_FINISHED) {
            checkIsCurrentPageBookmarked();
        }
    }

    private void checkIsCurrentPageBookmarked() {
        this.disposables.add(this.viewModel.isCurrentPageBookmarked().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda13
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BrowserActivity.this.lambda$checkIsCurrentPageBookmarked$1((Boolean) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda14
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BrowserActivity.this.lambda$checkIsCurrentPageBookmarked$2((Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$checkIsCurrentPageBookmarked$1(Boolean bool) throws Exception {
        this.isCurrentPageBookmarked = bool.booleanValue();
        invalidateOptionsMenu();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$checkIsCurrentPageBookmarked$2(Throwable th) throws Exception {
        this.isCurrentPageBookmarked = false;
        invalidateOptionsMenu();
    }

    private String getUrlFromIntent() {
        Intent intent = getIntent();
        if (intent == null) {
            return null;
        }
        if (intent.getData() != null) {
            return intent.getData().toString();
        }
        return intent.getStringExtra("android.intent.extra.TEXT");
    }

    private void initView() {
        if (this.viewModel.pref.browserBottomAddressBar()) {
            ActivityBrowserBottomAppBarBinding activityBrowserBottomAppBarBinding = (ActivityBrowserBottomAppBarBinding) DataBindingUtil.setContentView(this, R.layout.activity_browser_bottom_app_bar);
            activityBrowserBottomAppBarBinding.setLifecycleOwner(this);
            activityBrowserBottomAppBarBinding.setViewModel(this.viewModel);
            setSupportActionBar(activityBrowserBottomAppBarBinding.toolbar);
            this.webView = activityBrowserBottomAppBarBinding.webView;
            this.addressLayout = activityBrowserBottomAppBarBinding.addressBar.addressLayout;
            this.addressInput = activityBrowserBottomAppBarBinding.addressBar.addressInput;
            this.coordinatorLayout = activityBrowserBottomAppBarBinding.coordinatorLayout;
            return;
        }
        ActivityBrowserTopAppBarBinding activityBrowserTopAppBarBinding = (ActivityBrowserTopAppBarBinding) DataBindingUtil.setContentView(this, R.layout.activity_browser_top_app_bar);
        activityBrowserTopAppBarBinding.setLifecycleOwner(this);
        activityBrowserTopAppBarBinding.setViewModel(this.viewModel);
        setSupportActionBar(activityBrowserTopAppBarBinding.toolbar);
        this.webView = activityBrowserTopAppBarBinding.webView;
        this.addressLayout = activityBrowserTopAppBarBinding.addressBar.addressLayout;
        this.addressInput = activityBrowserTopAppBarBinding.addressBar.addressInput;
        this.coordinatorLayout = activityBrowserTopAppBarBinding.coordinatorLayout;
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(TAG_DOUBLE_BACK_PRESSED, this.doubleBackPressed);
        outState.putBoolean(TAG_IS_CURRENT_PAGE_BOOKMARKED, this.isCurrentPageBookmarked);
        this.webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    private void initWebView() {
        if (Build.VERSION.SDK_INT <= 22) {
            this.webView.setAnimationCacheEnabled(false);
            this.webView.setAlwaysDrawnWithCacheEnabled(false);
        }
        this.webView.setBackgroundColor(0);
        this.webView.setLongClickable(true);
        this.webView.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                boolean lambda$initWebView$3;
                lambda$initWebView$3 = BrowserActivity.this.lambda$initWebView$3(view);
                return lambda$initWebView$3;
            }
        });
        this.viewModel.initWebView(this.webView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$initWebView$3(View view) {
        WebView.HitTestResult hitTestResult = this.webView.getHitTestResult();
        int type = hitTestResult.getType();
        if (type != 5 && type != 7 && type != 8) {
            return false;
        }
        String extra = hitTestResult.getExtra();
        if (extra == null) {
            return true;
        }
        showContextMenu(extra);
        return true;
    }

    private void initAddressBar() {
        KeyboardVisibilityEvent.setEventListener(this, this, new KeyboardVisibilityEventListener() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda15
            @Override // net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener
            public final void onVisibilityChanged(boolean z) {
                BrowserActivity.this.lambda$initAddressBar$4(z);
            }
        });
        this.addressLayout.setEndIconOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                BrowserActivity.this.lambda$initAddressBar$5(view);
            }
        });
        toggleClearButton(false);
        this.addressInput.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                BrowserActivity.this.lambda$initAddressBar$6(view, z);
            }
        });
        this.addressInput.addTextChangedListener(new TextWatcher() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                BrowserActivity.this.toggleClearButton(s.length() > 0 && BrowserActivity.this.addressInput.hasFocus());
            }
        });
        this.addressInput.setOnKeyListener(new View.OnKeyListener() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnKeyListener
            public final boolean onKey(View view, int i, KeyEvent keyEvent) {
                boolean lambda$initAddressBar$7;
                lambda$initAddressBar$7 = BrowserActivity.this.lambda$initAddressBar$7(view, i, keyEvent);
                return lambda$initAddressBar$7;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAddressBar$4(boolean z) {
        if (z) {
            return;
        }
        this.addressLayout.clearFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAddressBar$5(View view) {
        this.viewModel.url.set("");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initAddressBar$6(View view, boolean z) {
        boolean z2 = false;
        if (!z) {
            this.addressInput.setSelection(0);
        }
        toggleMenuButtons(z);
        if (z && !TextUtils.isEmpty(this.viewModel.url.get())) {
            z2 = true;
        }
        toggleClearButton(z2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$initAddressBar$7(View view, int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() != 0 || i != 66) {
            return false;
        }
        this.addressLayout.clearFocus();
        hideKeyboard();
        this.viewModel.loadUrl(this.webView);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleClearButton(boolean show) {
        this.addressLayout.setEndIconVisible(show);
    }

    private void toggleMenuButtons(boolean hide) {
        this.hideMenuButtons = hide;
        invalidateOptionsMenu();
    }

    private void hideKeyboard() {
        ((InputMethodManager) getSystemService("input_method")).hideSoftInputFromWindow(this.addressInput.getWindowToken(), 0);
    }

    private void showContextMenu(String url) {
        BrowserContextMenuDialog.newInstance(url).show(getSupportFragmentManager(), TAG_CONTEXT_MENU_DIALOG);
    }

    @Override // com.tachibana.downloader.ui.FragmentCallback
    public void fragmentFinished(Intent intent, FragmentCallback.ResultCode code) {
        String action;
        String stringExtra;
        if (code == FragmentCallback.ResultCode.OK && (action = intent.getAction()) != null) {
            stringExtra = intent.getStringExtra(BrowserContextMenuDialog.TAG_URL);
            action.hashCode();
            switch (action) {
                case "action_download":
                    showAddDownloadDialog(stringExtra);
                    break;
                case "action_copy":
                    showCopyToClipboardDialog(stringExtra);
                    break;
                case "action_share":
                    makeShareDialog(stringExtra);
                    break;
            }
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        if (this.hideMenuButtons) {
            return false;
        }
        getMenuInflater().inflate(R.menu.browser, menu);
        if (menu instanceof MenuBuilder) {
            ((MenuBuilder) menu).setOptionalIconsVisible(true);
        }
        return true;
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        BrowserViewModel.UrlFetchState value = this.viewModel.observeUrlFetchState().getValue();
        MenuItem findItem = menu.findItem(R.id.refresh_menu);
        MenuItem findItem2 = menu.findItem(R.id.stop_menu);
        if (findItem != null && findItem2 != null) {
            boolean z = value == BrowserViewModel.UrlFetchState.FETCHING || value == BrowserViewModel.UrlFetchState.PAGE_STARTED;
            findItem.setVisible(!z);
            findItem2.setVisible(!z);
        }
        MenuItem findItem3 = menu.findItem(R.id.forward_menu);
        if (findItem3 != null) {
            findItem3.setVisible(this.webView.canGoForward());
        }
        MenuItem findItem4 = menu.findItem(R.id.desktop_version_menu);
        if (findItem4 != null) {
            findItem4.setChecked(this.viewModel.isDesktopMode());
        }
        MenuItem findItem5 = menu.findItem(R.id.add_bookmark_menu);
        MenuItem findItem6 = menu.findItem(R.id.edit_bookmark_menu);
        if (findItem5 != null && findItem6 != null) {
            findItem5.setVisible(!this.isCurrentPageBookmarked);
            findItem6.setVisible(this.isCurrentPageBookmarked);
        }
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.forward_menu) {
            if (this.webView.canGoForward()) {
                this.webView.goForward();
            }
        } else if (itemId == R.id.stop_menu) {
            this.viewModel.stopLoading(this.webView);
        } else if (itemId == R.id.refresh_menu) {
            this.webView.reload();
        } else if (itemId == R.id.share_menu) {
            makeShareDialog(this.viewModel.url.get());
        } else if (itemId == R.id.settings_menu) {
            showSettings();
        } else if (itemId == R.id.desktop_version_menu) {
            item.setChecked(!item.isChecked());
            this.viewModel.enableDesktopMode(this.webView, item.isChecked());
            this.webView.reload();
        } else if (itemId == R.id.bookmarks_menu) {
            showBookmarks();
        } else if (itemId == R.id.add_bookmark_menu) {
            addBookmark();
        } else if (itemId == R.id.edit_bookmark_menu) {
            this.disposables.add(this.viewModel.getBookmarkForCurrentPage().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda11
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    BrowserActivity.this.showEditBookmarkDialog((BrowserBookmark) obj);
                }
            }, new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda12
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    Log.e(BrowserActivity.TAG, Log.getStackTraceString((Throwable) obj));
                }
            }));
        } else if (itemId == R.id.close_menu) {
            finish();
        } else if (itemId == R.id.start_page_menu) {
            this.viewModel.loadStartPage(this.webView);
        }
        return true;
    }

    private void makeShareDialog(String url) {
        if (url == null) {
            return;
        }
        startActivity(Intent.createChooser(Utils.makeShareUrlIntent(url), getString(R.string.share_via)));
    }

    private void showCopyToClipboardDialog(String url) {
        if (url == null) {
            return;
        }
        Intent intent = new Intent(this, (Class<?>) SendTextToClipboard.class);
        intent.putExtra("android.intent.extra.TEXT", url);
        startActivityForResult(intent, 0);
    }

    private void showSettings() {
        Intent intent = new Intent(this, (Class<?>) SettingsActivity.class);
        intent.putExtra(SettingsActivity.TAG_OPEN_PREFERENCE, SettingsActivity.BrowserSettings);
        this.settings.launch(intent);
    }

    private void showBookmarks() {
        this.bookmarks.launch(new Intent(this, (Class<?>) BrowserBookmarksActivity.class));
    }

    private void addBookmark() {
        this.disposables.add(this.viewModel.addBookmark().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda6
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BrowserActivity.this.lambda$addBookmark$9((BrowserBookmark) obj);
            }
        }, new Consumer() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda7
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) {
                BrowserActivity.this.showAddBookmarkFailedSnackbar((Throwable) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addBookmark$9(BrowserBookmark browserBookmark) throws Exception {
        showBookmarkAddedSnackbar(browserBookmark);
        this.isCurrentPageBookmarked = browserBookmark.url.equals(this.viewModel.url.get());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showEditBookmarkDialog(BrowserBookmark bookmark) {
        if (bookmark == null) {
            return;
        }
        Intent intent = new Intent(this, (Class<?>) EditBookmarkActivity.class);
        intent.putExtra("bookmark", bookmark);
        this.editBookmark.launch(intent);
    }

    private void showBookmarkAddedSnackbar(final BrowserBookmark bookmark) {
        Snackbar.make(this.coordinatorLayout, R.string.browser_bookmark_added, -1).setAction(R.string.browser_bookmark_edit_menu, new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.BrowserActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                BrowserActivity.this.lambda$showBookmarkAddedSnackbar$10(bookmark, view);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showBookmarkAddedSnackbar$10(BrowserBookmark browserBookmark, View view) {
        showEditBookmarkDialog(browserBookmark);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAddBookmarkFailedSnackbar(Throwable e) {
        Log.e(TAG, Log.getStackTraceString(e));
        Snackbar.make(this.coordinatorLayout, R.string.browser_bookmark_add_failed, -1).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$11(ActivityResult activityResult) {
        recreate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$12(ActivityResult activityResult) {
        handleEditBookmarkRequest(activityResult.getResultCode(), activityResult.getData());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$13(ActivityResult activityResult) {
        handleBookmarksRequest(activityResult.getData());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void handleEditBookmarkRequest(int resultCode, Intent data) {
        String action;
        char c;
        String str;
        if (resultCode != -1 || data == null || (action = data.getAction()) == null) {
            return;
        }
        BrowserBookmark browserBookmark = (BrowserBookmark) data.getParcelableExtra("bookmark");
        action.hashCode();
        boolean z = false;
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
            case 733278091:
                if (action.equals(EditBookmarkActivity.TAG_RESULT_ACTION_APPLY_CHANGES)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1925869475:
                if (action.equals(EditBookmarkActivity.TAG_RESULT_ACTION_DELETE_BOOKMARK)) {
                    c = 3;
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
                str = getResources().getQuantityString(R.plurals.browser_bookmark_delete_failed, 1);
                break;
            case 1:
                str = getString(R.string.browser_bookmark_change_failed);
                break;
            case 2:
                if (browserBookmark != null && browserBookmark.url.equals(this.viewModel.url.get())) {
                    z = true;
                }
                this.isCurrentPageBookmarked = z;
                str = null;
                break;
            case 3:
                str = getResources().getQuantityString(R.plurals.browser_bookmark_deleted, 1);
                if (browserBookmark != null && browserBookmark.url.equals(this.viewModel.url.get())) {
                    this.isCurrentPageBookmarked = false;
                    break;
                }
                break;
            default:
                str = null;
                break;
        }
        if (str != null) {
            Snackbar.make(this.coordinatorLayout, str, -1).show();
        }
    }

    private void handleBookmarksRequest(Intent data) {
        if (BrowserBookmarksActivity.TAG_ACTION_OPEN_BOOKMARK.equals(data == null ? null : data.getAction())) {
            BrowserBookmark browserBookmark = (BrowserBookmark) data.getParcelableExtra("bookmark");
            if (browserBookmark == null) {
                return;
            }
            this.viewModel.url.set(browserBookmark.url);
            this.viewModel.loadUrl(this.webView);
            return;
        }
        checkIsCurrentPageBookmarked();
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.webView.canGoBack()) {
            this.doubleBackPressed = false;
            this.webView.goBack();
        } else if (this.doubleBackPressed) {
            this.doubleBackPressed = false;
            super.onBackPressed();
        } else {
            this.doubleBackPressed = true;
            Toast.makeText(this, R.string.browser_back_pressed, 0).show();
        }
    }
}
