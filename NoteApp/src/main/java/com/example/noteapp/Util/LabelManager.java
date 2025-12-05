package com.example.noteapp.Util;


import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LabelManager {

    private static final String PREF_NAME = "labels_prefs";
    private static final String KEY_LABELS = "labels";

    private static SharedPreferences getPrefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static List<String> getLabels(Context ctx) {
        Set<String> set = getPrefs(ctx).getStringSet(KEY_LABELS, new HashSet<>());
        return new ArrayList<>(set);
    }

    public static void addLabel(Context ctx, String name) {
        if (name == null) return;
        name = name.trim();
        if (name.isEmpty()) return;

        SharedPreferences prefs = getPrefs(ctx);
        Set<String> set = new HashSet<>(prefs.getStringSet(KEY_LABELS, new HashSet<>()));
        set.add(name);
        prefs.edit().putStringSet(KEY_LABELS, set).apply();
    }

    public static void removeLabel(Context ctx, String name) {
        SharedPreferences prefs = getPrefs(ctx);
        Set<String> set = new HashSet<>(prefs.getStringSet(KEY_LABELS, new HashSet<>()));
        if (set.remove(name)) {
            prefs.edit().putStringSet(KEY_LABELS, set).apply();
        }
    }
}
