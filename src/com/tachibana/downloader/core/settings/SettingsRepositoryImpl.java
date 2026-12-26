package com.tachibana.downloader.core.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.preference.PreferenceManager;
import androidx.core.content.ContextCompat;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.utils.UserAgentUtils;
import com.tachibana.downloader.core.utils.Utils;
import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.FlowableEmitter;
import io.reactivex.FlowableOnSubscribe;
import io.reactivex.disposables.Disposables;
import io.reactivex.functions.Action;

/* loaded from: classes3.dex */
public class SettingsRepositoryImpl implements SettingsRepository {
    private final Context appContext;
    private final SharedPreferences pref;

    private static class Default {
        static final boolean askDisableBatteryOptimization = true;
        static final boolean askNotificationPermission = true;
        static final boolean autoConnect = true;
        static final boolean autostart = false;
        static final boolean batteryControl = false;
        static final boolean browserAllowJavaScript = true;
        static final boolean browserAllowPopupWindows = false;
        static final boolean browserBottomAddressBar = true;
        static final boolean browserDisableFromSystem = false;
        static final boolean browserDoNotTrack = true;
        static final boolean browserEnableCaching = true;
        static final boolean browserEnableCookies = true;
        static final boolean browserHideMenuIcon = false;
        static final boolean browserLauncherIcon = false;
        static final String browserSearchEngine = "https://duckduckgo.com/?q={searchTerms}";
        static final String browserStartPage = "https://duckduckgo.com";
        static final boolean cpuDoNotSleep = false;
        static final boolean customBatteryControl = false;
        static final boolean deleteFileIfError = false;
        static final boolean enableRoaming = true;
        static final boolean finishNotify = true;
        static final boolean ledIndicatorNotify = true;
        static final int maxActiveDownloads = 3;
        static final int maxDownloadRetries = 5;
        static final boolean moveAfterDownload = false;
        static final boolean onlyCharging = false;
        static final boolean pendingNotify = true;
        static final boolean playSoundNotify = true;
        static final boolean preallocateDiskSpace = true;
        static final boolean progressNotify = true;
        static final boolean replaceDuplicateDownloads = true;
        static final int speedLimit = 0;
        static final int timeout = 20000;
        static final boolean unmeteredConnectionsOnly = false;
        static final boolean vibrationNotify = true;
        static final String notifySound = RingtoneManager.getDefaultUri(2).toString();
        static final int customBatteryControlValue = Utils.getDefaultBatteryLowLevel();

        private Default() {
        }

        static int theme(Context context) {
            return Integer.parseInt(context.getString(R.string.pref_theme_light_value));
        }

        static int ledIndicatorColorNotify(Context context) {
            return ContextCompat.getColor(context, R.color.primary);
        }

        static String userAgent(Context context) {
            String systemUserAgent = SystemFacadeHelper.getSystemFacade(context).getSystemUserAgent();
            return systemUserAgent == null ? UserAgentUtils.defaultUserAgents[0].userAgent : systemUserAgent;
        }

        /* 29: папка по умолчанию больше не /storage/emulated/0/Download —
           пустое значение = «папка не выбрана», приложение предложит выбрать её через SAF. */
        static String saveDownloadsIn(Context context) {
            return "";
        }

        static String moveAfterDownloadIn(Context context) {
            return "";
        }
    }

