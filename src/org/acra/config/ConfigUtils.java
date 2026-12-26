package org.acra.config;

import java.util.Iterator;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.acra.ACRA;

/* compiled from: ConfigUtils.kt */
@Metadata(d1 = {"\u0000\u0018\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u001a \u0010\u0000\u001a\u0004\u0018\u0001H\u0001\"\n\b\u0000\u0010\u0001\u0018\u0001*\u00020\u0002*\u00020\u0003H\u0086\b¢\u0006\u0002\u0010\u0004\u001a)\u0010\u0000\u001a\u0004\u0018\u0001H\u0001\"\b\b\u0000\u0010\u0001*\u00020\u0002*\u00020\u00032\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u0002H\u00010\u0006¢\u0006\u0002\u0010\u0007\u001a\u001e\u0010\b\u001a\u0002H\u0001\"\n\b\u0000\u0010\u0001\u0018\u0001*\u00020\u0002*\u00020\u0003H\u0086\b¢\u0006\u0002\u0010\u0004\u001a'\u0010\b\u001a\u0002H\u0001\"\b\b\u0000\u0010\u0001*\u00020\u0002*\u00020\u00032\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u0002H\u00010\u0006¢\u0006\u0002\u0010\u0007¨\u0006\t"}, d2 = {"findPluginConfiguration", "T", "Lorg/acra/config/Configuration;", "Lorg/acra/config/CoreConfiguration;", "(Lorg/acra/config/CoreConfiguration;)Lorg/acra/config/Configuration;", "c", "Ljava/lang/Class;", "(Lorg/acra/config/CoreConfiguration;Ljava/lang/Class;)Lorg/acra/config/Configuration;", "getPluginConfiguration", "acra-core_release"}, k = 2, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class ConfigUtils {
    public static final /* synthetic */ <T extends Configuration> T getPluginConfiguration(CoreConfiguration coreConfiguration) {
        Intrinsics.checkNotNullParameter(coreConfiguration, "<this>");
        Intrinsics.reifiedOperationMarker(4, "T");
        return (T) getPluginConfiguration(coreConfiguration, Configuration.class);
    }

    public static final <T extends Configuration> T getPluginConfiguration(CoreConfiguration coreConfiguration, Class<T> c) {
        Intrinsics.checkNotNullParameter(coreConfiguration, "<this>");
        Intrinsics.checkNotNullParameter(c, "c");
        T t = (T) findPluginConfiguration(coreConfiguration, c);
        if (t != null) {
            return t;
        }
        throw new IllegalArgumentException(c.getName() + " is no registered configuration");
    }

    public static final /* synthetic */ <T extends Configuration> T findPluginConfiguration(CoreConfiguration coreConfiguration) {
        Intrinsics.checkNotNullParameter(coreConfiguration, "<this>");
        Intrinsics.reifiedOperationMarker(4, "T");
        return (T) findPluginConfiguration(coreConfiguration, Configuration.class);
    }

    public static final <T extends Configuration> T findPluginConfiguration(CoreConfiguration coreConfiguration, Class<T> c) {
        Intrinsics.checkNotNullParameter(coreConfiguration, "<this>");
        Intrinsics.checkNotNullParameter(c, "c");
        if (ACRA.DEV_LOGGING) {
            ACRA.log.d(ACRA.LOG_TAG, "Checking plugin Configurations : " + coreConfiguration.getPluginConfigurations() + " for class : " + c);
        }
        Iterator<Configuration> it = coreConfiguration.getPluginConfigurations().iterator();
        while (it.hasNext()) {
            T t = (T) it.next();
            if (ACRA.DEV_LOGGING) {
                ACRA.log.d(ACRA.LOG_TAG, "Checking plugin Configuration : " + t + " against plugin class : " + c);
            }
            if (c.isAssignableFrom(t.getClass())) {
                Intrinsics.checkNotNull(t, "null cannot be cast to non-null type T of org.acra.config.ConfigUtils.findPluginConfiguration");
                return t;
            }
        }
        return null;
    }
}
