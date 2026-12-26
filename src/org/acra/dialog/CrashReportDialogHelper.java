package org.acra.dialog;

import android.content.Context;
import android.content.Intent;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import org.acra.ACRA;
import org.acra.ReportField;
import org.acra.config.CoreConfiguration;
import org.acra.data.CrashReportData;
import org.acra.file.BulkReportDeleter;
import org.acra.file.CrashReportPersister;
import org.acra.interaction.DialogInteraction;
import org.acra.scheduler.SchedulerStarter;
import org.json.JSONException;

/* compiled from: CrashReportDialogHelper.kt */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0013\u001a\u00020\u0014J\u001a\u0010\u0015\u001a\u00020\u00142\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0017R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001b\u0010\u000b\u001a\u00020\f8GX\u0086\u0084\u0002¢\u0006\f\n\u0004\b\u000f\u0010\u0010\u001a\u0004\b\r\u0010\u000eR\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lorg/acra/dialog/CrashReportDialogHelper;", "", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "(Landroid/content/Context;Landroid/content/Intent;)V", "config", "Lorg/acra/config/CoreConfiguration;", "getConfig", "()Lorg/acra/config/CoreConfiguration;", "reportData", "Lorg/acra/data/CrashReportData;", "getReportData", "()Lorg/acra/data/CrashReportData;", "reportData$delegate", "Lkotlin/Lazy;", "reportFile", "Ljava/io/File;", "cancelReports", "", "sendCrash", "comment", "", "userEmail", "acra-dialog_release"}, k = 1, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class CrashReportDialogHelper {
    private final CoreConfiguration config;
    private final Context context;

    /* renamed from: reportData$delegate, reason: from kotlin metadata */
    private final Lazy reportData;
    private final File reportFile;

    public CrashReportDialogHelper(Context context, Intent intent) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        this.context = context;
        Serializable serializableExtra = intent.getSerializableExtra(DialogInteraction.EXTRA_REPORT_CONFIG);
        Serializable serializableExtra2 = intent.getSerializableExtra(DialogInteraction.EXTRA_REPORT_FILE);
        if ((serializableExtra instanceof CoreConfiguration) && (serializableExtra2 instanceof File)) {
            this.config = (CoreConfiguration) serializableExtra;
            this.reportFile = (File) serializableExtra2;
            this.reportData = LazyKt.lazy(new Function0<CrashReportData>() { // from class: org.acra.dialog.CrashReportDialogHelper$reportData$2
                {
                    super(0);
                }

                @Override // kotlin.jvm.functions.Function0
                public final CrashReportData invoke() {
                    File file;
                    try {
                        CrashReportPersister crashReportPersister = new CrashReportPersister();
                        file = CrashReportDialogHelper.this.reportFile;
                        return crashReportPersister.load(file);
                    } catch (JSONException e) {
                        throw new IOException(e);
                    }
                }
            });
        } else {
            ACRA.log.e(ACRA.LOG_TAG, "Illegal or incomplete call of " + getClass().getSimpleName());
            throw new IllegalArgumentException();
        }
    }

    public final CoreConfiguration getConfig() {
        return this.config;
    }

    public final CrashReportData getReportData() throws IOException {
        return (CrashReportData) this.reportData.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void cancelReports$lambda$1(CrashReportDialogHelper this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        new BulkReportDeleter(this$0.context).deleteReports(false, 0);
    }

    public final void cancelReports() {
        new Thread(new Runnable() { // from class: org.acra.dialog.CrashReportDialogHelper$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                CrashReportDialogHelper.cancelReports$lambda$1(CrashReportDialogHelper.this);
            }
        }).start();
    }

    public final void sendCrash(final String comment, final String userEmail) {
        new Thread(new Runnable() { // from class: org.acra.dialog.CrashReportDialogHelper$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                CrashReportDialogHelper.sendCrash$lambda$5(CrashReportDialogHelper.this, comment, userEmail);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void sendCrash$lambda$5(CrashReportDialogHelper this$0, String str, String str2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            if (ACRA.DEV_LOGGING) {
                ACRA.log.d(ACRA.LOG_TAG, "Add user comment to " + this$0.reportFile);
            }
            CrashReportData reportData = this$0.getReportData();
            ReportField reportField = ReportField.USER_COMMENT;
            if (str == null) {
                str = "";
            }
            reportData.put(reportField, str);
            ReportField reportField2 = ReportField.USER_EMAIL;
            if (str2 == null) {
                str2 = "";
            }
            reportData.put(reportField2, str2);
            new CrashReportPersister().store(reportData, this$0.reportFile);
        } catch (IOException e) {
            ACRA.log.w(ACRA.LOG_TAG, "User comment not added: ", e);
        } catch (JSONException e2) {
            ACRA.log.w(ACRA.LOG_TAG, "User comment not added: ", e2);
        }
        new SchedulerStarter(this$0.context, this$0.config).scheduleReports(this$0.reportFile, false);
    }
}
