package vn.edu.baicuoikynhom5;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.Models;
import vn.edu.baicuoikynhom5.api.TokenStore;

public class LoginActivity extends AppCompatActivity {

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
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.btnGoRegister).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Nhập email và mật khẩu", Toast.LENGTH_SHORT).show();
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
                            store.save(r.body().token, u.fullName != null ? u.fullName : u.username);
                            openTasks();
                        } else {
                            Toast.makeText(LoginActivity.this, ApiClient.errorMessage(r), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Models.LoginResponse> call, Throwable t) {
                        btnLogin.setEnabled(true);
                        Toast.makeText(LoginActivity.this, "Không kết nối được server. Hãy kiểm tra Backend đã chạy chưa.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void openTasks() {
        startActivity(new Intent(this, TaskListActivity.class));
        finish();
    }
}
