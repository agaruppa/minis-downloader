package com.tachibana.downloader.ui;

import android.app.Dialog;
import android.content.ClipData;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.utils.Utils;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import java.util.ArrayList;

/* loaded from: classes3.dex */
public class ClipboardDialog extends DialogFragment {
    private static final String TAG = "ClipboardDialog";
    private AppCompatActivity activity;
    private ArrayAdapter<CharSequence> adapter;
    private SharedViewModel viewModel;

    public static class SharedViewModel extends ViewModel {
        private final PublishSubject<Item> selectedItemSubject = PublishSubject.create();

        public Observable<Item> observeSelectedItem() {
            return this.selectedItemSubject;
        }

        public void sendSelectedItem(Item item) {
            this.selectedItemSubject.onNext(item);
        }
    }

    public class Item {
        public String dialogTag;
        public String str;

        public Item(String dialogTag, String str) {
            this.dialogTag = dialogTag;
            this.str = str;
        }
    }

    public static ClipboardDialog newInstance() {
        ClipboardDialog clipboardDialog = new ClipboardDialog();
        clipboardDialog.setArguments(new Bundle());
        return clipboardDialog;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity) {
            this.activity = (AppCompatActivity) context;
        }
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.viewModel = (SharedViewModel) new ViewModelProvider(getActivity()).get(SharedViewModel.class);
    }

    @Override // androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (this.activity == null) {
            this.activity = (AppCompatActivity) getActivity();
        }
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(this.activity).setTitle(R.string.clipboard).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.tachibana.downloader.ui.ClipboardDialog$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        ArrayList<CharSequence> clipboardText = getClipboardText();
        ArrayAdapter<CharSequence> arrayAdapter = new ArrayAdapter<>(this.activity, R.layout.item_clipboard_list);
        this.adapter = arrayAdapter;
        arrayAdapter.addAll(clipboardText);
        negativeButton.setAdapter(this.adapter, new DialogInterface.OnClickListener() { // from class: com.tachibana.downloader.ui.ClipboardDialog$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ClipboardDialog.this.lambda$onCreateDialog$1(dialogInterface, i);
            }
        });
        return negativeButton.create();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreateDialog$1(DialogInterface dialogInterface, int i) {
        CharSequence item = this.adapter.getItem(i);
        if (item != null) {
            this.viewModel.sendSelectedItem(new Item(getTag(), item.toString()));
        }
    }

    private ArrayList<CharSequence> getClipboardText() {
        ArrayList<CharSequence> arrayList = new ArrayList<>();
        ClipData clipData = Utils.getClipData(this.activity.getApplicationContext());
        if (clipData != null) {
            for (int i = 0; i < clipData.getItemCount(); i++) {
                CharSequence text = clipData.getItemAt(i).getText();
                if (text != null) {
                    arrayList.add(text);
                }
            }
        }
        return arrayList;
    }
}
