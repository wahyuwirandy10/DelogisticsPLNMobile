package com.pln.delogistics;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "login_session";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_ID = "user_id";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // Simpan data login
    public void setLogin(String username, int userId) {
        editor.putString(KEY_USERNAME, username);
        editor.putInt(KEY_USER_ID, userId);
        editor.apply();
    }

    // Ambil username
    public String getUsername() {
        return pref.getString(KEY_USERNAME, null);
    }

    // Ambil user ID
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, 0); // 0 = default jika belum login
    }

    // Hapus data login
    public void logout() {
        editor.clear();
        editor.apply();
    }
}