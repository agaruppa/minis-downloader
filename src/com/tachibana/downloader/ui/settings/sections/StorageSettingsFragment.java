package com.tachibana.downloader.ui.settings.sections;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.system.FileSystemContracts;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SafStorageUtils;
import com.tachibana.downloader.core.system.SystemFacadeHelper;

/* loaded from: classes3.dex */
public class StorageSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "StorageSettingsFragment";
    private static final String TAG_DIR_CHOOSER_BIND_PREF = "dir_chooser_bind_pref";
    private static final String PREF_KEY_RESET_DOWNLOAD_DIR = "reset_downloads_dir";
    final ActivityResultLauncher<Uri> dirChoose = registerForActivityResult(new FileSystemContracts.OpenDirectory(), new ActivityResultCallback<Uri>() { // from class: com.tachibana.downloader.ui.settings.sections.StorageSettingsFragment.0
        @Override // androidx.activity.result.ActivityResultCallback
        public void onActivityResult(Uri uri) {
            StorageSettingsFragment.this.onDirChosen(uri);
        }
    });
    private Context appContext;
    private String dirChooserBindPref;
    private FileSystemFacade fs;
    private SettingsRepository pref;

    public static StorageSettingsFragment newInstance() {
        StorageSettingsFragment storageSettingsFragment = new StorageSettingsFragment();
        storageSettingsFragment.setArguments(new Bundle());
        return storageSettingsFragment;
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            this.dirChooserBindPref = savedInstanceState.getString(TAG_DIR_CHOOSER_BIND_PREF);
        }
        Context applicationContext = getActivity().getApplicationContext();
        this.appContext = applicationContext;
        this.pref = RepositoryHelper.getSettingsRepository(applicationContext);
        this.fs = SystemFacadeHelper.getFileSystemFacade(applicationContext);
        Preference savePref = findPreference(getString(R.string.pref_key_save_downloads_in));
        if (savePref != null) {
            savePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.StorageSettingsFragment.1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    StorageSettingsFragment.this.dirChooserBindPref = StorageSettingsFragment.this.getString(R.string.pref_key_save_downloads_in);
                    StorageSettingsFragment.this.dirChoose.launch((Uri) null);
                    return true;
                }
            });
        }
        Preference resetPref = findPreference(PREF_KEY_RESET_DOWNLOAD_DIR);
        if (resetPref != null) {
            resetPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.StorageSettingsFragment.2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    StorageSettingsFragment.this.pref.saveDownloadsIn("");
                    StorageSettingsFragment.this.refreshSummaries();
                    Toast.makeText(StorageSettingsFragment.this.appContext, R.string.saf_folder_reset_done, Toast.LENGTH_SHORT).show();
                    StorageSettingsFragment.this.dirChooserBindPref = StorageSettingsFragment.this.getString(R.string.pref_key_save_downloads_in);
                    StorageSettingsFragment.this.dirChoose.launch((Uri) null);
                    return true;
                }
            });
        }
        SwitchPreferenceCompat moveSwitch = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_move_after_download));
        if (moveSwitch != null) {
            moveSwitch.setChecked(this.pref.moveAfterDownload());
            bindOnPreferenceChangeListener(moveSwitch);
        }
        Preference movePref = findPreference(getString(R.string.pref_key_move_after_download_in));
        if (movePref != null) {
            movePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.tachibana.downloader.ui.settings.sections.StorageSettingsFragment.3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    StorageSettingsFragment.this.dirChooserBindPref = StorageSettingsFragment.this.getString(R.string.pref_key_move_after_download_in);
                    StorageSettingsFragment.this.dirChoose.launch((Uri) null);
                    return true;
                }
            });
        }
        SwitchPreferenceCompat deleteSwitch = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_delete_file_if_error));
        if (deleteSwitch != null) {
            deleteSwitch.setChecked(this.pref.deleteFileIfError());
            bindOnPreferenceChangeListener(deleteSwitch);
        }
        SwitchPreferenceCompat preallocateSwitch = (SwitchPreferenceCompat) findPreference(getString(R.string.pref_key_preallocate_disk_space));
        if (preallocateSwitch != null) {
            preallocateSwitch.setChecked(this.pref.preallocateDiskSpace());
            preallocateSwitch.setEnabled(true);
            bindOnPreferenceChangeListener(preallocateSwitch);
        }
        refreshSummaries();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshSummaries() {
        Preference savePref = findPreference(getString(R.string.pref_key_save_downloads_in));
        if (savePref != null) {
            savePref.setSummary(dirSummary(this.pref.saveDownloadsIn()));
        }
        Preference movePref = findPreference(getString(R.string.pref_key_move_after_download_in));
        if (movePref != null) {
            movePref.setSummary(dirSummary(this.pref.moveAfterDownloadIn()));
        }
    }

    private CharSequence dirSummary(String str) {
        if (str == null || str.isEmpty()) {
            return getString(R.string.saf_folder_none);
        }
        Uri parse = Uri.parse(str);
        if (parse.getScheme() == null) {
            return getString(R.string.saf_folder_none);
        }
        String describeDir = SafStorageUtils.describeDir(this.appContext, parse);
        if (describeDir == null) {
            describeDir = str;
        }
        if (!SafStorageUtils.isUsableDir(this.appContext, parse)) {
            return getString(R.string.saf_folder_no_access, new Object[]{describeDir});
        }
        return describeDir;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDirChosen(Uri uri) {
        String str;
        if (uri == null || (str = this.dirChooserBindPref) == null) {
            return;
        }
        try {
            this.fs.takePermissions(uri);
        } catch (Exception e) {
            Log.w(TAG, "takePermissions failed for " + uri, e);
        }
        if (this.dirChooserBindPref.equals(getString(R.string.pref_key_save_downloads_in))) {
            this.pref.saveDownloadsIn(uri.toString());
        } else if (this.dirChooserBindPref.equals(getString(R.string.pref_key_move_after_download_in))) {
            this.pref.moveAfterDownloadIn(uri.toString());
        }
        refreshSummaries();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(TAG_DIR_CHOOSER_BIND_PREF, this.dirChooserBindPref);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_storage, rootKey);
    }

    private void bindOnPreferenceChangeListener(Preference preference) {
        preference.setOnPreferenceChangeListener(this);
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference.getKey().equals(getString(R.string.pref_key_move_after_download))) {
            this.pref.moveAfterDownload(((Boolean) newValue).booleanValue());
            return true;
        }
        if (preference.getKey().equals(getString(R.string.pref_key_delete_file_if_error))) {
            this.pref.deleteFileIfError(((Boolean) newValue).booleanValue());
            return true;
        }
        if (!preference.getKey().equals(getString(R.string.pref_key_preallocate_disk_space))) {
            return true;
        }
        this.pref.preallocateDiskSpace(((Boolean) newValue).booleanValue());
        return true;
    }
}
