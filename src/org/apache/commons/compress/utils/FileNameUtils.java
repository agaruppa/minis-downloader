package org.apache.commons.compress.utils;

import java.io.File;
import java.nio.file.Path;

/* loaded from: classes3.dex */
public class FileNameUtils {
    private static String fileNameToBaseName(String str) {
        int lastIndexOf = str.lastIndexOf(46);
        return lastIndexOf < 0 ? str : str.substring(0, lastIndexOf);
    }

    private static String fileNameToExtension(String str) {
        int lastIndexOf = str.lastIndexOf(46);
        return lastIndexOf < 0 ? "" : str.substring(lastIndexOf + 1);
    }

    /* JADX WARN: Code restructure failed: missing block: B:5:0x0004, code lost:
    
        r1 = r1.getFileName();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static String getBaseName(Path path) {
        Path fileName;
        String path2;
        if (path == null || fileName == null) {
            return null;
        }
        path2 = fileName.toString();
        return fileNameToBaseName(path2);
    }

    public static String getBaseName(String str) {
        if (str == null) {
            return null;
        }
        return fileNameToBaseName(new File(str).getName());
    }

    /* JADX WARN: Code restructure failed: missing block: B:5:0x0004, code lost:
    
        r1 = r1.getFileName();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static String getExtension(Path path) {
        Path fileName;
        String path2;
        if (path == null || fileName == null) {
            return null;
        }
        path2 = fileName.toString();
        return fileNameToExtension(path2);
    }

    public static String getExtension(String str) {
        if (str == null) {
            return null;
        }
        return fileNameToExtension(new File(str).getName());
    }
}
