package com.tachibana.downloader.ui.main;

import android.app.Dialog;
import android.app.SearchManager;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.h6ah4i.android.widget.advrecyclerview.animator.RefactoredDefaultItemAnimator;
import com.h6ah4i.android.widget.advrecyclerview.expandable.RecyclerViewExpandableItemManager;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.DownloadEngine;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.receiver.NotificationReceiver;
import com.tachibana.downloader.service.DownloadService;
import com.tachibana.downloader.ui.BaseAlertDialog;
import com.tachibana.downloader.ui.BatteryOptimizationDialog;
import com.tachibana.downloader.ui.PermissionDeniedDialog;
import com.tachibana.downloader.ui.PermissionManager;
import com.tachibana.downloader.ui.adddownload.AddDownloadActivity;
import com.tachibana.downloader.ui.browser.BrowserActivity;
import com.tachibana.downloader.ui.main.drawer.DrawerExpandableAdapter;
import com.tachibana.downloader.ui.main.drawer.DrawerGroup;
import com.tachibana.downloader.ui.main.drawer.DrawerGroupItem;
import com.tachibana.downloader.ui.settings.SettingsActivity;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;

/* loaded from: classes3.dex */
public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String TAG_ABOUT_DIALOG = "about_dialog";
    private static final String TAG_BATTERY_DIALOG = "battery_dialog";
    private static final String TAG_PERM_DENIED_DIALOG = "perm_denied_dialog";
    private BaseAlertDialog aboutDialog;
    private BatteryOptimizationDialog batteryDialog;
    private CoordinatorLayout coordinatorLayout;
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    protected CompositeDisposable disposables = new CompositeDisposable();
    private DrawerExpandableAdapter drawerAdapter;
    private RecyclerViewExpandableItemManager drawerItemManager;
    private RecyclerView drawerItemsList;
    private DrawerLayout drawerLayout;
    private DownloadEngine engine;
    private FloatingActionButton fab;
    private DownloadsViewModel fragmentViewModel;
    private LinearLayoutManager layoutManager;
    private NavigationView navigationView;
    private DownloadListPagerAdapter pagerAdapter;
    private PermissionDeniedDialog permDeniedDialog;
    private PermissionManager permissionManager;
    /* 29: выбор папки загрузок через системный SAF-диалог */
    private final androidx.activity.result.ActivityResultLauncher<Uri> safDirLauncher = registerForActivityResult(new com.tachibana.downloader.core.system.FileSystemContracts.OpenDirectory(), new androidx.activity.result.ActivityResultCallback<Uri>() { // from class: com.tachibana.downloader.ui.main.MainActivity.0
        @Override // androidx.activity.result.ActivityResultCallback
        public void onActivityResult(Uri uri) {
            MainActivity.this.onSafDirChosen(uri);
        }
    });
    private SettingsRepository pref;
    private SearchView searchView;
    private TabLayout tabLayout;
    private com.google.android.material.bottomnavigation.BottomNavigationView bottomNav;
    private ActionBarDrawerToggle toggle;
    private Toolbar toolbar;
    private ViewPager2 viewPager;
    private RecyclerView.Adapter wrappedDrawerAdapter;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Utils.getAppTheme(getApplicationContext()));
        super.onCreate(savedInstanceState);
        if (getIntent().getAction() != null && getIntent().getAction().equals(NotificationReceiver.NOTIFY_ACTION_SHUTDOWN_APP)) {
            finish();
            return;
        }
        ViewModelProvider viewModelProvider = new ViewModelProvider(this);
        this.fragmentViewModel = (DownloadsViewModel) viewModelProvider.get(DownloadsViewModel.class);
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) viewModelProvider.get(BaseAlertDialog.SharedViewModel.class);
        final FragmentManager supportFragmentManager = getSupportFragmentManager();
        this.aboutDialog = (BaseAlertDialog) supportFragmentManager.findFragmentByTag(TAG_ABOUT_DIALOG);
        this.permDeniedDialog = (PermissionDeniedDialog) supportFragmentManager.findFragmentByTag(TAG_PERM_DENIED_DIALOG);
        this.batteryDialog = (BatteryOptimizationDialog) supportFragmentManager.findFragmentByTag(TAG_BATTERY_DIALOG);
        this.permissionManager = new PermissionManager(this, new PermissionManager.Callback() { // from class: com.tachibana.downloader.ui.main.MainActivity.1
            @Override // com.tachibana.downloader.ui.PermissionManager.Callback
            public void onStorageResult(boolean isGranted, boolean shouldRequestStoragePermission) {
                if (!isGranted && shouldRequestStoragePermission && supportFragmentManager.findFragmentByTag(MainActivity.TAG_PERM_DENIED_DIALOG) == null) {
                    MainActivity.this.permDeniedDialog = PermissionDeniedDialog.newInstance();
                    FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
                    beginTransaction.add(MainActivity.this.permDeniedDialog, MainActivity.TAG_PERM_DENIED_DIALOG);
                    beginTransaction.commitAllowingStateLoss();
                }
            }

            @Override // com.tachibana.downloader.ui.PermissionManager.Callback
            public void onNotificationResult(boolean isGranted, boolean shouldRequestNotificationPermission) {
                MainActivity.this.permissionManager.setDoNotAskNotifications(!isGranted);
            }
        });
        setContentView(R.layout.activity_main);
        this.pref = RepositoryHelper.getSettingsRepository(getApplicationContext());
        Utils.disableBrowserFromSystem(getApplicationContext(), this.pref.browserDisableFromSystem());
        Utils.enableBrowserLauncherIcon(getApplicationContext(), this.pref.browserLauncherIcon());
        this.engine = DownloadEngine.getInstance(getApplicationContext());
        initLayout();
        this.engine.restoreDownloads();
        if (com.tachibana.downloader.core.system.SafStorageUtils.resolveDownloadDir(getApplicationContext()) == null) {
            showDownloadDirDialog();
        }
        if (!this.permissionManager.checkPermissions() && this.permDeniedDialog == null) {
            this.permissionManager.requestPermissions();
        }
        if (Utils.shouldShowBatteryOptimizationDialog(this)) {
            showBatteryOptimizationDialog();
        }
    }

    /* 29: объясняющий диалог + системный ACTION_OPEN_DOCUMENT_TREE */
    private void showDownloadDirDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle(R.string.saf_folder_dialog_title).setMessage(R.string.saf_folder_dialog_message).setPositiveButton(R.string.saf_folder_choose, new android.content.DialogInterface.OnClickListener() { // from class: com.tachibana.downloader.ui.main.MainActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                MainActivity.this.safDirLauncher.launch((Uri) null);
            }
        }).setNegativeButton(R.string.saf_folder_later, (android.content.DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSafDirChosen(Uri uri) {
        if (uri == null) {
            return;
        }
        try {
            com.tachibana.downloader.core.system.SystemFacadeHelper.getFileSystemFacade(getApplicationContext()).takePermissions(uri);
            this.pref.saveDownloadsIn(uri.toString());
            String describeDir = com.tachibana.downloader.core.system.SafStorageUtils.describeDir(getApplicationContext(), uri);
            android.widget.Toast.makeText(getApplicationContext(), getString(R.string.saf_folder_selected, new Object[]{describeDir == null ? uri.toString() : describeDir}), android.widget.Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            android.util.Log.e(TAG, "Unable to use download folder " + uri, e);
        }
    }

    private void initLayout() {
        MainActivity mainActivity;
        this.toolbar = (Toolbar) findViewById(R.id.toolbar);
        this.coordinatorLayout = (CoordinatorLayout) findViewById(R.id.coordinator);
        this.navigationView = (NavigationView) findViewById(R.id.navigation_view);
        this.drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        this.tabLayout = null;
        this.bottomNav = (com.google.android.material.bottomnavigation.BottomNavigationView) findViewById(R.id.bottom_nav);
        this.viewPager = (ViewPager2) findViewById(R.id.download_list_viewpager);
        this.fab = (FloatingActionButton) findViewById(R.id.add_fab);
        this.drawerItemsList = (RecyclerView) findViewById(R.id.drawer_items_list);
        this.layoutManager = new LinearLayoutManager(this);
        this.toolbar.setTitle(R.string.app_name);
        if (!Utils.isTwoPane(this)) {
            this.toolbar.setElevation(0.0f);
        }
        setSupportActionBar(this.toolbar);
        if (this.drawerLayout != null) {
            mainActivity = this;
            ActionBarDrawerToggle actionBarDrawerToggle = new ActionBarDrawerToggle(mainActivity, this.drawerLayout, this.toolbar, R.string.open_navigation_drawer, R.string.close_navigation_drawer);
            mainActivity.toggle = actionBarDrawerToggle;
            mainActivity.drawerLayout.addDrawerListener(actionBarDrawerToggle);
        } else {
            mainActivity = this;
        }
        initDrawer();
        mainActivity.fragmentViewModel.resetSearch();
        DownloadListPagerAdapter downloadListPagerAdapter = new DownloadListPagerAdapter(this);
        mainActivity.pagerAdapter = downloadListPagerAdapter;
        mainActivity.viewPager.setAdapter(downloadListPagerAdapter);
        mainActivity.viewPager.setOffscreenPageLimit(2);
        mainActivity.setupBottomNav();
        mainActivity.fab.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$initLayout$1(view);
            }
        });
    }

    /* DM 2.0: нижняя навигация вместо вкладок */
    private void setupBottomNav() {
        final com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigationView = this.bottomNav;
        if (bottomNavigationView == null) {
            return;
        }
        int accentColor = resolveThemeColor(R.attr.colorPrimary);
        int idleColor = resolveThemeColor(R.attr.colorOnSurfaceVariant);
        android.content.res.ColorStateList navColors = new android.content.res.ColorStateList(
                new int[][]{ new int[]{ android.R.attr.state_checked }, new int[0] },
                new int[]{ accentColor, idleColor });
        bottomNavigationView.setItemActiveIndicatorEnabled(false);
        int navPad = Math.round(10 * getResources().getDisplayMetrics().density);
        bottomNavigationView.setItemPaddingTop(navPad);
        bottomNavigationView.setItemPaddingBottom(navPad);
        bottomNavigationView.setItemIconTintList(navColors);
        bottomNavigationView.setItemTextColor(navColors);
        bottomNavigationView.setOnItemSelectedListener(new com.google.android.material.navigation.NavigationBarView.OnItemSelectedListener() { // DM nav listener
            @Override // com.google.android.material.navigation.NavigationBarView.OnItemSelectedListener
            public boolean onNavigationItemSelected(android.view.MenuItem menuItem) {
                int itemId = menuItem.getItemId();
                if (itemId == R.id.nav_settings) {
                    MainActivity.this.startActivity(new Intent(MainActivity.this, com.tachibana.downloader.ui.settings.SettingsActivity.class));
                    MainActivity.this.syncBottomNav();
                    return false;
                }
                int page = 0;
                if (itemId == R.id.nav_completed) {
                    page = 1;
                } else if (itemId == R.id.nav_removed) {
                    page = 2;
                }
                if (MainActivity.this.viewPager != null && MainActivity.this.viewPager.getCurrentItem() != page) {
                    MainActivity.this.viewPager.setCurrentItem(page, true);
                }
                return true;
            }
        });
        if (this.viewPager != null) {
            this.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // DM page sync
                @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
                public void onPageSelected(int i) {
                    MainActivity.this.syncBottomNav();
                }
            });
        }
        syncBottomNav();
    }

    void syncBottomNav() {
        if (this.bottomNav == null || this.viewPager == null) {
            return;
        }
        int currentPage = this.viewPager.getCurrentItem();
        int itemId = currentPage == 1 ? R.id.nav_completed : (currentPage == 2 ? R.id.nav_removed : R.id.nav_active);
        android.view.MenuItem menuItem = this.bottomNav.getMenu().findItem(itemId);
        if (menuItem != null && !menuItem.isChecked()) {
            menuItem.setChecked(true);
        }
    }

    int resolveThemeColor(int attr) {
        android.util.TypedValue typedValue = new android.util.TypedValue();
        if (getTheme().resolveAttribute(attr, typedValue, true)) {
            if (typedValue.resourceId != 0) {
                return getResources().getColor(typedValue.resourceId);
            }
            return typedValue.data;
        }
        return -7829368;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initLayout$1(View view) {
        startActivity(new Intent(this, (Class<?>) AddDownloadActivity.class));
    }

    private void initDrawer() {
        RecyclerViewExpandableItemManager recyclerViewExpandableItemManager = new RecyclerViewExpandableItemManager(null);
        this.drawerItemManager = recyclerViewExpandableItemManager;
        recyclerViewExpandableItemManager.setDefaultGroupsExpandedState(false);
        this.drawerItemManager.setOnGroupCollapseListener(new RecyclerViewExpandableItemManager.OnGroupCollapseListener() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda3
            @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.RecyclerViewExpandableItemManager.OnGroupCollapseListener
            public final void onGroupCollapse(int i, boolean z, Object obj) {
                MainActivity.this.lambda$initDrawer$2(i, z, obj);
            }
        });
        this.drawerItemManager.setOnGroupExpandListener(new RecyclerViewExpandableItemManager.OnGroupExpandListener() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda4
            @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.RecyclerViewExpandableItemManager.OnGroupExpandListener
            public final void onGroupExpand(int i, boolean z, Object obj) {
                MainActivity.this.lambda$initDrawer$3(i, z, obj);
            }
        });
        RefactoredDefaultItemAnimator refactoredDefaultItemAnimator = new RefactoredDefaultItemAnimator();
        refactoredDefaultItemAnimator.setSupportsChangeAnimations(false);
        DrawerExpandableAdapter drawerExpandableAdapter = new DrawerExpandableAdapter(Utils.getNavigationDrawerItems(this, PreferenceManager.getDefaultSharedPreferences(this)), this.drawerItemManager, new DrawerExpandableAdapter.SelectionListener() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda5
            @Override // com.tachibana.downloader.ui.main.drawer.DrawerExpandableAdapter.SelectionListener
            public final void onItemSelected(DrawerGroup drawerGroup, DrawerGroupItem drawerGroupItem) {
                MainActivity.this.onDrawerItemSelected(drawerGroup, drawerGroupItem);
            }
        });
        this.drawerAdapter = drawerExpandableAdapter;
        this.wrappedDrawerAdapter = this.drawerItemManager.createWrappedAdapter(drawerExpandableAdapter);
        onDrawerGroupsCreated();
        this.drawerItemsList.setLayoutManager(this.layoutManager);
        this.drawerItemsList.setAdapter(this.wrappedDrawerAdapter);
        this.drawerItemsList.setItemAnimator(refactoredDefaultItemAnimator);
        this.drawerItemsList.setHasFixedSize(false);
        this.drawerItemManager.attachRecyclerView(this.drawerItemsList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initDrawer$2(int i, boolean z, Object obj) {
        if (z) {
            saveGroupExpandState(i, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initDrawer$3(int i, boolean z, Object obj) {
        if (z) {
            saveGroupExpandState(i, true);
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        ActionBarDrawerToggle actionBarDrawerToggle = this.toggle;
        if (actionBarDrawerToggle != null) {
            actionBarDrawerToggle.syncState();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        subscribeAlertDialog();
        subscribeSettingsChanged();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                MainActivity.this.lambda$subscribeAlertDialog$4((BaseAlertDialog.Event) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeAlertDialog$4(BaseAlertDialog.Event event) throws Exception {
        if (event.dialogTag == null) {
            return;
        }
        if (event.dialogTag.equals(TAG_ABOUT_DIALOG)) {
            int i = AnonymousClass3.$SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[event.type.ordinal()];
            if (i != 2) {
                return;
            }
            initAboutDialog();
            return;
        }
        if (event.dialogTag.equals(TAG_PERM_DENIED_DIALOG)) {
            if (event.type != BaseAlertDialog.EventType.DIALOG_SHOWN) {
                this.permDeniedDialog.dismiss();
            }
            if (event.type == BaseAlertDialog.EventType.NEGATIVE_BUTTON_CLICKED) {
                this.permissionManager.requestPermissions();
                return;
            }
            return;
        }
        if (event.dialogTag.equals(TAG_BATTERY_DIALOG)) {
            if (event.type != BaseAlertDialog.EventType.DIALOG_SHOWN) {
                this.batteryDialog.dismiss();
                this.pref.askDisableBatteryOptimization(false);
            }
            if (event.type == BaseAlertDialog.EventType.POSITIVE_BUTTON_CLICKED) {
                Utils.requestDisableBatteryOptimization(this);
            }
        }
    }

    /* renamed from: com.tachibana.downloader.ui.main.MainActivity$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType;

        static {
            int[] iArr = new int[BaseAlertDialog.EventType.values().length];
            $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType = iArr;
            try {
                iArr[BaseAlertDialog.EventType.NEGATIVE_BUTTON_CLICKED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$ui$BaseAlertDialog$EventType[BaseAlertDialog.EventType.DIALOG_SHOWN.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    private void showBatteryOptimizationDialog() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        if (supportFragmentManager.findFragmentByTag(TAG_BATTERY_DIALOG) == null) {
            this.batteryDialog = BatteryOptimizationDialog.newInstance();
            FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
            beginTransaction.add(this.batteryDialog, TAG_BATTERY_DIALOG);
            beginTransaction.commitAllowingStateLoss();
        }
    }

    private void subscribeSettingsChanged() {
        invalidateOptionsMenu();
        this.disposables.add(this.pref.observeSettingsChanged().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                MainActivity.this.lambda$subscribeSettingsChanged$5((String) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeSettingsChanged$5(String str) throws Exception {
        if (str.equals(getString(R.string.pref_key_browser_hide_menu_icon))) {
            invalidateOptionsMenu();
        }
    }

    private void onDrawerGroupsCreated() {
        DrawerGroup group;
        for (int i = 0; i < this.drawerAdapter.getGroupCount() && (group = this.drawerAdapter.getGroup(i)) != null; i++) {
            Resources resources = getResources();
            if (group.id == resources.getInteger(R.integer.drawer_category_id)) {
                this.fragmentViewModel.setCategoryFilter(Utils.getDrawerGroupCategoryFilter(this, group.getSelectedItemId()), false);
            } else if (group.id == resources.getInteger(R.integer.drawer_status_id)) {
                this.fragmentViewModel.setStatusFilter(Utils.getDrawerGroupStatusFilter(this, group.getSelectedItemId()), false);
            } else if (group.id == resources.getInteger(R.integer.drawer_date_added_id)) {
                this.fragmentViewModel.setDateAddedFilter(Utils.getDrawerGroupDateAddedFilter(this, group.getSelectedItemId()), false);
            } else if (group.id == resources.getInteger(R.integer.drawer_sorting_id)) {
                this.fragmentViewModel.setSort(Utils.getDrawerGroupItemSorting(this, group.getSelectedItemId()), false);
            }
            applyExpandState(group, i);
        }
    }

    private void applyExpandState(DrawerGroup group, int pos) {
        if (group.getDefaultExpandState()) {
            this.drawerItemManager.expandGroup(pos);
        } else {
            this.drawerItemManager.collapseGroup(pos);
        }
    }

    private void saveGroupExpandState(int groupPosition, boolean expanded) {
        String string;
        DrawerGroup group = this.drawerAdapter.getGroup(groupPosition);
        if (group == null) {
            return;
        }
        Resources resources = getResources();
        if (group.id == resources.getInteger(R.integer.drawer_category_id)) {
            string = getString(R.string.drawer_category_is_expanded);
        } else if (group.id == resources.getInteger(R.integer.drawer_status_id)) {
            string = getString(R.string.drawer_status_is_expanded);
        } else if (group.id == resources.getInteger(R.integer.drawer_date_added_id)) {
            string = getString(R.string.drawer_time_is_expanded);
        } else {
            string = group.id == ((long) resources.getInteger(R.integer.drawer_sorting_id)) ? getString(R.string.drawer_sorting_is_expanded) : null;
        }
        if (string != null) {
            PreferenceManager.getDefaultSharedPreferences(this).edit().putBoolean(string, expanded).apply();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDrawerItemSelected(DrawerGroup group, DrawerGroupItem item) {
        String str;
        Resources resources = getResources();
        if (group.id == resources.getInteger(R.integer.drawer_category_id)) {
            str = getString(R.string.drawer_category_selected_item);
            this.fragmentViewModel.setCategoryFilter(Utils.getDrawerGroupCategoryFilter(this, item.id), true);
        } else if (group.id == resources.getInteger(R.integer.drawer_status_id)) {
            str = getString(R.string.drawer_status_selected_item);
            this.fragmentViewModel.setStatusFilter(Utils.getDrawerGroupStatusFilter(this, item.id), true);
        } else if (group.id == resources.getInteger(R.integer.drawer_date_added_id)) {
            str = getString(R.string.drawer_time_selected_item);
            this.fragmentViewModel.setDateAddedFilter(Utils.getDrawerGroupDateAddedFilter(this, item.id), true);
        } else if (group.id == resources.getInteger(R.integer.drawer_sorting_id)) {
            str = getString(R.string.drawer_sorting_selected_item);
            this.fragmentViewModel.setSort(Utils.getDrawerGroupItemSorting(this, item.id), true);
        } else {
            str = null;
        }
        if (str != null) {
            saveSelectionState(str, item);
        }
        DrawerLayout drawerLayout = this.drawerLayout;
        if (drawerLayout != null) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }

    private void saveSelectionState(String prefKey, DrawerGroupItem item) {
        PreferenceManager.getDefaultSharedPreferences(this).edit().putLong(prefKey, item.id).apply();
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        this.searchView = (SearchView) menu.findItem(R.id.search).getActionView();
        initSearch();
        return true;
    }

    private void initSearch() {
        this.searchView.setMaxWidth(Integer.MAX_VALUE);
        this.searchView.setOnCloseListener(new SearchView.OnCloseListener() { // from class: com.tachibana.downloader.ui.main.MainActivity$$ExternalSyntheticLambda2
            @Override // androidx.appcompat.widget.SearchView.OnCloseListener
            public final boolean onClose() {
                boolean lambda$initSearch$6;
                lambda$initSearch$6 = MainActivity.this.lambda$initSearch$6();
                return lambda$initSearch$6;
            }
        });
        this.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.tachibana.downloader.ui.main.MainActivity.2
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                MainActivity.this.fragmentViewModel.setSearchQuery(query);
                MainActivity.this.searchView.clearFocus();
                return true;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String newText) {
                MainActivity.this.fragmentViewModel.setSearchQuery(newText);
                return true;
            }
        });
        this.searchView.setQueryHint(getString(R.string.search));
        this.searchView.setSearchableInfo(((SearchManager) getSystemService("search")).getSearchableInfo(getComponentName()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$initSearch$6() {
        this.fragmentViewModel.resetSearch();
        return false;
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        menu.findItem(R.id.browser_menu).setVisible(!this.pref.browserHideMenuIcon());
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.pause_all_menu) {
            pauseAll();
            return true;
        }
        if (itemId == R.id.resume_all_menu) {
            resumeAll();
            return true;
        }
        if (itemId == R.id.settings_menu) {
            startActivity(new Intent(this, (Class<?>) SettingsActivity.class));
            return true;
        }
        if (itemId == R.id.about_menu) {
            Intent aboutIntent = new Intent(this, (Class<?>) SettingsActivity.class);
            aboutIntent.putExtra(SettingsActivity.TAG_OPEN_PREFERENCE, SettingsActivity.AboutSection);
            startActivity(aboutIntent);
            return true;
        }
        if (itemId == R.id.shutdown_app_menu) {
            closeOptionsMenu();
            shutdown();
            return true;
        }
        if (itemId != R.id.browser_menu) {
            return true;
        }
        startActivity(new Intent(this, (Class<?>) BrowserActivity.class));
        return true;
    }

    private void pauseAll() {
        this.engine.pauseAllDownloads();
    }

    private void resumeAll() {
        this.engine.resumeDownloads(false);
    }

    private void showAboutDialog() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        if (supportFragmentManager.findFragmentByTag(TAG_ABOUT_DIALOG) == null) {
            BaseAlertDialog newInstance = BaseAlertDialog.newInstance(getString(R.string.about_title), null, R.layout.dialog_about, getString(R.string.ok), null, null, true);
            this.aboutDialog = newInstance;
            newInstance.show(supportFragmentManager, TAG_ABOUT_DIALOG);
        }
    }

    private void initAboutDialog() {
        Dialog dialog;
        BaseAlertDialog baseAlertDialog = this.aboutDialog;
        if (baseAlertDialog == null || (dialog = baseAlertDialog.getDialog()) == null) {
            return;
        }
        TextView textView = (TextView) dialog.findViewById(R.id.about_version);
        TextView textView2 = (TextView) dialog.findViewById(R.id.about_description);
        String appVersionName = Utils.getAppVersionName(this);
        if (appVersionName != null) {
            textView.setText(appVersionName);
        }
        textView2.setText(Html.fromHtml(getString(R.string.about_description)));
        textView2.setMovementMethod(LinkMovementMethod.getInstance());
    }

    public void shutdown() {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) DownloadService.class);
        intent.setAction(DownloadService.ACTION_SHUTDOWN);
        startService(intent);
        finish();
    }
}
