package com.zhishi.phonesettings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** 数据模型：读取 assets/data.json，机型选择、自动识别与勾选进度持久化。 */
public class Data {

    public static class Item {
        public String id, cat, title, value, path, reason, search, action, adb, scope;
        public int level;
    }

    public static class Profile {
        public String id, name, note;
        public final List<Item> items = new ArrayList<>();
    }

    public static class Model {
        public String name;
        public boolean tablet;
        /** 机型专属设置库 id；为空时沿用品牌默认设置库。 */
        public String profileId;
    }

    public static class Brand {
        public String id, name, profileId, os, colorHex, note;
        public int color;
        public final List<String> aliases = new ArrayList<>();
        public final List<Model> models = new ArrayList<>();

        public int phoneCount() {
            int n = 0;
            for (Model m : models) if (!m.tablet) n++;
            return n;
        }

        public int tabletCount() {
            return models.size() - phoneCount();
        }
    }

    public static class Device {
        public Brand brand;
        public String modelName;
        public boolean tablet;
        public boolean custom;
        public int modelIndex = -1;

        public Profile profile(Map<String, Profile> profiles) {
            if (brand != null && modelIndex >= 0 && modelIndex < brand.models.size()) {
                String pid = brand.models.get(modelIndex).profileId;
                if (pid != null && !pid.isEmpty() && profiles.containsKey(pid)) {
                    return profiles.get(pid);
                }
            }
            return profiles.get(brand.profileId);
        }
    }

    public final Map<String, Profile> profiles = new LinkedHashMap<>();
    public final List<Brand> brands = new ArrayList<>();

    private final SharedPreferences prefs;
    private final Context ctx;

    private static final String KEY_BRAND = "sel_brand";
    private static final String KEY_MODEL = "sel_model";
    private static final String KEY_CUSTOM_NAME = "sel_custom_name";
    private static final String KEY_CUSTOM_TABLET = "sel_custom_tablet";
    private static final String KEY_CHECKS = "checks";

    public Data(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        this.prefs = this.ctx.getSharedPreferences("phone_best_settings", Context.MODE_PRIVATE);
        load();
    }

    private void load() {
        try {
            InputStream in = ctx.getAssets().open("data.json");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            in.close();
            JSONObject root = new JSONObject(new String(bos.toByteArray(), "UTF-8"));

            JSONObject ps = root.getJSONObject("profiles");
            Iterator<String> pit = ps.keys();
            while (pit.hasNext()) {
                String pid = pit.next();
                JSONObject po = ps.getJSONObject(pid);
                Profile p = new Profile();
                p.id = pid;
                p.name = po.optString("name");
                p.note = po.optString("note");
                JSONArray arr = po.getJSONArray("items");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    Item it = new Item();
                    it.id = o.getString("id");
                    it.cat = o.getString("cat");
                    it.level = o.getInt("level");
                    it.title = o.getString("title");
                    it.value = o.getString("value");
                    it.path = o.getString("path");
                    it.reason = o.getString("reason");
                    it.search = o.optString("search");
                    it.action = o.optString("action");
                    it.adb = o.optString("adb");
                    it.scope = o.optString("scope", "all");
                    p.items.add(it);
                }
                profiles.put(pid, p);
            }

            JSONArray bs = root.getJSONArray("brands");
            for (int i = 0; i < bs.length(); i++) {
                JSONObject o = bs.getJSONObject(i);
                Brand b = new Brand();
                b.id = o.getString("id");
                b.name = o.getString("name");
                b.profileId = o.getString("profile");
                b.os = o.optString("os");
                b.colorHex = o.optString("color", "#22D3EE");
                try {
                    b.color = Color.parseColor(b.colorHex);
                } catch (Exception e) {
                    b.color = Ui.ACCENT;
                }
                b.note = o.optString("note");
                JSONArray al = o.optJSONArray("aliases");
                if (al != null) for (int k = 0; k < al.length(); k++) b.aliases.add(al.getString(k));
                JSONArray ms = o.getJSONArray("models");
                for (int k = 0; k < ms.length(); k++) {
                    JSONArray m = ms.getJSONArray(k);
                    Model md = new Model();
                    md.name = m.getString(0);
                    md.tablet = "t".equals(m.optString(1, "p"));
                    md.profileId = m.length() > 2 ? m.optString(2, "") : "";
                    b.models.add(md);
                }
                brands.add(b);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load data.json", e);
        }
    }

