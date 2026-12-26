package com.anthonynsimon.url;

import com.tachibana.downloader.ui.filemanager.FileManagerNode;
import java.util.ArrayList;

/* loaded from: classes.dex */
final class PathResolver {
    private PathResolver() {
    }

    public static String resolve(String str, String str2) {
        String merge = merge(str, str2);
        if (merge == null || merge.isEmpty()) {
            return "";
        }
        return resolve(merge.split("/", -1));
    }

    private static String merge(String str, String str2) {
        if (str2 != null && !str2.isEmpty()) {
            if (str2.charAt(0) == '/' || str == null || str.isEmpty()) {
                str = str2;
            } else {
                str = str.substring(0, str.lastIndexOf("/") + 1) + str2;
            }
        }
        return (str == null || str.isEmpty()) ? "" : str;
    }

    private static String resolve(String[] strArr) {
        if (strArr.length == 0) {
            return "";
        }
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < strArr.length; i++) {
            String str = strArr[i];
            str.hashCode();
            switch (str) {
                case "":
                case ".":
                    break;
                case "..":
                    if (arrayList.size() > 0) {
                        arrayList.remove(arrayList.size() - 1);
                        break;
                    } else {
                        break;
                    }
                default:
                    arrayList.add(strArr[i]);
                    break;
            }
        }
        String str2 = strArr[strArr.length - 1];
        str2.hashCode();
        if (str2.equals(".") || str2.equals(FileManagerNode.PARENT_DIR)) {
            arrayList.add("");
        }
        return "/" + String.join("/", arrayList);
    }
}
