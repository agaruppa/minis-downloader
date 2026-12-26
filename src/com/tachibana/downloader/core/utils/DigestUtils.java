package com.tachibana.downloader.core.utils;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.regex.Pattern;

/* loaded from: classes3.dex */
public class DigestUtils {
    private static final String MD5_PATTERN = "[A-Fa-f0-9]{32}";
    private static final String SHA256_PATTERN = "[A-Fa-f0-9]{64}";
    private static final int STREAM_BUFFER_LENGTH = 1024;

    public static String makeSha256Hash(FileInputStream is) {
        try {
            BufferedInputStream bufferedInputStream = new BufferedInputStream(is);
            try {
                String makeHash = makeHash("SHA-256", bufferedInputStream);
                bufferedInputStream.close();
                return makeHash;
            } finally {
            }
        } catch (IOException unused) {
            return null;
        }
    }

    public static String makeMd5Hash(FileInputStream is) {
        try {
            BufferedInputStream bufferedInputStream = new BufferedInputStream(is);
            try {
                String makeHash = makeHash("MD5", bufferedInputStream);
                bufferedInputStream.close();
                return makeHash;
            } finally {
            }
        } catch (IOException unused) {
            return null;
        }
    }

    public static String makeSha256Hash(byte[] bytes) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
            try {
                String makeHash = makeHash("SHA-256", byteArrayInputStream);
                byteArrayInputStream.close();
                return makeHash;
            } finally {
            }
        } catch (IOException unused) {
            return null;
        }
    }

    public static String makeMd5Hash(byte[] bytes) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
            try {
                String makeHash = makeHash("MD5", byteArrayInputStream);
                byteArrayInputStream.close();
                return makeHash;
            } finally {
            }
        } catch (IOException unused) {
            return null;
        }
    }

    private static String makeHash(String algorithm, InputStream is) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance(algorithm);
            updateDigest(messageDigest, is);
            return digestToString(messageDigest.digest());
        } catch (Exception unused) {
            return null;
        }
    }

    private static void updateDigest(MessageDigest messageDigest, InputStream is) throws IOException {
        byte[] bArr = new byte[1024];
        int read = is.read(bArr, 0, 1024);
        while (read > -1) {
            messageDigest.update(bArr, 0, read);
            read = is.read(bArr, 0, 1024);
        }
    }

    private static String digestToString(byte[] digest) {
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            int i = b & 255;
            if (i < 16) {
                sb.append("0");
            }
            sb.append(Integer.toHexString(i));
        }
        return sb.toString();
    }

    public static boolean isMd5Hash(String hash) {
        return Pattern.compile(MD5_PATTERN).matcher(hash).matches();
    }

    public static boolean isSha256Hash(String hash) {
        return Pattern.compile(SHA256_PATTERN).matcher(hash).matches();
    }
}