    public Brand brandById(String id) {
        if (id == null) return null;
        for (Brand b : brands) if (b.id.equals(id)) return b;
        return null;
    }

    public int totalModels() {
        int n = 0;
        for (Brand b : brands) n += b.models.size();
        return n;
    }

    public int totalItems() {
        int n = 0;
        for (Profile p : profiles.values()) n += p.items.size();
        return n;
    }

    // ---------------------------------------------------------------- 设备选择

    public Device getDevice() {
        String bid = prefs.getString(KEY_BRAND, null);
        Brand b = brandById(bid);
        if (b == null) return null;
        int idx = prefs.getInt(KEY_MODEL, -2);
        if (idx >= 0 && idx < b.models.size()) {
            Device d = new Device();
            d.brand = b;
            d.modelIndex = idx;
            d.modelName = b.models.get(idx).name;
            d.tablet = b.models.get(idx).tablet;
            d.custom = false;
            return d;
        }
        if (idx == -1) {
            String name = prefs.getString(KEY_CUSTOM_NAME, null);
            if (name != null && !name.isEmpty()) {
                Device d = new Device();
                d.brand = b;
                d.modelIndex = -1;
                d.modelName = name;
                d.tablet = prefs.getBoolean(KEY_CUSTOM_TABLET, false);
                d.custom = true;
                return d;
            }
        }
        return null;
    }

    public void select(String brandId, int modelIdx) {
        prefs.edit()
                .putString(KEY_BRAND, brandId)
                .putInt(KEY_MODEL, modelIdx)
                .remove(KEY_CUSTOM_NAME)
                .remove(KEY_CUSTOM_TABLET)
                .apply();
    }

    public void selectDetected(Detected d) {
        SharedPreferences.Editor ed = prefs.edit();
        ed.putString(KEY_BRAND, d.brand.id);
        if (d.modelIndex >= 0) {
            ed.putInt(KEY_MODEL, d.modelIndex);
            ed.remove(KEY_CUSTOM_NAME);
            ed.remove(KEY_CUSTOM_TABLET);
        } else {
            ed.putInt(KEY_MODEL, -1);
            ed.putString(KEY_CUSTOM_NAME, d.displayName);
            ed.putBoolean(KEY_CUSTOM_TABLET, d.tablet);
        }
        ed.apply();
    }

    public static class Detected {
        public Brand brand;
        public int modelIndex = -1;
        public String displayName;
        public boolean tablet;
        public boolean exactModel;
        public String raw;
    }

