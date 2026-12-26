package com.tachibana.downloader.ui.settings.sections;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebStorage;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.google.android.material.snackbar.Snackbar;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.utils.Utils;

/* loaded from: classes3.dex */
public class BrowserSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "BrowserSettingsFragment";
    private CoordinatorLayout coordinatorLayout;
    private SettingsRepository pref;

    public static BrowserSettingsFragment newInstance() {
        BrowserSettingsFragment browserSettingsFragment = new BrowserSettingsFragment();
        browserSettingsFragment.setArguments(new Bundle());
        return browserSettingsFragment;
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.coordinatorLayout = (CoordinatorLayout) view.findViewById(R.id.coordinator_layout);
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.pref = RepositoryHelper.getSettingsRepository(getActivity().getApplicationContext());
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_bottom_address_bar));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(this.pref.browserBottomAddressBar());
            bindOnPreferenceChangeListener(switchPreferenceCompat);
        }
        EditTextPreference editTextPreference = (EditTextPreference) findPreference(getString(R.string.pref_key_browser_start_page));
        if (editTextPreference != null) {
            String browserStartPage = this.pref.browserStartPage();
            editTextPreference.setSummary(browserStartPage);
            editTextPreference.setText(browserStartPage);
            bindOnPreferenceChangeListener(editTextPreference);
        }
        SwitchPreferenceCompat switchPreferenceCompat2 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_allow_java_script));
        if (switchPreferenceCompat2 != null) {
            switchPreferenceCompat2.setChecked(this.pref.browserAllowJavaScript());
            bindOnPreferenceChangeListener(switchPreferenceCompat2);
        }
        SwitchPreferenceCompat switchPreferenceCompat3 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_allow_popup_windows));
        if (switchPreferenceCompat3 != null) {
            switchPreferenceCompat3.setChecked(this.pref.browserAllowPopupWindows());
            bindOnPreferenceChangeListener(switchPreferenceCompat3);
        }
        SwitchPreferenceCompat switchPreferenceCompat4 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_do_not_track));
        if (switchPreferenceCompat4 != null) {
            switchPreferenceCompat4.setChecked(this.pref.browserDoNotTrack());
            bindOnPreferenceChangeListener(switchPreferenceCompat4);
        }
        SwitchPreferenceCompat switchPreferenceCompat5 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_enable_cookies));
        if (switchPreferenceCompat5 != null) {
            switchPreferenceCompat5.setChecked(this.pref.browserEnableCookies());
            bindOnPreferenceChangeListener(switchPreferenceCompat5);
        }
        Preference findPreference = findPreference("delete_cookies");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.BrowserSettingsFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    boolean lambda$onCreate$0;
                    lambda$onCreate$0 = BrowserSettingsFragment.this.lambda$onCreate$0(preference);
                    return lambda$onCreate$0;
                }
            });
        }
        SwitchPreferenceCompat switchPreferenceCompat6 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_enable_caching));
        if (switchPreferenceCompat6 != null) {
            switchPreferenceCompat6.setChecked(this.pref.browserEnableCaching());
            bindOnPreferenceChangeListener(switchPreferenceCompat6);
        }
        Preference findPreference2 = findPreference("clear_cache");
        if (findPreference2 != null) {
            findPreference2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.BrowserSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    boolean lambda$onCreate$1;
                    lambda$onCreate$1 = BrowserSettingsFragment.this.lambda$onCreate$1(preference);
                    return lambda$onCreate$1;
                }
            });
        }
        SwitchPreferenceCompat switchPreferenceCompat7 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_disable_from_system));
        if (switchPreferenceCompat7 != null) {
            switchPreferenceCompat7.setChecked(this.pref.browserDisableFromSystem());
            bindOnPreferenceChangeListener(switchPreferenceCompat7);
        }
        SwitchPreferenceCompat switchPreferenceCompat8 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_launcher_icon));
        if (switchPreferenceCompat8 != null) {
            switchPreferenceCompat8.setChecked(this.pref.browserLauncherIcon());
            bindOnPreferenceChangeListener(switchPreferenceCompat8);
        }
        ListPreference listPreference = (ListPreference) findPreference(getString(R.string.pref_key_browser_search_engine));
        if (listPreference != null) {
            listPreference.setValue(this.pref.browserSearchEngine());
            bindOnPreferenceChangeListener(listPreference);
        }
        SwitchPreferenceCompat switchPreferenceCompat9 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_browser_hide_menu_icon));
        if (switchPreferenceCompat9 != null) {
            switchPreferenceCompat9.setChecked(this.pref.browserHideMenuIcon());
            bindOnPreferenceChangeListener(switchPreferenceCompat9);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onCreate$0(Preference preference) {
        Utils.deleteCookies();
        Snackbar.make(this.coordinatorLayout, R.string.pref_browser_delete_cookies_done, -1).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onCreate$1(Preference preference) {
        WebStorage.getInstance().deleteAllData();
        Snackbar.make(this.coordinatorLayout, R.string.pref_browser_clear_cache_done, -1).show();
        return true;
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_browser, rootKey);
    }

    private void bindOnPreferenceChangeListener(Preference preference) {
        preference.setOnPreferenceChangeListener(this);
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference.getKey().equals(getString(R.string.pref_key_browser_bottom_address_bar))) {
            this.pref.browserBottomAddressBar(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_start_page))) {
            String str = (String) newValue;
            if (TextUtils.isEmpty(str)) {
                return false;
            }
            if (!str.startsWith(Utils.HTTP_PREFIX)) {
                str = "http://" + str;
            }
            this.pref.browserStartPage(str);
            preference.setSummary(str);
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_allow_java_script))) {
            this.pref.browserAllowJavaScript(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_allow_popup_windows))) {
            this.pref.browserAllowPopupWindows(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_do_not_track))) {
            this.pref.browserDoNotTrack(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_enable_cookies))) {
            boolean booleanValue = ((Boolean) newValue).booleanValue();
            this.pref.browserEnableCookies(booleanValue);
            if (booleanValue) {
                return true;
            }
            Utils.deleteCookies();
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_enable_caching))) {
            boolean booleanValue2 = ((Boolean) newValue).booleanValue();
            this.pref.browserEnableCaching(booleanValue2);
            if (booleanValue2) {
                return true;
            }
            WebStorage.getInstance().deleteAllData();
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_disable_from_system))) {
            boolean booleanValue3 = ((Boolean) newValue).booleanValue();
            this.pref.browserDisableFromSystem(booleanValue3);
            Utils.disableBrowserFromSystem(getContext().getApplicationContext(), booleanValue3);
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_launcher_icon))) {
            boolean booleanValue4 = ((Boolean) newValue).booleanValue();
            this.pref.browserLauncherIcon(booleanValue4);
            Utils.enableBrowserLauncherIcon(getContext().getApplicationContext(), booleanValue4);
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_browser_search_engine))) {
            this.pref.browserSearchEngine((String) newValue);
            return true;
        }
        if (!preference.getKey().equals(getString(R.string.pref_key_browser_hide_menu_icon))) {
            return true;
        }
        this.pref.browserHideMenuIcon(((Boolean) newValue).booleanValue());
        return true;
    }
}
