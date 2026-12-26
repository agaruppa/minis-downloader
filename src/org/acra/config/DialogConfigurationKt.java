package org.acra.config;

import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.acra.ktx.ExtensionsKt;

/* compiled from: DialogConfiguration.kt */
@Metadata(d1 = {"\u0000\u001a\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\u001a#\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\u0017\u0010\u0003\u001a\u0013\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00010\u0004¢\u0006\u0002\b\u0006¨\u0006\u0007"}, d2 = {"dialog", "", "Lorg/acra/config/CoreConfigurationBuilder;", "initializer", "Lkotlin/Function1;", "Lorg/acra/config/DialogConfigurationBuilder;", "Lkotlin/ExtensionFunctionType;", "acra-dialog_release"}, k = 2, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class DialogConfigurationKt {
    public static final void dialog(CoreConfigurationBuilder coreConfigurationBuilder, Function1<? super DialogConfigurationBuilder, Unit> initializer) {
        Intrinsics.checkNotNullParameter(coreConfigurationBuilder, "<this>");
        Intrinsics.checkNotNullParameter(initializer, "initializer");
        List<Configuration> pluginConfigurations = coreConfigurationBuilder.getPluginConfigurations();
        DialogConfigurationBuilder dialogConfigurationBuilder = new DialogConfigurationBuilder();
        initializer.invoke(dialogConfigurationBuilder);
        coreConfigurationBuilder.setPluginConfigurations(ExtensionsKt.plus(pluginConfigurations, dialogConfigurationBuilder.build()));
    }
}
