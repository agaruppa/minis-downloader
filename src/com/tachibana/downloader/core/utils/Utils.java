package com.tachibana.downloader.core.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Parcelable;
import android.os.PowerManager;
import android.text.TextUtils;
import android.util.Patterns;
import android.util.TypedValue;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.widget.ProgressBar;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.filter.DownloadFilter;
import com.tachibana.downloader.core.filter.DownloadFilterCollection;
import com.tachibana.downloader.core.model.data.entity.DownloadInfo;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.core.sorting.BaseSorting;
import com.tachibana.downloader.core.sorting.DownloadSorting;
import com.tachibana.downloader.core.sorting.DownloadSortingComparator;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SafFileSystem;
import com.tachibana.downloader.core.system.SystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import com.tachibana.downloader.core.utils.MimeTypeUtils;
import com.tachibana.downloader.receiver.BootReceiver;
import com.tachibana.downloader.ui.browser.BrowserContextMenuDialog;
import com.tachibana.downloader.ui.main.DownloadItem;
import com.tachibana.downloader.ui.main.drawer.DrawerGroup;
import com.tachibana.downloader.ui.main.drawer.DrawerGroupItem;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.acra.ACRA;
import org.acra.ReportField;

/* loaded from: classes3.dex */
public class Utils {
    private static final Pattern ACCEPTED_URI_SCHEMA = Pattern.compile("(?i)((?:http|https|file|chrome)://|(?:inline|data|about|javascript):)(.*)");
    public static final String HTTP_PREFIX = "http";
    public static final String INFINITY_SYMBOL = "∞";

    public static void colorizeProgressBar(Context context, ProgressBar progress) {
    }

    public static boolean isStatusRetryable(int statusCode) {
        return statusCode == 492 || statusCode == 495 || statusCode == 500 || statusCode == 503;
    }

    public static void startServiceBackground(Context context, Intent i) {
        if (Build.VERSION.SDK_INT >= 26) {
            context.startForegroundService(i);
        } else {
            context.startService(i);
        }
    }

    public static int getThemePreference(Context appContext) {
        return RepositoryHelper.getSettingsRepository(appContext).theme();
    }

    public static boolean isSystemThemeNight(Context appContext) {
        return (appContext.getResources().getConfiguration().uiMode & 48) == 32;
    }

