package vn.edu.baicuoikynhom5;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.ApiService;
import vn.edu.baicuoikynhom5.api.Models;
import vn.edu.baicuoikynhom5.reminder.ReminderScheduler;

/**
 * Màn hình Thêm / Sửa công việc với trải nghiệm chọn ngày giờ thông minh:
 *  - 1 chạm chọn ngày (Hôm nay, Ngày mai, 2 ngày nữa, hoặc lịch MaterialDatePicker)
 *  - 1 chạm chọn giờ (Cả ngày, 09:00 Sáng, 14:00 Chiều, 20:00 Tối, hoặc MaterialTimePicker)
 *  - Xem trước lịch trình kèm đếm ngược thông báo trực quan
 */
public class TaskEditActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private static final String[] PRIORITY_VALUES = {"LOW", "MEDIUM", "HIGH"};
    private static final int[] PRIORITY_CHIPS = {R.id.chipLow, R.id.chipMedium, R.id.chipHigh};
    private static final String[] STATUS_VALUES = {"TODO", "IN_PROGRESS", "DONE"};
    private static final int[] STATUS_CHIPS = {R.id.chipTodo, R.id.chipProgress, R.id.chipDone};

    private ApiService api;
    private EditText etTitle, etDescription;
    private TextView tvScreenTitle, tvSelectedDateDisplay, tvSelectedTimeDisplay, tvTimeActionHint;
    private View cardPickDate, cardPickTime, btnClearTime;
    private ChipGroup cgPriority, cgStatus, cgCategories;
    private Button btnSave, btnSaveTop;

    private String selectedDate;
    private String selectedTime = null; // null = ca ngay
    private Long selectedCategoryId = null;

    private final List<Models.Category> categories = new ArrayList<>();
    private long taskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_edit);
        api = ApiClient.get(this);
        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        tvScreenTitle.setText(taskId > 0 ? "Sửa công việc" : "Thêm công việc mới");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        VietnameseTelexHelper.attach(etTitle);
        VietnameseTelexHelper.attach(etDescription);

        // Tự động rà soát hoàn thiện dấu tiếng Việt khi người dùng chuyển qua ô khác
        etTitle.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String cur = etTitle.getText().toString();
                String accented = VietnameseTelexHelper.autoAccentSentence(cur);
                if (!accented.equals(cur)) {
                    etTitle.setText(accented);
                    etTitle.setSelection(accented.length());
                }
            }
        });
        etDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String cur = etDescription.getText().toString();
                String accented = VietnameseTelexHelper.autoAccentSentence(cur);
                if (!accented.equals(cur)) {
                    etDescription.setText(accented);
                    etDescription.setSelection(accented.length());
                }
            }
        });

        // 1 chạm chọn ngày - 1 chạm chọn giờ
        cardPickDate = findViewById(R.id.cardPickDate);
        tvSelectedDateDisplay = findViewById(R.id.tvSelectedDateDisplay);

        cardPickTime = findViewById(R.id.cardPickTime);
        tvSelectedTimeDisplay = findViewById(R.id.tvSelectedTimeDisplay);
        tvTimeActionHint = findViewById(R.id.tvTimeActionHint);
        btnClearTime = findViewById(R.id.btnClearTime);

        cgPriority = findViewById(R.id.cgPriority);
        cgStatus = findViewById(R.id.cgStatus);
        cgCategories = findViewById(R.id.cgCategories);

        btnSave = findViewById(R.id.btnSave);
        btnSaveTop = findViewById(R.id.btnSaveTop);

        btnSave.setOnClickListener(v -> save());
        btnSaveTop.setOnClickListener(v -> save());

        // Khởi tạo mặc định: Hôm nay (hoặc ngày truyền sang từ bộ lọc), cả ngày
        String initDate = getIntent().getStringExtra("initial_date");
        if (initDate != null && !initDate.isEmpty()) {
            selectedDate = initDate;
        } else {
            selectedDate = TimeUtil.today();
        }
        setupDatePicker();
        setupTimePicker();

        loadCategories();
    }

    private void setupDatePicker() {
        cardPickDate.setOnClickListener(v -> openMaterialDatePicker());
        updateDateDisplay();
    }

    private void updateDateDisplay() {
        if (selectedDate == null) {
            selectedDate = TimeUtil.today();
        }
        String formatted = formatDateVietnamese(selectedDate);
        if (selectedDate.equals(TimeUtil.today())) {
            tvSelectedDateDisplay.setText("Hôm nay (" + formatted + ")");
        } else if (selectedDate.equals(addDays(1))) {
            tvSelectedDateDisplay.setText("Ngày mai (" + formatted + ")");
        } else {
            tvSelectedDateDisplay.setText(formatted);
        }
    }

    private static String formatDateVietnamese(String yyyyMMdd) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(yyyyMMdd);
            return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(d);
        } catch (Exception e) {
            return yyyyMMdd;
        }
    }

    private void openMaterialDatePicker() {
        long currentSelection = MaterialDatePicker.todayInUtcMilliseconds();
        if (selectedDate != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = sdf.parse(selectedDate);
                if (d != null) currentSelection = d.getTime();
            } catch (Exception ignored) { }
        }
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Chọn ngày thực hiện")
                .setSelection(currentSelection)
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            selectedDate = sdf.format(new Date(selection));
            updateDateDisplay();
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void setupTimePicker() {
        cardPickTime.setOnClickListener(v -> openMaterialTimePicker());
        btnClearTime.setOnClickListener(v -> {
            selectedTime = null;
            updateTimeDisplay();
        });
        updateTimeDisplay();
    }

    private void updateTimeDisplay() {
        if (selectedTime == null) {
            tvSelectedTimeDisplay.setText("Cả ngày (Bấm để đặt giờ)");
            tvSelectedTimeDisplay.setTextColor(getColor(R.color.text_secondary));
            if (tvTimeActionHint != null) {
                tvTimeActionHint.setText("Chọn giờ ⏰");
            }
            btnClearTime.setVisibility(View.GONE);
        } else {
            tvSelectedTimeDisplay.setText("⏰ " + selectedTime);
            tvSelectedTimeDisplay.setTextColor(getColor(R.color.indigo_primary));
            if (tvTimeActionHint != null) {
                tvTimeActionHint.setText("Đổi giờ ⏰");
            }
            btnClearTime.setVisibility(View.VISIBLE);
        }
    }

    private void openMaterialTimePicker() {
        int h = 9, m = 0;
        if (selectedTime != null && selectedTime.length() >= 5) {
            try {
                h = Integer.parseInt(selectedTime.substring(0, 2));
                m = Integer.parseInt(selectedTime.substring(3, 5));
            } catch (Exception ignored) { }
        }
        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(h)
                .setMinute(m)
                .setTitleText("Chọn giờ nhắc việc")
                .build();

        timePicker.addOnPositiveButtonClickListener(v -> {
            selectedTime = String.format(Locale.US, "%02d:%02d", timePicker.getHour(), timePicker.getMinute());
            updateTimeDisplay();
        });

        timePicker.show(getSupportFragmentManager(), "TIME_PICKER");
    }

    private static String addDays(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    private void loadCategories() {
        api.getCategories().enqueue(new Callback<List<Models.Category>>() {
            @Override
            public void onResponse(Call<List<Models.Category>> call, Response<List<Models.Category>> r) {
                categories.clear();
                if (r.isSuccessful() && r.body() != null) {
                    categories.addAll(r.body());
                }
                renderCategoryChips();
                if (taskId > 0) loadTask();
            }

            @Override
            public void onFailure(Call<List<Models.Category>> call, Throwable t) {
                renderCategoryChips();
                if (taskId > 0) loadTask();
            }
        });
    }

    private void renderCategoryChips() {
        cgCategories.removeAllViews();

        // Chip mac dinh: Khong co danh muc
        Chip noneChip = new Chip(this);
        noneChip.setText("Không phân loại");
        noneChip.setCheckable(true);
        noneChip.setChecked(selectedCategoryId == null);
        noneChip.setOnClickListener(v -> selectedCategoryId = null);
        cgCategories.addView(noneChip);

        // Cac danh muc nguoi dung
        for (Models.Category c : categories) {
            Chip chip = new Chip(this);
            chip.setText(c.name);
            chip.setCheckable(true);
            try {
                int col = Color.parseColor(c.color);
                chip.setChipIconResource(R.drawable.bg_dot);
                chip.setChipIconTint(ColorStateList.valueOf(col));
                chip.setChipIconVisible(true);
            } catch (Exception ignored) { }

            if (selectedCategoryId != null && selectedCategoryId.equals(c.id)) {
                chip.setChecked(true);
            }
            chip.setOnClickListener(v -> selectedCategoryId = c.id);
            cgCategories.addView(chip);
        }
    }

    private void loadTask() {
        api.getTask(taskId).enqueue(new Callback<Models.Task>() {
            @Override
            public void onResponse(Call<Models.Task> call, Response<Models.Task> r) {
                if (!r.isSuccessful() || r.body() == null) {
                    Toast.makeText(TaskEditActivity.this, ApiClient.errorMessage(r), Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                Models.Task t = r.body();
                etTitle.setText(t.title);
                etDescription.setText(t.description != null ? t.description : "");
                selectedDate = t.taskDate;
                selectedTime = TimeUtil.hhmm(t.taskTime);
                selectedCategoryId = t.categoryId;

                // Cập nhật hiển thị ngày và giờ
                updateDateDisplay();
                updateTimeDisplay();

                cgPriority.check(PRIORITY_CHIPS[indexOf(PRIORITY_VALUES, t.priority)]);
                cgStatus.check(STATUS_CHIPS[indexOf(STATUS_VALUES, t.status)]);
                renderCategoryChips();
            }

            @Override
            public void onFailure(Call<Models.Task> call, Throwable t) {
                Toast.makeText(TaskEditActivity.this, "Không kết nối được server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static int indexOf(String[] arr, String v) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return 0;
    }

    private static String checked(ChipGroup g, int[] chips, String[] values, String def) {
        for (int i = 0; i < chips.length; i++) if (g.getCheckedChipId() == chips[i]) return values[i];
        return def;
    }

    private void save() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tiêu đề công việc", Toast.LENGTH_SHORT).show();
            etTitle.requestFocus();
            return;
        }

        // Tu dong them dau neu nguoi dung go chua kip bam nut
        title = VietnameseTelexHelper.autoAccentSentence(title);
        etTitle.setText(title);

        String desc = etDescription.getText().toString().trim();
        if (!desc.isEmpty()) {
            desc = VietnameseTelexHelper.autoAccentSentence(desc);
            etDescription.setText(desc);
        }

        btnSave.setEnabled(false);
        btnSaveTop.setEnabled(false);

        Models.TaskRequest body = new Models.TaskRequest();
        body.title = title;
        body.description = desc;
        body.taskDate = selectedDate;
        body.taskTime = selectedTime;
        body.priority = checked(cgPriority, PRIORITY_CHIPS, PRIORITY_VALUES, "MEDIUM");
        body.status = checked(cgStatus, STATUS_CHIPS, STATUS_VALUES, "TODO");
        body.categoryId = selectedCategoryId;

        Call<Models.Task> call = taskId > 0 ? api.updateTask(taskId, body) : api.createTask(body);
        call.enqueue(new Callback<Models.Task>() {
            @Override
            public void onResponse(Call<Models.Task> c, Response<Models.Task> r) {
                btnSave.setEnabled(true);
                btnSaveTop.setEnabled(true);
                if (r.isSuccessful() && r.body() != null) {
                    ReminderScheduler.schedule(TaskEditActivity.this, r.body());
                    if (r.body().taskTime != null) {
                        Toast.makeText(TaskEditActivity.this,
                                "✅ Đã lưu! Sẽ nhắc việc lúc " + TimeUtil.hhmm(r.body().taskTime),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(TaskEditActivity.this, "✅ Đã lưu công việc thành công", Toast.LENGTH_SHORT).show();
                    }
                    finish();
                } else {
                    Toast.makeText(TaskEditActivity.this, ApiClient.errorMessage(r), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Models.Task> c, Throwable t) {
                btnSave.setEnabled(true);
                btnSaveTop.setEnabled(true);
                Toast.makeText(TaskEditActivity.this, "Không kết nối được server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
