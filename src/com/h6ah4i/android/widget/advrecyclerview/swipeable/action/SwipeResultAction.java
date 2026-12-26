package com.h6ah4i.android.widget.advrecyclerview.swipeable.action;

/* loaded from: classes3.dex */
public abstract class SwipeResultAction {
    private final int mResultAction;

    protected void onCleanUp() {
    }

    protected void onPerformAction() {
    }

    protected void onSlideAnimationEnd() {
    }

    protected SwipeResultAction(int i) {
        this.mResultAction = i;
    }

    public int getResultActionType() {
        return this.mResultAction;
    }

    public final void performAction() {
        onPerformAction();
    }

    public final void slideAnimationEnd() {
        onSlideAnimationEnd();
        onCleanUp();
    }
}
