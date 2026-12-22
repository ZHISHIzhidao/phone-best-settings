package com.zhishi.phonesettings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String REPO_URL = "https://github.com/ZHISHIzhidao/phone-best-settings";
    private static final String[] CAT_ORDER = {"性能", "游戏", "续航", "显示", "网络", "隐私", "电池健康", "相机", "音频", "平板"};

    private Data data;
    private FrameLayout root;
    private Data.Detected detected;
    private final Deque<Entry> stack = new ArrayDeque<>();

    private static class Entry {
        String page;
        String arg;
    }

    // 页面状态
    private String deviceCat = "全部";
    private String libCat = "全部";
    private String libQuery = "";
    private String modelsBrandId = null;
    private String modelsQuery = "";
    private String modelsFilter = "全部";

    // 机型页动态视图引用
    private LinearLayout modelsResults;
    private final List<TextView> modelChips = new ArrayList<>();
    private final List<String> modelChipNames = Arrays.asList("全部", "手机", "平板");

    // 设置库动态视图引用
    private LinearLayout libChipsRow;
    private LinearLayout libResults;
    private final List<TextView> libChips = new ArrayList<>();
    private final List<String> libChipNames = new ArrayList<>();

    // 设备页动态视图引用
    private TextView deviceProgressLabel;
    private TextView deviceProgressPercent;
    private ProgressBarView deviceProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Ui.BG_TOP);
        w.setNavigationBarColor(Ui.BG);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

        data = new Data(this);
        detected = data.detect();

        root = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Ui.BG_TOP, Ui.BG, Ui.BG});
        root.setBackground(bg);
        setContentView(root);

        Entry e = new Entry();
        e.page = "home";
        stack.push(e);
        render();
    }

    private int dp(float v) {
        return Ui.dp(this, v);
    }

    private void toast(String msg) {
        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
    }

    private void go(String page, String arg) {
        Entry e = new Entry();
        e.page = page;
        e.arg = arg;
        stack.push(e);
        render();
    }

    @Override
    public void onBackPressed() {
        if (stack.size() > 1) {
            stack.pop();
            render();
        } else {
            super.onBackPressed();
        }
    }

    private void render() {
        root.removeAllViews();
        deviceProgressLabel = null;
        deviceProgressPercent = null;
        deviceProgressBar = null;
        modelsResults = null;
        libResults = null;
        libChipsRow = null;
        modelChips.clear();
        libChips.clear();
        Entry cur = stack.peek();
        View page;
        if ("brands".equals(cur.page)) page = buildBrandsPage();
        else if ("models".equals(cur.page)) page = buildModelsPage(cur.arg);
        else if ("device".equals(cur.page)) page = buildDevicePage();
        else if ("library".equals(cur.page)) page = buildLibraryPage();
        else if ("about".equals(cur.page)) page = buildAboutPage();
        else page = buildHomePage();
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // ============================================================ 通用容器 / 头部

    private ScrollView scrollWrap(View content) {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setClipToPadding(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(content);
        return sv;
    }

    private LinearLayout column() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(8), dp(16), dp(44));
        return col;
    }

    private View withToolbar(String title, String subtitle, View body) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(8), dp(16), dp(8));

        TextView back = Ui.tv(this, "‹", 32f, Ui.TEXT, false);
        back.setGravity(Gravity.CENTER);
        back.setPadding(0, 0, 0, dp(6));
        back.setBackground(Ui.ripple(Ui.round(0x16FFFFFF, 100, this)));
        back.setClickable(true);
        back.setFocusable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = Ui.bold(this, title, 18f, Ui.TEXT);
        t1.setSingleLine(true);
        t1.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(t1);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView t2 = Ui.tv(this, subtitle, 12f, Ui.TEXT_2, false);
            t2.setSingleLine(true);
            t2.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp = Ui.wrapWrap();
            lp.topMargin = dp(3);
            titles.addView(t2, lp);
        }
        bar.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        wrap.addView(bar, Ui.matchWrap());
        wrap.addView(Ui.hline(this), Ui.matchWrap());

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        wrap.addView(body, blp);
        return wrap;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        c.setBackground(Ui.roundStroke(Ui.SURFACE, 20, Ui.STROKE, 1, this));
        c.setLayoutParams(Ui.matchWrap());
        return c;
    }

    private TextView sectionTitle(String text) {
        TextView t = Ui.bold(this, text, 15.5f, Ui.TEXT);
        LinearLayout.LayoutParams lp = Ui.wrapWrap();
        lp.topMargin = dp(20);
        lp.bottomMargin = dp(10);
        t.setLayoutParams(lp);
        return t;
    }

    private HorizontalScrollView hscroll(View inner) {
        HorizontalScrollView h = new HorizontalScrollView(this);
        h.setHorizontalScrollBarEnabled(false);
        h.setOverScrollMode(View.OVER_SCROLL_NEVER);
        h.setClipToPadding(false);
        h.addView(inner);
        return h;
    }

    private void copyText(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("phone-best-settings", text));
            toast("已复制" + label);
        } catch (Exception e) {
            toast("复制失败，请手动长按选择复制");
        }
    }

    private String actionFor(String key) {
        if (key == null) return null;
        switch (key) {
            case "dev": return Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS;
            case "display": return Settings.ACTION_DISPLAY_SETTINGS;
            case "battery": return Settings.ACTION_BATTERY_SAVER_SETTINGS;
            case "wifi": return Settings.ACTION_WIFI_SETTINGS;
            case "network": return Settings.ACTION_WIRELESS_SETTINGS;
            case "privacy": return Settings.ACTION_PRIVACY_SETTINGS;
            case "security": return Settings.ACTION_SECURITY_SETTINGS;
            case "location": return Settings.ACTION_LOCATION_SOURCE_SETTINGS;
            case "apps": return Settings.ACTION_APPLICATION_SETTINGS;
            case "storage": return Settings.ACTION_INTERNAL_STORAGE_SETTINGS;
            case "sound": return Settings.ACTION_SOUND_SETTINGS;
            case "settings": return Settings.ACTION_SETTINGS;
            default: return null;
        }
    }

    private void openSettings(String key, String search) {
        String action = actionFor(key);
        if (action == null) action = Settings.ACTION_SETTINGS;
        boolean ok = true;
        try {
            Intent i = new Intent(action);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            ok = false;
            try {
                Intent i = new Intent(Settings.ACTION_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception ignored) {
                ok = false;
            }
        }
        if (!ok) {
            toast("无法打开系统设置，请手动打开「设置」");
            return;
        }
        String msg;
        if ("dev".equals(key)) {
            msg = "已尝试打开开发者选项；若不可用，请先到「关于手机」连点版本号 7 次";
        } else if (search != null && !search.isEmpty()) {
            msg = "已打开设置，可在顶部搜索「" + search + "」快速定位";
        } else {
            msg = "已打开设置";
        }
        toast(msg);
    }

    private int[] progressOf(Data.Device d) {
        List<Data.Item> items = data.itemsFor(d);
        int done = 0;
        if (d != null) {
            Data.Profile p = d.profile(data.profiles);
            if (p != null) {
                for (Data.Item it : items) {
                    if (data.isChecked(p.id, it.id)) done++;
                }
            }
        }
        return new int[]{done, items.size()};
    }

    /** 顶部渐变进度条。 */
    private class ProgressBarView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float progress = 0f;
        private Shader shader;

        ProgressBarView() {
            super(MainActivity.this);
        }

        void setProgress(float p) {
            progress = Math.max(0f, Math.min(1f, p));
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w > 0) {
                shader = new LinearGradient(0, 0, w, 0, 0xFF22D3EE, 0xFF8B5CF6, Shader.TileMode.CLAMP);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float h = getHeight();
            float r = h / 2f;
            paint.setShader(null);
            paint.setColor(0xFF1E2740);
            canvas.drawRoundRect(0, 0, getWidth(), h, r, r, paint);
            if (progress > 0f) {
                float fw = Math.max(h, getWidth() * progress);
                paint.setShader(shader);
                canvas.drawRoundRect(0, 0, fw, h, r, r, paint);
            }
        }
    }

    private ProgressBarView progressBar(float progress) {
        ProgressBarView bar = new ProgressBarView();
        bar.setProgress(progress);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        lp.topMargin = dp(8);
        bar.setLayoutParams(lp);
        return bar;
    }

    // ============================================================ 首页

    private View buildHomePage() {
        LinearLayout col = column();
        col.setPadding(dp(16), dp(14), dp(16), dp(40));

        // Hero
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = Ui.bold(this, "⚡", 26f, 0xFF04121D);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(Ui.gradient(new int[]{0xFF22D3EE, 0xFF8B5CF6}, GradientDrawable.Orientation.TL_BR, 16, this));
        hero.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));

        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams htlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        htlp.leftMargin = dp(13);
        heroText.addView(Ui.bold(this, "手机最强设置", 27f, Ui.TEXT));
        TextView sub = Ui.tv(this, "全机型 · 手机 / 平板 · 一键最优设置清单", 12.5f, Ui.TEXT_2, false);
        LinearLayout.LayoutParams slp = Ui.wrapWrap();
        slp.topMargin = dp(5);
        heroText.addView(sub, slp);
        hero.addView(heroText, htlp);
        col.addView(hero, Ui.matchWrap());

        col.addView(Ui.space(this, 18));

        // 设备卡片
        LinearLayout deviceCard = card();
        final Data.Device d = data.getDevice();
        if (d != null) {
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);
            topRow.addView(Ui.tv(this, "当前设备", 11.5f, Ui.TEXT_2, true));
            View sp = new View(this);
            topRow.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
            topRow.addView(Ui.pill(this, d.profile(data.profiles).name, Ui.ACCENT, Ui.alpha(Ui.ACCENT, 0.14f)));
            deviceCard.addView(topRow, Ui.matchWrap());

            deviceCard.addView(Ui.space(this, 12));

            LinearLayout nameRow = new LinearLayout(this);
            nameRow.setOrientation(LinearLayout.HORIZONTAL);
            nameRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView emoji = Ui.tv(this, d.tablet ? "💻" : "📱", 26f, Ui.TEXT, false);
            nameRow.addView(emoji, Ui.wrapWrap());
            LinearLayout nameCol = new LinearLayout(this);
            nameCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams nclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nclp.leftMargin = dp(11);
            TextView nameTv = Ui.bold(this, d.modelName, 18f, Ui.TEXT);
            nameTv.setMaxLines(2);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            nameCol.addView(nameTv);
            TextView meta = Ui.tv(this, d.brand.name + " · " + (d.tablet ? "平板" : "手机") + (d.custom ? " · 系统自动匹配" : ""), 12.5f, Ui.TEXT_2, false);
            LinearLayout.LayoutParams mlp = Ui.wrapWrap();
            mlp.topMargin = dp(4);
            nameCol.addView(meta, mlp);
            nameRow.addView(nameCol, nclp);
            deviceCard.addView(nameRow, Ui.matchWrap());

            final int[] prog = progressOf(d);
            deviceCard.addView(Ui.space(this, 14));
            LinearLayout progRow = new LinearLayout(this);
            progRow.setOrientation(LinearLayout.HORIZONTAL);
            progRow.setGravity(Gravity.CENTER_VERTICAL);
            progRow.addView(Ui.tv(this, "已设置 " + prog[0] + " / " + prog[1] + " 项", 13f, Ui.TEXT_2, false));
            View sp2 = new View(this);
            progRow.addView(sp2, new LinearLayout.LayoutParams(0, 1, 1f));
            int pct = prog[1] == 0 ? 0 : Math.round(prog[0] * 100f / prog[1]);
            progRow.addView(Ui.bold(this, pct + "%", 13.5f, Ui.GOOD));
            deviceCard.addView(progRow, Ui.matchWrap());
            deviceCard.addView(progressBar(prog[1] == 0 ? 0f : prog[0] * 1f / prog[1]));

            deviceCard.addView(Ui.space(this, 14));
            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView goBtn = Ui.button(this, "继续设置 →", 1);
            goBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deviceCat = "全部";
                    go("device", null);
                }
            });
            btnRow.addView(goBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));
            TextView changeBtn = Ui.button(this, "更换机型", 0);
            LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            cblp.leftMargin = dp(10);
            changeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    go("brands", null);
                }
            });
            btnRow.addView(changeBtn, cblp);
            deviceCard.addView(btnRow, Ui.matchWrap());
        } else {
            deviceCard.addView(Ui.tv(this, "当前设备", 11.5f, Ui.TEXT_2, true));
            LinearLayout.LayoutParams nlp = Ui.wrapWrap();
            nlp.topMargin = dp(8);
            deviceCard.addView(Ui.bold(this, "还没有选择机型", 19f, Ui.TEXT), nlp);
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setPadding(dp(12), dp(11), dp(12), dp(11));
            info.setBackground(Ui.round(0xFF101A2E, 12, this));
            LinearLayout.LayoutParams ilp = Ui.matchWrap();
            ilp.topMargin = dp(12);
            info.setLayoutParams(ilp);
            info.addView(Ui.tv(this, "本机自动识别", 11f, Ui.TEXT_3, true));
            String line1, line2;
            if (detected != null) {
                line1 = detected.brand.name + " · " + detected.raw;
                line2 = "系统：" + detected.brand.os + (detected.exactModel ? " · 已精确命中机型库" : " · 未精确命中型号，将按系统匹配");
            } else {
                line1 = Build.MANUFACTURER + " " + Build.MODEL;
                line2 = "暂未识别到品牌，请手动选择机型（Android " + Build.VERSION.RELEASE + "）";
            }
            TextView l1 = Ui.tv(this, line1, 13.5f, Ui.TEXT, true);
            LinearLayout.LayoutParams l1lp = Ui.wrapWrap();
            l1lp.topMargin = dp(6);
            info.addView(l1, l1lp);
            TextView l2 = Ui.tv(this, line2, 12f, Ui.TEXT_2, false);
            LinearLayout.LayoutParams l2lp = Ui.wrapWrap();
            l2lp.topMargin = dp(4);
            info.addView(l2, l2lp);
            deviceCard.addView(info);

            deviceCard.addView(Ui.space(this, 12));
            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView matchBtn = Ui.button(this, "⚡ 一键匹配我的机型", 1);
            matchBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (detected == null) {
                        toast("未识别到品牌，请手动选择机型");
                        go("brands", null);
                        return;
                    }
                    data.selectDetected(detected);
                    deviceCat = "全部";
                    toast("已匹配：" + detected.brand.name + " · " + detected.brand.os);
                    go("device", null);
                }
            });
            btnRow.addView(matchBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));
            TextView manualBtn = Ui.button(this, "手动选择", 0);
            LinearLayout.LayoutParams mblp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mblp.leftMargin = dp(10);
            manualBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    go("brands", null);
                }
            });
            btnRow.addView(manualBtn, mblp);
            deviceCard.addView(btnRow, Ui.matchWrap());
        }
        col.addView(deviceCard, Ui.matchWrap());

        // 快捷入口
        col.addView(Ui.space(this, 14));
        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        String[][] qs = {{"📚", "设置库", "搜索设置项", "library"}, {"⚙️", "机型库", "19 品牌任选", "brands"}, {"ℹ️", "关于", "来源与声明", "about"}};
        for (int i = 0; i < qs.length; i++) {
            final String page = qs[i][3];
            LinearLayout q = new LinearLayout(this);
            q.setOrientation(LinearLayout.VERTICAL);
            q.setPadding(dp(12), dp(12), dp(12), dp(12));
            q.setBackground(Ui.ripple(Ui.roundStroke(Ui.SURFACE, 16, Ui.STROKE, 1, this)));
            q.setClickable(true);
            q.setFocusable(true);
            q.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if ("library".equals(page)) {
                        libQuery = "";
                        libCat = "全部";
                    }
                    go(page, null);
                }
            });
            q.addView(Ui.tv(this, qs[i][0], 18f, Ui.TEXT, false));
            LinearLayout.LayoutParams qlp = Ui.wrapWrap();
            qlp.topMargin = dp(6);
            q.addView(Ui.bold(this, qs[i][1], 14f, Ui.TEXT), qlp);
            LinearLayout.LayoutParams q2lp = Ui.wrapWrap();
            q2lp.topMargin = dp(3);
            q.addView(Ui.tv(this, qs[i][2], 11f, Ui.TEXT_2, false), q2lp);
            LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) qp.leftMargin = dp(9);
            quick.addView(q, qp);
        }
        col.addView(quick, Ui.matchWrap());

        // 热门品牌
        col.addView(sectionTitle("按品牌选择机型"));
        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < data.brands.size(); i++) {
            final Data.Brand b = data.brands.get(i);
            LinearLayout bc = new LinearLayout(this);
            bc.setOrientation(LinearLayout.VERTICAL);
            bc.setGravity(Gravity.CENTER_HORIZONTAL);
            bc.setPadding(dp(14), dp(11), dp(14), dp(11));
            bc.setBackground(Ui.ripple(Ui.roundStroke(Ui.SURFACE, 14, Ui.STROKE, 1, this)));
            bc.setClickable(true);
            bc.setFocusable(true);
            bc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openModels(b);
                }
            });
            View dot = new View(this);
            dot.setBackground(Ui.round(b.color, 100, this));
            bc.addView(dot, new LinearLayout.LayoutParams(dp(8), dp(8)));
            String shortName = b.name.length() > 6 ? b.name.substring(0, 6) : b.name;
            TextView bn = Ui.bold(this, shortName, 13f, Ui.TEXT);
            LinearLayout.LayoutParams bnlp = Ui.wrapWrap();
            bnlp.topMargin = dp(6);
            bc.addView(bn, bnlp);
            TextView bo = Ui.tv(this, b.os, 10.5f, Ui.TEXT_2, false);
            LinearLayout.LayoutParams bolp = Ui.wrapWrap();
            bolp.topMargin = dp(3);
            bc.addView(bo, bolp);
            LinearLayout.LayoutParams bclp = Ui.wrapWrap();
            bclp.rightMargin = dp(8);
            brandRow.addView(bc, bclp);
        }
        col.addView(hscroll(brandRow), Ui.matchWrap());
        LinearLayout.LayoutParams allLp = Ui.wrapWrap();
        allLp.topMargin = dp(8);
        TextView allBrands = Ui.tv(this, "查看全部 " + data.brands.size() + " 个品牌 ›", 13f, Ui.ACCENT, true);
        allBrands.setPadding(dp(2), dp(6), dp(2), dp(6));
        allBrands.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                go("brands", null);
            }
        });
        col.addView(allBrands, allLp);

        // 统计
        col.addView(Ui.space(this, 18));
        LinearLayout stats = card();
        stats.setOrientation(LinearLayout.HORIZONTAL);
        String[][] st = {{String.valueOf(data.brands.size()), "覆盖品牌"}, {String.valueOf(data.totalModels()), "手机与平板"}, {String.valueOf(data.totalItems()), "设置项"}};
        for (int i = 0; i < st.length; i++) {
            LinearLayout s = new LinearLayout(this);
            s.setOrientation(LinearLayout.VERTICAL);
            s.setGravity(Gravity.CENTER_HORIZONTAL);
            s.addView(Ui.bold(this, st[i][0], 23f, Ui.ACCENT));
            LinearLayout.LayoutParams stlp = Ui.wrapWrap();
            stlp.topMargin = dp(4);
            s.addView(Ui.tv(this, st[i][1], 11.5f, Ui.TEXT_2, false), stlp);
            stats.addView(s, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(stats, Ui.matchWrap());

        // 使用说明
        col.addView(sectionTitle("三步用上最强设置"));
        LinearLayout how = card();
        String[][] steps = {
                {"1", "选择机型", "点「一键匹配」自动识别系统，或从 19 个品牌、783 款手机与平板中手动选择。"},
                {"2", "逐项设置", "清单按「必做 → 推荐 → 进阶」排列；每完成一项勾选一次，进度自动保存。"},
                {"3", "快速定位", "能跳转的直接点「打开设置」；不能跳转的复制路径与搜索词，到设置顶部搜索。"}
        };
        for (int i = 0; i < steps.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = Ui.matchWrap();
            if (i > 0) rlp.topMargin = dp(13);
            TextView num = Ui.bold(this, steps[i][0], 14f, Ui.ACCENT);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.round(Ui.alpha(Ui.ACCENT, 0.14f), 100, this));
            row.addView(num, new LinearLayout.LayoutParams(dp(28), dp(28)));
            LinearLayout txt = new LinearLayout(this);
            txt.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp.leftMargin = dp(11);
            txt.addView(Ui.bold(this, steps[i][1], 14.5f, Ui.TEXT));
            TextView desc = Ui.tv(this, steps[i][2], 12.5f, Ui.TEXT_2, false);
            LinearLayout.LayoutParams dlp = Ui.wrapWrap();
            dlp.topMargin = dp(4);
            txt.addView(desc, dlp);
            row.addView(txt, tlp);
            how.addView(row, rlp);
        }
        col.addView(how, Ui.matchWrap());

        // 声明
        col.addView(Ui.space(this, 16));
        TextView note = Ui.tv(this, "本应用只提供设置建议、路径指引和系统设置页快捷入口，不修改系统、不需要 ROOT、不联网也不收集任何数据。不同系统版本菜单名称可能略有差异，请以设置内搜索为准。", 12f, Ui.TEXT_3, false);
        note.setLineSpacing(dp(4), 1.0f);
        col.addView(note, Ui.matchWrap());

        return scrollWrap(col);
    }

    private void openModels(Data.Brand b) {
        modelsBrandId = b.id;
        modelsQuery = "";
        modelsFilter = "全部";
        go("models", b.id);
    }

    // ============================================================ 品牌页

    private View buildBrandsPage() {
        LinearLayout col = column();
        for (int i = 0; i < data.brands.size(); i++) {
            final Data.Brand b = data.brands.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(14), dp(14), dp(14));
            row.setBackground(Ui.ripple(Ui.roundStroke(Ui.SURFACE, 18, Ui.STROKE, 1, this)));
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openModels(b);
                }
            });

            TextView avatar = Ui.bold(this, b.name.substring(0, 1), 18f, Ui.mix(b.color, 0xFFFFFFFF, 0.45f));
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(Ui.round(Ui.alpha(b.color, 0.22f), 14, this));
            row.addView(avatar, new LinearLayout.LayoutParams(dp(44), dp(44)));

            LinearLayout mid = new LinearLayout(this);
            mid.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mlp.leftMargin = dp(12);
            mid.addView(Ui.bold(this, b.name, 16.5f, Ui.TEXT));

            LinearLayout subRow = new LinearLayout(this);
            subRow.setOrientation(LinearLayout.HORIZONTAL);
            subRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams srlp = Ui.wrapWrap();
            srlp.topMargin = dp(6);
            subRow.addView(Ui.badge(this, b.os, Ui.mix(b.color, 0xFFFFFFFF, 0.4f), Ui.alpha(b.color, 0.18f)));
            TextView cnt = Ui.tv(this, "  手机 " + b.phoneCount() + " · 平板 " + b.tabletCount(), 12f, Ui.TEXT_2, false);
            subRow.addView(cnt);
            mid.addView(subRow, srlp);
            row.addView(mid, mlp);

            row.addView(Ui.tv(this, "›", 22f, Ui.TEXT_3, false));

            LinearLayout.LayoutParams rlp = Ui.matchWrap();
            rlp.bottomMargin = dp(10);
            col.addView(row, rlp);
        }
        TextView tip = Ui.tv(this, "找不到您的具体型号？选同品牌、同系统的最新机型即可，设置清单完全通用；首页的「一键匹配」也能按品牌自动识别系统。", 12f, Ui.TEXT_3, false);
        tip.setLineSpacing(dp(4), 1.0f);
        LinearLayout.LayoutParams tlp = Ui.matchWrap();
        tlp.topMargin = dp(8);
        col.addView(tip, tlp);

        return withToolbar("选择品牌", data.brands.size() + " 个品牌 · " + data.totalModels() + " 款手机与平板", scrollWrap(col));
    }

    // ============================================================ 机型页

    private View buildModelsPage(String brandId) {
        final Data.Brand b = data.brandById(brandId);
        if (b == null) {
            return withToolbar("选择机型", "", scrollWrap(column()));
        }
        if (!b.id.equals(modelsBrandId)) {
            modelsBrandId = b.id;
            modelsQuery = "";
            modelsFilter = "全部";
        }
        LinearLayout col = column();
        col.setPadding(dp(16), dp(12), dp(16), dp(44));

        EditText search = Ui.search(this, "搜索机型，如 K80、Mate 70、iPad…");
        search.setText(modelsQuery);
        search.setSelection(search.getText().length());
        col.addView(search, Ui.matchWrap());

        LinearLayout chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams crlp = Ui.wrapWrap();
        crlp.topMargin = dp(12);
        for (int i = 0; i < modelChipNames.size(); i++) {
            final String name = modelChipNames.get(i);
            TextView chip = Ui.chip(this, name, name.equals(modelsFilter));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    modelsFilter = name;
                    refreshModelChips();
                    updateModelsList();
                }
            });
            LinearLayout.LayoutParams lp = Ui.wrapWrap();
            if (i > 0) lp.leftMargin = dp(8);
            chipsRow.addView(chip, lp);
            modelChips.add(chip);
        }
        col.addView(chipsRow, crlp);

        modelsResults = new LinearLayout(this);
        modelsResults.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams mrLp = Ui.matchWrap();
        mrLp.topMargin = dp(14);
        col.addView(modelsResults, mrLp);

        TextView tip = Ui.tv(this, "选中机型后即可查看该机对应的完整设置清单；进度按系统分别保存。", 12f, Ui.TEXT_3, false);
        LinearLayout.LayoutParams tlp = Ui.matchWrap();
        tlp.topMargin = dp(6);
        col.addView(tip, tlp);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                modelsQuery = s.toString();
                updateModelsList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        refreshModelChips();
        updateModelsList();

        return withToolbar(b.name, b.os + " · 手机 " + b.phoneCount() + " 款 · 平板 " + b.tabletCount() + " 款", scrollWrap(col));
    }

    private void refreshModelChips() {
        for (int i = 0; i < modelChips.size(); i++) {
            TextView chip = modelChips.get(i);
            boolean active = modelChipNames.get(i).equals(modelsFilter);
            chip.setTextColor(active ? 0xFF06131F : Ui.TEXT_2);
            Drawable bg = active
                    ? Ui.gradient(new int[]{0xFF22D3EE, 0xFF60A5FA}, GradientDrawable.Orientation.LEFT_RIGHT, 100, this)
                    : Ui.roundStroke(0xFF172036, 100, Ui.STROKE, 1, this);
            chip.setBackground(Ui.ripple(bg));
        }
    }

    private void updateModelsList() {
        if (modelsResults == null) return;
        modelsResults.removeAllViews();
        final Data.Brand b = data.brandById(modelsBrandId);
        if (b == null) return;
        String q = modelsQuery == null ? "" : modelsQuery.trim().toLowerCase(Locale.ROOT);
        final Data.Device current = data.getDevice();
        int shown = 0;
        for (int i = 0; i < b.models.size(); i++) {
            final Data.Model m = b.models.get(i);
            if ("手机".equals(modelsFilter) && m.tablet) continue;
            if ("平板".equals(modelsFilter) && !m.tablet) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            shown++;
            final int idx = i;
            boolean selected = current != null && current.brand.id.equals(b.id) && current.modelIndex == idx;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(13), dp(14), dp(13));
            row.setBackground(Ui.ripple(Ui.roundStroke(selected ? 0xFF16283E : Ui.SURFACE, 16, selected ? 0x6622D3EE : Ui.STROKE, 1, this)));
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    data.select(b.id, idx);
                    deviceCat = "全部";
                    toast("已选择：" + m.name);
                    go("device", null);
                }
            });

            LinearLayout mid = new LinearLayout(this);
            mid.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            TextView name = Ui.bold(this, m.name, 15.5f, Ui.TEXT);
            mid.addView(name);
            LinearLayout tagRow = new LinearLayout(this);
            tagRow.setOrientation(LinearLayout.HORIZONTAL);
            tagRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams trlp = Ui.wrapWrap();
            trlp.topMargin = dp(6);
            int tagColor = m.tablet ? 0xFFA78BFA : Ui.ACCENT;
            tagRow.addView(Ui.badge(this, m.tablet ? "平板" : "手机", tagColor, Ui.alpha(tagColor, 0.14f)));
            if (selected) {
                TextView cur = Ui.badge(this, "当前设备", Ui.GOOD, Ui.alpha(Ui.GOOD, 0.15f));
                LinearLayout.LayoutParams clp = Ui.wrapWrap();
                clp.leftMargin = dp(6);
                tagRow.addView(cur, clp);
            }
            mid.addView(tagRow, trlp);
            row.addView(mid, mlp);
            row.addView(Ui.tv(this, "›", 22f, Ui.TEXT_3, false));

            LinearLayout.LayoutParams rlp = Ui.matchWrap();
            rlp.bottomMargin = dp(8);
            modelsResults.addView(row, rlp);
        }
        if (shown == 0) {
            TextView empty = Ui.tv(this, "没有找到匹配的机型，换个更短的关键词试试（如 K80、Mate、Pad）。", 13.5f, Ui.TEXT_2, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(34), dp(12), dp(34));
            modelsResults.addView(empty, Ui.matchWrap());
        }
    }

    // ============================================================ 设备设置页

    private View buildDevicePage() {
        final Data.Device d = data.getDevice();
        if (d == null) return withToolbar("设置清单", "", scrollWrap(column()));
        final Data.Profile p = d.profile(data.profiles);
        if (p == null) return withToolbar("设置清单", "", scrollWrap(column()));

        LinearLayout col = column();
        col.setPadding(dp(16), dp(12), dp(16), dp(44));

        // 头部卡片
        LinearLayout header = card();
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView emoji = Ui.tv(this, d.tablet ? "💻" : "📱", 27f, Ui.TEXT, false);
        top.addView(emoji, Ui.wrapWrap());
        LinearLayout tcol = new LinearLayout(this);
        tcol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tclp.leftMargin = dp(11);
        TextView name = Ui.bold(this, d.modelName, 18.5f, Ui.TEXT);
        name.setMaxLines(2);
        tcol.addView(name);
        LinearLayout tags = new LinearLayout(this);
        tags.setOrientation(LinearLayout.HORIZONTAL);
        tags.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams taglp = Ui.wrapWrap();
        taglp.topMargin = dp(6);
        tags.addView(Ui.badge(this, p.name, Ui.mix(d.brand.color, 0xFFFFFFFF, 0.45f), Ui.alpha(d.brand.color, 0.22f)));
        TextView typeTv = Ui.badge(this, d.tablet ? "平板" : "手机", Ui.TEXT_2, 0x14FFFFFF);
        LinearLayout.LayoutParams ttlp = Ui.wrapWrap();
        ttlp.leftMargin = dp(6);
        tags.addView(typeTv, ttlp);
        if (d.custom) {
            TextView cus = Ui.badge(this, "自动匹配", Ui.GOOD, Ui.alpha(Ui.GOOD, 0.15f));
            LinearLayout.LayoutParams clp = Ui.wrapWrap();
            clp.leftMargin = dp(6);
            tags.addView(cus, clp);
        }
        tcol.addView(tags, taglp);
        top.addView(tcol, tclp);
        header.addView(top, Ui.matchWrap());

        if (p.note != null && !p.note.isEmpty()) {
            TextView note = Ui.tv(this, "ℹ️ " + p.note, 12f, Ui.TEXT_2, false);
            note.setLineSpacing(dp(4), 1f);
            LinearLayout.LayoutParams nlp = Ui.matchWrap();
            nlp.topMargin = dp(10);
            header.addView(note, nlp);
        }

        final int[] prog = progressOf(d);
        LinearLayout progRow = new LinearLayout(this);
        progRow.setOrientation(LinearLayout.HORIZONTAL);
        progRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams prlp = Ui.matchWrap();
        prlp.topMargin = dp(14);
        deviceProgressLabel = Ui.tv(this, "已完成 " + prog[0] + " / " + prog[1] + " 项", 13f, Ui.TEXT_2, false);
        progRow.addView(deviceProgressLabel);
        View sp = new View(this);
        progRow.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        deviceProgressPercent = Ui.bold(this, (prog[1] == 0 ? 0 : Math.round(prog[0] * 100f / prog[1])) + "%", 14f, Ui.GOOD);
        progRow.addView(deviceProgressPercent);
        header.addView(progRow, prlp);
        deviceProgressBar = progressBar(prog[1] == 0 ? 0f : prog[0] * 1f / prog[1]);
        header.addView(deviceProgressBar);

        final Runnable updater = new Runnable() {
            @Override
            public void run() {
                int[] np = progressOf(d);
                if (deviceProgressLabel != null) deviceProgressLabel.setText("已完成 " + np[0] + " / " + np[1] + " 项");
                int pct = np[1] == 0 ? 0 : Math.round(np[0] * 100f / np[1]);
                if (deviceProgressPercent != null) deviceProgressPercent.setText(pct + "%");
                if (deviceProgressBar != null) deviceProgressBar.setProgress(np[1] == 0 ? 0f : np[0] * 1f / np[1]);
            }
        };

        LinearLayout.LayoutParams resetLp = Ui.wrapWrap();
        resetLp.topMargin = dp(12);
        TextView reset = Ui.button(this, "重置本系统的勾选进度", 3);
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                data.resetChecks(p.id);
                toast("已重置 " + p.name + " 的勾选进度");
                render();
            }
        });
        header.addView(reset, resetLp);

        col.addView(header, Ui.matchWrap());

        // 分类筛选
        List<Data.Item> applicable = data.itemsFor(d);
        final List<String> cats = new ArrayList<>();
        cats.add("全部");
        for (String c : CAT_ORDER) {
            for (Data.Item it : applicable) {
                if (it.cat.equals(c)) { cats.add(c); break; }
            }
        }
        if (!cats.contains(deviceCat)) deviceCat = "全部";
        LinearLayout chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < cats.size(); i++) {
            final String c = cats.get(i);
            TextView chip = Ui.chip(this, c, c.equals(deviceCat));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deviceCat = c;
                    render();
                }
            });
            LinearLayout.LayoutParams lp = Ui.wrapWrap();
            if (i > 0) lp.leftMargin = dp(8);
            chipsRow.addView(chip, lp);
        }
        LinearLayout.LayoutParams crlp = Ui.matchWrap();
        crlp.topMargin = dp(14);
        col.addView(hscroll(chipsRow), crlp);

        // 清单
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = Ui.matchWrap();
        listLp.topMargin = dp(12);
        int shown = 0;
        boolean isIos = "ios".equals(p.id);
        for (Data.Item it : applicable) {
            if (!"全部".equals(deviceCat) && !it.cat.equals(deviceCat)) continue;
            list.addView(buildItemCard(p, it, d, updater, isIos));
            shown++;
        }
        if (shown == 0) {
            TextView empty = Ui.tv(this, "该分类下暂无设置项。", 13.5f, Ui.TEXT_2, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(30), dp(12), dp(30));
            list.addView(empty, Ui.matchWrap());
        }
        col.addView(list, listLp);

        // 底部提示
        TextView tip = Ui.tv(this, "🔎 找不到菜单？在设置顶部搜索框粘贴该条的搜索词即可；能跳转的条目点「打开设置」直接到对应页面。修改前请记住原值，遇到异常改回默认即可。", 12f, Ui.TEXT_3, false);
        tip.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams tlp = Ui.matchWrap();
        tlp.topMargin = dp(8);
        col.addView(tip, tlp);

        return withToolbar(d.modelName, p.name + " · " + (d.tablet ? "平板" : "手机") + " · 共 " + prog[1] + " 项", scrollWrap(col));
    }

    private View buildItemCard(final Data.Profile p, final Data.Item it, final Data.Device d, final Runnable onProgress, boolean isIos) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(14));
        card.setBackground(Ui.roundStroke(Ui.SURFACE, 18, Ui.STROKE, 1, this));

        // 第一行：等级 + 分类 + 勾选框
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        int lvColor = it.level == 1 ? Ui.LEVEL1 : (it.level == 2 ? Ui.LEVEL2 : Ui.LEVEL3);
        String lvText = it.level == 1 ? "必做" : (it.level == 2 ? "推荐" : "进阶");
        row1.addView(Ui.badge(this, lvText, lvColor, Ui.alpha(lvColor, 0.16f)));
        TextView catBadge = Ui.badge(this, it.cat, Ui.TEXT_2, 0x14FFFFFF);
        LinearLayout.LayoutParams cblp = Ui.wrapWrap();
        cblp.leftMargin = dp(6);
        row1.addView(catBadge, cblp);
        View sp = new View(this);
        row1.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));

        CheckBox cb = new CheckBox(this);
        int[][] states = new int[][]{{android.R.attr.state_checked}, {}};
        cb.setButtonTintList(new ColorStateList(states, new int[]{Ui.GOOD, 0xFF51607D}));
        cb.setChecked(data.isChecked(p.id, it.id));
        cb.setPadding(0, 0, 0, 0);
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                data.setChecked(p.id, it.id, isChecked);
                if (onProgress != null) onProgress.run();
            }
        });
        row1.addView(cb, new LinearLayout.LayoutParams(dp(38), dp(34)));
        card.addView(row1, Ui.matchWrap());

        // 标题
        TextView title = Ui.bold(this, it.title, 16f, Ui.TEXT);
        LinearLayout.LayoutParams tlp = Ui.matchWrap();
        tlp.topMargin = dp(8);
        card.addView(title, tlp);

        // 推荐值
        TextView value = Ui.tv(this, "✓ 推荐：" + it.value, 13.5f, 0xFF7DF3D2, true);
        value.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams vlp = Ui.matchWrap();
        vlp.topMargin = dp(8);
        card.addView(value, vlp);

        // 路径
        TextView pathLabel = Ui.tv(this, "设置路径", 11f, Ui.ACCENT, true);
        LinearLayout.LayoutParams plp = Ui.matchWrap();
        plp.topMargin = dp(10);
        card.addView(pathLabel, plp);
        TextView path = Ui.tv(this, it.path, 13f, 0xFFC7D2E5, false);
        path.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams pathLp = Ui.matchWrap();
        pathLp.topMargin = dp(3);
        card.addView(path, pathLp);

        // 原因
        TextView rLabel = Ui.tv(this, "为什么", 11f, Ui.TEXT_3, true);
        LinearLayout.LayoutParams rllp = Ui.matchWrap();
        rllp.topMargin = dp(9);
        card.addView(rLabel, rllp);
        TextView reason = Ui.tv(this, it.reason, 12.5f, Ui.TEXT_2, false);
        reason.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams rlp = Ui.matchWrap();
        rlp.topMargin = dp(3);
        card.addView(reason, rlp);

        // ADB 命令
        boolean hasAdb = it.adb != null && !it.adb.isEmpty();
        if (hasAdb) {
            TextView code = Ui.tv(this, it.adb, 11.5f, 0xFFA5F3FC, false);
            code.setTypeface(Typeface.MONOSPACE);
            code.setLineSpacing(dp(4), 1f);
            code.setBackground(Ui.round(0xFF0E1626, 10, this));
            code.setPadding(dp(12), dp(10), dp(12), dp(10));
            code.setTextIsSelectable(true);
            LinearLayout.LayoutParams clp = Ui.matchWrap();
            clp.topMargin = dp(10);
            card.addView(code, clp);
        }

        // 操作按钮
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = Ui.wrapWrap();
        blp.topMargin = dp(11);

        if (!isIos && it.action != null && !it.action.isEmpty()) {
            TextView open = Ui.button(this, "打开设置", 4);
            open.setPadding(dp(12), dp(7), dp(12), dp(7));
            open.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            open.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSettings(it.action, it.search);
                }
            });
            btns.addView(open, Ui.wrapWrap());
        }

        TextView copyPath = Ui.button(this, "复制路径", 2);
        LinearLayout.LayoutParams cplp = Ui.wrapWrap();
        if (btns.getChildCount() > 0) cplp.leftMargin = dp(8);
        copyPath.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String txt = "【" + it.title + "】\n推荐：" + it.value + "\n路径：" + it.path;
                if (it.search != null && !it.search.isEmpty()) txt += "\n设置内搜索词：" + it.search;
                copyText("路径与搜索词", txt);
            }
        });
        btns.addView(copyPath, cplp);

        if (hasAdb) {
            TextView copyAdb = Ui.button(this, "复制 ADB 命令", 2);
            LinearLayout.LayoutParams calp = Ui.wrapWrap();
            calp.leftMargin = dp(8);
            copyAdb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    copyText(" ADB 命令", it.adb);
                }
            });
            btns.addView(copyAdb, calp);
        }
        card.addView(hscroll(btns), blp);

        LinearLayout.LayoutParams cardLp = Ui.matchWrap();
        cardLp.bottomMargin = dp(10);
        card.setLayoutParams(cardLp);
        return card;
    }

    // ============================================================ 设置库

    private View buildLibraryPage() {
        final Data.Device d = data.getDevice();
        LinearLayout col = column();
        col.setPadding(dp(16), dp(12), dp(16), dp(44));

        if (d == null) {
            LinearLayout c = card();
            c.addView(Ui.bold(this, "先选择机型，再搜索设置库", 17f, Ui.TEXT));
            TextView t = Ui.tv(this, "设置库会按你选择的系统展示完整条目（如澎湃OS、ColorOS、OriginOS、HarmonyOS、One UI、iOS 等）。", 13f, Ui.TEXT_2, false);
            t.setLineSpacing(dp(4), 1f);
            LinearLayout.LayoutParams tlp = Ui.matchWrap();
            tlp.topMargin = dp(8);
            c.addView(t, tlp);
            TextView btn = Ui.button(this, "去选择机型", 1);
            LinearLayout.LayoutParams blp = Ui.wrapWrap();
            blp.topMargin = dp(14);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    go("brands", null);
                }
            });
            c.addView(btn, blp);
            col.addView(c, Ui.matchWrap());
            return withToolbar("设置库", "按系统浏览全部设置项", scrollWrap(col));
        }

        final Data.Profile p = d.profile(data.profiles);
        final List<Data.Item> applicable = data.itemsFor(d);
        boolean isIos = "ios".equals(p.id);

        EditText search = Ui.search(this, "搜索：动画、刷新率、广告、电池、5G…");
        search.setText(libQuery);
        search.setSelection(search.getText().length());
        col.addView(search, Ui.matchWrap());

        libChipNames.clear();
        libChips.clear();
        libChipNames.add("全部");
        for (String c : CAT_ORDER) {
            for (Data.Item it : applicable) {
                if (it.cat.equals(c)) { libChipNames.add(c); break; }
            }
        }
        if (!libChipNames.contains(libCat)) libCat = "全部";

        libChipsRow = new LinearLayout(this);
        libChipsRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < libChipNames.size(); i++) {
            final String name = libChipNames.get(i);
            TextView chip = Ui.chip(this, name, name.equals(libCat));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    libCat = name;
                    refreshLibChips();
                    updateLibraryList();
                }
            });
            LinearLayout.LayoutParams lp = Ui.wrapWrap();
            if (i > 0) lp.leftMargin = dp(8);
            libChipsRow.addView(chip, lp);
            libChips.add(chip);
        }
        LinearLayout.LayoutParams crlp = Ui.matchWrap();
        crlp.topMargin = dp(12);
        col.addView(hscroll(libChipsRow), crlp);

        libResults = new LinearLayout(this);
        libResults.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lrlp = Ui.matchWrap();
        lrlp.topMargin = dp(12);
        col.addView(libResults, lrlp);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                libQuery = s.toString();
                updateLibraryList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        updateLibraryList();
        return withToolbar("设置库", p.name + " · 当前设备 " + applicable.size() + " 项", scrollWrap(col));
    }

    private void refreshLibChips() {
        for (int i = 0; i < libChips.size(); i++) {
            TextView chip = libChips.get(i);
            boolean active = libChipNames.get(i).equals(libCat);
            chip.setTextColor(active ? 0xFF06131F : Ui.TEXT_2);
            Drawable bg = active
                    ? Ui.gradient(new int[]{0xFF22D3EE, 0xFF60A5FA}, GradientDrawable.Orientation.LEFT_RIGHT, 100, this)
                    : Ui.roundStroke(0xFF172036, 100, Ui.STROKE, 1, this);
            chip.setBackground(Ui.ripple(bg));
        }
    }

    private void updateLibraryList() {
        if (libResults == null) return;
        libResults.removeAllViews();
        final Data.Device d = data.getDevice();
        if (d == null) return;
        final Data.Profile p = d.profile(data.profiles);
        if (p == null) return;
        boolean isIos = "ios".equals(p.id);
        String q = libQuery == null ? "" : libQuery.trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (Data.Item it : data.itemsFor(d)) {
            if (!"全部".equals(libCat) && !it.cat.equals(libCat)) continue;
            if (!q.isEmpty()) {
                String hay = (it.title + " " + it.value + " " + it.path + " " + it.reason + " " + it.search + " " + it.cat).toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) continue;
            }
            libResults.addView(buildItemCard(p, it, d, null, isIos));
            shown++;
        }
        if (shown == 0) {
            TextView empty = Ui.tv(this, "没有找到相关设置项，换个关键词或切换分类试试。", 13.5f, Ui.TEXT_2, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(34), dp(12), dp(34));
            libResults.addView(empty, Ui.matchWrap());
        }
    }

    // ============================================================ 关于页

    private View bullet(String head, String body) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView dot = Ui.bold(this, "✓", 12.5f, Ui.GOOD);
        row.addView(dot, Ui.wrapWrap());
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(9);
        if (head != null && !head.isEmpty()) txt.addView(Ui.bold(this, head, 13.5f, Ui.TEXT));
        TextView b = Ui.tv(this, body, 12.5f, Ui.TEXT_2, false);
        b.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams blp = Ui.wrapWrap();
        if (head != null && !head.isEmpty()) blp.topMargin = dp(3);
        txt.addView(b, blp);
        row.addView(txt, tlp);
        return row;
    }

    private View buildAboutPage() {
        LinearLayout col = column();
        col.setPadding(dp(16), dp(14), dp(16), dp(44));

        // 头部
        LinearLayout hero = card();
        LinearLayout heroRow = new LinearLayout(this);
        heroRow.setOrientation(LinearLayout.HORIZONTAL);
        heroRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = Ui.bold(this, "⚡", 24f, 0xFF04121D);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(Ui.gradient(new int[]{0xFF22D3EE, 0xFF8B5CF6}, GradientDrawable.Orientation.TL_BR, 14, this));
        heroRow.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout hcol = new LinearLayout(this);
        hcol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams hclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hclp.leftMargin = dp(12);
        hcol.addView(Ui.bold(this, "手机最强设置", 20f, Ui.TEXT));
        TextView ver = Ui.tv(this, "版本 1.0.0 · 支持 Android 7.0 及以上", 12f, Ui.TEXT_2, false);
        LinearLayout.LayoutParams vlp = Ui.wrapWrap();
        vlp.topMargin = dp(4);
        hcol.addView(ver, vlp);
        heroRow.addView(hcol, hclp);
        hero.addView(heroRow, Ui.matchWrap());

        TextView repo = Ui.tv(this, "GitHub 开源仓库：" + REPO_URL + "  ›", 12.5f, Ui.ACCENT, true);
        LinearLayout.LayoutParams rlp = Ui.matchWrap();
        rlp.topMargin = dp(12);
        repo.setPadding(0, dp(4), 0, dp(4));
        repo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)));
                } catch (Exception e) {
                    copyText("仓库地址", REPO_URL);
                }
            }
        });
        hero.addView(repo, rlp);
        col.addView(hero, Ui.matchWrap());

        // 功能
        col.addView(sectionTitle("能做什么"));
        LinearLayout f = card();
        String[][] feats = {
                {"全机型任选", data.brands.size() + " 个品牌 · " + data.totalModels() + " 款手机与平板，含 小米/红米、华为、荣耀、OPPO、一加、真我、vivo、iQOO、三星、魅族、红魔、努比亚、联想、摩托罗拉、谷歌、华硕 ROG、索尼、Nothing、苹果。"},
                {"全场景覆盖", data.profiles.size() + " 套系统设置库 · " + data.totalItems() + " 条设置项：性能流畅、游戏、续航省电、显示屏幕、网络信号、隐私广告、电池健康、相机、音频、平板专属。"},
                {"每条都能落地", "推荐值 + 设置路径 + 原因 + 设置内搜索词；可一键打开对应的系统设置页，也能一键复制路径与 ADB 命令。"},
                {"进度自动保存", "做完一项勾选一项，进度按系统分别记录，随时可以重置。"}
        };
        for (int i = 0; i < feats.length; i++) {
            LinearLayout.LayoutParams lp = Ui.matchWrap();
            if (i > 0) lp.topMargin = dp(12);
            f.addView(bullet(feats[i][0], feats[i][1]), lp);
        }
        col.addView(f, Ui.matchWrap());

        // 数据来源
        col.addView(sectionTitle("数据来源（公开资料整理）"));
        LinearLayout s = card();
        String[] sources = {
                "华为官方支持：耗电快、卡顿缓解与续航保养指南（consumer.huawei.com）",
                "OPPO 官方支持与新机设置教程：应用耗电管理、电池健康、负一屏与通知设置（support.oppo.com）",
                "三星官方支持：电池保护说明（samsung.com.cn）；One UI 设置与扫描开关（samsungmagazine.eu）",
                "Apple 官方支持：低电量模式、后台 App 刷新、电池建议与洞察（support.apple.com）",
                "vivo 官方支持：系统升级后耗电快与「应用深度优化」（vivo.com.cn）",
                "荣耀服务：续航提升指南、充放电保护（service.hihonor.com）；MagicOS 广告关闭与设置技巧（荣耀俱乐部）",
                "魅族开放平台：屏幕刷新率与亮度、电量管理（open.flyme.cn）；魅族官方待机耗电排查",
                "红魔官方 Game Space 文档：性能模式（均衡 / 觉醒 / 暗黑）、风扇、能量魔方触控采样率（redmagic.gg）",
                "Android 开发者文档：配置设备上的开发者选项、动画缩放与 GPU 调试项（developer.android.com）",
                "小米澎湃OS / 各家系统通用设置路径与数码社区实测整理（设置路径随版本可能变化）"
        };
        for (int i = 0; i < sources.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView idx = Ui.tv(this, (i + 1) + ".", 12.5f, Ui.TEXT_3, true);
            row.addView(idx, Ui.wrapWrap());
            TextView txt = Ui.tv(this, sources[i], 12.5f, Ui.TEXT_2, false);
            txt.setLineSpacing(dp(3.5f), 1f);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp.leftMargin = dp(6);
            row.addView(txt, tlp);
            LinearLayout.LayoutParams lp = Ui.matchWrap();
            if (i > 0) lp.topMargin = dp(8);
            s.addView(row, lp);
        }
        col.addView(s, Ui.matchWrap());

        // 声明
        col.addView(sectionTitle("声明"));
        LinearLayout disc = card();
        TextView d1 = Ui.tv(this, "本应用仅提供设置建议、路径指引与设置页快捷跳转，不会修改系统分区或系统参数，不需要 ROOT，不申请任何权限，不联网、不收集、不上传任何个人信息。", 13f, Ui.TEXT_2, false);
        d1.setLineSpacing(dp(4), 1f);
        disc.addView(d1);
        TextView d2 = Ui.tv(this, "标注「进阶」的条目可能增加耗电或发热（如 ADB 命令、图形驱动、性能模式），请确认后再调整；遇到异常请改回默认值。", 13f, Ui.TEXT_2, false);
        d2.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams d2lp = Ui.matchWrap();
        d2lp.topMargin = dp(10);
        disc.addView(d2, d2lp);
        col.addView(disc, Ui.matchWrap());

        col.addView(sectionTitle("开源协议"));
        LinearLayout lic = card();
        TextView l1 = Ui.tv(this, "MIT License · 欢迎在 GitHub 提交 Issue 补充新机型与设置项。", 13f, Ui.TEXT_2, false);
        l1.setLineSpacing(dp(4), 1f);
        lic.addView(l1);
        col.addView(lic, Ui.matchWrap());

        return withToolbar("关于", "来源、声明与开源协议", scrollWrap(col));
    }
}
