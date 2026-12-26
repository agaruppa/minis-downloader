package com.tachibana.downloader.ui;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;

/* loaded from: classes3.dex */
public class BaseAlertDialog extends DialogFragment {
    private static final String TAG = "BaseAlertDialog";
    protected static final String TAG_AUTO_DISMISS = "auto_dismiss";
    protected static final String TAG_MESSAGE = "message";
    protected static final String TAG_NEG_TEXT = "negative_text";
    protected static final String TAG_NEUTRAL_BUTTON = "neutral_button";
    protected static final String TAG_POS_TEXT = "positive_test";
    protected static final String TAG_RES_ID_VIEW = "res_id_view";
    protected static final String TAG_TITLE = "title";
    protected SharedViewModel viewModel;

    public enum EventType {
        POSITIVE_BUTTON_CLICKED,
        NEGATIVE_BUTTON_CLICKED,
        NEUTRAL_BUTTON_CLICKED,
        DIALOG_SHOWN
    }

    public static class SharedViewModel extends ViewModel {
        private final PublishSubject<Event> dialogEvents = PublishSubject.create();

        public Observable<Event> observeEvents() {
            return this.dialogEvents;
        }

        public void sendEvent(Event event) {
            this.dialogEvents.onNext(event);
        }
    }

    public static class Event {
        public String dialogTag;
        public EventType type;

        public Event(String dialogTag, EventType type) {
            this.dialogTag = dialogTag;
            this.type = type;
        }
    }

    public static BaseAlertDialog newInstance(String title, String message, int resIdView, String positiveText, String negativeText, String neutralText, boolean autoDismiss) {
        BaseAlertDialog baseAlertDialog = new BaseAlertDialog();
        Bundle bundle = new Bundle();
        bundle.putString(TAG_TITLE, title);
        bundle.putString(TAG_MESSAGE, message);
        bundle.putString(TAG_POS_TEXT, positiveText);
        bundle.putString(TAG_NEG_TEXT, negativeText);
        bundle.putString(TAG_NEUTRAL_BUTTON, neutralText);
        bundle.putInt(TAG_RES_ID_VIEW, resIdView);
        bundle.putBoolean(TAG_AUTO_DISMISS, autoDismiss);
        baseAlertDialog.setArguments(bundle);
        return baseAlertDialog;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.viewModel = (SharedViewModel) new ViewModelProvider(getActivity()).get(SharedViewModel.class);
    }

    @Override // androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Bundle arguments = getArguments();
        String string = arguments.getString(TAG_TITLE);
        String string2 = arguments.getString(TAG_MESSAGE);
        String string3 = arguments.getString(TAG_POS_TEXT);
        String string4 = arguments.getString(TAG_NEG_TEXT);
        String string5 = arguments.getString(TAG_NEUTRAL_BUTTON);
        int i = arguments.getInt(TAG_RES_ID_VIEW);
        return buildDialog(string, string2, i != 0 ? LayoutInflater.from(getActivity()).inflate(i, (ViewGroup) null) : null, string3, string4, string5, arguments.getBoolean(TAG_AUTO_DISMISS));
    }

    private Event makeEvent(EventType type) {
        return new Event(getTag(), type);
    }

    protected AlertDialog buildDialog(String title, String message, View view, String positiveText, String negativeText, String neutralText, final boolean autoDismiss) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        if (title != null) {
            builder.setTitle(title);
        }
        if (message != null) {
            builder.setMessage(message);
        }
        if (view != null) {
            builder.setView(view);
        }
        if (positiveText != null) {
            builder.setPositiveButton(positiveText, (DialogInterface.OnClickListener) null);
        }
        if (negativeText != null) {
            builder.setNegativeButton(negativeText, (DialogInterface.OnClickListener) null);
        }
        if (neutralText != null) {
            builder.setNeutralButton(neutralText, (DialogInterface.OnClickListener) null);
        }
        final AlertDialog create = builder.create();
        create.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.tachibana.downloader.ui.BaseAlertDialog$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                BaseAlertDialog.this.lambda$buildDialog$3(create, autoDismiss, dialogInterface);
            }
        });
        return create;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildDialog$3(AlertDialog alertDialog, final boolean z, DialogInterface dialogInterface) {
        Button button = alertDialog.getButton(-1);
        Button button2 = alertDialog.getButton(-2);
        Button button3 = alertDialog.getButton(-3);
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.BaseAlertDialog$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    BaseAlertDialog.this.lambda$buildDialog$0(z, view);
                }
            });
        }
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.BaseAlertDialog$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    BaseAlertDialog.this.lambda$buildDialog$1(z, view);
                }
            });
        }
        if (button3 != null) {
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.BaseAlertDialog$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    BaseAlertDialog.this.lambda$buildDialog$2(z, view);
                }
            });
        }
        this.viewModel.sendEvent(makeEvent(EventType.DIALOG_SHOWN));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildDialog$0(boolean z, View view) {
        this.viewModel.sendEvent(makeEvent(EventType.POSITIVE_BUTTON_CLICKED));
        if (z) {
            dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildDialog$1(boolean z, View view) {
        this.viewModel.sendEvent(makeEvent(EventType.NEGATIVE_BUTTON_CLICKED));
        if (z) {
            dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buildDialog$2(boolean z, View view) {
        this.viewModel.sendEvent(makeEvent(EventType.NEUTRAL_BUTTON_CLICKED));
        if (z) {
            dismiss();
        }
    }
}
