package vn.edu.baicuoikynhom5;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.Models;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etUsername, etEmail, etPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        etFullName = findViewById(R.id.etFullName);
        VietnameseTelexHelper.attach(etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {
        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ tên đăng nhập, email và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!username.matches("^[A-Za-z0-9_.]{3,50}$")) {
            etUsername.setError("Tên đăng nhập 3–50 ký tự, chỉ gồm chữ, số, _ và .");
            etUsername.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email không đúng định dạng");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 6 || password.length() > 72) {
            etPassword.setError("Mật khẩu phải từ 6 đến 72 ký tự");
            etPassword.requestFocus();
            return;
        }

        Models.RegisterRequest body = new Models.RegisterRequest(username, email, password, fullName);
        btnRegister.setEnabled(false);
        ApiClient.get(this).register(body).enqueue(new Callback<Models.RegisterResponse>() {
            @Override
            public void onResponse(Call<Models.RegisterResponse> call, Response<Models.RegisterResponse> r) {
                btnRegister.setEnabled(true);
                if (r.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công, hãy đăng nhập", Toast.LENGTH_LONG).show();
                    finish(); // quay ve man hinh dang nhap
                } else {
                    Toast.makeText(RegisterActivity.this, ApiClient.errorMessage(r), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Models.RegisterResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, "Không kết nối được server. Hãy kiểm tra Backend đã chạy chưa.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
