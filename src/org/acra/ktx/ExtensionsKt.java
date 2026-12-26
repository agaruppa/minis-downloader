package org.acra.ktx;

import android.app.Application;
import java.util.Collection;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.acra.ACRA;
import org.acra.config.CoreConfigurationBuilder;

/* compiled from: Extensions.kt */
@Metadata(d1 = {"\u0000*\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0002\b\u0002\u001a%\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\u0019\b\u0002\u0010\u0003\u001a\u0013\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00010\u0004¢\u0006\u0002\b\u0006\u001a.\u0010\u0007\u001a\b\u0012\u0004\u0012\u0002H\t0\b\"\u0004\b\u0000\u0010\t*\n\u0012\u0004\u0012\u0002H\t\u0018\u00010\b2\u0006\u0010\n\u001a\u0002H\tH\u0086\u0002¢\u0006\u0002\u0010\u000b\u001a\n\u0010\f\u001a\u00020\u0001*\u00020\r\u001a\n\u0010\u000e\u001a\u00020\u0001*\u00020\r¨\u0006\u000f"}, d2 = {"initAcra", "", "Landroid/app/Application;", "initializer", "Lkotlin/Function1;", "Lorg/acra/config/CoreConfigurationBuilder;", "Lkotlin/ExtensionFunctionType;", "plus", "", "T", "element", "(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;", "sendSilentlyWithAcra", "", "sendWithAcra", "acra-core_release"}, k = 2, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class ExtensionsKt {
    public static /* synthetic */ void initAcra$default(Application application, Function1 function1, int i, Object obj) {
        if ((i & 1) != 0) {
            function1 = new Function1<CoreConfigurationBuilder, Unit>() { // from class: org.acra.ktx.ExtensionsKt$initAcra$1
                /* renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(CoreConfigurationBuilder coreConfigurationBuilder) {
                    Intrinsics.checkNotNullParameter(coreConfigurationBuilder, "$this$null");
                }

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(CoreConfigurationBuilder coreConfigurationBuilder) {
                    invoke2(coreConfigurationBuilder);
                    return Unit.INSTANCE;
                }
            };
        }
        initAcra(application, function1);
    }

    public static final void initAcra(Application application, Function1<? super CoreConfigurationBuilder, Unit> initializer) {
        Intrinsics.checkNotNullParameter(application, "<this>");
        Intrinsics.checkNotNullParameter(initializer, "initializer");
        CoreConfigurationBuilder coreConfigurationBuilder = new CoreConfigurationBuilder();
        initializer.invoke(coreConfigurationBuilder);
        ACRA.init$default(application, coreConfigurationBuilder, false, 4, (Object) null);
    }

    public static final void sendWithAcra(Throwable th) {
        Intrinsics.checkNotNullParameter(th, "<this>");
        ACRA.getErrorReporter().handleException(th);
    }

    public static final void sendSilentlyWithAcra(Throwable th) {
        Intrinsics.checkNotNullParameter(th, "<this>");
        ACRA.getErrorReporter().handleSilentException(th);
    }

    public static final <T> List<T> plus(List<? extends T> list, T t) {
        List<T> plus;
        return (list == null || (plus = CollectionsKt.plus((Collection) list, (Object) t)) == null) ? CollectionsKt.listOf(t) : plus;
    }
}
