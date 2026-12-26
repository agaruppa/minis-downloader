package org.acra.config;

import android.app.Activity;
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

/* compiled from: DialogConfigurationDsl.kt */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0019\n\u0002\u0018\u0002\n\u0002\b\f\b\u0007\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010;\u001a\u00020<J\u0010\u0010=\u001a\u00020\u00002\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006J\u0010\u0010>\u001a\u00020\u00002\b\u0010\u000e\u001a\u0004\u0018\u00010\u0006J\u000e\u0010?\u001a\u00020\u00002\u0006\u0010\u0013\u001a\u00020\u0012J\u0010\u0010@\u001a\u00020\u00002\b\u0010\u0019\u001a\u0004\u0018\u00010\u0006J\u0010\u0010A\u001a\u00020\u00002\b\u0010\u001d\u001a\u0004\u0018\u00010\u0006J\u0016\u0010B\u001a\u00020\u00002\u000e\u0010#\u001a\n\u0012\u0006\b\u0001\u0012\u00020\"0!J\u0015\u0010C\u001a\u00020\u00002\b\u0010)\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010DJ\u0015\u0010E\u001a\u00020\u00002\b\u0010/\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010DJ\u0010\u0010F\u001a\u00020\u00002\b\u00103\u001a\u0004\u0018\u00010\u0006J\u0010\u0010G\u001a\u00020\u00002\b\u00107\u001a\u0004\u0018\u00010\u0006R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R/\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\f\u0010\r\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR/\u0010\u000e\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\u0011\u0010\r\u001a\u0004\b\u000f\u0010\t\"\u0004\b\u0010\u0010\u000bR/\u0010\u0013\u001a\u0004\u0018\u00010\u00122\b\u0010\u0005\u001a\u0004\u0018\u00010\u00128F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\u0018\u0010\r\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017R/\u0010\u0019\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b\u001c\u0010\r\u001a\u0004\b\u001a\u0010\t\"\u0004\b\u001b\u0010\u000bR/\u0010\u001d\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b \u0010\r\u001a\u0004\b\u001e\u0010\t\"\u0004\b\u001f\u0010\u000bR?\u0010#\u001a\f\u0012\u0006\b\u0001\u0012\u00020\"\u0018\u00010!2\u0010\u0010\u0005\u001a\f\u0012\u0006\b\u0001\u0012\u00020\"\u0018\u00010!8F@GX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b(\u0010\r\u001a\u0004\b$\u0010%\"\u0004\b&\u0010'R/\u0010)\u001a\u0004\u0018\u00010\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00048F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b.\u0010\r\u001a\u0004\b*\u0010+\"\u0004\b,\u0010-R/\u0010/\u001a\u0004\u0018\u00010\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00048F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b2\u0010\r\u001a\u0004\b0\u0010+\"\u0004\b1\u0010-R/\u00103\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@GX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b6\u0010\r\u001a\u0004\b4\u0010\t\"\u0004\b5\u0010\u000bR/\u00107\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068F@FX\u0086\u008e\u0002¢\u0006\u0012\n\u0004\b:\u0010\r\u001a\u0004\b8\u0010\t\"\u0004\b9\u0010\u000b¨\u0006H"}, d2 = {"Lorg/acra/config/DialogConfigurationBuilder;", "", "()V", "_defaultsBitField0", "", "<set-?>", "", "commentPrompt", "getCommentPrompt", "()Ljava/lang/String;", "setCommentPrompt", "(Ljava/lang/String;)V", "commentPrompt$delegate", "Lkotlin/properties/ReadWriteProperty;", "emailPrompt", "getEmailPrompt", "setEmailPrompt", "emailPrompt$delegate", "", "enabled", "getEnabled", "()Ljava/lang/Boolean;", "setEnabled", "(Ljava/lang/Boolean;)V", "enabled$delegate", "negativeButtonText", "getNegativeButtonText", "setNegativeButtonText", "negativeButtonText$delegate", "positiveButtonText", "getPositiveButtonText", "setPositiveButtonText", "positiveButtonText$delegate", "Ljava/lang/Class;", "Landroid/app/Activity;", "reportDialogClass", "getReportDialogClass", "()Ljava/lang/Class;", "setReportDialogClass", "(Ljava/lang/Class;)V", "reportDialogClass$delegate", "resIcon", "getResIcon", "()Ljava/lang/Integer;", "setResIcon", "(Ljava/lang/Integer;)V", "resIcon$delegate", "resTheme", "getResTheme", "setResTheme", "resTheme$delegate", "text", "getText", "setText", "text$delegate", "title", "getTitle", "setTitle", "title$delegate", "build", "Lorg/acra/config/DialogConfiguration;", "withCommentPrompt", "withEmailPrompt", "withEnabled", "withNegativeButtonText", "withPositiveButtonText", "withReportDialogClass", "withResIcon", "(Ljava/lang/Integer;)Lorg/acra/config/DialogConfigurationBuilder;", "withResTheme", "withText", "withTitle", "acra-dialog_release"}, k = 1, mv = {1, 7, 1}, xi = 48)
/* loaded from: classes3.dex */
public final class DialogConfigurationBuilder {
    static final /* synthetic */ KProperty<Object>[] $$delegatedProperties = {Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "enabled", "getEnabled()Ljava/lang/Boolean;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "reportDialogClass", "getReportDialogClass()Ljava/lang/Class;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "positiveButtonText", "getPositiveButtonText()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "negativeButtonText", "getNegativeButtonText()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "commentPrompt", "getCommentPrompt()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "emailPrompt", "getEmailPrompt()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "resIcon", "getResIcon()Ljava/lang/Integer;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "text", "getText()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "title", "getTitle()Ljava/lang/String;", 0)), Reflection.mutableProperty1(new MutablePropertyReference1Impl(DialogConfigurationBuilder.class, "resTheme", "getResTheme()Ljava/lang/Integer;", 0))};
    private int _defaultsBitField0 = -1;

    /* renamed from: commentPrompt$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty commentPrompt;

    /* renamed from: emailPrompt$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty emailPrompt;

    /* renamed from: enabled$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty enabled;

    /* renamed from: negativeButtonText$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty negativeButtonText;

    /* renamed from: positiveButtonText$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty positiveButtonText;

    /* renamed from: reportDialogClass$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty reportDialogClass;

    /* renamed from: resIcon$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty resIcon;

    /* renamed from: resTheme$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty resTheme;

    /* renamed from: text$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty text;

    /* renamed from: title$delegate, reason: from kotlin metadata */
    private final ReadWriteProperty title;

    public DialogConfigurationBuilder() {
        Delegates delegates = Delegates.INSTANCE;
        final Object obj = null;
        this.enabled = new ObservableProperty<Boolean>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$1
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, Boolean oldValue, Boolean newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-2);
            }
        };
        Delegates delegates2 = Delegates.INSTANCE;
        this.reportDialogClass = new ObservableProperty<Class<? extends Activity>>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$2
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, Class<? extends Activity> oldValue, Class<? extends Activity> newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-3);
            }
        };
        Delegates delegates3 = Delegates.INSTANCE;
        this.positiveButtonText = new ObservableProperty<String>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$3
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-5);
            }
        };
        Delegates delegates4 = Delegates.INSTANCE;
        this.negativeButtonText = new ObservableProperty<String>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$4
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-9);
            }
        };
        Delegates delegates5 = Delegates.INSTANCE;
        this.commentPrompt = new ObservableProperty<String>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$5
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-17);
            }
        };
        Delegates delegates6 = Delegates.INSTANCE;
        this.emailPrompt = new ObservableProperty<String>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$6
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-33);
            }
        };
        Delegates delegates7 = Delegates.INSTANCE;
        this.resIcon = new ObservableProperty<Integer>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$7
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, Integer oldValue, Integer newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-65);
            }
        };
        Delegates delegates8 = Delegates.INSTANCE;
        this.text = new ObservableProperty<String>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$8
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-129);
            }
        };
        Delegates delegates9 = Delegates.INSTANCE;
        this.title = new ObservableProperty<String>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$9
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, String oldValue, String newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-257);
            }
        };
        Delegates delegates10 = Delegates.INSTANCE;
        this.resTheme = new ObservableProperty<Integer>(obj) { // from class: org.acra.config.DialogConfigurationBuilder$special$$inlined$observable$10
            @Override // kotlin.properties.ObservableProperty
            protected void afterChange(KProperty<?> property, Integer oldValue, Integer newValue) {
                int i;
                Intrinsics.checkNotNullParameter(property, "property");
                DialogConfigurationBuilder dialogConfigurationBuilder = this;
                i = dialogConfigurationBuilder._defaultsBitField0;
                dialogConfigurationBuilder._defaultsBitField0 = i & (-513);
            }
        };
    }

    public final Boolean getEnabled() {
        return (Boolean) this.enabled.getValue(this, $$delegatedProperties[0]);
    }

    public final void setEnabled(Boolean bool) {
        this.enabled.setValue(this, $$delegatedProperties[0], bool);
    }

    public final Class<? extends Activity> getReportDialogClass() {
        return (Class) this.reportDialogClass.getValue(this, $$delegatedProperties[1]);
    }

    public final void setReportDialogClass(Class<? extends Activity> cls) {
        this.reportDialogClass.setValue(this, $$delegatedProperties[1], cls);
    }

    public final String getPositiveButtonText() {
        return (String) this.positiveButtonText.getValue(this, $$delegatedProperties[2]);
    }

    public final void setPositiveButtonText(String str) {
        this.positiveButtonText.setValue(this, $$delegatedProperties[2], str);
    }

    public final String getNegativeButtonText() {
        return (String) this.negativeButtonText.getValue(this, $$delegatedProperties[3]);
    }

    public final void setNegativeButtonText(String str) {
        this.negativeButtonText.setValue(this, $$delegatedProperties[3], str);
    }

    public final String getCommentPrompt() {
        return (String) this.commentPrompt.getValue(this, $$delegatedProperties[4]);
    }

    public final void setCommentPrompt(String str) {
        this.commentPrompt.setValue(this, $$delegatedProperties[4], str);
    }

    public final String getEmailPrompt() {
        return (String) this.emailPrompt.getValue(this, $$delegatedProperties[5]);
    }

    public final void setEmailPrompt(String str) {
        this.emailPrompt.setValue(this, $$delegatedProperties[5], str);
    }

    public final Integer getResIcon() {
        return (Integer) this.resIcon.getValue(this, $$delegatedProperties[6]);
    }

    public final void setResIcon(Integer num) {
        this.resIcon.setValue(this, $$delegatedProperties[6], num);
    }

    public final String getText() {
        return (String) this.text.getValue(this, $$delegatedProperties[7]);
    }

    public final void setText(String str) {
        this.text.setValue(this, $$delegatedProperties[7], str);
    }

    public final String getTitle() {
        return (String) this.title.getValue(this, $$delegatedProperties[8]);
    }

    public final void setTitle(String str) {
        this.title.setValue(this, $$delegatedProperties[8], str);
    }

    public final Integer getResTheme() {
        return (Integer) this.resTheme.getValue(this, $$delegatedProperties[9]);
    }

    public final void setResTheme(Integer num) {
        this.resTheme.setValue(this, $$delegatedProperties[9], num);
    }

    public final DialogConfigurationBuilder withEnabled(boolean enabled) {
        setEnabled(Boolean.valueOf(enabled));
        return this;
    }

    public final DialogConfigurationBuilder withReportDialogClass(Class<? extends Activity> reportDialogClass) {
        Intrinsics.checkNotNullParameter(reportDialogClass, "reportDialogClass");
        setReportDialogClass(reportDialogClass);
        return this;
    }

    public final DialogConfigurationBuilder withPositiveButtonText(String positiveButtonText) {
        setPositiveButtonText(positiveButtonText);
        return this;
    }

    public final DialogConfigurationBuilder withNegativeButtonText(String negativeButtonText) {
        setNegativeButtonText(negativeButtonText);
        return this;
    }

    public final DialogConfigurationBuilder withCommentPrompt(String commentPrompt) {
        setCommentPrompt(commentPrompt);
        return this;
    }

    public final DialogConfigurationBuilder withEmailPrompt(String emailPrompt) {
        setEmailPrompt(emailPrompt);
        return this;
    }

    public final DialogConfigurationBuilder withResIcon(Integer resIcon) {
        setResIcon(resIcon);
        return this;
    }

    public final DialogConfigurationBuilder withText(String text) {
        setText(text);
        return this;
    }

    public final DialogConfigurationBuilder withTitle(String title) {
        setTitle(title);
        return this;
    }

    public final DialogConfigurationBuilder withResTheme(Integer resTheme) {
        setResTheme(resTheme);
        return this;
    }

    public final DialogConfiguration build() {
        if (getReportDialogClass() == null && getText() == null) {
            throw new IllegalStateException("One of reportDialogClass, text must be assigned.".toString());
        }
        Constructor constructor = DialogConfiguration.class.getConstructor(Boolean.TYPE, Class.class, String.class, String.class, String.class, String.class, Integer.class, String.class, String.class, Integer.class, Integer.TYPE, DefaultConstructorMarker.class);
        Boolean enabled = getEnabled();
        Object newInstance = constructor.newInstance(Boolean.valueOf(enabled != null ? enabled.booleanValue() : false), getReportDialogClass(), getPositiveButtonText(), getNegativeButtonText(), getCommentPrompt(), getEmailPrompt(), getResIcon(), getText(), getTitle(), getResTheme(), Integer.valueOf(this._defaultsBitField0), null);
        Intrinsics.checkNotNullExpressionValue(newInstance, "DialogConfiguration::cla…_defaultsBitField0, null)");
        return (DialogConfiguration) newInstance;
    }
}
