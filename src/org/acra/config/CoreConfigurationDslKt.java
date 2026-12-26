package org.acra.config;

import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: CoreConfigurationDsl.kt */
@Metadata(d1 = {"\u0000\u001a\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0000\u001a\u001f\u0010\u0000\u001a\u00020\u00012\u0017\u0010\u0002\u001a\u0013\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00050\u0003¢\u0006\u0002\b\u0006¨\u0006\u0007"}, d2 = {"coreConfiguration", "Lorg/acra/config/CoreConfiguration;", "initializer", "Lkotlin/Function1;", "Lorg/acra/config/CoreConfigurationBuilder;", "", "Lkotlin/ExtensionFunctionType;", "acra-core_release"}, k = 2, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class CoreConfigurationDslKt {
    public static final CoreConfiguration coreConfiguration(Function1<? super CoreConfigurationBuilder, Unit> initializer) {
        Intrinsics.checkNotNullParameter(initializer, "initializer");
        CoreConfigurationBuilder coreConfigurationBuilder = new CoreConfigurationBuilder();
        initializer.invoke(coreConfigurationBuilder);
        return coreConfigurationBuilder.build();
    }
}
