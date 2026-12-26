package org.acra.plugins;

import kotlin.Metadata;
import kotlin.jvm.JvmDefault;
import kotlin.jvm.internal.Intrinsics;
import org.acra.config.CoreConfiguration;

/* compiled from: Plugin.kt */
@Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\bg\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0017¨\u0006\u0006"}, d2 = {"Lorg/acra/plugins/Plugin;", "", "enabled", "", "config", "Lorg/acra/config/CoreConfiguration;", "acra-core_release"}, k = 1, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public interface Plugin {

    /* compiled from: Plugin.kt */
    /* renamed from: org.acra.plugins.Plugin$-CC, reason: invalid class name */
    public final /* synthetic */ class CC {
        @JvmDefault
        public static boolean $default$enabled(Plugin _this, CoreConfiguration config) {
            Intrinsics.checkNotNullParameter(config, "config");
            return true;
        }
    }

    @JvmDefault
    boolean enabled(CoreConfiguration config);
}
