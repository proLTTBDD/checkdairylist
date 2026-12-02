package vn.edu.baicuoikynhom5.api;

import android.content.Context;
import android.os.Build;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    /**
     * Tu dong dung 10.0.2.2 khi chay tren may ao Android, hoac IP LAN (192.168.1.12) khi chay tren may that.
     */
    public static final String BASE_URL = isEmulator()
            ? "http://10.0.2.2:8080/api/v1/"
            : "http://192.168.1.12:8080/api/v1/";

    private static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.PRODUCT.contains("sdk_gphone");
    }

    private static ApiService service;

    public static synchronized ApiService get(Context context) {
        if (service == null) {
            final TokenStore store = new TokenStore(context);
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new Interceptor() {
                        @Override
                        public Response intercept(Chain chain) throws IOException {
                            Request.Builder b = chain.request().newBuilder();
                            String token = store.getToken();
                            if (token != null)
                                b.header("Authorization", "Bearer " + token);
                            return chain.proceed(b.build());
                        }
                    }).build();
            service = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build().create(ApiService.class);
        }
        return service;
    }

    /**
     * Lay thong bao loi tu body JSON {"message": "...", "errors": {...}} cua
     * backend.
     */
    public static String errorMessage(retrofit2.Response<?> response) {
        try {
            if (response.errorBody() != null) {
                JsonObject o = JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
                StringBuilder sb = new StringBuilder(o.has("message") ? o.get("message").getAsString() : "Loi");
                if (o.has("errors")) {
                    for (String k : o.getAsJsonObject("errors").keySet()) {
                        sb.append("\n- ").append(o.getAsJsonObject("errors").get(k).getAsString());
                    }
                }
                return sb.toString();
            }
        } catch (Exception ignored) {
        }
        return "Loi " + response.code();
    }}

    
    

