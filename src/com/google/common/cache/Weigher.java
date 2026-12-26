package com.google.common.cache;

@ElementTypesAreNonnullByDefault
@FunctionalInterface
/* loaded from: classes.dex */
public interface Weigher<K, V> {
    int weigh(K k, V v);
}
