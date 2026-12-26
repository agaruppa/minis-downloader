package org.acra.plugins;

import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.acra.ACRA;
import org.acra.config.CoreConfiguration;

/* compiled from: SimplePluginLoader.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B+\b\u0007\u0012\"\u0010\u0002\u001a\u0012\u0012\u000e\b\u0001\u0012\n\u0012\u0006\b\u0001\u0012\u00020\u00050\u00040\u0003\"\n\u0012\u0006\b\u0001\u0012\u00020\u00050\u0004¢\u0006\u0002\u0010\u0006J&\u0010\b\u001a\b\u0012\u0004\u0012\u0002H\n0\t\"\b\b\u0000\u0010\n*\u00020\u00052\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u0002H\n0\u0004H\u0016J.\u0010\f\u001a\b\u0012\u0004\u0012\u0002H\n0\t\"\b\b\u0000\u0010\n*\u00020\u00052\u0006\u0010\r\u001a\u00020\u000e2\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u0002H\n0\u0004H\u0016R \u0010\u0002\u001a\u0012\u0012\u000e\b\u0001\u0012\n\u0012\u0006\b\u0001\u0012\u00020\u00050\u00040\u0003X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0007¨\u0006\u000f"}, d2 = {"Lorg/acra/plugins/SimplePluginLoader;", "Lorg/acra/plugins/PluginLoader;", "plugins", "", "Ljava/lang/Class;", "Lorg/acra/plugins/Plugin;", "([Ljava/lang/Class;)V", "[Ljava/lang/Class;", "load", "", "T", "clazz", "loadEnabled", "config", "Lorg/acra/config/CoreConfiguration;", "acra-core_release"}, k = 1, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class SimplePluginLoader implements PluginLoader {
    private final Class<? extends Plugin>[] plugins;

    @SafeVarargs
    public SimplePluginLoader(Class<? extends Plugin>... plugins) {
        Intrinsics.checkNotNullParameter(plugins, "plugins");
        this.plugins = plugins;
    }

    @Override // org.acra.plugins.PluginLoader
    public <T extends Plugin> List<T> loadEnabled(CoreConfiguration config, Class<T> clazz) {
        Intrinsics.checkNotNullParameter(config, "config");
        Intrinsics.checkNotNullParameter(clazz, "clazz");
        List<T> load = load(clazz);
        ArrayList arrayList = new ArrayList();
        for (Object obj : load) {
            if (((Plugin) obj).enabled(config)) {
                arrayList.add(obj);
            }
        }
        return arrayList;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0078  */
    /* JADX WARN: Removed duplicated region for block: B:13:0x007b A[SYNTHETIC] */
    @Override // org.acra.plugins.PluginLoader
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public <T extends Plugin> List<T> load(Class<T> clazz) {
        Plugin plugin;
        Intrinsics.checkNotNullParameter(clazz, "clazz");
        if (ACRA.DEV_LOGGING) {
            ACRA.log.d(ACRA.LOG_TAG, "SimplePluginLoader loading services from plugin classes : " + this.plugins);
        }
        Class<? extends Plugin>[] clsArr = this.plugins;
        ArrayList arrayList = new ArrayList();
        for (Class<? extends Plugin> cls : clsArr) {
            if (clazz.isAssignableFrom(cls)) {
                try {
                    Plugin newInstance = cls.newInstance();
                    Intrinsics.checkNotNull(newInstance, "null cannot be cast to non-null type T of org.acra.plugins.SimplePluginLoader.load$lambda$3");
                    plugin = newInstance;
                    if (ACRA.DEV_LOGGING) {
                        ACRA.log.d(ACRA.LOG_TAG, "Loaded plugin from class : " + cls);
                    }
                } catch (Exception e) {
                    ACRA.log.w(ACRA.LOG_TAG, "Could not load plugin from class : " + cls, e);
                }
                if (plugin == null) {
                    arrayList.add(plugin);
                }
            }
            plugin = null;
            if (plugin == null) {
            }
        }
        return arrayList;
    }
}
