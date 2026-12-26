package com.tachibana.downloader.ui.customview;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.motion.widget.Key;
import com.tachibana.downloader.R;

/* loaded from: classes3.dex */
public class ExpansionHeader extends FrameLayout {
    private static final String TAG_EXPANDED = "expanded";
    private static final String TAG_SUPER = "super";
    private static final int animationDuration = 300;
    private static final float rotationCollapsed = 0.0f;
    private static final float rotationExpanded = 180.0f;
    private ImageView arrow;
    private boolean expanded;
    private TextView textView;

    public ExpansionHeader(Context context) {
        super(context);
        this.expanded = false;
        init(context, null);
    }

    public ExpansionHeader(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.expanded = false;
        init(context, attrs);
    }

    public ExpansionHeader(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.expanded = false;
        init(context, attrs);
    }

    public void toggleExpand() {
        setExpanded(!this.expanded, true);
    }

    public void setExpanded(boolean expanded) {
        setExpanded(expanded, true);
    }

    public void setText(CharSequence charSequence) {
        this.textView.setText(charSequence);
    }

    public void setText(int resId) {
        this.textView.setText(resId);
    }

    public void setExpanded(boolean expanded, boolean animation) {
        this.expanded = expanded;
        ImageView imageView = this.arrow;
        if (imageView == null) {
            return;
        }
        if (expanded) {
            if (animation) {
                createRotateAnimator(imageView, 0.0f, rotationExpanded).start();
                return;
            } else {
                imageView.setRotation(rotationExpanded);
                return;
            }
        }
        if (animation) {
            createRotateAnimator(imageView, rotationExpanded, 0.0f).start();
        } else {
            imageView.setRotation(0.0f);
        }
    }

    private ObjectAnimator createRotateAnimator(View target, float from, float to) {
        ObjectAnimator ofFloat = ObjectAnimator.ofFloat(target, Key.ROTATION, from, to);
        ofFloat.setDuration(300L);
        ofFloat.setInterpolator(new LinearInterpolator());
        return ofFloat;
    }

    /* JADX WARN: Removed duplicated region for block: B:11:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:8:0x004f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void init(Context context, AttributeSet attrs) {
        TypedArray typedArray = null;
        boolean z = false;
        int i = -1;
        String str = null;
        if (attrs != null) {
            typedArray = context.obtainStyledAttributes(attrs, R.styleable.ExpansionHeader);
            if (typedArray != null) {
                z = typedArray.getBoolean(0, false);
                str = typedArray.getString(1);
                i = typedArray.getResourceId(2, -1);
            }
        }
        inflate(context, R.layout.expansion_header, this);
        this.textView = (TextView) findViewById(R.id._expansion_header_text);
        this.arrow = (ImageView) findViewById(R.id._expansion_header_arrow);
        this.textView.setText(str);
        setTextAppearance(context, i);
        setExpanded(z, false);
        if (typedArray != null) {
            typedArray.recycle();
        }
    }

    private void setTextAppearance(Context context, int resId) {
        if (resId == -1) {
            return;
        }
        if (Build.VERSION.SDK_INT < 23) {
            this.textView.setTextAppearance(context, resId);
        } else {
            this.textView.setTextAppearance(resId);
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(TAG_SUPER, super.onSaveInstanceState());
        bundle.putBoolean(TAG_EXPANDED, this.expanded);
        return bundle;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            Bundle bundle = (Bundle) state;
            setExpanded(bundle.getBoolean(TAG_EXPANDED), false);
            super.onRestoreInstanceState(bundle.getParcelable(TAG_SUPER));
            return;
        }
        super.onRestoreInstanceState(state);
    }
}
