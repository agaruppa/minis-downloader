package org.reactivestreams;

import java.util.StringJoiner;
import java.util.concurrent.Flow;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes3.dex */
public final /* synthetic */ class FlowAdapters$$ExternalSyntheticApiModelOutline0 {
    public static /* synthetic */ StringJoiner m(CharSequence charSequence, CharSequence charSequence2, CharSequence charSequence3) {
        return new StringJoiner(charSequence, charSequence2, charSequence3);
    }

    public static /* bridge */ /* synthetic */ Flow.Processor m(Object obj) {
        return (Flow.Processor) obj;
    }

    /* renamed from: m, reason: collision with other method in class */
    public static /* bridge */ /* synthetic */ Flow.Publisher m2175m(Object obj) {
        return (Flow.Publisher) obj;
    }

    /* renamed from: m, reason: collision with other method in class */
    public static /* bridge */ /* synthetic */ Flow.Subscriber m2176m(Object obj) {
        return (Flow.Subscriber) obj;
    }

    /* renamed from: m, reason: collision with other method in class */
    public static /* bridge */ /* synthetic */ boolean m2177m(Object obj) {
        return obj instanceof Flow.Publisher;
    }

    public static /* bridge */ /* synthetic */ boolean m$1(Object obj) {
        return obj instanceof Flow.Subscriber;
    }

    public static /* bridge */ /* synthetic */ boolean m$2(Object obj) {
        return obj instanceof Flow.Processor;
    }
}