    public SettingsRepositoryImpl(Context appContext) {
        this.appContext = appContext;
        this.pref = PreferenceManager.getDefaultSharedPreferences(appContext);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public Flowable<String> observeSettingsChanged() {
        return Flowable.create(new FlowableOnSubscribe() { // from class: com.tachibana.downloader.core.settings.SettingsRepositoryImpl$$ExternalSyntheticLambda0
            @Override // io.reactivex.FlowableOnSubscribe
            public final void subscribe(FlowableEmitter flowableEmitter) throws Exception {
                SettingsRepositoryImpl.this.lambda$observeSettingsChanged$2(flowableEmitter);
            }
        }, BackpressureStrategy.LATEST);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$observeSettingsChanged$2(final FlowableEmitter flowableEmitter) throws Exception {
        final SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() { // from class: com.tachibana.downloader.core.settings.SettingsRepositoryImpl$$ExternalSyntheticLambda1
            @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
            public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
                SettingsRepositoryImpl.lambda$observeSettingsChanged$0(flowableEmitter, sharedPreferences, str);
            }
        };
        if (flowableEmitter.isCancelled()) {
            return;
        }
        this.pref.registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
        flowableEmitter.setDisposable(Disposables.fromAction(new Action() { // from class: com.tachibana.downloader.core.settings.SettingsRepositoryImpl$$ExternalSyntheticLambda2
            @Override // io.reactivex.functions.Action
            public final void run() throws Exception {
                SettingsRepositoryImpl.this.lambda$observeSettingsChanged$1(onSharedPreferenceChangeListener);
            }
        }));
    }

    static /* synthetic */ void lambda$observeSettingsChanged$0(FlowableEmitter flowableEmitter, SharedPreferences sharedPreferences, String str) {
        if (flowableEmitter.isCancelled()) {
            return;
        }
        flowableEmitter.onNext(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$observeSettingsChanged$1(SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) throws Exception {
        this.pref.unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int theme() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_theme), Default.theme(this.appContext));
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void theme(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_theme), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean progressNotify() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_progress_notify), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void progressNotify(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_progress_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean finishNotify() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_finish_notify), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void finishNotify(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_finish_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean pendingNotify() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_pending_notify), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void pendingNotify(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_finish_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public String notifySound() {
        return this.pref.getString(this.appContext.getString(R.string.pref_key_notify_sound), Default.notifySound);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void notifySound(String val) {
        this.pref.edit().putString(this.appContext.getString(R.string.pref_key_notify_sound), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean playSoundNotify() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_play_sound_notify), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void playSoundNotify(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_play_sound_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean ledIndicatorNotify() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_led_indicator_notify), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void ledIndicatorNotify(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_led_indicator_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean vibrationNotify() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_vibration_notify), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void vibrationNotify(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_vibration_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int ledIndicatorColorNotify() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_led_indicator_color_notify), Default.ledIndicatorColorNotify(this.appContext));
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void ledIndicatorColorNotify(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_led_indicator_color_notify), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean unmeteredConnectionsOnly() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_umnetered_connections_only), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void unmeteredConnectionsOnly(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_umnetered_connections_only), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean enableRoaming() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_enable_roaming), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void enableRoaming(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_enable_roaming), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean autostart() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_autostart), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void autostart(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_autostart), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean cpuDoNotSleep() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_cpu_do_not_sleep), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void cpuDoNotSleep(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_cpu_do_not_sleep), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean onlyCharging() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_download_only_when_charging), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void onlyCharging(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_download_only_when_charging), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean batteryControl() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_battery_control), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void batteryControl(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_battery_control), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean customBatteryControl() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_custom_battery_control), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void customBatteryControl(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_custom_battery_control), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int customBatteryControlValue() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_custom_battery_control_value), Default.customBatteryControlValue);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void customBatteryControlValue(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_custom_battery_control_value), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int maxActiveDownloads() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_max_active_downloads), 3);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void maxActiveDownloads(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_max_active_downloads), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int maxDownloadRetries() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_max_download_retries), 5);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void maxDownloadRetries(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_max_download_retries), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int speedLimit() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_speed_limit), 0);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void speedLimit(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_speed_limit), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public int timeout() {
        return this.pref.getInt(this.appContext.getString(R.string.pref_key_timeout), 20000);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void timeout(int val) {
        this.pref.edit().putInt(this.appContext.getString(R.string.pref_key_timeout), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean replaceDuplicateDownloads() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_replace_duplicate_downloads), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void replaceDuplicateDownloads(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_replace_duplicate_downloads), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean autoConnect() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_auto_connect), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void autoConnect(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_auto_connect), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public String userAgent() {
        return this.pref.getString(this.appContext.getString(R.string.pref_key_user_agent), Default.userAgent(this.appContext));
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void userAgent(String val) {
        this.pref.edit().putString(this.appContext.getString(R.string.pref_key_user_agent), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public String saveDownloadsIn() {
        return this.pref.getString(this.appContext.getString(R.string.pref_key_save_downloads_in), Default.saveDownloadsIn(this.appContext));
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void saveDownloadsIn(String val) {
        this.pref.edit().putString(this.appContext.getString(R.string.pref_key_save_downloads_in), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean moveAfterDownload() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_move_after_download), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void moveAfterDownload(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_move_after_download), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public String moveAfterDownloadIn() {
        return this.pref.getString(this.appContext.getString(R.string.pref_key_move_after_download_in), Default.moveAfterDownloadIn(this.appContext));
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void moveAfterDownloadIn(String val) {
        this.pref.edit().putString(this.appContext.getString(R.string.pref_key_move_after_download_in), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean deleteFileIfError() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_delete_file_if_error), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void deleteFileIfError(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_delete_file_if_error), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean preallocateDiskSpace() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_preallocate_disk_space), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void preallocateDiskSpace(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_preallocate_disk_space), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserAllowJavaScript() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_allow_java_script), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserAllowJavaScript(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_allow_java_script), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserAllowPopupWindows() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_allow_popup_windows), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserAllowPopupWindows(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_allow_popup_windows), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserLauncherIcon() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_launcher_icon), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserLauncherIcon(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_launcher_icon), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserEnableCaching() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_enable_caching), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserEnableCaching(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_enable_caching), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserEnableCookies() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_enable_cookies), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserEnableCookies(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_enable_cookies), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserDisableFromSystem() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_disable_from_system), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserDisableFromSystem(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_disable_from_system), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public String browserStartPage() {
        return this.pref.getString(this.appContext.getString(R.string.pref_key_browser_start_page), "https://duckduckgo.com");
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserStartPage(String val) {
        this.pref.edit().putString(this.appContext.getString(R.string.pref_key_browser_start_page), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserBottomAddressBar() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_bottom_address_bar), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserBottomAddressBar(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_bottom_address_bar), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserDoNotTrack() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_do_not_track), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserDoNotTrack(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_do_not_track), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public String browserSearchEngine() {
        return this.pref.getString(this.appContext.getString(R.string.pref_key_browser_search_engine), "https://duckduckgo.com/?q={searchTerms}");
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserSearchEngine(String val) {
        this.pref.edit().putString(this.appContext.getString(R.string.pref_key_browser_search_engine), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean browserHideMenuIcon() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_browser_hide_menu_icon), false);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void browserHideMenuIcon(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_browser_hide_menu_icon), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void askDisableBatteryOptimization(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_ask_disable_battery_optimization), val).apply();
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean askDisableBatteryOptimization() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_ask_disable_battery_optimization), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public boolean askNotificationPermission() {
        return this.pref.getBoolean(this.appContext.getString(R.string.pref_key_ask_notification_permission), true);
    }

    @Override // com.tachibana.downloader.core.settings.SettingsRepository
    public void askNotificationPermission(boolean val) {
        this.pref.edit().putBoolean(this.appContext.getString(R.string.pref_key_ask_notification_permission), val).apply();
    }
}
