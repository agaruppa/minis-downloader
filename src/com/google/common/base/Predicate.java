package com.google.common.base;

import javax.annotation.CheckForNull;

@FunctionalInterface
@ElementTypesAreNonnullByDefault
/* loaded from: classes.dex */
public interface Predicate<T> extends java.util.function.Predicate<T> {
    boolean apply(@ParametricNullness T t);

    boolean equals(@CheckForNull Object obj);

    @Override // java.util.function.Predicate
    boolean test(@ParametricNullness T t);

    /* renamed from: com.google.common.base.Predicate$-CC, reason: invalid class name */
    public final /* synthetic */ class CC {
    }
}
