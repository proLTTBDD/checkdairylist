package vn.edu.baicuoikynhom5.api;

import android.content.Context;
import android.content.SharedPreferences;

/** Luu JWT tren may de giu dang nhap va tuy chon giao dien. */
public class TokenStore {
    private static final String PREF = "dailyflow";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NAME = "name";
    private static final String KEY_THEME_GRADIENT = "theme_gradient";

    private final SharedPreferences prefs;

    public TokenStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void save(String token, String name) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_NAME, name).apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public String getName() { return prefs.getString(KEY_NAME, ""); }
    public boolean isLoggedIn() { return getToken() != null; }
    public void clear() { prefs.edit().clear().apply(); }

    public boolean isGradientTheme() {
        return prefs.getBoolean(KEY_THEME_GRADIENT, true); // Mac dinh: giao dien Gradient mong mo theo anh mau
    }

    public void setGradientTheme(boolean gradient) {
        prefs.edit().putBoolean(KEY_THEME_GRADIENT, gradient).apply();
    }
}
