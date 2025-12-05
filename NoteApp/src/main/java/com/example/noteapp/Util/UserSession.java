// package com.example.noteapp.Util;
package com.example.noteapp.Util;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSession {

    private static final String PREF_NAME   = "NoteAppPrefs";
    private static final String KEY_USER_ID = "USER_ID";
    private static final String KEY_NAME    = "FULL_NAME";
    private static final String KEY_EMAIL   = "EMAIL";

    public static void saveUser(Context context, int userId, String fullName, String email) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        pref.edit()
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_NAME, fullName)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public static int getUserId(Context context) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return pref.getInt(KEY_USER_ID, -1);
    }

    public static String getFullName(Context context) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return pref.getString(KEY_NAME, "");
    }

    public static String getEmail(Context context) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return pref.getString(KEY_EMAIL, "");
    }

    public static void clear(Context context) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        pref.edit().clear().apply();
    }
}
