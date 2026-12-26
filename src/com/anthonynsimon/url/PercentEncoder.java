package com.anthonynsimon.url;

import com.anthonynsimon.url.exceptions.InvalidHexException;
import com.anthonynsimon.url.exceptions.MalformedURLException;
import com.google.common.base.Ascii;
import java.nio.charset.StandardCharsets;
import kotlin.text.Typography;

/* loaded from: classes.dex */
final class PercentEncoder {
    private static final String hexSet = "0123456789ABCDEF";
    private static final char[] reservedChars = {'!', Typography.dollar, Typography.amp, '\'', '(', ')', '*', '+', ',', ';', '=', ':', '[', ']', Typography.less, Typography.greater, Typography.quote};
    private static final char[] unreservedChars = {'-', '_', '.', '~'};
    private static final short[] utf8Masks = {0, 192, 224, 240};

    private static int pow(int i, int i2) {
        int i3 = 1;
        while (i2 > 0) {
            i3 *= i;
            i2--;
        }
        return i3;
    }

    private PercentEncoder() {
    }

    private static boolean shouldEscapeChar(char c, URLPart uRLPart) {
        if (('A' <= c && c <= 'Z') || (('a' <= c && c <= 'z') || ('0' <= c && c <= '9'))) {
            return false;
        }
        if (uRLPart == URLPart.HOST || uRLPart == URLPart.PATH) {
            if (c == '%') {
                return true;
            }
            for (char c2 : reservedChars) {
                if (c2 == c) {
                    return false;
                }
            }
        }
        for (char c3 : unreservedChars) {
            if (c3 == c) {
                return false;
            }
        }
        char[] cArr = {Typography.dollar, Typography.amp, '+', ',', '/', ':', ';', '=', '?', '@'};
        for (int i = 0; i < 10; i++) {
            if (cArr[i] == c) {
                int i2 = AnonymousClass1.$SwitchMap$com$anthonynsimon$url$URLPart[uRLPart.ordinal()];
                return i2 != 1 ? i2 != 2 ? i2 != 4 : c == '@' || c == '/' || c == '?' || c == ':' : c == '?';
            }
        }
        return true;
    }

    /* renamed from: com.anthonynsimon.url.PercentEncoder$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$anthonynsimon$url$URLPart;

        static {
            int[] iArr = new int[URLPart.values().length];
            $SwitchMap$com$anthonynsimon$url$URLPart = iArr;
            try {
                iArr[URLPart.PATH.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$anthonynsimon$url$URLPart[URLPart.CREDENTIALS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$anthonynsimon$url$URLPart[URLPart.QUERY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$anthonynsimon$url$URLPart[URLPart.FRAGMENT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    private static boolean needsEscaping(String str, URLPart uRLPart) {
        for (char c : str.toCharArray()) {
            if (shouldEscapeChar(c, uRLPart)) {
                return true;
            }
        }
        return false;
    }

    private static boolean needsUnescaping(String str) {
        return str.indexOf(37) >= 0;
    }

    public static String encode(String str, URLPart uRLPart) {
        if (!needsEscaping(str, uRLPart)) {
            return str;
        }
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        String str2 = "";
        int i = 0;
        while (i < bytes.length) {
            int i2 = 0;
            for (short s : utf8Masks) {
                if ((bytes[i] & s) != s) {
                    break;
                }
                i2++;
            }
            for (int i3 = 0; i3 < i2; i3++) {
                char c = (char) bytes[i];
                str2 = shouldEscapeChar(c, uRLPart) ? str2 + "%" + hexSet.charAt((bytes[i] & 255) >> 4) + hexSet.charAt(bytes[i] & Ascii.SI) : str2 + c;
                i++;
            }
        }
        return str2;
    }

    public static String decode(String str) throws MalformedURLException {
        if (!needsUnescaping(str)) {
            return str;
        }
        char[] charArray = str.toCharArray();
        int length = str.length();
        String str2 = "";
        int i = 0;
        while (i < charArray.length) {
            char c = charArray[i];
            if (c != '%') {
                str2 = str2 + c;
                i++;
            } else {
                if (i + 2 >= length) {
                    throw new MalformedURLException("invalid escape sequence");
                }
                try {
                    byte unhex = unhex(str.substring(i + 1, i + 3).toCharArray());
                    int i2 = 0;
                    for (short s : utf8Masks) {
                        if ((unhex & s) != s) {
                            break;
                        }
                        i2++;
                    }
                    byte[] bArr = new byte[i2];
                    int i3 = 0;
                    while (true) {
                        if (i3 >= i2) {
                            break;
                        }
                        if (str.charAt(i) != '%') {
                            byte[] bArr2 = new byte[i3];
                            for (int i4 = 0; i4 < i3; i4++) {
                                bArr2[i4] = bArr[i4];
                            }
                            bArr = bArr2;
                        } else {
                            int i5 = i + 3;
                            if (i5 > length) {
                                bArr = "�".getBytes();
                                break;
                            }
                            try {
                                bArr[i3] = unhex(str.substring(i + 1, i5).toCharArray());
                                i3++;
                                i = i5;
                            } catch (InvalidHexException e) {
                                throw new MalformedURLException(e.getMessage());
                            }
                        }
                    }
                    str2 = str2 + new String(bArr);
                } catch (InvalidHexException e2) {
                    throw new MalformedURLException(e2.getMessage());
                }
            }
        }
        return str2;
    }

    private static byte unhex(char[] cArr) throws InvalidHexException {
        int i = 0;
        for (int i2 = 0; i2 < cArr.length; i2++) {
            char c = cArr[(cArr.length - i2) - 1];
            int i3 = ('0' > c || c > '9') ? ('a' > c || c > 'f') ? ('A' > c || c > 'F') ? -1 : c - '7' : c - 'W' : c - '0';
            if (i3 < 0 || i3 >= 16) {
                throw new InvalidHexException("not a valid hex char: " + c);
            }
            i += i3 * pow(16, i2);
        }
        return (byte) i;
    }
}
