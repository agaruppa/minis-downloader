package com.tachibana.downloader.core.utils;

import android.net.Uri;
import com.tachibana.downloader.core.system.FileSystemFacade;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.mozilla.universalchardet.UniversalDetector;

/* loaded from: classes3.dex */
public class DownloadUtils {
    private static final int ALTERNATIVE_ENCODING_GROUP = 2;
    private static final int ALTERNATIVE_FILE_NAME_GROUP = 3;
    public static final String DEFAULT_DOWNLOAD_FILENAME = "downloadfile";
    private static final int ENCODED_FILE_NAME_GROUP = 5;
    private static final int ENCODING_GROUP = 4;
    private static final int QUOTED_FILE_NAME_GROUP = 3;
    private static final int UNQUOTED_FILE_NAME = 2;
    private static final String contentDispositionFileNameAsterisk = "\\s*filename\\*\\s*=\\s*(utf-8|iso-8859-1|windows-1251)'[^']*'([^;\\s]*)";
    private static final String contentDispositionType = "(inline|attachment)\\s*;";
    private static final Pattern contentDispositionPattern = Pattern.compile("(inline|attachment)\\s*;\\s*filename\\s*=\\s*(\"((?:\\\\.|[^\"\\\\])*)\"|[^;]*)\\s*(?:;\\s*filename\\*\\s*=\\s*(utf-8|iso-8859-1|windows-1251)'[^']*'([^;\\s]*))?", 2);
    private static final Pattern fileNameAsteriskContentDispositionPattern = Pattern.compile("(inline|attachment)\\s*;\\s*filename\\*\\s*=\\s*(utf-8|iso-8859-1|windows-1251)'[^']*'([^;\\s]*)", 2);
    private static final Pattern encodedSymbolPattern = Pattern.compile("%[0-9a-f]{2}|[\\S|\\s*]", 2);
    private static final Pattern extensionWithDot = Pattern.compile("(\\.\\w+)+", 2);
    public static final String[] CONTENT_DISPOSITION_TYPES = {"attachment", "inline"};

    public static String getHttpFileName(FileSystemFacade fs, String decodedUrl, String contentDisposition, String contentLocation, String mimeType) {
        String str;
        String mimeTypeFromExtension;
        int lastIndexOf;
        String autoDecodePercentEncoding;
        String decode;
        int lastIndexOf2;
        String str2 = null;
        if (contentDisposition != null) {
            str = parseContentDisposition(contentDisposition);
            if (str != null && (lastIndexOf2 = str.lastIndexOf(47) + 1) > 0) {
                str = str.substring(lastIndexOf2);
            }
        } else {
            str = null;
        }
        if (str == null && contentLocation != null && (decode = Uri.decode(contentLocation)) != null) {
            int indexOf = decode.indexOf(63);
            if (indexOf > 0) {
                decodedUrl = decode.substring(0, indexOf);
            }
            if (!decode.endsWith("/")) {
                int lastIndexOf3 = decode.lastIndexOf(47) + 1;
                str = lastIndexOf3 > 0 ? decode.substring(lastIndexOf3) : decode;
            }
        }
        if (str == null) {
            int indexOf2 = decodedUrl.indexOf(63);
            if (indexOf2 > 0) {
                decodedUrl = decodedUrl.substring(0, indexOf2);
            }
            if (!decodedUrl.endsWith("/") && (lastIndexOf = decodedUrl.lastIndexOf(47) + 1) > 0 && (autoDecodePercentEncoding = autoDecodePercentEncoding((str = decodedUrl.substring(lastIndexOf)))) != null) {
                str = autoDecodePercentEncoding;
            }
        }
        if (str == null) {
            str = DEFAULT_DOWNLOAD_FILENAME;
        }
        Matcher matcher = extensionWithDot.matcher(str);
        int i = -1;
        String str3 = null;
        while (matcher.find()) {
            str3 = matcher.group();
            i = matcher.start();
        }
        if (str3 == null) {
            if (mimeType != null && (str2 = MimeTypeUtils.getExtensionFromMimeType(mimeType)) != null) {
                str2 = "." + str2;
            }
            if (str2 == null) {
                if (mimeType != null && mimeType.toLowerCase(Locale.ROOT).startsWith("text/")) {
                    if (mimeType.equalsIgnoreCase("text/html")) {
                        str2 = ".html";
                    } else {
                        str2 = ".txt";
                    }
                } else {
                    str2 = ".bin";
                }
            }
        } else {
            String substring = str3.substring(1);
            if (mimeType != null && (mimeTypeFromExtension = MimeTypeUtils.getMimeTypeFromExtension(substring)) != null && !mimeTypeFromExtension.equalsIgnoreCase(mimeType) && (str2 = MimeTypeUtils.getExtensionFromMimeType(mimeType)) != null) {
                str2 = "." + str2;
            }
            if (str2 == null) {
                str2 = substring;
            }
            str = str.substring(0, i + 1);
        }
        return fs.buildValidFatFilename(str + str2);
    }

