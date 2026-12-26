package com.tachibana.downloader.ui.main;

import io.reactivex.functions.Consumer;
import java.util.List;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes3.dex */
public final /* synthetic */ class DownloadsFragment$$ExternalSyntheticLambda7 implements Consumer {
    public DownloadsFragment$$ExternalSyntheticLambda7(DownloadListAdapter f$0) { this.f$0 = f$0; }
    public final /* synthetic */ DownloadListAdapter f$0;

    @Override // io.reactivex.functions.Consumer
    public final void accept(Object obj) {
        this.f$0.submitList((List) obj);
    }
}
