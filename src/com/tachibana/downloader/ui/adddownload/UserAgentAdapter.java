package com.tachibana.downloader.ui.adddownload;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.entity.UserAgent;

/* loaded from: classes3.dex */
public class UserAgentAdapter extends ArrayAdapter<UserAgent> {
    private final DeleteListener deleteListener;

    public interface DeleteListener {
        void onDelete(UserAgent userAgent);
    }

    public UserAgentAdapter(Context context, DeleteListener deleteListener) {
        super(context, R.layout.spinner_user_agent_item);
        this.deleteListener = deleteListener;
    }

    @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
    public View getDropDownView(int position, View view, ViewGroup parent) {
        if (view == null) {
            view = ((LayoutInflater) getContext().getSystemService("layout_inflater")).inflate(R.layout.spinner_user_agent_item, parent, false);
        }
        final UserAgent item = getItem(position);
        if (item != null) {
            ((TextView) view.findViewById(android.R.id.text1)).setText(item.userAgent);
        }
        ImageView imageView = (ImageView) view.findViewById(R.id.delete);
        if (item != null && !item.readOnly) {
            imageView.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.adddownload.UserAgentAdapter$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    UserAgentAdapter.this.lambda$getDropDownView$0(item, view2);
                }
            });
            return view;
        }
        imageView.setVisibility(8);
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$getDropDownView$0(UserAgent userAgent, View view) {
        DeleteListener deleteListener = this.deleteListener;
        if (deleteListener != null) {
            deleteListener.onDelete(userAgent);
        }
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null) {
            view = ((LayoutInflater) getContext().getSystemService("layout_inflater")).inflate(R.layout.spinner_user_agent_view, parent, false);
        }
        UserAgent item = getItem(position);
        if (item != null) {
            ((TextView) view.findViewById(android.R.id.text1)).setText(item.userAgent);
        }
        return view;
    }
}
