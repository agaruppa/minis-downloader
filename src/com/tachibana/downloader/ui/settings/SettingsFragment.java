package com.tachibana.downloader.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.Preference;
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
public class SettingsFragment extends PreferenceFragmentCompat {
    private static final String TAG = "SettingsFragment";
    private AppCompatActivity activity;
    private final Preference.OnPreferenceClickListener prefClickListener = new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.SettingsFragment$$ExternalSyntheticLambda0
        @Override // androidx.preference.Preference.OnPreferenceClickListener
        public final boolean onPreferenceClick(Preference preference) {
            boolean lambda$new$0;
            lambda$new$0 = SettingsFragment.this.lambda$new$0(preference);
            return lambda$new$0;
        }
    };
    private SettingsViewModel viewModel;

    public static SettingsFragment newInstance() {
        SettingsFragment settingsFragment = new SettingsFragment();
        settingsFragment.setArguments(new Bundle());
        return settingsFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity) {
            this.activity = (AppCompatActivity) context;
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (this.activity == null) {
            this.activity = (AppCompatActivity) getActivity();
        }
        this.viewModel = (SettingsViewModel) new ViewModelProvider(this.activity).get(SettingsViewModel.class);
        String stringExtra = this.activity.getIntent().getStringExtra(SettingsActivity.TAG_OPEN_PREFERENCE);
        if (stringExtra != null) {
            openPreference(stringExtra);
            if (!Utils.isLargeScreenDevice(this.activity)) {
                this.activity.finish();
            }
        } else if (Utils.isTwoPane(this.activity) && this.activity.getSupportFragmentManager().findFragmentById(R.id.detail_fragment_container) == null) {
            setFragment(AppearanceSettingsFragment.newInstance(), getString(R.string.pref_header_appearance));
        }
        findPreference(SettingsActivity.AppearanceSettings).setOnPreferenceClickListener(this.prefClickListener);
        findPreference(SettingsActivity.BehaviorSettings).setOnPreferenceClickListener(this.prefClickListener);
        findPreference(SettingsActivity.StorageSettings).setOnPreferenceClickListener(this.prefClickListener);
        findPreference(SettingsActivity.BrowserSettings).setOnPreferenceClickListener(this.prefClickListener);
        findPreference(SettingsActivity.LimitationsSettings).setOnPreferenceClickListener(this.prefClickListener);
        findPreference(SettingsActivity.ControlSettings).setOnPreferenceClickListener(this.prefClickListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$new$0(Preference preference) {
        openPreference(preference.getKey());
        return true;
    }

    private void openPreference(String prefName) {
        prefName.hashCode();
        switch (prefName) {
            case "BehaviorSettingsFragment":
                if (Utils.isLargeScreenDevice(this.activity)) {
                    setFragment(BehaviorSettingsFragment.newInstance(), getString(R.string.pref_header_behavior));
                    break;
                } else {
                    startActivity(BehaviorSettingsFragment.class, getString(R.string.pref_header_behavior));
                    break;
                }
            case "ControlSettingsFragment":
                if (Utils.isLargeScreenDevice(this.activity)) {
                    setFragment(ControlSettingsFragment.newInstance(), getString(R.string.pref_header_remote_control));
                    break;
                } else {
                    startActivity(ControlSettingsFragment.class, getString(R.string.pref_header_remote_control));
                    break;
                }
            case "BrowserSettingsFragment":
                if (Utils.isLargeScreenDevice(this.activity)) {
                    setFragment(BrowserSettingsFragment.newInstance(), getString(R.string.pref_header_browser));
                    break;
                } else {
                    startActivity(BrowserSettingsFragment.class, getString(R.string.pref_header_browser));
                    break;
                }
            case "AppearanceSettingsFragment":
                if (Utils.isLargeScreenDevice(this.activity)) {
                    setFragment(AppearanceSettingsFragment.newInstance(), getString(R.string.pref_header_appearance));
                    break;
                } else {
                    startActivity(AppearanceSettingsFragment.class, getString(R.string.pref_header_appearance));
                    break;
                }
            case "StorageSettingsFragment":
                if (Utils.isLargeScreenDevice(this.activity)) {
                    setFragment(StorageSettingsFragment.newInstance(), getString(R.string.pref_header_storage));
                    break;
                } else {
                    startActivity(StorageSettingsFragment.class, getString(R.string.pref_header_storage));
                    break;
                }
            case "LimitationsSettingsFragment":
                if (Utils.isLargeScreenDevice(this.activity)) {
                    setFragment(LimitationsSettingsFragment.newInstance(), getString(R.string.pref_header_limitations));
                    break;
                } else {
                    startActivity(LimitationsSettingsFragment.class, getString(R.string.pref_header_limitations));
                    break;
                }
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_headers, rootKey);
    }

    private <F extends PreferenceFragmentCompat> void setFragment(F fragment, String title) {
        this.viewModel.detailTitleChanged.setValue(title);
        if (Utils.isLargeScreenDevice(this.activity)) {
            this.activity.getSupportFragmentManager().beginTransaction().replace(R.id.detail_fragment_container, fragment).setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE).commit();
        }
    }

    private <F extends PreferenceFragmentCompat> void startActivity(Class<F> fragment, String title) {
        Intent intent = new Intent(this.activity, (Class<?>) PreferenceActivity.class);
        intent.putExtra("config", new PreferenceActivityConfig(fragment.getSimpleName(), title));
        startActivity(intent);
    }
}
