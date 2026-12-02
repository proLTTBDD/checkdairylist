package vn.edu.baicuoikynhom5;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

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

                int colorInt = Color.parseColor("#7E57C2");
                try {
                    colorInt = Color.parseColor(c.color);
                } catch (Exception ignored) {
                }

                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(colorInt);
                h.color.setBackground(circle);

                h.color.setImageResource(UiDialogs.categoryIconRes(c.name));
                h.color.setColorFilter(Color.WHITE);

                h.delete.setOnClickListener(v -> confirmDelete(c));
            }

            @Override
            public int getItemCount() {
                return items.size();
            }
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
            public void onFailure(Call<List<Models.Category>> call, Throwable t) {
                networkError();
            }
        });
    }

    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        BottomSheetDialog dialog = UiDialogs.createBottomSheet(this, view);

        TextInputLayout tilName = view.findViewById(R.id.tilCategoryName);
        EditText etName = view.findViewById(R.id.etCategoryName);
        LinearLayout containerColors = view.findViewById(R.id.containerColors);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelCategory);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveCategory);

        VietnameseTelexHelper.attach(etName);
        LoginActivity.applySingleLineInputGuard(etName);

        final int[] selectedColorIndex = {4}; // Mặc định màu Tím chủ đạo (#7E57C2)
        final List<ImageView> checkIcons = new ArrayList<>();
        final List<FrameLayout> swatchFrames = new ArrayList<>();

        float density = getResources().getDisplayMetrics().density;
        int swatchSize = (int) (42 * density);
        int checkSize = (int) (20 * density);

        for (int i = 0; i < COLOR_VALUES.length; i++) {
            final int index = i;
            int colorInt = Color.parseColor(COLOR_VALUES[i]);

            LinearLayout wrapper = new LinearLayout(this);
            wrapper.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            wrapper.setGravity(Gravity.CENTER);

            FrameLayout swatch = new FrameLayout(this);
            swatch.setLayoutParams(new LinearLayout.LayoutParams(swatchSize, swatchSize));
            swatch.setClickable(true);
            swatch.setFocusable(true);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(colorInt);
            swatch.setBackground(circle);

            ImageView ivCheck = new ImageView(this);
            FrameLayout.LayoutParams checkLp = new FrameLayout.LayoutParams(checkSize, checkSize, Gravity.CENTER);
            ivCheck.setLayoutParams(checkLp);
            ivCheck.setImageResource(R.drawable.ic_check);
            ivCheck.setColorFilter(Color.WHITE);
            ivCheck.setVisibility(i == selectedColorIndex[0] ? View.VISIBLE : View.GONE);

            swatch.addView(ivCheck);
            wrapper.addView(swatch);
            containerColors.addView(wrapper);

            checkIcons.add(ivCheck);
            swatchFrames.add(swatch);

            swatch.setOnClickListener(v -> {
                selectedColorIndex[0] = index;
                for (int j = 0; j < checkIcons.size(); j++) {
                    checkIcons.get(j).setVisibility(j == index ? View.VISIBLE : View.GONE);
                    swatchFrames.get(j).setScaleX(j == index ? 1.12f : 1.0f);
                    swatchFrames.get(j).setScaleY(j == index ? 1.12f : 1.0f);
                }
            });
            swatch.setScaleX(i == selectedColorIndex[0] ? 1.12f : 1.0f);
            swatch.setScaleY(i == selectedColorIndex[0] ? 1.12f : 1.0f);
        }

        Runnable submitAction = () -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                tilName.setError("Vui lòng nhập tên danh mục");
                return;
            }
            tilName.setError(null);
            btnSave.setEnabled(false);
            api.createCategory(new Models.CategoryRequest(name, COLOR_VALUES[selectedColorIndex[0]]))
                    .enqueue(new Callback<Models.Category>() {
                        @Override
                        public void onResponse(Call<Models.Category> call, Response<Models.Category> r) {
                            btnSave.setEnabled(true);
                            if (r.isSuccessful()) {
                                dialog.dismiss();
                                UiNotifier.showSuccess(CategoryActivity.this, "Đã lưu danh mục mới", name);
                                load();
                            } else {
                                handleError(r);
                            }
                        }

                        @Override
                        public void onFailure(Call<Models.Category> call, Throwable t) {
                            btnSave.setEnabled(true);
                            networkError();
                        }
                    });
        };

        etName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitAction.run();
                return true;
            }
            return false;
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> submitAction.run());

        dialog.show();
    }

    private void confirmDelete(Models.Category c) {
        UiDialogs.showConfirmDialog(
                this,
                R.drawable.ic_delete,
                getColor(R.color.rose_container),
                getColor(R.color.rose_primary),
                "Xóa danh mục \"" + c.name + "\"?",
                "Các công việc thuộc danh mục này vẫn được giữ lại và chuyển về chưa phân loại.",
                "Xóa danh mục",
                getColor(R.color.rose_primary),
                () -> api.deleteCategory(c.id).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> r) {
                        if (r.isSuccessful()) {
                            UiNotifier.showInfo(CategoryActivity.this, R.drawable.ic_delete, "Đã xóa danh mục", c.name);
                            load();
                        } else {
                            handleError(r);
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        networkError();
                    }
                })
        );
    }

    private void handleError(Response<?> r) {
        if (r.code() == 401) {
            UiNotifier.queueForNextScreen(
                    UiNotifier.Type.WARNING,
                    R.drawable.ic_lock,
                    "Phiên đăng nhập đã hết hạn",
                    "Vui lòng đăng nhập lại để tiếp tục"
            );
            new vn.edu.baicuoikynhom5.api.TokenStore(this).clear();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        } else {
            UiNotifier.showError(this, "Thao tác không thành công", ApiClient.errorMessage(r));
        }
    }

    private void networkError() {
        UiNotifier.showError(this, "Không kết nối được máy chủ", "Hãy kiểm tra mạng hoặc Backend đã khởi động chưa");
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
