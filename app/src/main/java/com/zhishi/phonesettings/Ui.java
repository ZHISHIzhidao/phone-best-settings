package com.zhishi.phonesettings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 纯代码 UI 工具：颜色、圆角背景、文本与控件工厂。 */
public final class Ui {
    public static final int BG = 0xFF0B1020;
    public static final int BG_TOP = 0xFF101A33;
    public static final int SURFACE = 0xFF151C2E;
    public static final int SURFACE_2 = 0xFF1E2740;
    public static final int STROKE = 0x1AFFFFFF;
    public static final int TEXT = 0xFFF2F5FA;
    public static final int TEXT_2 = 0xFF9AA6BF;
    public static final int TEXT_3 = 0xFF6C7A96;
    public static final int ACCENT = 0xFF22D3EE;
    public static final int ACCENT_2 = 0xFF8B5CF6;
    public static final int GOOD = 0xFF34D399;
    public static final int WARN = 0xFFFBBF24;
    public static final int DANGER = 0xFFF87171;
    public static final int LEVEL1 = 0xFFFF5A6E;
    public static final int LEVEL2 = 0xFF22D3EE;
    public static final int LEVEL3 = 0xFFA78BFA;

    private Ui() {}

    public static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static Drawable round(int fill, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable roundStroke(int fill, float radiusDp, int strokeColor, float strokeDp, Context c) {
        GradientDrawable g = (GradientDrawable) round(fill, radiusDp, c);
        g.setStroke(Math.max(1, dp(c, strokeDp)), strokeColor);
        return g;
    }

    public static GradientDrawable gradient(int[] colors, GradientDrawable.Orientation o, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable(o, colors);
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static Drawable ripple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), content, null);
    }

    public static TextView tv(Context c, CharSequence text, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setLineSpacing(dp(c, 3), 1.0f);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    public static TextView bold(Context c, CharSequence text, float sp, int color) {
        TextView t = tv(c, text, sp, color, true);
        t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return t;
    }

    public static TextView badge(Context c, CharSequence text, int textColor, int bgColor) {
        TextView t = tv(c, text, 10.5f, textColor, true);
        t.setPadding(dp(c, 8), dp(c, 3), dp(c, 8), dp(c, 3));
        t.setBackground(round(bgColor, 6, c));
        return t;
    }

    /** 胶囊标签（品牌 OS 标签、简介标签等）。 */
    public static TextView pill(Context c, CharSequence text, int textColor, int bgColor) {
        TextView t = tv(c, text, 12f, textColor, true);
        t.setPadding(dp(c, 10), dp(c, 5), dp(c, 10), dp(c, 5));
        t.setBackground(round(bgColor, 100, c));
        return t;
    }

    /** 可点击的胶囊筛选按钮。 */
    public static TextView chip(Context c, CharSequence text, boolean active) {
        TextView t = tv(c, text, 13f, active ? 0xFF06131F : TEXT_2, active);
        t.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
        t.setGravity(Gravity.CENTER);
        Drawable bg = active
                ? gradient(new int[]{0xFF22D3EE, 0xFF60A5FA}, GradientDrawable.Orientation.LEFT_RIGHT, 100, c)
                : roundStroke(0xFF172036, 100, STROKE, 1, c);
        t.setBackground(ripple(bg));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    /** 圆角按钮：primary = 渐变实心；ghost = 描边；small 用于卡片内操作。 */
    public static TextView button(Context c, CharSequence text, int style) {
        TextView t = tv(c, text, style == 2 ? 12.5f : 14.5f, TEXT, true);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        int ph = dp(c, style == 2 ? 12 : 18);
        int pv = dp(c, style == 2 ? 7 : 12);
        t.setPadding(ph, pv, ph, pv);
        if (style == 1) { // primary
            t.setBackground(ripple(gradient(new int[]{0xFF22D3EE, 0xFF6366F1}, GradientDrawable.Orientation.LEFT_RIGHT, 14, c)));
            t.setTextColor(0xFF04121D);
            t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        } else if (style == 3) { // danger ghost
            t.setBackground(ripple(roundStroke(0x1AF87171, 12, 0x40F87171, 1, c)));
            t.setTextColor(DANGER);
        } else if (style == 4) { // accent ghost
            t.setBackground(ripple(roundStroke(0x1A22D3EE, 12, 0x4022D3EE, 1, c)));
            t.setTextColor(ACCENT);
        } else { // ghost
            t.setBackground(ripple(roundStroke(SURFACE_2, 12, STROKE, 1, c)));
            t.setTextColor(TEXT);
        }
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    public static EditText search(Context c, String hint) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(TEXT_3);
        e.setTextColor(TEXT);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        e.setBackground(roundStroke(0xFF131B2E, 14, STROKE, 1, c));
        e.setPadding(dp(c, 16), dp(c, 13), dp(c, 16), dp(c, 13));
        e.setCompoundDrawablePadding(dp(c, 8));
        return e;
    }

    public static View hline(Context c) {
        final int h = Math.max(1, dp(c, 1));
        // 普通 View 在 WRAP_CONTENT 下默认会按 AT_MOST 撑满父容器剩余高度；
        // 分隔线必须固定为自己声明的 1dp，否则会把下方内容挤出屏幕。
        View v = new View(c) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int w = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec);
                int mode = MeasureSpec.getMode(heightMeasureSpec);
                int size = MeasureSpec.getSize(heightMeasureSpec);
                int measuredH = (mode == MeasureSpec.EXACTLY) ? size : Math.min(h, size);
                if (mode == MeasureSpec.UNSPECIFIED) measuredH = h;
                setMeasuredDimension(w, measuredH);
            }
        };
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
        v.setLayoutParams(lp);
        v.setMinimumHeight(h);
        v.setBackgroundColor(STROKE);
        return v;
    }

    public static View space(Context c, float dp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, dp)));
        return v;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    public static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams wrapWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static void margins(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) lp).setMargins(l, t, r, b);
        } else if (lp instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) lp).setMargins(l, t, r, b);
        }
    }

    public static int alpha(int color, float a) {
        int A = Math.round(255 * a);
        return (A << 24) | (color & 0xFFFFFF);
    }

    public static int mix(int c1, int c2, float t) {
        int r = (int) (Color.red(c1) * (1 - t) + Color.red(c2) * t);
        int g = (int) (Color.green(c1) * (1 - t) + Color.green(c2) * t);
        int b = (int) (Color.blue(c1) * (1 - t) + Color.blue(c2) * t);
        return Color.rgb(r, g, b);
    }
}
