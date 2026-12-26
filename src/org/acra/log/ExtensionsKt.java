package org.acra.log;

import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import org.acra.ACRA;

/* compiled from: extensions.kt */
@Metadata(d1 = {"\u0000\u001c\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0003\n\u0002\b\u0003\u001a\u001a\u0010\u0000\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0086\bø\u0001\u0000\u001a\u001a\u0010\u0005\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0086\bø\u0001\u0000\u001a\"\u0010\u0005\u001a\u00020\u00012\u0006\u0010\u0006\u001a\u00020\u00072\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0086\bø\u0001\u0000\u001a\u001a\u0010\b\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0086\bø\u0001\u0000\u001a\u001a\u0010\t\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0086\bø\u0001\u0000\u001a\"\u0010\t\u001a\u00020\u00012\u0006\u0010\u0006\u001a\u00020\u00072\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0086\bø\u0001\u0000\u0082\u0002\u0007\n\u0005\b\u009920\u0001¨\u0006\n"}, d2 = {"debug", "", "messageGenerator", "Lkotlin/Function0;", "", "error", "throwable", "", "info", "warn", "acra-core_release"}, k = 2, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class ExtensionsKt {
    public static final void debug(Function0<String> messageGenerator) {
        Intrinsics.checkNotNullParameter(messageGenerator, "messageGenerator");
        if (ACRA.DEV_LOGGING) {
            ACRA.log.d(ACRA.LOG_TAG, messageGenerator.invoke());
        }
    }

    public static final void info(Function0<String> messageGenerator) {
        Intrinsics.checkNotNullParameter(messageGenerator, "messageGenerator");
        ACRA.log.i(ACRA.LOG_TAG, messageGenerator.invoke());
    }

    public static final void warn(Function0<String> messageGenerator) {
        Intrinsics.checkNotNullParameter(messageGenerator, "messageGenerator");
        ACRA.log.w(ACRA.LOG_TAG, messageGenerator.invoke());
    }

    public static final void warn(Throwable throwable, Function0<String> messageGenerator) {
        Intrinsics.checkNotNullParameter(throwable, "throwable");
        Intrinsics.checkNotNullParameter(messageGenerator, "messageGenerator");
        ACRA.log.w(ACRA.LOG_TAG, messageGenerator.invoke(), throwable);
    }

    public static final void error(Function0<String> messageGenerator) {
        Intrinsics.checkNotNullParameter(messageGenerator, "messageGenerator");
        ACRA.log.e(ACRA.LOG_TAG, messageGenerator.invoke());
    }

    public static final void error(Throwable throwable, Function0<String> messageGenerator) {
        Intrinsics.checkNotNullParameter(throwable, "throwable");
        Intrinsics.checkNotNullParameter(messageGenerator, "messageGenerator");
        ACRA.log.e(ACRA.LOG_TAG, messageGenerator.invoke(), throwable);
    }
}
