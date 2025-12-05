package com.example.noteapp.Util;

import android.content.Context;
import android.content.SharedPreferences;

public class AuthManager {

    private static final String PREF_NAME = "NoteAppAuth";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_TOKEN = "token";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveLogin(Context context,
                                 int userId,
                                 String fullName,
                                 String email,
                                 String token) {
        SharedPreferences.Editor ed = getPrefs(context).edit();
        ed.putBoolean(KEY_LOGGED_IN, true);
        ed.putInt(KEY_USER_ID, userId);
        ed.putString(KEY_FULL_NAME, fullName);
        ed.putString(KEY_EMAIL, email);
        ed.putString(KEY_TOKEN, token);
        ed.apply();
    }

    public static void logout(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getPrefs(context).getBoolean(KEY_LOGGED_IN, false);
    }

    public static int getUserId(Context context) {
        return getPrefs(context).getInt(KEY_USER_ID, -1);
    }

    public static String getFullName(Context context) {
        return getPrefs(context).getString(KEY_FULL_NAME, "");
    }

    public static String getEmail(Context context) {
        return getPrefs(context).getString(KEY_EMAIL, "");
    }

    public static String getToken(Context context) {
        return getPrefs(context).getString(KEY_TOKEN, "");
    }
}
