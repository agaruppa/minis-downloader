package com.google.common.util.concurrent;

import java.time.Duration;

@ElementTypesAreNonnullByDefault
/* loaded from: classes3.dex */
final class Internal {
    static long toNanosSaturated(Duration duration) {
        boolean isNegative;
        long nanos;
        try {
            nanos = duration.toNanos();
            return nanos;
        } catch (ArithmeticException unused) {
            isNegative = duration.isNegative();
            return isNegative ? Long.MIN_VALUE : Long.MAX_VALUE;
        }
    }

    private Internal() {
    }
}
