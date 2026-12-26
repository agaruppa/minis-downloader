package com.tachibana.downloader.ui.settings.sections;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.TextUtils;
import android.widget.EditText;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;
import androidx.preference.SwitchPreferenceCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.InputFilterMinMax;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.BaseAlertDialog;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;

/* loaded from: classes3.dex */
public class BehaviorSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "BehaviorSettingsFragment";
    private static final String TAG_CUSTOM_BATTERY_DIALOG = "custom_battery_dialog";
    private BaseAlertDialog.SharedViewModel dialogViewModel;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private SettingsRepository pref;

    public static BehaviorSettingsFragment newInstance() {
        BehaviorSettingsFragment behaviorSettingsFragment = new BehaviorSettingsFragment();
        behaviorSettingsFragment.setArguments(new Bundle());
        return behaviorSettingsFragment;
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.dialogViewModel = (BaseAlertDialog.SharedViewModel) new ViewModelProvider(getActivity()).get(BaseAlertDialog.SharedViewModel.class);
        this.pref = RepositoryHelper.getSettingsRepository(getActivity().getApplicationContext());
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_autostart));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(this.pref.autostart());
            bindOnPreferenceChangeListener(switchPreferenceCompat);
        }
        SwitchPreferenceCompat switchPreferenceCompat2 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_cpu_do_not_sleep));
        if (switchPreferenceCompat2 != null) {
            switchPreferenceCompat2.setChecked(this.pref.cpuDoNotSleep());
            bindOnPreferenceChangeListener(switchPreferenceCompat2);
        }
        SwitchPreferenceCompat switchPreferenceCompat3 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_download_only_when_charging));
        if (switchPreferenceCompat3 != null) {
            switchPreferenceCompat3.setChecked(this.pref.onlyCharging());
            bindOnPreferenceChangeListener(switchPreferenceCompat3);
        }
        SwitchPreferenceCompat switchPreferenceCompat4 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_battery_control));
        if (switchPreferenceCompat4 != null) {
            switchPreferenceCompat4.setSummary(getString(R.string.pref_battery_control_summary, Integer.valueOf(Utils.getDefaultBatteryLowLevel())));
            switchPreferenceCompat4.setChecked(this.pref.batteryControl());
            bindOnPreferenceChangeListener(switchPreferenceCompat4);
        }
        SwitchPreferenceCompat switchPreferenceCompat5 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_custom_battery_control));
        if (switchPreferenceCompat5 != null) {
            switchPreferenceCompat5.setSummary(getString(R.string.pref_custom_battery_control_summary, Integer.valueOf(Utils.getDefaultBatteryLowLevel())));
            switchPreferenceCompat5.setChecked(this.pref.customBatteryControl());
            bindOnPreferenceChangeListener(switchPreferenceCompat5);
        }
        SeekBarPreference seekBarPreference = (SeekBarPreference) findPreference(getString(R.string.pref_key_custom_battery_control_value));
        if (seekBarPreference != null) {
            seekBarPreference.setValue(this.pref.customBatteryControlValue());
            seekBarPreference.setMin(10);
            seekBarPreference.setMax(90);
            bindOnPreferenceChangeListener(seekBarPreference);
        }
        SwitchPreferenceCompat switchPreferenceCompat6 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_umnetered_connections_only));
        if (switchPreferenceCompat6 != null) {
            switchPreferenceCompat6.setChecked(this.pref.unmeteredConnectionsOnly());
            bindOnPreferenceChangeListener(switchPreferenceCompat6);
        }
        SwitchPreferenceCompat switchPreferenceCompat7 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_enable_roaming));
        if (switchPreferenceCompat7 != null) {
            switchPreferenceCompat7.setChecked(this.pref.enableRoaming());
            bindOnPreferenceChangeListener(switchPreferenceCompat7);
        }
        SwitchPreferenceCompat switchPreferenceCompat8 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_replace_duplicate_downloads));
        if (switchPreferenceCompat8 != null) {
            switchPreferenceCompat8.setChecked(this.pref.replaceDuplicateDownloads());
            bindOnPreferenceChangeListener(switchPreferenceCompat8);
        }
        SwitchPreferenceCompat switchPreferenceCompat9 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_auto_connect));
        if (switchPreferenceCompat9 != null) {
            switchPreferenceCompat9.setChecked(this.pref.autoConnect());
            bindOnPreferenceChangeListener(switchPreferenceCompat9);
        }
        EditTextPreference editTextPreference = (EditTextPreference) findPreference(getString(R.string.pref_key_timeout));
        if (editTextPreference != null) {
            editTextPreference.setDialogMessage(R.string.pref_timeout_summary);
            String num = Integer.toString(this.pref.timeout());
            editTextPreference.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: com.tachibana.downloader.ui.settings.sections.BehaviorSettingsFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    editText.setFilters(new InputFilter[]{new InputFilterMinMax(0, Integer.MAX_VALUE)});
                }
            });
            editTextPreference.setSummary(num);
            editTextPreference.setText(num);
            bindOnPreferenceChangeListener(editTextPreference);
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        this.disposables.clear();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        subscribeAlertDialog();
    }

    private void subscribeAlertDialog() {
        this.disposables.add(this.dialogViewModel.observeEvents().subscribe(new Consumer() { // from class: com.tachibana.downloader.ui.settings.sections.BehaviorSettingsFragment$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                BehaviorSettingsFragment.this.lambda$subscribeAlertDialog$1((BaseAlertDialog.Event) obj);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$subscribeAlertDialog$1(BaseAlertDialog.Event event) throws Exception {
        if (event.dialogTag != null && event.dialogTag.equals(TAG_CUSTOM_BATTERY_DIALOG) && event.type == BaseAlertDialog.EventType.NEGATIVE_BUTTON_CLICKED) {
            disableCustomBatteryControl();
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_behavior, rootKey);
    }

    private void bindOnPreferenceChangeListener(Preference preference) {
        preference.setOnPreferenceChangeListener(this);
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(final Preference preference, Object newValue) {
        if (preference.getKey().equals(getString(R.string.pref_key_autostart))) {
            Boolean bool = (Boolean) newValue;
            this.pref.autostart(bool.booleanValue());
            Utils.enableBootReceiver(getActivity(), bool.booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_cpu_do_not_sleep))) {
            this.pref.cpuDoNotSleep(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_download_only_when_charging))) {
            this.pref.onlyCharging(((Boolean) newValue).booleanValue());
            if (((SwitchPreferenceCompat) preference).isChecked()) {
                return true;
            }
            disableBatteryControl();
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_battery_control))) {
            this.pref.batteryControl(((Boolean) newValue).booleanValue());
            if (!((SwitchPreferenceCompat) preference).isChecked()) {
                return true;
            }
            disableCustomBatteryControl();
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_custom_battery_control))) {
            this.pref.customBatteryControl(((Boolean) newValue).booleanValue());
            if (((SwitchPreferenceCompat) preference).isChecked()) {
                return true;
            }
            showCustomBatteryDialog();
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_custom_battery_control_value))) {
            this.pref.customBatteryControlValue(((Integer) newValue).intValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_umnetered_connections_only))) {
            this.pref.unmeteredConnectionsOnly(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_enable_roaming))) {
            this.pref.enableRoaming(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_replace_duplicate_downloads))) {
            this.pref.replaceDuplicateDownloads(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_auto_connect))) {
            this.pref.autoConnect(((Boolean) newValue).booleanValue());
            return true;
        }
        if (!preference.getKey().equals(getString(R.string.pref_key_timeout))) {
            return true;
        }
        String str = (String) newValue;
        int parseInt = !TextUtils.isEmpty(str) ? Integer.parseInt(str) : 0;
        this.pref.timeout(parseInt);
        preference.setSummary(Integer.toString(parseInt));
        return true;
    }

    private void showCustomBatteryDialog() {
        FragmentManager childFragmentManager = getChildFragmentManager();
        if (childFragmentManager.findFragmentByTag(TAG_CUSTOM_BATTERY_DIALOG) == null) {
            BaseAlertDialog.newInstance(getString(R.string.warning), getString(R.string.pref_custom_battery_control_dialog_summary), 0, getString(R.string.yes), getString(R.string.no), null, true).show(childFragmentManager, TAG_CUSTOM_BATTERY_DIALOG);
        }
    }

    private void disableBatteryControl() {
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_battery_control));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(false);
        }
        this.pref.batteryControl(false);
        disableCustomBatteryControl();
    }

    private void disableCustomBatteryControl() {
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_custom_battery_control));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(false);
        }
        this.pref.customBatteryControl(false);
    }
}
