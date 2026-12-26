package com.tachibana.downloader.core.storage.converter;

import java.util.UUID;

/* loaded from: classes3.dex */
public class UUIDConverter {
    public static UUID toUUID(String uuidStr) {
        if (uuidStr == null) {
            return null;
        }
        try {
            return UUID.fromString(uuidStr);
        } catch (IllegalArgumentException unused) {
            return null;
        }
    }

    public static String fromUUID(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        return uuid.toString();
    }
}
