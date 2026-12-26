package org.acra.config;

import java.lang.reflect.Constructor;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.properties.Delegates;
import kotlin.properties.ObservableProperty;
import kotlin.properties.ReadWriteProperty;
import kotlin.reflect.KProperty;

/* compiled from: MailSenderConfigurationDsl.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0002\b\u0016\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0007\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010$\u001a\u00020%J\u0010\u0010&\u001a\u00020\u00002\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006J\u000e\u0010'\u001a\u00020\u00002\u0006\u0010\u000f\u001a\u00020\u000eJ\u000e\u0010(\u001a\u00020\u00002\u0006\u0010\u0015\u001a\u00020\u0006J\u000e\u0010)\u001a\u00020\u00002\u0006\u0010\u0018\u001a\u00020\u000eJ\u000e\u0010*\u001a\u00020\u00002\u0006\u0010\u001c\u001a\u00020\u0006J\u0010\u0010+\u001a\u00020\u00002\b\u0010 \u001a\u0004\u0018\u00010\u0006R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R/\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\f\u0010\r\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR/\u0010\u000f\u001a\u0004\u0018\u00010\u000e2\b\u0010\u0005\u001a\u0004\u0018\u00010\u000e8F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\u0014\u0010\r\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R(\u0010\u0015\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006@GX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\t\"\u0004\b\u0017\u0010\u000bR/\u0010\u0018\u001a\u0004\u0018\u00010\u000e2\b\u0010\u0005\u001a\u0004\u0018\u00010\u000e8F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\u001b\u0010\r\u001a\u0004\b\u0019\u0010\u0011\"\u0004\b\u001a\u0010\u0013R/\u0010\u001c\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\u001f\u0010\r\u001a\u0004\b\u001d\u0010\t\"\u0004\b\u001e\u0010\u000bR/\u0010 \u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b#\u0010\r\u001a\u0004\b!\u0010\t\"\u0004\b\"\u0010\u000b¨\u0006,"}, d2 = {"Lorg/acra/config/MailSenderConfigurationBuilder;", "", "()V", "_defaultsBitField0", "", "<set-?>", "", "body", "getBody", "()Ljava/lang/String;", "setBody", "(Ljava/lang/String;)V", "body$delegate", "Lkotlin/properties/ReadWriteProperty;", "", "enabled", "getEnabled", "()Ljava/lang/Boolean;", "setEnabled", "(Ljava/lang/Boolean;)V", "enabled$delegate", "mailTo", "getMailTo", "setMailTo", "reportAsFile", "getReportAsFile", "setReportAsFile", "reportAsFile$delegate", "reportFileName", "getReportFileName", "setReportFileName", "reportFileName$delegate", "subject", "getSubject", "setSubject", "subject$delegate", "build", "Lorg/acra/config/MailSenderConfiguration;", "withBody", "withEnabled", "withMailTo", "withReportAsFile", "withReportFileName", "withSubject", "acra-mail_release"}, k = 1, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class MailSenderConfigurationBuilder {
    static final /* synthetic */ KProperty<Object>[] $$delegatedProperties = {Reflection.mutableProperty1(new MutablePropertyReference1Impl(MailSenderConfigurationBuilder.class, "enabled", "getEnabled()Ljava/lang/Boolean;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(MailSenderConfigurationBuilder.class, "reportAsFile", "getReportAsFile()Ljava/lang/Boolean;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(MailSenderConfigurationBuilder.class, "reportFileName", "getReportFileName()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(MailSenderConfigurationBuilder.class, "subject", "getSubject()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(MailSenderConfigurationBuilder.class, "body", "getBody()Ljava/lang/String;", 0))};
    private int _defaultsBitField0 = -1;

    /* renamed from: body$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty body;

    /* renamed from: enabled$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty enabled;
    private String mailTo;

    /* renamed from: reportAsFile$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty reportAsFile;

    /* renamed from: reportFileName$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty reportFileName;

    /* renamed from: subject$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty subject;

    public MailSenderConfigurationBuilder() {
        Delegates delegates = Delegates.INSTANCE;
        final Object obj = null;
        this.enabled = new ObservableProperty<Boolean>(obj) { // from class: org.acra.config.MailSenderConfigurationBuilder$special$$inlined$observable$1
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, Boolean oldValue, Boolean newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                MailSenderConfigurationBuilder mailSenderConfigurationBuilder = this;
                i = mailSenderConfigurationBuilder._defaultsBitField0;
                mailSenderConfigurationBuilder._defaultsBitField0 = i & (-2);
            }
        };
        Delegates delegates2 = Delegates.INSTANCE;
        this.reportAsFile = new ObservableProperty<Boolean>(obj) { // from class: org.acra.config.MailSenderConfigurationBuilder$special$$inlined$observable$2
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, Boolean oldValue, Boolean newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                MailSenderConfigurationBuilder mailSenderConfigurationBuilder = this;
                i = mailSenderConfigurationBuilder._defaultsBitField0;
                mailSenderConfigurationBuilder._defaultsBitField0 = i & (-5);
            }
        };
        Delegates delegates3 = Delegates.INSTANCE;
        this.reportFileName = new ObservableProperty<String>(obj) { // from class: org.acra.config.MailSenderConfigurationBuilder$special$$inlined$observable$3
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                MailSenderConfigurationBuilder mailSenderConfigurationBuilder = this;
                i = mailSenderConfigurationBuilder._defaultsBitField0;
                mailSenderConfigurationBuilder._defaultsBitField0 = i & (-9);
            }
        };
        Delegates delegates4 = Delegates.INSTANCE;
        this.subject = new ObservableProperty<String>(obj) { // from class: org.acra.config.MailSenderConfigurationBuilder$special$$inlined$observable$4
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                MailSenderConfigurationBuilder mailSenderConfigurationBuilder = this;
                i = mailSenderConfigurationBuilder._defaultsBitField0;
                mailSenderConfigurationBuilder._defaultsBitField0 = i & (-17);
            }
        };
        Delegates delegates5 = Delegates.INSTANCE;
        this.body = new ObservableProperty<String>(obj) { // from class: org.acra.config.MailSenderConfigurationBuilder$special$$inlined$observable$5
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                MailSenderConfigurationBuilder mailSenderConfigurationBuilder = this;
                i = mailSenderConfigurationBuilder._defaultsBitField0;
                mailSenderConfigurationBuilder._defaultsBitField0 = i & (-33);
            }
        };
    }

    public final Boolean getEnabled() {
        return (Boolean) this.enabled.getValue(this, $$delegatedProperties[0]);
    }

    public final void setEnabled(Boolean bool) {
        this.enabled.setValue(this, $$delegatedProperties[0], bool);
    }

    public final String getMailTo() {
        return this.mailTo;
    }

    public final void setMailTo(String str) {
        this.mailTo = str;
    }

    public final Boolean getReportAsFile() {
        return (Boolean) this.reportAsFile.getValue(this, $$delegatedProperties[1]);
    }

    public final void setReportAsFile(Boolean bool) {
        this.reportAsFile.setValue(this, $$delegatedProperties[1], bool);
    }

    public final String getReportFileName() {
        return (String) this.reportFileName.getValue(this, $$delegatedProperties[2]);
    }

    public final void setReportFileName(String str) {
        this.reportFileName.setValue(this, $$delegatedProperties[2], str);
    }

    public final String getSubject() {
        return (String) this.subject.getValue(this, $$delegatedProperties[3]);
    }

    public final void setSubject(String str) {
        this.subject.setValue(this, $$delegatedProperties[3], str);
    }

    public final String getBody() {
        return (String) this.body.getValue(this, $$delegatedProperties[4]);
    }

    public final void setBody(String str) {
        this.body.setValue(this, $$delegatedProperties[4], str);
    }

    public final MailSenderConfigurationBuilder withEnabled(boolean enabled) {
        setEnabled(Boolean.valueOf(enabled));
        return this;
    }

    public final MailSenderConfigurationBuilder withMailTo(String mailTo) {
        Intrinsics.checkNotNullParameter(mailTo, "mailTo");
        this.mailTo = mailTo;
        return this;
    }

    public final MailSenderConfigurationBuilder withReportAsFile(boolean reportAsFile) {
        setReportAsFile(Boolean.valueOf(reportAsFile));
        return this;
    }

    public final MailSenderConfigurationBuilder withReportFileName(String reportFileName) {
        Intrinsics.checkNotNullParameter(reportFileName, "reportFileName");
        setReportFileName(reportFileName);
        return this;
    }

    public final MailSenderConfigurationBuilder withSubject(String subject) {
        setSubject(subject);
        return this;
    }

    public final MailSenderConfigurationBuilder withBody(String body) {
        setBody(body);
        return this;
    }

    public final MailSenderConfiguration build() {
        if (this.mailTo == null) {
            throw new IllegalStateException("mailTo must be assigned.".toString());
        }
        Class cls = Boolean.TYPE;
        Constructor constructor = MailSenderConfiguration.class.getConstructor(cls, String.class, cls, String.class, String.class, String.class, Integer.TYPE, DefaultConstructorMarker.class);
        Boolean enabled = getEnabled();
        Boolean valueOf = Boolean.valueOf(enabled != null ? enabled.booleanValue() : false);
        String str = this.mailTo;
        Boolean reportAsFile = getReportAsFile();
        Object newInstance = constructor.newInstance(valueOf, str, Boolean.valueOf(reportAsFile != null ? reportAsFile.booleanValue() : false), getReportFileName(), getSubject(), getBody(), Integer.valueOf(this._defaultsBitField0), null);
        Intrinsics.checkNotNullExpressionValue(newInstance, "MailSenderConfiguration:…_defaultsBitField0, null)");
        return (MailSenderConfiguration) newInstance;
    }
}
