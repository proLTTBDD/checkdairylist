package vn.edu.baicuoikynhom5;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.Checkable;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.Models;
import vn.edu.baicuoikynhom5.api.TokenStore;

public class LoginActivity extends AppCompatActivity {

    private static final InputFilter NO_NEWLINE_FILTER = (source, start, end, dest, dstart, dend) -> {
        for (int i = start; i < end; i++) {
            char c = source.charAt(i);
            if (c == '\n' || c == '\r') {
                StringBuilder sb = new StringBuilder(end - start);
                for (int j = start; j < end; j++) {
                    char ch = source.charAt(j);
                    if (ch != '\n' && ch != '\r') {
                        sb.append(ch);
                    }
                }
                return sb.toString();
            }
        }
        return null;
    };

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TokenStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new TokenStore(this);
        if (store.isLoggedIn()) { // da dang nhap tu truoc -> vao thang danh sach
            openTasks();
            return;
        }
        setContentView(R.layout.activity_login);

        TextInputLayout tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        applySingleLineInputGuard(etEmail);
        applySingleLineInputGuard(etPassword);
        setupSafePasswordToggle(tilPassword, etPassword);

        etEmail.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN
                    && (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
                etPassword.requestFocus();
                return true;
            }
            return false;
        });

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                login();
                return true;
            }
            return false;
        });
        etPassword.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN
                    && (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
                login();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.btnGoRegister).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        UiNotifier.consumePending(this);
    }

    static void applySingleLineInputGuard(EditText editText) {
        InputFilter[] existing = editText.getFilters();
        InputFilter[] combined = new InputFilter[existing.length + 1];
        System.arraycopy(existing, 0, combined, 0, existing.length);
        combined[existing.length] = NO_NEWLINE_FILTER;
        editText.setFilters(combined);
    }

    static void setupSafePasswordToggle(TextInputLayout layout, EditText editText) {
        final Typeface defaultTypeface = Typeface.DEFAULT;
        editText.setTypeface(defaultTypeface);
        editText.setTransformationMethod(PasswordTransformationMethod.getInstance());

        layout.setEndIconOnClickListener(v -> {
            int selStart = editText.getSelectionStart();
            int selEnd = editText.getSelectionEnd();
            boolean isCurrentlyMasked = editText.getTransformationMethod() instanceof PasswordTransformationMethod;

            if (isCurrentlyMasked) {
                editText.setTransformationMethod(SingleLineTransformationMethod.getInstance());
            } else {
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            editText.setTypeface(defaultTypeface);

            if (v instanceof Checkable) {
                ((Checkable) v).setChecked(isCurrentlyMasked);
            }
            layout.refreshEndIconDrawableState();

            int len = editText.getText() != null ? editText.getText().length() : 0;
            if (selStart >= 0 && selEnd >= 0) {
                editText.setSelection(Math.min(selStart, len), Math.min(selEnd, len));
            }
            editText.scrollTo(0, 0);
        });
    }

    private void login() {
        String email = etEmail.getText().toString().replace("\r", "").replace("\n", "").trim();
        String password = etPassword.getText().toString().replace("\r", "").replace("\n", "");
        if (email.isEmpty() || password.isEmpty()) {
            UiNotifier.showWarning(this, "Thiếu thông tin đăng nhập", "Vui lòng nhập đầy đủ email và mật khẩu");
            return;
        }
        btnLogin.setEnabled(false);
        ApiClient.get(this).login(new Models.LoginRequest(email, password))
                .enqueue(new Callback<Models.LoginResponse>() {
                    @Override
                    public void onResponse(Call<Models.LoginResponse> call, Response<Models.LoginResponse> r) {
                        btnLogin.setEnabled(true);
                        if (r.isSuccessful() && r.body() != null) {
                            Models.User u = r.body().user;
                            String displayName = u.fullName != null && !u.fullName.trim().isEmpty() ? u.fullName : u.username;
                            store.save(r.body().token, displayName);
                            openTasks();
                        } else {
                            UiNotifier.showError(LoginActivity.this, "Đăng nhập không thành công", ApiClient.errorMessage(r));
                        }
                    }

                    @Override
                    public void onFailure(Call<Models.LoginResponse> call, Throwable t) {
                        btnLogin.setEnabled(true);
                        UiNotifier.showError(LoginActivity.this, "Không kết nối được máy chủ", "Hãy kiểm tra mạng hoặc Backend đã khởi động chưa");
                    }
                });
    }

    private void openTasks() {
        startActivity(new Intent(this, TaskListActivity.class));
        finish();
    }
}
