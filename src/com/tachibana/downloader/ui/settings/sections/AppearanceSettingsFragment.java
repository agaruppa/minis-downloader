package com.tachibana.downloader.ui.settings.sections;

import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.Settings;
import android.view.View;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.google.android.material.snackbar.Snackbar;
import com.jaredrummler.android.colorpicker.ColorPreferenceCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.ui.main.MainActivity;

/* loaded from: classes3.dex */
public class AppearanceSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "AppearanceSettingsFragment";
    final ActivityResultLauncher<Intent> alertRingtone = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.tachibana.downloader.ui.settings.sections.AppearanceSettingsFragment$$ExternalSyntheticLambda0
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            AppearanceSettingsFragment.this.lambda$new$1((ActivityResult) obj);
        }
    });
    private CoordinatorLayout coordinatorLayout;
    private SettingsRepository pref;

    public static AppearanceSettingsFragment newInstance() {
        AppearanceSettingsFragment appearanceSettingsFragment = new AppearanceSettingsFragment();
        appearanceSettingsFragment.setArguments(new Bundle());
        return appearanceSettingsFragment;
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
        ListPreference listPreference = (ListPreference) findPreference(getString(R.string.pref_key_theme));
        if (listPreference != null) {
            listPreference.setValueIndex(this.pref.theme());
            bindOnPreferenceChangeListener(listPreference);
        }
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_progress_notify));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(this.pref.progressNotify());
            bindOnPreferenceChangeListener(switchPreferenceCompat);
        }
        SwitchPreferenceCompat switchPreferenceCompat2 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_finish_notify));
        if (switchPreferenceCompat2 != null) {
            switchPreferenceCompat2.setChecked(this.pref.finishNotify());
            bindOnPreferenceChangeListener(switchPreferenceCompat2);
        }
        SwitchPreferenceCompat switchPreferenceCompat3 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_pending_notify));
        if (switchPreferenceCompat3 != null) {
            switchPreferenceCompat3.setChecked(this.pref.pendingNotify());
            bindOnPreferenceChangeListener(switchPreferenceCompat3);
        }
        if (Build.VERSION.SDK_INT < 26) {
            initLegacyNotifySettings(this.pref);
        }
    }

    private void initLegacyNotifySettings(final SettingsRepository pref) {
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_play_sound_notify));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(pref.playSoundNotify());
            bindOnPreferenceChangeListener(switchPreferenceCompat);
        }
        Preference findPreference = findPreference(getString(R.string.pref_key_notify_sound));
        String notifySound = pref.notifySound();
        if (findPreference != null) {
            findPreference.setSummary(RingtoneManager.getRingtone(getActivity().getApplicationContext(), Uri.parse(notifySound)).getTitle(getActivity().getApplicationContext()));
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.AppearanceSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    boolean lambda$initLegacyNotifySettings$0;
                    lambda$initLegacyNotifySettings$0 = AppearanceSettingsFragment.this.lambda$initLegacyNotifySettings$0(pref, preference);
                    return lambda$initLegacyNotifySettings$0;
                }
            });
        }
        SwitchPreferenceCompat switchPreferenceCompat2 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_led_indicator_notify));
        if (switchPreferenceCompat2 != null) {
            switchPreferenceCompat2.setChecked(pref.ledIndicatorNotify());
            bindOnPreferenceChangeListener(switchPreferenceCompat2);
        }
        ColorPreferenceCompat colorPreferenceCompat = (ColorPreferenceCompat) findPreference(getString(R.string.pref_key_led_indicator_color_notify));
        if (colorPreferenceCompat != null) {
            colorPreferenceCompat.saveValue(pref.ledIndicatorColorNotify());
            bindOnPreferenceChangeListener(colorPreferenceCompat);
        }
        SwitchPreferenceCompat switchPreferenceCompat3 = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_vibration_notify));
        if (switchPreferenceCompat3 != null) {
            switchPreferenceCompat3.setChecked(pref.vibrationNotify());
            bindOnPreferenceChangeListener(switchPreferenceCompat3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$initLegacyNotifySettings$0(SettingsRepository settingsRepository, Preference preference) {
        Intent intent = new Intent("android.intent.action.RINGTONE_PICKER");
        intent.putExtra("android.intent.extra.ringtone.TYPE", 2);
        intent.putExtra("android.intent.extra.ringtone.SHOW_DEFAULT", true);
        intent.putExtra("android.intent.extra.ringtone.SHOW_SILENT", true);
        intent.putExtra("android.intent.extra.ringtone.DEFAULT_URI", Settings.System.DEFAULT_NOTIFICATION_URI);
        String notifySound = settingsRepository.notifySound();
        if (notifySound == null) {
            intent.putExtra("android.intent.extra.ringtone.EXISTING_URI", Settings.System.DEFAULT_NOTIFICATION_URI);
        } else if (notifySound.length() != 0) {
            intent.putExtra("android.intent.extra.ringtone.EXISTING_URI", Uri.parse(notifySound));
        } else {
            intent.putExtra("android.intent.extra.ringtone.EXISTING_URI", (Parcelable) null);
        }
        this.alertRingtone.launch(intent);
        return true;
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_appearance, rootKey);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$1(ActivityResult activityResult) {
        Uri uri;
        Intent data = activityResult.getData();
        if (activityResult.getResultCode() != -1 || data == null || (uri = (Uri) data.getParcelableExtra("android.intent.extra.ringtone.PICKED_URI")) == null) {
            return;
        }
        Preference findPreference = findPreference(getString(R.string.pref_key_notify_sound));
        if (findPreference != null) {
            Context applicationContext = getActivity().getApplicationContext();
            findPreference.setSummary(RingtoneManager.getRingtone(applicationContext, uri).getTitle(applicationContext));
        }
        this.pref.notifySound(uri.toString());
    }

    private void bindOnPreferenceChangeListener(Preference preference) {
        preference.setOnPreferenceChangeListener(this);
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference.getKey().equals(getString(R.string.pref_key_theme))) {
            this.pref.theme(Integer.parseInt((String) newValue));
            Snackbar.make(this.coordinatorLayout, R.string.theme_settings_apply_after_reboot, 0).setAction(R.string.apply, new View.OnClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.AppearanceSettingsFragment$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    AppearanceSettingsFragment.this.lambda$onPreferenceChange$2(view);
                }
            }).show();
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_finish_notify))) {
            this.pref.finishNotify(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_progress_notify))) {
            this.pref.progressNotify(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_pending_notify))) {
            this.pref.pendingNotify(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_play_sound_notify))) {
            this.pref.playSoundNotify(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_led_indicator_notify))) {
            this.pref.ledIndicatorNotify(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_vibration_notify))) {
            this.pref.vibrationNotify(((Boolean) newValue).booleanValue());
            return true;
        }
        if (!preference.getKey().equals(getString(R.string.pref_key_led_indicator_color_notify))) {
            return true;
        }
        this.pref.ledIndicatorColorNotify(((Integer) newValue).intValue());
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onPreferenceChange$2(View view) {
        restartMainActivity();
    }

    private void restartMainActivity() {
        Intent intent = new Intent(getActivity().getApplicationContext(), (Class<?>) MainActivity.class);
        intent.addFlags(335544320);
        startActivity(intent);
    }
}
