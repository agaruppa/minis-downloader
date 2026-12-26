package com.tachibana.downloader.ui.settings.sections;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.TextUtils;
import android.widget.EditText;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.InputFilterMinMax;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;

/* loaded from: classes3.dex */
public class LimitationsSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "LimitationsSettingsFragment";
    private SettingsRepository pref;

    public static LimitationsSettingsFragment newInstance() {
        LimitationsSettingsFragment limitationsSettingsFragment = new LimitationsSettingsFragment();
        limitationsSettingsFragment.setArguments(new Bundle());
        return limitationsSettingsFragment;
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.pref = RepositoryHelper.getSettingsRepository(getActivity().getApplicationContext());
        EditTextPreference editTextPreference = (EditTextPreference) findPreference(getString(R.string.pref_key_max_active_downloads));
        if (editTextPreference != null) {
            String num = Integer.toString(this.pref.maxActiveDownloads());
            editTextPreference.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: com.tachibana.downloader.ui.settings.sections.LimitationsSettingsFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    editText.setFilters(new InputFilter[]{new InputFilterMinMax(1, Integer.MAX_VALUE)});
                }
            });
            editTextPreference.setSummary(num);
            editTextPreference.setText(num);
            bindOnPreferenceChangeListener(editTextPreference);
        }
        EditTextPreference editTextPreference2 = (EditTextPreference) findPreference(getString(R.string.pref_key_max_download_retries));
        if (editTextPreference2 != null) {
            String num2 = Integer.toString(this.pref.maxDownloadRetries());
            editTextPreference2.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: com.tachibana.downloader.ui.settings.sections.LimitationsSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    editText.setFilters(new InputFilter[]{new InputFilterMinMax(0, Integer.MAX_VALUE)});
                }
            });
            editTextPreference2.setSummary(num2);
            editTextPreference2.setText(num2);
            editTextPreference2.setDialogMessage(R.string.pref_max_download_retries_dialog_msg);
            bindOnPreferenceChangeListener(editTextPreference2);
        }
        EditTextPreference editTextPreference3 = (EditTextPreference) findPreference(getString(R.string.pref_key_speed_limit));
        if (editTextPreference3 != null) {
            String l = Long.toString(this.pref.speedLimit());
            editTextPreference3.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: com.tachibana.downloader.ui.settings.sections.LimitationsSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    editText.setFilters(new InputFilter[]{new InputFilterMinMax(0, Integer.MAX_VALUE)});
                }
            });
            editTextPreference3.setSummary(l);
            editTextPreference3.setText(l);
            editTextPreference3.setDialogMessage(R.string.pref_speed_limit_dialog_hint);
            bindOnPreferenceChangeListener(editTextPreference3);
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_limitations, rootKey);
    }

    private void bindOnPreferenceChangeListener(Preference preference) {
        preference.setOnPreferenceChangeListener(this);
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(final Preference preference, Object newValue) {
        int parseInt;
        if (preference.getKey().equals(getString(R.string.pref_key_max_active_downloads))) {
            String str = (String) newValue;
            int parseInt2 = !TextUtils.isEmpty(str) ? Integer.parseInt(str) : 1;
            this.pref.maxActiveDownloads(parseInt2);
            preference.setSummary(Integer.toString(parseInt2));
        } else {
            if (preference.getKey().equals(getString(R.string.pref_key_max_download_retries))) {
                String str2 = (String) newValue;
                parseInt = TextUtils.isEmpty(str2) ? 0 : Integer.parseInt(str2);
                this.pref.maxDownloadRetries(parseInt);
                preference.setSummary(Integer.toString(parseInt));
            } else if (preference.getKey().equals(getString(R.string.pref_key_speed_limit))) {
                String str3 = (String) newValue;
                parseInt = TextUtils.isEmpty(str3) ? 0 : Integer.parseInt(str3);
                this.pref.speedLimit(parseInt);
                preference.setSummary(Integer.toString(parseInt));
            }
        }
        return true;
    }
}
