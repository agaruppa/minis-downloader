package com.google.android.material.carousel;

import android.content.Context;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.R;
import com.google.android.material.carousel.KeylineState;

/* loaded from: classes.dex */
public final class MultiBrowseCarouselStrategy extends CarouselStrategy {
    private static final float MEDIUM_SIZE_PERCENTAGE_DELTA = 0.25f;
    private final boolean forceCompactArrangement;

    public MultiBrowseCarouselStrategy() {
        this(false);
    }

    public MultiBrowseCarouselStrategy(boolean z) {
        this.forceCompactArrangement = z;
    }

    private float getExtraSmallSize(Context context) {
        return context.getResources().getDimension(R.dimen.m3_carousel_gone_size);
    }

    private float getSmallSize(Context context) {
        return context.getResources().getDimension(R.dimen.m3_carousel_small_item_size);
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x00b7  */
    /* JADX WARN: Removed duplicated region for block: B:15:0x00bb  */
    /* JADX WARN: Removed duplicated region for block: B:7:0x00ac  */
    /* JADX WARN: Removed duplicated region for block: B:9:0x00b1  */
    @Override // com.google.android.material.carousel.CarouselStrategy
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    KeylineState onFirstChildMeasuredWithMargins(Carousel carousel, View view) {
        int i;
        float f;
        int i2;
        RecyclerView.LayoutParams layoutParams = (RecyclerView.LayoutParams) view.getLayoutParams();
        float f2 = layoutParams.leftMargin + layoutParams.rightMargin;
        float smallSize = getSmallSize(view.getContext()) + f2;
        float extraSmallSize = getExtraSmallSize(view.getContext()) + f2;
        float containerWidth = carousel.getContainerWidth();
        float f3 = containerWidth - smallSize;
        float measuredWidth = view.getMeasuredWidth() + f2;
        char c = 1;
        if (f3 <= smallSize) {
            f = 0.0f;
            i2 = 0;
        } else {
            if (measuredWidth < f3) {
                float f4 = (smallSize * MEDIUM_SIZE_PERCENTAGE_DELTA) + smallSize;
                float f5 = containerWidth - ((measuredWidth - (MEDIUM_SIZE_PERCENTAGE_DELTA * measuredWidth)) + smallSize);
                float f6 = containerWidth - (f4 + smallSize);
                int round = Math.round(((f5 + f6) / 2.0f) / measuredWidth);
                float f7 = round;
                float f8 = measuredWidth * f7;
                float f9 = f8 < f5 ? f5 / f7 : f8 > f6 ? f6 / f7 : measuredWidth;
                int round2 = Math.round(f3 / measuredWidth);
                float f10 = f3 / round2;
                if (Math.abs(measuredWidth - f9) > Math.abs(measuredWidth - f10) || this.forceCompactArrangement) {
                    containerWidth = f10;
                    i = round2;
                    f = 0.0f;
                    i2 = 1;
                    c = 0;
                } else {
                    f = (containerWidth - (f7 * f9)) - smallSize;
                    containerWidth = f9;
                    i = round;
                    i2 = 1;
                }
                float f11 = extraSmallSize / 2.0f;
                float f12 = 0.0f - f11;
                float f13 = containerWidth / 2.0f;
                float f14 = f13 + 0.0f;
                float max = (Math.max(0, i - 1) * containerWidth) + f14;
                float f15 = f13 + max;
                if (c > 0) {
                    max = (f / 2.0f) + f15;
                }
                if (c > 0) {
                    f15 = max + (f / 2.0f);
                }
                float f16 = i2 <= 0 ? f15 + (smallSize / 2.0f) : max;
                float containerWidth2 = carousel.getContainerWidth() + f11;
                float childMaskPercentage = getChildMaskPercentage(extraSmallSize, containerWidth, f2);
                return new KeylineState.Builder(containerWidth).addKeyline(f12, childMaskPercentage, extraSmallSize).addKeylineRange(f14, 0.0f, containerWidth, i, true).addKeyline(max, getChildMaskPercentage(f, containerWidth, f2), f).addKeylineRange(f16, getChildMaskPercentage(smallSize, containerWidth, f2), smallSize, i2).addKeyline(containerWidth2, childMaskPercentage, extraSmallSize).build();
            }
            containerWidth = f3;
            f = 0.0f;
            i2 = 1;
        }
        c = 0;
        i = 1;
        float f112 = extraSmallSize / 2.0f;
        float f122 = 0.0f - f112;
        float f132 = containerWidth / 2.0f;
        float f142 = f132 + 0.0f;
        float max2 = (Math.max(0, i - 1) * containerWidth) + f142;
        float f152 = f132 + max2;
        if (c > 0) {
        }
        if (c > 0) {
        }
        if (i2 <= 0) {
        }
        float containerWidth22 = carousel.getContainerWidth() + f112;
        float childMaskPercentage2 = getChildMaskPercentage(extraSmallSize, containerWidth, f2);
        return new KeylineState.Builder(containerWidth).addKeyline(f122, childMaskPercentage2, extraSmallSize).addKeylineRange(f142, 0.0f, containerWidth, i, true).addKeyline(max2, getChildMaskPercentage(f, containerWidth, f2), f).addKeylineRange(f16, getChildMaskPercentage(smallSize, containerWidth, f2), smallSize, i2).addKeyline(containerWidth22, childMaskPercentage2, extraSmallSize).build();
    }
}
