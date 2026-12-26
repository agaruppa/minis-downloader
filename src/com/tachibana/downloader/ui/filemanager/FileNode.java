package com.tachibana.downloader.ui.filemanager;

import java.io.Serializable;

/* loaded from: classes3.dex */
public interface FileNode<F> extends Comparable<F> {

    public static class Type implements Serializable {
        public static int DIR = 0;
        public static int FILE = 1;
    }

    @Override // java.lang.Comparable
    int compareTo(F another);

    String getName();

    int getType();

    void setName(String name);

    void setType(int type);
}
