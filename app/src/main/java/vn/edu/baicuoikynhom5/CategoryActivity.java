package vn.edu.baicuoikynhom5;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.ApiService;
import vn.edu.baicuoikynhom5.api.Models;

/** Quản lý danh mục: xem, thêm, xóa. (Xóa danh mục không xóa task: task chuyển về "không có danh mục".) */
public class CategoryActivity extends AppCompatActivity {

    private static final String[] COLOR_NAMES = {"Xanh lá", "Xanh dương", "Cam", "Đỏ", "Tím", "Hồng"};
    private static final String[] COLOR_VALUES = {"#4CAF50", "#2196F3", "#FF9800", "#F44336", "#7E57C2", "#EC407A"};

    private ApiService api;
    private final List<Models.Category> items = new ArrayList<>();
    private RecyclerView.Adapter<Holder> adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);
        api = ApiClient.get(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAdd).setOnClickListener(v -> showAddDialog());

        adapter = new RecyclerView.Adapter<Holder>() {
            @NonNull
            @Override
            public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false));
            }

            @Override
            public void onBindViewHolder(@NonNull Holder h, int position) {
                Models.Category c = items.get(position);
                h.name.setText(c.name);

                // Parse màu — mặc định tím nếu lỗi
                int colorInt = Color.parseColor("#7E57C2");
                try {
                    colorInt = Color.parseColor(c.color);
                } catch (Exception ignored) { }

                // Tạo hình tròn màu trực tiếp bằng GradientDrawable
                // (setBackgroundTintList không ổn định trên mọi thiết bị)
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(colorInt);
                h.color.setBackground(circle);

                // Chọn icon theo tên danh mục
                String lower = c.name != null ? c.name.toLowerCase() : "";
                if (lower.contains("học") || lower.contains("hoc") || lower.contains("study") || lower.contains("sách")) {
                    h.color.setImageResource(R.drawable.ic_sparkle);
                } else if (lower.contains("việc") || lower.contains("viec") || lower.contains("work") || lower.contains("công") || lower.contains("cong")) {
                    h.color.setImageResource(R.drawable.ic_calendar);
                } else if (lower.contains("nhân") || lower.contains("nhan") || lower.contains("personal") || lower.contains("tôi")) {
                    h.color.setImageResource(R.drawable.ic_person);
                } else {
                    h.color.setImageResource(R.drawable.ic_tag);
                }
                // Icon luôn trắng để nổi bật trên nền màu
                h.color.setColorFilter(Color.WHITE);

                h.delete.setOnClickListener(v -> confirmDelete(c));
            }

            @Override
            public int getItemCount() { return items.size(); }
        };
        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        api.getCategories().enqueue(new Callback<List<Models.Category>>() {
            @Override
            public void onResponse(Call<List<Models.Category>> call, Response<List<Models.Category>> r) {
                if (r.isSuccessful() && r.body() != null) {
                    items.clear();
                    items.addAll(r.body());
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    handleError(r);
                }
            }

            @Override
            public void onFailure(Call<List<Models.Category>> call, Throwable t) { networkError(); }
        });
    }

    private void showAddDialog() {
        final EditText et = new EditText(this);
        et.setHint("Tên danh mục");
        et.setSingleLine(true);
        VietnameseTelexHelper.attach(et);
        final android.widget.Spinner spColor = new android.widget.Spinner(this);
        spColor.setAdapter(new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, COLOR_NAMES));
        android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(et);
        box.addView(spColor);
        new AlertDialog.Builder(this)
                .setTitle("Thêm danh mục")
                .setView(box)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Thêm", (d, w) -> {
                    String name = et.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Tên danh mục không được để trống", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    api.createCategory(new Models.CategoryRequest(name, COLOR_VALUES[spColor.getSelectedItemPosition()]))
                            .enqueue(new Callback<Models.Category>() {
                                @Override
                                public void onResponse(Call<Models.Category> call, Response<Models.Category> r) {
                                    if (r.isSuccessful()) load();
                                    else handleError(r);
                                }

                                @Override
                                public void onFailure(Call<Models.Category> call, Throwable t) { networkError(); }
                            });
                }).show();
    }

    private void confirmDelete(Models.Category c) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa danh mục \"" + c.name + "\"?")
                .setMessage("Các công việc thuộc danh mục này vẫn được giữ lại.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) -> api.deleteCategory(c.id).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> r) {
                        if (r.isSuccessful()) load();
                        else handleError(r);
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) { networkError(); }
                })).show();
    }

    private void handleError(Response<?> r) {
        if (r.code() == 401) {
            Toast.makeText(this, "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại", Toast.LENGTH_LONG).show();
            new vn.edu.baicuoikynhom5.api.TokenStore(this).clear();
            android.content.Intent i = new android.content.Intent(this, LoginActivity.class);
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, ApiClient.errorMessage(r), Toast.LENGTH_LONG).show();
        }
    }

    private void networkError() {
        Toast.makeText(this, "Không kết nối được server. Hãy kiểm tra Backend đã chạy chưa.", Toast.LENGTH_LONG).show();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView color;
        final TextView name;
        final View delete;
        Holder(View v) {
            super(v);
            color = v.findViewById(R.id.viewColor);
            name = v.findViewById(R.id.tvName);
            delete = v.findViewById(R.id.btnDelete);
        }
    }
}
