package com.tachibana.downloader.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceFragmentCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.settings.sections.AppearanceSettingsFragment;
import com.tachibana.downloader.ui.settings.sections.BehaviorSettingsFragment;
import com.tachibana.downloader.ui.settings.sections.BrowserSettingsFragment;
import com.tachibana.downloader.ui.settings.sections.ControlSettingsFragment;
import com.tachibana.downloader.ui.settings.sections.LimitationsSettingsFragment;
import com.tachibana.downloader.ui.settings.sections.StorageSettingsFragment;

/* loaded from: classes3.dex */
public class PreferenceActivity extends AppCompatActivity {
    private static final String TAG = "PreferenceActivity";
    public static final String TAG_CONFIG = "config";
    private Toolbar toolbar;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        String str;
        String str2;
        setTheme(Utils.getSettingsTheme(getApplicationContext()));
        super.onCreate(savedInstanceState);
        // Unified 2-level Minis settings hub opens PreferenceActivity on all screen sizes
        setContentView(R.layout.activity_preference);
        Intent intent = getIntent();
        if (intent.hasExtra("config")) {
            PreferenceActivityConfig preferenceActivityConfig = (PreferenceActivityConfig) intent.getParcelableExtra("config");
            str = preferenceActivityConfig.getFragment();
            str2 = preferenceActivityConfig.getTitle();
        } else {
            str = null;
            str2 = null;
        }
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        this.toolbar = toolbar;
        if (str2 != null) {
            toolbar.setTitle(str2);
        }
        setSupportActionBar(this.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        if (str == null || savedInstanceState != null) {
            return;
        }
        setFragment(getFragment(str));
    }

    public <F extends PreferenceFragmentCompat> void setFragment(F fragment) {
        if (fragment == null) {
            return;
        }
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment).commit();
    }

    private PreferenceFragmentCompat getFragment(String fragment) {
        if (fragment != null) {
            if (fragment.equals(SettingsActivity.AppearanceSettings)) {
                return AppearanceSettingsFragment.newInstance();
            }
            if (fragment.equals(SettingsActivity.BehaviorSettings)) {
                return BehaviorSettingsFragment.newInstance();
            }
            if (fragment.equals(SettingsActivity.StorageSettings)) {
                return StorageSettingsFragment.newInstance();
            }
            if (fragment.equals(SettingsActivity.BrowserSettings)) {
                return BrowserSettingsFragment.newInstance();
            }
            if (fragment.equals(SettingsActivity.LimitationsSettings)) {
                return LimitationsSettingsFragment.newInstance();
            }
            if (fragment.equals(SettingsActivity.ControlSettings)) {
                return ControlSettingsFragment.newInstance();
            }
        }
        return null;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return true;
        }
        finish();
        return true;
    }
}
