package com.tachibana.downloader.control;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.security.SecureRandom;

/* loaded from: classes3.dex */
public class ControlPrefs {
    public static final boolean DEFAULT_ENABLED = true;
    public static final int DEFAULT_PORT = 8799;
    public static final String KEY_ENABLED = "control_enabled";
    public static final String KEY_PORT = "control_port";
    public static final String KEY_TOKEN = "control_token";
    public static final int MAX_PORT = 65535;
    public static final int MIN_PORT = 1024;
    public static final String PREF_NAME = "control_prefs";
    private final SharedPreferences pref;

    public ControlPrefs(Context context) {
        this.pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, 0);
    }

    public boolean isEnabled() {
        return this.pref.getBoolean(KEY_ENABLED, true);
    }

    public void setEnabled(boolean enabled) {
        this.pref.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public int getPort() {
        int i = this.pref.getInt(KEY_PORT, DEFAULT_PORT);
        return (i < 1024 || i > 65535) ? DEFAULT_PORT : i;
    }

    public void setPort(int port) {
        if (port < 1024 || port > 65535) {
            return;
        }
        this.pref.edit().putInt(KEY_PORT, port).apply();
    }

    public synchronized String getToken() {
        String string;
        string = this.pref.getString(KEY_TOKEN, null);
        if (string == null || string.isEmpty()) {
            string = regenerateToken();
        }
        return string;
    }

    public synchronized String regenerateToken() {
        String encodeToString;
        byte[] bArr = new byte[32];
        new SecureRandom().nextBytes(bArr);
        encodeToString = Base64.encodeToString(bArr, 11);
        this.pref.edit().putString(KEY_TOKEN, encodeToString).apply();
        return encodeToString;
    }
}
