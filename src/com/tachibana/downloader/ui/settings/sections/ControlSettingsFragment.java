package com.tachibana.downloader.ui.settings.sections;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.control.ControlPrefs;
import com.tachibana.downloader.core.InputFilterMinMax;
import com.tachibana.downloader.service.ControlService;

/* loaded from: classes3.dex */
public class ControlSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "ControlSettingsFragment";
    private ControlPrefs controlPrefs;

    public static ControlSettingsFragment newInstance() {
        ControlSettingsFragment controlSettingsFragment = new ControlSettingsFragment();
        controlSettingsFragment.setArguments(new Bundle());
        return controlSettingsFragment;
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.controlPrefs = new ControlPrefs(getActivity().getApplicationContext());
        SwitchPreferenceCompat switchPreferenceCompat = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_control_enabled));
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(this.controlPrefs.isEnabled());
            switchPreferenceCompat.setOnPreferenceChangeListener(this);
        }
        EditTextPreference editTextPreference = (EditTextPreference) findPreference(getString(R.string.pref_key_control_port));
        if (editTextPreference != null) {
            String num = Integer.toString(this.controlPrefs.getPort());
            editTextPreference.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: com.tachibana.downloader.ui.settings.sections.ControlSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
                public final void onBindEditText(EditText editText) {
                    editText.setFilters(new InputFilter[]{new InputFilterMinMax(1024, 65535)});
                }
            });
            editTextPreference.setSummary(num);
            editTextPreference.setText(num);
            editTextPreference.setDialogMessage(R.string.pref_control_port_dialog_msg);
            editTextPreference.setOnPreferenceChangeListener(this);
        }
        Preference findPreference = findPreference(getString(R.string.pref_key_control_token));
        if (findPreference != null) {
            findPreference.setSummary(getString(R.string.pref_control_token_summary));
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.ControlSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    boolean lambda$onCreate$1;
                    lambda$onCreate$1 = ControlSettingsFragment.this.lambda$onCreate$1(preference);
                    return lambda$onCreate$1;
                }
            });
        }
        Preference findPreference2 = findPreference(getString(R.string.pref_key_control_regenerate_token));
        if (findPreference2 != null) {
            findPreference2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.ControlSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    boolean lambda$onCreate$2;
                    lambda$onCreate$2 = ControlSettingsFragment.this.lambda$onCreate$2(preference);
                    return lambda$onCreate$2;
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onCreate$1(Preference preference) {
        showTokenDialog();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onCreate$2(Preference preference) {
        showRegenerateDialog();
        return true;
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_control, rootKey);
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(final Preference preference, Object newValue) {
        if (preference.getKey().equals(getString(R.string.pref_key_control_enabled))) {
            boolean booleanValue = ((Boolean) newValue).booleanValue();
            this.controlPrefs.setEnabled(booleanValue);
            if (booleanValue) {
                ControlService.start(getActivity().getApplicationContext());
            } else {
                ControlService.stop(getActivity().getApplicationContext());
            }
            return true;
        }
        if (!preference.getKey().equals(getString(R.string.pref_key_control_port))) {
            return false;
        }
        String str = (String) newValue;
        if (TextUtils.isEmpty(str)) {
            str = Integer.toString(ControlPrefs.DEFAULT_PORT);
        }
        int parseInt = Integer.parseInt(str);
        this.controlPrefs.setPort(parseInt);
        preference.setSummary(Integer.toString(parseInt));
        ControlService.reload(getActivity().getApplicationContext());
        return true;
    }

    private void showTokenDialog() {
        final String token = this.controlPrefs.getToken();
        new AlertDialog.Builder(getActivity()).setTitle(R.string.pref_control_token_title).setMessage(token).setPositiveButton(R.string.pref_control_copy_token, new DialogInterface.OnClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.ControlSettingsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ControlSettingsFragment.this.lambda$showTokenDialog$3(token, dialogInterface, i);
            }
        }).setNegativeButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showTokenDialog$3(String str, DialogInterface dialogInterface, int i) {
        copyToClipboard(str);
    }

    private void showRegenerateDialog() {
        new AlertDialog.Builder(getActivity()).setTitle(R.string.pref_control_regenerate_token_title).setMessage(R.string.pref_control_regenerate_token_confirm).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.ControlSettingsFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ControlSettingsFragment.this.lambda$showRegenerateDialog$4(dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showRegenerateDialog$4(DialogInterface dialogInterface, int i) {
        this.controlPrefs.regenerateToken();
        ControlService.reload(getActivity().getApplicationContext());
        Toast.makeText(getActivity().getApplicationContext(), R.string.pref_control_regenerate_token_done, 0).show();
    }

    private void copyToClipboard(String token) {
        Context applicationContext = getActivity().getApplicationContext();
        ClipboardManager clipboardManager = (ClipboardManager) applicationContext.getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText(ControlPrefs.KEY_TOKEN, token));
            Toast.makeText(applicationContext, R.string.pref_control_token_copied, 0).show();
        }
    }
}
