package com.tachibana.downloader.core.urlnormalizer;

import com.tachibana.downloader.ui.filemanager.FileManagerNode;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
final class PathResolver {
    private PathResolver() {
    }

    public static String resolve(String base, String ref) {
        String merge = merge(base, ref);
        if (merge == null || merge.isEmpty()) {
            return "";
        }
        return resolve(merge.split("/", -1));
    }

    private static String merge(String base, String ref) {
        if (ref != null && !ref.isEmpty()) {
            if (ref.charAt(0) == '/' || base == null || base.isEmpty()) {
                base = ref;
            } else {
                base = base.substring(0, base.lastIndexOf("/") + 1) + ref;
            }
        }
        return (base == null || base.isEmpty()) ? "" : base;
    }

    private static String resolve(String[] parts) {
        if (parts.length == 0) {
            return "";
        }
        ArrayList arrayList = new ArrayList();
        for (String str : parts) {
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
                    arrayList.add(str);
                    break;
            }
        }
        String str2 = parts[parts.length - 1];
        str2.hashCode();
        if (str2.equals(".") || str2.equals(FileManagerNode.PARENT_DIR)) {
            arrayList.add("");
        }
        return "/" + join("/", arrayList);
    }

    private static String join(CharSequence delimiter, List<String> tokens) {
        int size = tokens.size();
        if (size == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(tokens.get(0));
        for (int i = 1; i < size; i++) {
            sb.append(delimiter);
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }
}