    public static int getAppTheme(Context appContext) {
        int themePreference = getThemePreference(appContext);
        if (themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_system_value))) {
            themePreference = isSystemThemeNight(appContext) ? Integer.parseInt(appContext.getString(R.string.pref_theme_dark_value)) : Integer.parseInt(appContext.getString(R.string.pref_theme_light_value));
        }
        return themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_light_value)) ? R.style.AppTheme : themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_dark_value)) ? R.style.AppTheme_Dark : themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_black_value)) ? R.style.AppTheme_Black : R.style.AppTheme;
    }

    public static int getTranslucentAppTheme(Context appContext) {
        int themePreference = getThemePreference(appContext);
        if (themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_system_value))) {
            themePreference = isSystemThemeNight(appContext) ? Integer.parseInt(appContext.getString(R.string.pref_theme_dark_value)) : Integer.parseInt(appContext.getString(R.string.pref_theme_light_value));
        }
        return themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_light_value)) ? R.style.AppTheme_Translucent : themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_dark_value)) ? R.style.AppTheme_Translucent_Dark : themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_black_value)) ? R.style.AppTheme_Translucent_Black : R.style.AppTheme_Translucent;
    }

    public static int getSettingsTheme(Context appContext) {
        int themePreference = getThemePreference(appContext);
        if (themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_system_value))) {
            themePreference = isSystemThemeNight(appContext) ? Integer.parseInt(appContext.getString(R.string.pref_theme_dark_value)) : Integer.parseInt(appContext.getString(R.string.pref_theme_light_value));
        }
        return themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_light_value)) ? R.style.AppTheme_Settings : themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_dark_value)) ? R.style.AppTheme_Settings_Dark : themePreference == Integer.parseInt(appContext.getString(R.string.pref_theme_black_value)) ? R.style.AppTheme_Settings_Black : R.style.AppTheme_Settings;
    }

    public static ClipData getClipData(Context context) {
        ClipData primaryClip;
        ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService("clipboard");
        if (!clipboardManager.hasPrimaryClip() || (primaryClip = clipboardManager.getPrimaryClip()) == null || primaryClip.getItemCount() == 0) {
            return null;
        }
        return primaryClip;
    }

    public static List<CharSequence> getClipboardText(Context context) {
        ArrayList arrayList = new ArrayList();
        ClipData clipData = getClipData(context);
        if (clipData != null) {
            for (int i = 0; i < clipData.getItemCount(); i++) {
                CharSequence text = clipData.getItemAt(i).getText();
                if (text != null) {
                    arrayList.add(text);
                }
            }
        }
        return arrayList;
    }

    public static boolean checkConnectivity(SettingsRepository pref, SystemFacade systemFacade) {
        NetworkInfo activeNetworkInfo = systemFacade.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected() && isNetworkTypeAllowed(pref, systemFacade);
    }

    /* JADX WARN: Code restructure failed: missing block: B:42:0x006d, code lost:
    
        if (r1.isRoaming() != false) goto L33;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static boolean isNetworkTypeAllowed(SettingsRepository pref, SystemFacade systemFacade) {
        boolean z;
        boolean z2;
        boolean enableRoaming = pref.enableRoaming();
        boolean unmeteredConnectionsOnly = pref.unmeteredConnectionsOnly();
        if (Build.VERSION.SDK_INT >= 23) {
            NetworkCapabilities networkCapabilities = systemFacade.getNetworkCapabilities();
            z = !unmeteredConnectionsOnly || ((networkCapabilities != null && networkCapabilities.hasCapability(11)) || !systemFacade.isActiveNetworkMetered());
            if (Build.VERSION.SDK_INT < 28) {
                z2 = !enableRoaming || (networkCapabilities != null && networkCapabilities.hasCapability(18));
            } else {
                NetworkInfo activeNetworkInfo2 = systemFacade.getActiveNetworkInfo();
                z2 = activeNetworkInfo2 != null && (!enableRoaming || !activeNetworkInfo2.isRoaming());
            }
        } else {
            NetworkInfo activeNetworkInfo = systemFacade.getActiveNetworkInfo();
            if (activeNetworkInfo == null) {
                z = false;
                z2 = false;
            } else {
                z = (unmeteredConnectionsOnly && systemFacade.isActiveNetworkMetered()) ? false : true;
                z2 = enableRoaming || !activeNetworkInfo.isRoaming();
            }
        }
        return z && z2;
    }

    public static boolean isMetered(SystemFacade systemFacade) {
        if (Build.VERSION.SDK_INT >= 23) {
            NetworkCapabilities networkCapabilities = systemFacade.getNetworkCapabilities();
            return !(networkCapabilities == null || networkCapabilities.hasCapability(11)) || systemFacade.isActiveNetworkMetered();
        }
        return systemFacade.isActiveNetworkMetered();
    }

    public static boolean isRoaming(SystemFacade systemFacade) {
        if (Build.VERSION.SDK_INT >= 28) {
            NetworkCapabilities networkCapabilities = systemFacade.getNetworkCapabilities();
            return (networkCapabilities == null || networkCapabilities.hasCapability(18)) ? false : true;
        }
        NetworkInfo activeNetworkInfo = systemFacade.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isRoaming();
    }

    public static boolean isTwoPane(Context context) {
        return context.getResources().getBoolean(R.bool.isTwoPane);
    }

    public static boolean isLargeScreenDevice(Context context) {
        return context.getResources().getBoolean(R.bool.isLargeScreenDevice);
    }

    public static long calcETA(long totalBytes, long curBytes, long speed) {
        long j = totalBytes - curBytes;
        if (j <= 0) {
            return 0L;
        }
        if (speed <= 0) {
            return -1L;
        }
        return j / speed;
    }

    public static String getHostFromUrl(String url) {
        try {
            String host = new URL(url).getHost();
            if (host == null) {
                return null;
            }
            return host.replaceAll("^www\\.", "");
        } catch (MalformedURLException unused) {
            return null;
        }
    }

    public static int getAttributeColor(Context context, int attributeId) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attributeId, typedValue, true);
        try {
            return context.getResources().getColor(typedValue.resourceId);
        } catch (Resources.NotFoundException unused) {
            return -1;
        }
    }

    public static boolean isSafPath(Context appContext, Uri path) {
        return SafFileSystem.getInstance(appContext).isSafPath(path);
    }

    public static boolean isFileSystemPath(Uri path) {
        String scheme = path.getScheme();
        if (scheme == null) {
            throw new IllegalArgumentException("Scheme of " + path.getPath() + " is null");
        }
        return scheme.equals("file");
    }

    public static Intent makeFileShareIntent(Context context, List<DownloadItem> items) {
        String str;
        FileSystemFacade fileSystemFacade = SystemFacadeHelper.getFileSystemFacade(context);
        Intent intent = new Intent();
        ArrayList<Parcelable> arrayList = new ArrayList<>();
        String str2 = "";
        String[] strArr = {"", ""};
        for (DownloadItem downloadItem : items) {
            if (downloadItem != null) {
                DownloadInfo downloadInfo = downloadItem.info;
                Uri fileUri = fileSystemFacade.getFileUri(downloadInfo.dirPath, downloadInfo.fileName);
                if (fileUri != null && fileSystemFacade.exists(fileUri)) {
                    if (isFileSystemPath(fileUri)) {
                        arrayList.add(FileProvider.getUriForFile(context, context.getPackageName() + ".provider", new File(fileUri.getPath())));
                    } else {
                        arrayList.add(fileUri);
                    }
                }
                String str3 = downloadItem.info.mimeType;
                if (TextUtils.isEmpty(str3)) {
                    str2 = MimeTypeUtils.DEFAULT_MIME_TYPE;
                    continue;
                }
                if (TextUtils.isEmpty(str2)) {
                    if (!TextUtils.isEmpty(str3)) {
                        strArr = str3.split("/");
                        if (strArr.length != 2) {
                            str2 = MimeTypeUtils.DEFAULT_MIME_TYPE;
                            continue;
                        }
                    }
                    str2 = str3;
                    continue;
                }
                if (TextUtils.equals(str2, MimeTypeUtils.DEFAULT_MIME_TYPE) || TextUtils.equals(str2, str3)) {
                    continue;
                }
                if (TextUtils.equals(strArr[0], str3.split("/")[0])) {
                    str2 = strArr[0] + "/*";
                } else {
                    str2 = MimeTypeUtils.DEFAULT_MIME_TYPE;
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        if (arrayList.size() == 1) {
            intent.putExtra("android.intent.extra.STREAM", arrayList.get(0));
            intent.putExtra("android.intent.extra.SUBJECT", items.get(0).info.fileName);
            str = "android.intent.action.SEND";
        } else {
            intent.putParcelableArrayListExtra("android.intent.extra.STREAM", arrayList);
            str = "android.intent.action.SEND_MULTIPLE";
        }
        intent.setAction(str);
        intent.setType(str2);
        intent.addFlags(268435456);
        return intent;
    }

    public static Intent createOpenFileIntent(Context context, DownloadInfo info) {
        FileSystemFacade fileSystemFacade = SystemFacadeHelper.getFileSystemFacade(context);
        Uri fileUri = fileSystemFacade.getFileUri(info.dirPath, info.fileName);
        if (fileUri == null || !fileSystemFacade.exists(fileUri)) {
            return null;
        }
        return createOpenFileIntent(context, fileUri, info.mimeType);
    }

    public static Intent createOpenFileIntent(Context context, Uri filePath, String mimeType) {
        Intent intent = new Intent();
        intent.setAction("android.intent.action.VIEW");
        intent.addFlags(1);
        if (filePath != null && mimeType != null) {
            if (isFileSystemPath(filePath)) {
                intent.setDataAndType(FileProvider.getUriForFile(context, context.getPackageName() + ".provider", new File(filePath.getPath())), mimeType);
                return intent;
            }
            intent.setDataAndType(filePath, mimeType);
        }
        return intent;
    }

    public static boolean checkStoragePermission(Context context) {
        return ContextCompat.checkSelfPermission(context, "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    public static boolean shouldRequestStoragePermission(Activity activity) {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, "android.permission.WRITE_EXTERNAL_STORAGE");
    }

    public static Intent makeShareUrlIntent(List<String> urlList) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.SUBJECT", BrowserContextMenuDialog.TAG_URL);
        if (!urlList.isEmpty()) {
            if (urlList.size() == 1) {
                intent.putExtra("android.intent.extra.TEXT", urlList.get(0));
                return intent;
            }
            intent.putExtra("android.intent.extra.TEXT", TextUtils.join(getLineSeparator(), urlList));
        }
        return intent;
    }

    public static Intent makeShareUrlIntent(String url) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.SUBJECT", BrowserContextMenuDialog.TAG_URL);
        intent.putExtra("android.intent.extra.TEXT", url);
        return intent;
    }

    public static String getLineSeparator() {
        return System.getProperty("line.separator");
    }

    public static int getDefaultBatteryLowLevel() {
        return Resources.getSystem().getInteger(Resources.getSystem().getIdentifier("config_lowBatteryWarningLevel", TypedValues.Custom.S_INT, "android"));
    }

    public static float getBatteryLevel(Context context) {
        Intent registerReceiver = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        int intExtra = registerReceiver.getIntExtra("level", -1);
        int intExtra2 = registerReceiver.getIntExtra("scale", -1);
        if (intExtra == -1 || intExtra2 == -1) {
            return 50.0f;
        }
        return (intExtra / intExtra2) * 100.0f;
    }

    public static boolean isBatteryCharging(Context context) {
        int intExtra = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED")).getIntExtra(NotificationCompat.CATEGORY_STATUS, -1);
        return intExtra == 2 || intExtra == 5;
    }

    public static boolean isBatteryLow(Context context) {
        return getBatteryLevel(context) <= ((float) getDefaultBatteryLowLevel());
    }

    public static boolean isBatteryBelowThreshold(Context context, int threshold) {
        return getBatteryLevel(context) <= ((float) threshold);
    }

    public static void enableBootReceiver(Context appContext, boolean enable) {
        appContext.getPackageManager().setComponentEnabledSetting(new ComponentName(appContext, (Class<?>) BootReceiver.class), enable ? 1 : 2, 1);
    }

    public static void reportError(Throwable error, String comment) {
        if (comment != null) {
            ACRA.getErrorReporter().putCustomData(ReportField.USER_COMMENT.toString(), comment);
        }
        ACRA.getErrorReporter().handleSilentException(error);
    }

    public static String getAppVersionName(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException unused) {
            return null;
        }
    }

    public static String getScheme(String url) {
        int indexOf = url.indexOf(58);
        if (indexOf <= 0) {
            return null;
        }
        return url.substring(0, indexOf).toLowerCase();
    }

    public static boolean isWebViewAvailable(Context context) {
        return context.getPackageManager().hasSystemFeature("android.software.webview");
    }

    public static void enableBrowserLauncherIcon(Context context, boolean enable) {
        context.getPackageManager().setComponentEnabledSetting(new ComponentName(context, "com.tachibana.downloader.ui.browser.BrowserIcon"), enable ? 1 : 2, 1);
    }

    public static void disableBrowserFromSystem(Context context, boolean disable) {
        context.getPackageManager().setComponentEnabledSetting(new ComponentName(context, "com.tachibana.downloader.ui.browser.Browser"), disable ? 2 : 1, 1);
    }

    public static void deleteCookies() {
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.removeAllCookies(null);
        cookieManager.flush();
    }

    public static String getFormattedSearchUrl(String templateUrl, String query) {
        return URLUtil.composeSearchUrl(query, templateUrl, "{searchTerms}");
    }

    public static String smartUrlFilter(String url) {
        String trim = url.trim();
        boolean z = trim.indexOf(32) != -1;
        Matcher matcher = ACCEPTED_URI_SCHEMA.matcher(trim);
        if (matcher.matches()) {
            String group = matcher.group(1);
            String lowerCase = group.toLowerCase(Locale.getDefault());
            if (!lowerCase.equals(group)) {
                trim = lowerCase + matcher.group(2);
            }
            return (z && Patterns.WEB_URL.matcher(trim).matches()) ? trim.replace(" ", "%20") : trim;
        }
        if (z || !Patterns.WEB_URL.matcher(trim).matches()) {
            return null;
        }
        return URLUtil.guessUrl(trim);
    }

    public static boolean needsReferer(String mimeType, String extension) {
        return "text/html".equals(mimeType) || "html".equals(extension) || "htm".equals(extension);
    }

    public static boolean shouldShowBatteryOptimizationDialog(Context appContext) {
        return Build.VERSION.SDK_INT >= 31 && RepositoryHelper.getSettingsRepository(appContext).askDisableBatteryOptimization() && !isBatteryOptimizationEnabled(appContext);
    }

    public static boolean isBatteryOptimizationEnabled(Context context) {
        boolean isIgnoringBatteryOptimizations;
        isIgnoringBatteryOptimizations = ((PowerManager) context.getSystemService("power")).isIgnoringBatteryOptimizations(context.getPackageName());
        return isIgnoringBatteryOptimizations;
    }

    public static void requestDisableBatteryOptimization(Context context) {
        context.startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.fromParts("package", context.getPackageName(), null)));
    }

    public static List<DrawerGroup> getNavigationDrawerItems(Context context, SharedPreferences localPref) {
        Resources resources = context.getResources();
        ArrayList arrayList = new ArrayList();
        DrawerGroup drawerGroup = new DrawerGroup(resources.getInteger(R.integer.drawer_category_id), resources.getString(R.string.drawer_category), localPref.getBoolean(resources.getString(R.string.drawer_category_is_expanded), true));
        drawerGroup.selectItem(localPref.getLong(resources.getString(R.string.drawer_category_selected_item), 0L));
        DrawerGroup drawerGroup2 = new DrawerGroup(resources.getInteger(R.integer.drawer_status_id), resources.getString(R.string.drawer_status), localPref.getBoolean(resources.getString(R.string.drawer_status_is_expanded), false));
        drawerGroup2.selectItem(localPref.getLong(resources.getString(R.string.drawer_status_selected_item), 0L));
        DrawerGroup drawerGroup3 = new DrawerGroup(resources.getInteger(R.integer.drawer_date_added_id), resources.getString(R.string.drawer_date_added), localPref.getBoolean(resources.getString(R.string.drawer_time_is_expanded), false));
        drawerGroup3.selectItem(localPref.getLong(resources.getString(R.string.drawer_time_selected_item), 0L));
        DrawerGroup drawerGroup4 = new DrawerGroup(resources.getInteger(R.integer.drawer_sorting_id), resources.getString(R.string.drawer_sorting), localPref.getBoolean(resources.getString(R.string.drawer_sorting_is_expanded), false));
        drawerGroup4.selectItem(localPref.getLong(resources.getString(R.string.drawer_sorting_selected_item), 1L));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_all_id), R.drawable.ic_all_inclusive_grey600_24dp, resources.getString(R.string.all)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_others_id), R.drawable.ic_file_grey600_24dp, resources.getString(R.string.drawer_category_others)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_documents_id), R.drawable.ic_file_document_grey600_24dp, resources.getString(R.string.drawer_category_documents)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_images_id), R.drawable.ic_image_grey600_24dp, resources.getString(R.string.drawer_category_images)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_video_id), R.drawable.ic_video_grey600_24dp, resources.getString(R.string.drawer_category_video)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_apk_id), R.drawable.ic_android_grey600_24dp, resources.getString(R.string.drawer_category_apk)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_audio_id), R.drawable.ic_music_note_grey600_24dp, resources.getString(R.string.drawer_category_audio)));
        drawerGroup.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_category_archives_id), R.drawable.ic_zip_box_grey600_24dp, resources.getString(R.string.drawer_category_archives)));
        drawerGroup2.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_status_all_id), R.drawable.ic_all_inclusive_grey600_24dp, resources.getString(R.string.all)));
        drawerGroup2.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_status_running_id), R.drawable.ic_play_circle_outline_grey600_24dp, resources.getString(R.string.drawer_status_running)));
        drawerGroup2.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_status_stopped_id), R.drawable.ic_stop_circle_outline_grey600_24dp, resources.getString(R.string.drawer_status_stopped)));
        drawerGroup3.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_date_added_all_id), R.drawable.ic_all_inclusive_grey600_24dp, resources.getString(R.string.all)));
        drawerGroup3.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_date_added_today_id), R.drawable.ic_calendar_today_grey600_24dp, resources.getString(R.string.drawer_date_added_today)));
        drawerGroup3.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_date_added_yesterday_id), R.drawable.ic_calendar_yesterday_grey600_24dp, resources.getString(R.string.drawer_date_added_yesterday)));
        drawerGroup3.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_date_added_week_id), R.drawable.ic_calendar_week_grey600_24dp, resources.getString(R.string.drawer_date_added_week)));
        drawerGroup3.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_date_added_month_id), R.drawable.ic_calendar_month_grey600_24dp, resources.getString(R.string.drawer_date_added_month)));
        drawerGroup3.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_date_added_year_id), R.drawable.ic_calendar_year_grey600_24dp, resources.getString(R.string.drawer_date_added_year)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_date_added_asc_id), R.drawable.ic_sort_ascending_grey600_24dp, resources.getString(R.string.drawer_sorting_date_added)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_date_added_desc_id), R.drawable.ic_sort_descending_grey600_24dp, resources.getString(R.string.drawer_sorting_date_added)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_name_asc_id), R.drawable.ic_sort_ascending_grey600_24dp, resources.getString(R.string.drawer_sorting_name)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_name_desc_id), R.drawable.ic_sort_descending_grey600_24dp, resources.getString(R.string.drawer_sorting_name)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_size_asc_id), R.drawable.ic_sort_ascending_grey600_24dp, resources.getString(R.string.drawer_sorting_size)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_size_desc_id), R.drawable.ic_sort_descending_grey600_24dp, resources.getString(R.string.drawer_sorting_size)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_category_asc_id), R.drawable.ic_sort_ascending_grey600_24dp, resources.getString(R.string.drawer_sorting_category)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_category_desc_id), R.drawable.ic_sort_descending_grey600_24dp, resources.getString(R.string.drawer_sorting_category)));
        drawerGroup4.items.add(new DrawerGroupItem(resources.getInteger(R.integer.drawer_sorting_no_sorting_id), R.drawable.ic_sort_off_grey600_24dp, resources.getString(R.string.drawer_sorting_no_sorting)));
        arrayList.add(drawerGroup);
        arrayList.add(drawerGroup2);
        arrayList.add(drawerGroup3);
        arrayList.add(drawerGroup4);
        return arrayList;
    }

    public static DownloadSortingComparator getDrawerGroupItemSorting(Context context, long itemId) {
        Resources resources = context.getResources();
        if (itemId == resources.getInteger(R.integer.drawer_sorting_no_sorting_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.none, BaseSorting.Direction.ASC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_name_asc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.name, BaseSorting.Direction.ASC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_name_desc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.name, BaseSorting.Direction.DESC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_size_asc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.size, BaseSorting.Direction.ASC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_size_desc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.size, BaseSorting.Direction.DESC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_date_added_asc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.dateAdded, BaseSorting.Direction.ASC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_date_added_desc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.dateAdded, BaseSorting.Direction.DESC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_category_asc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.category, BaseSorting.Direction.ASC));
        }
        if (itemId == resources.getInteger(R.integer.drawer_sorting_category_desc_id)) {
            return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.category, BaseSorting.Direction.DESC));
        }
        return new DownloadSortingComparator(new DownloadSorting(DownloadSorting.SortingColumns.none, BaseSorting.Direction.ASC));
    }

    public static DownloadFilter getDrawerGroupCategoryFilter(Context context, long itemId) {
        Resources resources = context.getResources();
        if (itemId == resources.getInteger(R.integer.drawer_category_all_id)) {
            return DownloadFilterCollection.all();
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_others_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.OTHER);
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_documents_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.DOCUMENT);
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_images_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.IMAGE);
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_video_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.VIDEO);
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_apk_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.APK);
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_audio_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.AUDIO);
        }
        if (itemId == resources.getInteger(R.integer.drawer_category_archives_id)) {
            return DownloadFilterCollection.category(MimeTypeUtils.Category.ARCHIVE);
        }
        return DownloadFilterCollection.all();
    }

    public static DownloadFilter getDrawerGroupStatusFilter(Context context, long itemId) {
        Resources resources = context.getResources();
        if (itemId == resources.getInteger(R.integer.drawer_status_all_id)) {
            return DownloadFilterCollection.all();
        }
        if (itemId == resources.getInteger(R.integer.drawer_status_running_id)) {
            return DownloadFilterCollection.statusRunning();
        }
        if (itemId == resources.getInteger(R.integer.drawer_status_stopped_id)) {
            return DownloadFilterCollection.statusStopped();
        }
        return DownloadFilterCollection.all();
    }

    public static DownloadFilter getDrawerGroupDateAddedFilter(Context context, long itemId) {
        Resources resources = context.getResources();
        if (itemId == resources.getInteger(R.integer.drawer_date_added_all_id)) {
            return DownloadFilterCollection.all();
        }
        if (itemId == resources.getInteger(R.integer.drawer_date_added_today_id)) {
            return DownloadFilterCollection.dateAddedToday();
        }
        if (itemId == resources.getInteger(R.integer.drawer_date_added_yesterday_id)) {
            return DownloadFilterCollection.dateAddedYesterday();
        }
        if (itemId == resources.getInteger(R.integer.drawer_date_added_week_id)) {
            return DownloadFilterCollection.dateAddedWeek();
        }
        if (itemId == resources.getInteger(R.integer.drawer_date_added_month_id)) {
            return DownloadFilterCollection.dateAddedMonth();
        }
        if (itemId == resources.getInteger(R.integer.drawer_date_added_year_id)) {
            return DownloadFilterCollection.dateAddedYear();
        }
        return DownloadFilterCollection.all();
    }
}
