package vn.edu.baicuoikynhom5;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.Models;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilFullName, tilUsername, tilEmail, tilPassword, tilConfirmPassword;
    private EditText etFullName, etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilFullName = findViewById(R.id.tilFullName);
        tilUsername = findViewById(R.id.tilUsername);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etFullName = findViewById(R.id.etFullName);
        VietnameseTelexHelper.attach(etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        LoginActivity.applySingleLineInputGuard(etFullName);
        LoginActivity.applySingleLineInputGuard(etUsername);
        LoginActivity.applySingleLineInputGuard(etEmail);
        LoginActivity.applySingleLineInputGuard(etPassword);
        LoginActivity.applySingleLineInputGuard(etConfirmPassword);

        LoginActivity.setupSafePasswordToggle(tilPassword, etPassword);
        LoginActivity.setupSafePasswordToggle(tilConfirmPassword, etConfirmPassword);

        clearErrorOnType(etFullName, tilFullName);
        clearErrorOnType(etUsername, tilUsername);
        clearErrorOnType(etEmail, tilEmail);
        clearErrorOnType(etPassword, tilPassword);
        clearErrorOnType(etConfirmPassword, tilConfirmPassword);

        etConfirmPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                register();
                return true;
            }
            return false;
        });
        etConfirmPassword.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN
                    && (keyCode == android.view.KeyEvent.KEYCODE_ENTER
                    || keyCode == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER)) {
                register();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnGoLogin).setOnClickListener(v -> finish());

        btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> register());
    }

    private void clearErrorOnType(EditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (layout.getError() != null) {
                    layout.setError(null);
                    layout.setErrorEnabled(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void hideKeyboard() {
        if (getCurrentFocus() != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
            }
        }
    }

    private void register() {
        String fullName = etFullName.getText().toString().replace("\r", "").replace("\n", "").trim();
        String username = etUsername.getText().toString().replace("\r", "").replace("\n", "").trim();
        String email = etEmail.getText().toString().replace("\r", "").replace("\n", "").trim();
        String password = etPassword.getText().toString().replace("\r", "").replace("\n", "");
        String confirmPassword = etConfirmPassword.getText().toString().replace("\r", "").replace("\n", "");

        boolean hasError = false;

        if (username.isEmpty()) {
            tilUsername.setError("Vui lòng nhập tên đăng nhập");
            hasError = true;
        } else if (!username.matches("^[A-Za-z0-9_.]{3,50}$")) {
            tilUsername.setError("3–50 ký tự, chỉ gồm chữ, số, dấu _ và .");
            hasError = true;
        }

        if (email.isEmpty()) {
            tilEmail.setError("Vui lòng nhập địa chỉ email");
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email không đúng định dạng");
            hasError = true;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Vui lòng nhập mật khẩu");
            hasError = true;
        } else if (password.length() < 6 || password.length() > 72) {
            tilPassword.setError("Mật khẩu phải từ 6 đến 72 ký tự");
            hasError = true;
        }

        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Vui lòng xác nhận lại mật khẩu");
            hasError = true;
        } else if (!confirmPassword.equals(password)) {
            tilConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            hasError = true;
        }

        if (hasError) {
            return;
        }

        hideKeyboard();
        Models.RegisterRequest body = new Models.RegisterRequest(username, email, password, fullName);
        btnRegister.setEnabled(false);
        btnRegister.setText("Đang tạo tài khoản...");
        ApiClient.get(this).register(body).enqueue(new Callback<Models.RegisterResponse>() {
            @Override
            public void onResponse(Call<Models.RegisterResponse> call, Response<Models.RegisterResponse> r) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Tạo tài khoản");
                if (r.isSuccessful()) {
                    UiNotifier.queueSuccessForNextScreen(
                            "Đăng ký tài khoản thành công",
                            "Hãy đăng nhập để bắt đầu sử dụng DailyFlow"
                    );
                    finish();
                } else {
                    UiNotifier.showError(RegisterActivity.this, "Đăng ký không thành công", ApiClient.errorMessage(r));
                }
            }

            @Override
            public void onFailure(Call<Models.RegisterResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Tạo tài khoản");
                UiNotifier.showError(RegisterActivity.this, "Không kết nối được máy chủ", "Hãy kiểm tra mạng hoặc Backend đã khởi động chưa");
            }
        });
    }
}