    /** 根据 Build 信息识别品牌，并尽量在机型库中精确匹配型号。 */
    public Detected detect() {
        String brandKey = norm(Build.BRAND);
        String manuKey = norm(Build.MANUFACTURER);
        String modelKey = norm(Build.MODEL + " " + Build.DEVICE);
        String raw = Build.MANUFACTURER + " " + Build.MODEL;

        Brand match = null;
        // 1) 品牌字段直接命中（iQOO / realme / 一加 / 红魔 等子品牌会先命中自己）
        for (Brand b : brands) {
            if ("apple".equals(b.id)) continue;
            for (String a : b.aliases) {
                if (a.length() >= 3 && brandKey.contains(a)) { match = b; break; }
            }
            if (match != null) break;
        }
        // 2) 型号 / 设备代号命中（如 红魔、iQOO 机型代号）
        if (match == null) {
            for (Brand b : brands) {
                if ("apple".equals(b.id)) continue;
                boolean hit = false;
                for (String a : b.aliases) {
                    if (a.length() >= 3 && modelKey.contains(a)) { hit = true; break; }
                }
                if (!hit && b.name.contains("红魔") && (modelKey.contains("红魔") || modelKey.contains("redmagic"))) hit = true;
                if (hit) { match = b; break; }
            }
        }
        // 3) 厂商字段兜底
        if (match == null) {
            for (Brand b : brands) {
                if ("apple".equals(b.id)) continue;
                for (String a : b.aliases) {
                    if (a.length() >= 3 && manuKey.contains(a)) { match = b; break; }
                }
                if (match != null) break;
            }
        }
        if (match == null) return null;

        Detected d = new Detected();
        d.brand = match;
        d.raw = raw;
        String buildModel = norm(Build.MODEL);
        String buildDevice = norm(Build.DEVICE);
        for (int i = 0; i < match.models.size(); i++) {
            Model m = match.models.get(i);
            String mn = norm(m.name);
            if (mn.equals(buildModel) || mn.equals(buildDevice)) {
                d.modelIndex = i;
                d.displayName = m.name;
                d.tablet = m.tablet;
                d.exactModel = true;
                return d;
            }
        }
        // 名称包含匹配（如 Build.MODEL = "Pixel 8 Pro"）
        for (int i = 0; i < match.models.size(); i++) {
            Model m = match.models.get(i);
            String mn = norm(m.name);
            if (mn.length() >= 6 && (buildModel.contains(mn) || mn.contains(buildModel) && buildModel.length() >= 5)) {
                d.modelIndex = i;
                d.displayName = m.name;
                d.tablet = m.tablet;
                d.exactModel = true;
                return d;
            }
        }
        boolean isTablet = (ctx.getResources().getConfiguration().smallestScreenWidthDp >= 600);
        d.modelIndex = -1;
        d.tablet = isTablet;
        d.displayName = Build.MANUFACTURER + " " + Build.MODEL;
        d.exactModel = false;
        return d;
    }

    private static String norm(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT).replace(" ", "").replace("-", "").replace("_", "").replace("（", "").replace("）", "");
    }

    // ---------------------------------------------------------------- 勾选进度

    public boolean isChecked(String profileId, String itemId) {
        Set<String> set = prefs.getStringSet(KEY_CHECKS, null);
        return set != null && set.contains(profileId + "|" + itemId);
    }

    public void setChecked(String profileId, String itemId, boolean checked) {
        Set<String> old = prefs.getStringSet(KEY_CHECKS, null);
        Set<String> set = old == null ? new HashSet<String>() : new HashSet<>(old);
        String key = profileId + "|" + itemId;
        if (checked) set.add(key); else set.remove(key);
        prefs.edit().putStringSet(KEY_CHECKS, set).apply();
    }

    public void resetChecks(String profileId) {
        Set<String> old = prefs.getStringSet(KEY_CHECKS, null);
        if (old == null) return;
        Set<String> set = new HashSet<>();
        String prefix = profileId + "|";
        for (String s : old) if (!s.startsWith(prefix)) set.add(s);
        prefs.edit().putStringSet(KEY_CHECKS, set).apply();
    }

    /** 某类设备适用的设置项（all + 对应 phone/tablet）。 */
    public List<Item> itemsFor(Device d) {
        List<Item> out = new ArrayList<>();
        Profile p = d.profile(profiles);
        if (p == null) return out;
        for (Item it : p.items) {
            if ("all".equals(it.scope) || (d.tablet ? "tablet" : "phone").equals(it.scope)) out.add(it);
        }
        return out;
    }

    public static boolean isTabletScreen(Context c) {
        return c.getResources().getConfiguration().smallestScreenWidthDp >= 600
                || (c.getResources().getConfiguration().screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK) >= Configuration.SCREENLAYOUT_SIZE_LARGE;
    }
}
