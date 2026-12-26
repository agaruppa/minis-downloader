package com.tachibana.downloader.ui;

/* loaded from: classes3.dex */
public interface Selectable<T> {
    T getItemKey(int position);

    int getItemPosition(T key);
}