    private static String parseContentDisposition(String contentDisposition) {
        try {
            String parseContentDispositionWithFileName = parseContentDispositionWithFileName(contentDisposition);
            return parseContentDispositionWithFileName == null ? parseContentDispositionWithFileNameAsterisk(contentDisposition) : parseContentDispositionWithFileName;
        } catch (UnsupportedEncodingException | IllegalStateException | NumberFormatException unused) {
            return null;
        }
    }

    private static String parseContentDispositionWithFileName(String contentDisposition) throws UnsupportedEncodingException {
        String replaceAll;
        Matcher matcher = contentDispositionPattern.matcher(contentDisposition);
        if (!matcher.find()) {
            return null;
        }
        String group = matcher.group(5);
        String group2 = matcher.group(4);
        if (group != null && group2 != null) {
            return decodePercentEncoding(group, group2);
        }
        String group3 = matcher.group(3);
        if (group3 == null) {
            replaceAll = matcher.group(2);
        } else {
            replaceAll = group3.replaceAll("\\\\(.)", "$1");
        }
        String autoDecodePercentEncoding = autoDecodePercentEncoding(replaceAll);
        return autoDecodePercentEncoding == null ? replaceAll : autoDecodePercentEncoding;
    }

    private static String parseContentDispositionWithFileNameAsterisk(String contentDisposition) throws UnsupportedEncodingException {
        String group;
        String group2;
        Matcher matcher = fileNameAsteriskContentDispositionPattern.matcher(contentDisposition);
        if (!matcher.find() || (group = matcher.group(2)) == null || (group2 = matcher.group(3)) == null) {
            return null;
        }
        return decodePercentEncoding(group2, group);
    }

    private static String decodePercentEncoding(String field, String encoding) throws UnsupportedEncodingException, NumberFormatException {
        byte[] percentEncodingBytes = percentEncodingBytes(field);
        return new String(percentEncodingBytes, 0, percentEncodingBytes.length, encoding);
    }

    private static byte[] percentEncodingBytes(String field) throws NumberFormatException {
        Matcher matcher = encodedSymbolPattern.matcher(field);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        while (matcher.find()) {
            String group = matcher.group();
            if (group.startsWith("%")) {
                byteArrayOutputStream.write(Integer.parseInt(group.substring(1), 16));
            } else {
                try {
                    byteArrayOutputStream.write(group.getBytes());
                } catch (IOException unused) {
                }
            }
        }
        return byteArrayOutputStream.toByteArray();
    }

    private static String autoDecodePercentEncoding(String field) throws NumberFormatException {
        UniversalDetector universalDetector = new UniversalDetector(null);
        byte[] percentEncodingBytes = percentEncodingBytes(field);
        universalDetector.handleData(percentEncodingBytes, 0, percentEncodingBytes.length);
        universalDetector.dataEnd();
        String detectedCharset = universalDetector.getDetectedCharset();
        universalDetector.reset();
        if (detectedCharset == null) {
            return null;
        }
        try {
            return new String(percentEncodingBytes, 0, percentEncodingBytes.length, detectedCharset);
        } catch (UnsupportedEncodingException unused) {
            return null;
        }
    }

    public static long parseContentRangeFullSize(String contentRange) {
        String substring;
        if (contentRange != null && !contentRange.isEmpty()) {
            String substring2 = contentRange.substring(6);
            int indexOf = substring2.indexOf(47);
            int indexOf2 = substring2.indexOf(45);
            if (indexOf > 0) {
                String substring3 = substring2.substring(indexOf + 1);
                if (!"*".equals(substring3)) {
                    return parseContentSizeLong(substring3);
                }
            }
            if (!"*".startsWith(substring2) && indexOf2 > 0) {
                String substring4 = substring2.substring(0, indexOf2);
                if (indexOf > 0) {
                    substring = substring2.substring(indexOf2 + 1, indexOf);
                } else {
                    substring = substring2.substring(indexOf2 + 1);
                }
                long parseContentSizeLong = (parseContentSizeLong(substring) - parseContentSizeLong(substring4)) + 1;
                if (parseContentSizeLong < 0) {
                    return -1L;
                }
                return parseContentSizeLong;
            }
        }
        return -1L;
    }

    private static long parseContentSizeLong(String size) {
        try {
            return Long.parseLong(size);
        } catch (NumberFormatException unused) {
            return -1L;
        }
    }
}
