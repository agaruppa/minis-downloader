package com.tachibana.downloader.ui.settings;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Фирменный выдвижной лист снизу (Minis Bottom Sheet) для Minis Downloader.
 */
final class MinisDmSheet {

    private MinisDmSheet() {
    }

    static Dialog create(Context ctx, MinisDmTheme theme, String title, View body) {
        Dialog d = new Dialog(ctx);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(theme.topSheetBg(ctx));
        root.setPadding(MinisDmTheme.dp(ctx, 18), MinisDmTheme.dp(ctx, 10),
                MinisDmTheme.dp(ctx, 18), MinisDmTheme.dp(ctx, 20));

        View handle = new View(ctx);
        handle.setBackground(theme.rounded(ctx, theme.divider, 3));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                MinisDmTheme.dp(ctx, 38), MinisDmTheme.dp(ctx, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = MinisDmTheme.dp(ctx, 14);
        root.addView(handle, hlp);

        if (title != null && title.length() > 0) {
            TextView tv = new TextView(ctx);
            tv.setText(title);
            tv.setTextSize(18f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setTextColor(theme.textPrimary);
            tv.setPadding(MinisDmTheme.dp(ctx, 4), 0, MinisDmTheme.dp(ctx, 4), MinisDmTheme.dp(ctx, 12));
            root.addView(tv);
        }

        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        d.setContentView(root);
        d.setCanceledOnTouchOutside(true);

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0));
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.gravity = Gravity.BOTTOM;
            w.setAttributes(lp);
            w.setDimAmount(0.55f);
        }
        return d;
    }
}
