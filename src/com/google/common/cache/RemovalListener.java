package com.google.common.cache;

@ElementTypesAreNonnullByDefault
@FunctionalInterface
/* loaded from: classes.dex */
public interface RemovalListener<K, V> {
    void onRemoval(RemovalNotification<K, V> removalNotification);
}
