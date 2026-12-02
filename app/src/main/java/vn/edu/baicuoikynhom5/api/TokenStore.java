package vn.edu.baicuoikynhom5.api;

import android.content.Context;
import android.content.SharedPreferences;

/** Lưu JWT trên máy để giữ đăng nhập và tùy chọn giao diện đa dạng. */
public class TokenStore {
    private static final String PREF = "dailyflow";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NAME = "name";
    private static final String KEY_THEME_ID = "theme_id";
    private static final String KEY_THEME_GRADIENT = "theme_gradient";

    // 6 chủ đề giao diện đẹp mắt
    public static final String THEME_DREAMY = "dreamy";       // Mộng mơ (Pastel Lavender)
    public static final String THEME_MINIMAL = "minimal";     // Tối giản (Minimalist Light)
    public static final String THEME_OCEAN = "ocean";         // Đại dương (Ocean Breeze)
    public static final String THEME_SUNSET = "sunset";       // Hoàng hôn (Sunset Glow)
    public static final String THEME_EMERALD = "emerald";     // Thiên nhiên (Emerald Mint)
    public static final String THEME_MIDNIGHT = "midnight";   // Đêm huyền bí (Midnight Dark)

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

    public String getTheme() {
        String theme = prefs.getString(KEY_THEME_ID, null);
        if (theme != null) return theme;
        // Tương thích ngược với cờ boolean cũ nếu có
        return prefs.getBoolean(KEY_THEME_GRADIENT, true) ? THEME_DREAMY : THEME_MINIMAL;
    }

    public void setTheme(String themeId) {
        prefs.edit()
                .putString(KEY_THEME_ID, themeId)
                .putBoolean(KEY_THEME_GRADIENT, !THEME_MINIMAL.equals(themeId))
                .apply();
    }

    public boolean isGradientTheme() {
        return !THEME_MINIMAL.equals(getTheme());
    }

    public void setGradientTheme(boolean gradient) {
        setTheme(gradient ? THEME_DREAMY : THEME_MINIMAL);
    }
}
