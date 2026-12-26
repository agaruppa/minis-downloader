package com.tachibana.downloader.ui.settings;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;

import com.tachibana.downloader.R;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;

/**
 * Единая дизайн-система Minis App Suite для Minis Downloader (DM).
 */
final class MinisDmTheme {

    final boolean dark;
    final boolean amoled;
    final int bg;
    final int card;
    final int cardAlt;
    final int pill;
    final int divider;
    final int textPrimary;
    final int textSecondary;
    final int accent;
    final int accentSoft;
    final int onAccent;
    final int ok;
    final int danger;

    private MinisDmTheme(boolean dark, boolean amoled) {
        this.dark = dark;
        this.amoled = amoled;
        if (dark) {
            bg = amoled ? 0xFF090B0F : 0xFF0F1117;
            card = amoled ? 0xFF141720 : 0xFF1A1D26;
            cardAlt = 0xFF232734;
            pill = 0xFF262B3A;
            divider = 0x26FFFFFF;
            textPrimary = 0xFFF3F5FA;
            textSecondary = 0xFF9EA6B8;
            accent = 0xFF7CA8FF;
            accentSoft = 0x2B7CA8FF;
            onAccent = 0xFF0A1426;
            ok = 0xFF5AD291;
            danger = 0xFFFF6B6B;
        } else {
            bg = 0xFFF4F6FA;
            card = 0xFFFFFFFF;
            cardAlt = 0xFFECEFF6;
            pill = 0xFFE6EAF3;
            divider = 0x1A0F172A;
            textPrimary = 0xFF141824;
            textSecondary = 0xFF5D667A;
            accent = 0xFF2B6DF5;
            accentSoft = 0x1F2B6DF5;
            onAccent = 0xFFFFFFFF;
            ok = 0xFF1D9E5B;
            danger = 0xFFD93025;
        }
    }

    static MinisDmTheme resolve(Context ctx) {
        SettingsRepository pref = RepositoryHelper.getSettingsRepository(ctx.getApplicationContext());
        int th = pref.theme();
        int thDark = Integer.parseInt(ctx.getString(R.string.pref_theme_dark_value));
        int thBlack = Integer.parseInt(ctx.getString(R.string.pref_theme_black_value));
        int thLight = Integer.parseInt(ctx.getString(R.string.pref_theme_light_value));
        if (th == thBlack) {
            return new MinisDmTheme(true, true);
        }
        if (th == thDark) {
            return new MinisDmTheme(true, false);
        }
        if (th == thLight) {
            return new MinisDmTheme(false, false);
        }
        int night = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return new MinisDmTheme(night == Configuration.UI_MODE_NIGHT_YES, false);
    }

    void applyWindow(Activity act) {
        Window w = act.getWindow();
        if (w == null) return;
        w.getDecorView().setBackgroundColor(bg);
        if (Build.VERSION.SDK_INT >= 21) {
            w.setStatusBarColor(bg);
            w.setNavigationBarColor(bg);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            int flags = w.getDecorView().getSystemUiVisibility();
            if (dark) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            w.getDecorView().setSystemUiVisibility(flags);
        }
    }

    static void applyEdgePadding(final View target, final int extraTopDp, final int extraBottomDp,
                                 final boolean addTop, final boolean addBottom) {
        if (Build.VERSION.SDK_INT < 20) return;
        final int padL = target.getPaddingLeft();
        final int padR = target.getPaddingRight();
        final int baseT = dp(target.getContext(), extraTopDp);
        final int baseB = dp(target.getContext(), extraBottomDp);
        target.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int top = addTop ? insets.getSystemWindowInsetTop() : 0;
                int bot = addBottom ? insets.getSystemWindowInsetBottom() : 0;
                v.setPadding(padL, baseT + top, padR, baseB + bot);
                return insets;
            }
        });
        target.requestApplyInsets();
    }

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    GradientDrawable rounded(Context ctx, int fillColor, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(ctx, radiusDp));
        return gd;
    }

    GradientDrawable topSheetBg(Context ctx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(card);
        float r = dp(ctx, 26);
        gd.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        return gd;
    }

    static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
