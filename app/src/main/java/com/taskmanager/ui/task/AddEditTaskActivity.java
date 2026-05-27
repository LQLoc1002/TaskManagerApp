package com.taskmanager.ui.task;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityAddEditTaskBinding;
import com.taskmanager.model.Deadline;
import com.taskmanager.model.Notification;
import com.taskmanager.model.ProjectMember;
import com.taskmanager.model.Schedule;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskProgress;
import com.taskmanager.model.User;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.NotificationHelper;
import com.taskmanager.R;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditTaskActivity extends AppCompatActivity {

    private static final String TAG = "AddEditTask";

    private ActivityAddEditTaskBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int editTaskId             = -1;
    private int projectId              = -1;
    private long selectedDueDateMillis = 0;
    private long presetDateMillis      = 0;
    private List<User> projectMembers  = new ArrayList<>();
    private int selectedAssigneeId     = -1;
    private int reminderOffsetMinutes  = 60;

    // Chế độ: false = deadline, true = lặp
    private boolean isRepeatMode = false;

    // Monthly repeat
    private long monthlyStartMillis = 0;
    private long monthlyEndMillis   = 0;   // 0 = không kết thúc
    private boolean monthlyNoEnd    = true;

    // Yearly repeat
    private long yearlyStartMillis = 0;
    private long yearlyEndMillis   = 0;    // 0 = không kết thúc
    private boolean yearlyNoEnd    = true;

    private static final String[] PRIORITY_VALUES = {"low","medium","high","critical"};
    private static final String[] PRIORITY_LABELS = {"Thấp","Trung bình","Cao","Khẩn cấp"};
    private static final String[] REMINDER_LABELS = {"1 giờ trước","1 ngày trước","1 tuần trước","Tùy chỉnh"};
    private static final int[]    REMINDER_MINUTES = {60, 1440, 10080, -1};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding  = ActivityAddEditTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        editTaskId       = getIntent().getIntExtra("taskId", -1);
        projectId        = getIntent().getIntExtra("projectId", -1);
        presetDateMillis = getIntent().getLongExtra("presetDate", 0);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(editTaskId != -1 ? "Sửa công việc" : "Thêm công việc");
        }

        binding.spinnerPriority.setAdapter(makeAdapter(PRIORITY_LABELS));
        binding.spinnerReminder.setAdapter(makeAdapter(REMINDER_LABELS));
        binding.spinnerReminder.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                if (REMINDER_MINUTES[pos] == -1) showCustomReminderDialog();
                else reminderOffsetMinutes = REMINDER_MINUTES[pos];
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Mode selection
        isRepeatMode = false;
        binding.panelDeadline.setVisibility(View.VISIBLE);
        binding.panelRepeat.setVisibility(View.GONE);

        binding.rgScheduleMode.setOnCheckedChangeListener((group, checkedId) -> {
            isRepeatMode = (checkedId == R.id.rbRepeat);
            binding.panelDeadline.setVisibility(isRepeatMode ? View.GONE : View.VISIBLE);
            binding.panelRepeat.setVisibility(isRepeatMode ? View.VISIBLE : View.GONE);
        });

        // Day-of-week checkboxes: uncheck monthly/yearly when day is picked
        View.OnClickListener dayClick = v -> {
            if (binding.cbMonthly.isChecked()) {
                binding.cbMonthly.setChecked(false);
                binding.panelMonthly.setVisibility(View.GONE);
            }
            if (binding.cbYearly.isChecked()) {
                binding.cbYearly.setChecked(false);
                binding.panelYearly.setVisibility(View.GONE);
            }
        };
        binding.cbMon.setOnClickListener(dayClick);
        binding.cbTue.setOnClickListener(dayClick);
        binding.cbWed.setOnClickListener(dayClick);
        binding.cbThu.setOnClickListener(dayClick);
        binding.cbFri.setOnClickListener(dayClick);
        binding.cbSat.setOnClickListener(dayClick);
        binding.cbSun.setOnClickListener(dayClick);

        // Monthly checkbox
        binding.cbMonthly.setOnCheckedChangeListener((cb, checked) -> {
            binding.panelMonthly.setVisibility(checked ? View.VISIBLE : View.GONE);
            if (checked) {
                // Uncheck all days and yearly
                uncheckAllDays();
                binding.cbYearly.setChecked(false);
                binding.panelYearly.setVisibility(View.GONE);
            }
        });

        // Monthly end radio
        binding.rgMonthlyEnd.setOnCheckedChangeListener((g, id) -> {
            monthlyNoEnd = (id == R.id.rbMonthlyNoEnd);
            binding.layoutMonthlyEndDate.setVisibility(monthlyNoEnd ? View.GONE : View.VISIBLE);
        });
        binding.btnPickMonthlyStart.setOnClickListener(v -> pickDate(result -> {
            monthlyStartMillis = result;
            binding.tvMonthlyStartDate.setText("Ngày bắt đầu: " + DateUtils.formatDateOnly(String.valueOf(result)));
        }));
        binding.btnPickMonthlyEnd.setOnClickListener(v -> pickDate(result -> {
            monthlyEndMillis = result;
            binding.tvMonthlyEndDate.setText(DateUtils.formatDateOnly(String.valueOf(result)));
        }));

        // Yearly checkbox
        binding.cbYearly.setOnCheckedChangeListener((cb, checked) -> {
            binding.panelYearly.setVisibility(checked ? View.VISIBLE : View.GONE);
            if (checked) {
                uncheckAllDays();
                binding.cbMonthly.setChecked(false);
                binding.panelMonthly.setVisibility(View.GONE);
            }
        });

        // Yearly end radio
        binding.rgYearlyEnd.setOnCheckedChangeListener((g, id) -> {
            yearlyNoEnd = (id == R.id.rbYearlyNoEnd);
            binding.layoutYearlyEndDate.setVisibility(yearlyNoEnd ? View.GONE : View.VISIBLE);
        });
        binding.btnPickYearlyStart.setOnClickListener(v -> pickDate(result -> {
            yearlyStartMillis = result;
            binding.tvYearlyStartDate.setText("Ngày trong năm: " + DateUtils.formatDateOnly(String.valueOf(result)));
        }));
        binding.btnPickYearlyEnd.setOnClickListener(v -> pickDate(result -> {
            yearlyEndMillis = result;
            binding.tvYearlyEndDate.setText(DateUtils.formatDateOnly(String.valueOf(result)));
        }));

        // Assignee
        if (projectId != -1) {
            binding.layoutAssignee.setVisibility(View.VISIBLE);
            loadProjectMembers();
        } else {
            binding.layoutAssignee.setVisibility(View.GONE);
        }

        if (presetDateMillis > 0) {
            selectedDueDateMillis = presetDateMillis;
            binding.tvDeadline.setText(DateUtils.formatTimestamp(String.valueOf(presetDateMillis)));
        }

        if (editTaskId != -1) loadTask(editTaskId);

        binding.btnPickDeadline.setOnClickListener(v -> pickDeadline());
        binding.btnSave.setOnClickListener(v -> saveTask());
    }

    interface DateCallback { void onDatePicked(long millis); }

    private void pickDate(DateCallback callback) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            cal.set(y, m, d, 0, 0, 0);
            callback.onDatePicked(cal.getTimeInMillis());
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void uncheckAllDays() {
        binding.cbMon.setChecked(false); binding.cbTue.setChecked(false);
        binding.cbWed.setChecked(false); binding.cbThu.setChecked(false);
        binding.cbFri.setChecked(false); binding.cbSat.setChecked(false);
        binding.cbSun.setChecked(false);
    }

    private ArrayAdapter<String> makeAdapter(String[] items) {
        ArrayAdapter<String> a = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private void showCustomReminderDialog() {
        EditText et = new EditText(this);
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        et.setHint("Số phút trước deadline");
        new AlertDialog.Builder(this)
            .setTitle("Tùy chỉnh thời gian nhắc")
            .setView(et)
            .setPositiveButton("Xác nhận", (d, w) -> {
                String val = et.getText().toString().trim();
                if (!val.isEmpty()) reminderOffsetMinutes = Integer.parseInt(val);
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void loadProjectMembers() {
        executor.execute(() -> {
            try {
                List<ProjectMember> pms = db.projectMemberDao().getMembersByProjectSync(projectId);
                List<User> users = new ArrayList<>();
                List<String> names = new ArrayList<>();
                names.add("Tự đảm nhận");
                for (ProjectMember pm : pms) {
                    User u = db.userDao().getUserByIdSync(pm.userId);
                    if (u != null) { users.add(u); names.add(u.fullName + " (@" + u.username + ")"); }
                }
                projectMembers = users;
                runOnUiThread(() -> {
                    ArrayAdapter<String> a = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, names);
                    a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerAssignee.setAdapter(a);
                    binding.spinnerAssignee.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                            selectedAssigneeId = (pos == 0 || pos > projectMembers.size())
                                ? -1 : projectMembers.get(pos - 1).id;
                        }
                        @Override public void onNothingSelected(AdapterView<?> p) {}
                    });
                });
            } catch (Exception e) { Log.e(TAG, "loadProjectMembers error", e); }
        });
    }

    private void pickDeadline() {
        Calendar cal = Calendar.getInstance();
        if (presetDateMillis > 0) cal.setTimeInMillis(presetDateMillis);
        new DatePickerDialog(this, (view, y, m, d) -> {
            cal.set(y, m, d);
            new TimePickerDialog(this, (v2, h, min) -> {
                cal.set(Calendar.HOUR_OF_DAY, h);
                cal.set(Calendar.MINUTE, min);
                selectedDueDateMillis = cal.getTimeInMillis();
                binding.tvDeadline.setText(DateUtils.formatTimestamp(String.valueOf(selectedDueDateMillis)));
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String title = binding.etTitle.getText().toString().trim();
        String desc  = binding.etDescription.getText().toString().trim();
        String cat   = binding.etCategory.getText().toString().trim();
        int priIdx   = binding.spinnerPriority.getSelectedItemPosition();

        if (TextUtils.isEmpty(title)) {
            binding.etTitle.setError("Nhập tiêu đề công việc");
            return;
        }

        // Read all UI state before background thread
        final boolean finalRepeat   = isRepeatMode;
        final boolean finalMonthly  = binding.cbMonthly.isChecked();
        final boolean finalYearly   = binding.cbYearly.isChecked();
        final List<Integer> selDays = getSelectedDaysOfWeek();
        final long fMonthlyStart    = monthlyStartMillis;
        final long fMonthlyEnd      = monthlyNoEnd ? 0 : monthlyEndMillis;
        final long fYearlyStart     = yearlyStartMillis;
        final long fYearlyEnd       = yearlyNoEnd ? 0 : yearlyEndMillis;

        // Validations
        if (finalRepeat) {
            if (finalMonthly && fMonthlyStart == 0) {
                Toast.makeText(this, "Vui lòng chọn ngày bắt đầu lặp tháng!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (finalYearly && fYearlyStart == 0) {
                Toast.makeText(this, "Vui lòng chọn ngày trong năm để lặp!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!finalMonthly && !finalYearly && selDays.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất một lựa chọn lặp!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        binding.btnSave.setEnabled(false);

        executor.execute(() -> {
            try {
                int creatorId  = session.getUserId();
                int assigneeId = (selectedAssigneeId != -1) ? selectedAssigneeId : creatorId;
                String now     = DateUtils.now();
                Integer projId = (projectId != -1) ? projectId : null;

                if (editTaskId == -1) {
                    Task task = new Task();
                    task.title = title; task.description = desc; task.category = cat;
                    task.priority = PRIORITY_VALUES[priIdx]; task.status = "todo";
                    task.usersId = assigneeId; task.createdBy = creatorId;
                    task.projectsId = projId; task.createdAt = now; task.updatedAt = now;

                    long taskId = db.taskDao().insert(task);

                    if (finalRepeat) {
                        if (finalMonthly) {
                            createMonthlyDeadlines((int) taskId, assigneeId, title,
                                fMonthlyStart, fMonthlyEnd, now);
                        } else if (finalYearly) {
                            createYearlyDeadlines((int) taskId, assigneeId, title,
                                fYearlyStart, fYearlyEnd, now);
                        } else if (!selDays.isEmpty()) {
                            createWeeklyDeadlines((int) taskId, assigneeId, title, selDays, now);
                        }
                    } else if (selectedDueDateMillis > 0) {
                        Deadline dl = new Deadline();
                        dl.taskId = (int) taskId; dl.userId = assigneeId;
                        dl.dueDateTime = String.valueOf(selectedDueDateMillis);
                        dl.reminderOffset = reminderOffsetMinutes;
                        dl.isNotified = 0; dl.status = "pending";
                        long dlId = db.deadlineDao().insert(dl);
                        db.taskDao().updateDeadlineId((int) taskId, (int) dlId, now);
                        long rt = selectedDueDateMillis - reminderOffsetMinutes * 60_000L;
                        if (rt > System.currentTimeMillis())
                            NotificationHelper.scheduleDeadlineReminder(this, (int) dlId,
                                "Sắp đến deadline!", "Công việc \"" + title + "\" sắp hết hạn!", rt);
                    }

                    Notification cn = new Notification();
                    cn.userId = creatorId; cn.taskId = (int) taskId; cn.type = "task_created";
                    cn.title = "✅ Tạo công việc thành công";
                    cn.message = "Công việc \"" + title + "\" đã được tạo.";
                    cn.isRead = 0; cn.sentAt = now;
                    db.notificationDao().insert(cn);

                    if (assigneeId != creatorId) {
                        Notification an = new Notification();
                        an.userId = assigneeId; an.taskId = (int) taskId; an.type = "task_assigned";
                        an.title = "📋 Được phân công công việc mới";
                        an.message = "Trưởng nhóm đã giao cho bạn công việc \"" + title + "\". Bạn có chấp nhận không?";
                        an.isRead = 0; an.sentAt = now;
                        db.notificationDao().insert(an);
                    }

                    if (projId != null) recalcProgress(projId);

                } else {
                    Task task = db.taskDao().getTaskByIdSync(editTaskId);
                    if (task != null) {
                        task.title = title; task.description = desc;
                        task.priority = PRIORITY_VALUES[priIdx]; task.category = cat;
                        task.usersId = assigneeId; task.updatedAt = now;
                        db.taskDao().update(task);
                        if (task.projectsId != null) recalcProgress(task.projectsId);
                    }
                }

                runOnUiThread(() -> {
                    binding.btnSave.setEnabled(true);
                    Toast.makeText(this, "Lưu thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                });

            } catch (Exception e) {
                Log.e(TAG, "saveTask error", e);
                runOnUiThread(() -> {
                    binding.btnSave.setEnabled(true);
                    Toast.makeText(this, "Lỗi khi lưu: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /** Lặp theo thứ trong tuần - tạo deadline cho 8 tuần tới */
    private void createWeeklyDeadlines(int taskId, int userId, String title,
                                        List<Integer> days, String now) {
        Schedule sch = new Schedule();
        sch.userId = userId; sch.title = title; sch.type = "weekly_days";
        sch.startDateTime = now; sch.endDateTime = "";
        long schedId = db.scheduleDao().insert(sch);
        Task saved = db.taskDao().getTaskByIdSync(taskId);
        if (saved != null) { saved.scheduleId = (int) schedId; db.taskDao().update(saved); }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 8); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0);
        Calendar end = Calendar.getInstance(); end.add(Calendar.WEEK_OF_YEAR, 8);

        boolean first = true; int count = 0;
        while (cal.before(end) && count < 56) {
            if (days.contains(cal.get(Calendar.DAY_OF_WEEK))) {
                Deadline dl = new Deadline();
                dl.taskId = taskId; dl.userId = userId;
                dl.dueDateTime = String.valueOf(cal.getTimeInMillis());
                dl.reminderOffset = reminderOffsetMinutes > 0 ? reminderOffsetMinutes : 60;
                dl.isNotified = 0; dl.status = "pending";
                long dlId = db.deadlineDao().insert(dl);
                if (first) { db.taskDao().updateDeadlineId(taskId, (int) dlId, now); first = false; }
                count++;
            }
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        Log.d(TAG, "Tạo " + count + " deadline tuần cho task " + taskId);
    }

    /** Lặp theo tháng - mỗi tháng 1 lần vào ngày đã chọn */
    private void createMonthlyDeadlines(int taskId, int userId, String title,
                                         long startMillis, long endMillis, String now) {
        Schedule sch = new Schedule();
        sch.userId = userId; sch.title = title; sch.type = "monthly";
        sch.startDateTime = String.valueOf(startMillis);
        sch.endDateTime   = endMillis > 0 ? String.valueOf(endMillis) : "";
        long schedId = db.scheduleDao().insert(sch);
        Task saved = db.taskDao().getTaskByIdSync(taskId);
        if (saved != null) { saved.scheduleId = (int) schedId; db.taskDao().update(saved); }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startMillis);
        cal.set(Calendar.HOUR_OF_DAY, 8); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0);
        int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);

        // End: either specified end date or 2 years from start
        Calendar endCal = Calendar.getInstance();
        if (endMillis > 0) {
            endCal.setTimeInMillis(endMillis);
        } else {
            endCal.setTimeInMillis(startMillis);
            endCal.add(Calendar.YEAR, 2);
        }

        boolean first = true; int count = 0;
        while (!cal.after(endCal) && count < 120) {
            // Clamp day to last day of month
            int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            cal.set(Calendar.DAY_OF_MONTH, Math.min(dayOfMonth, maxDay));

            if (!cal.after(endCal)) {
                Deadline dl = new Deadline();
                dl.taskId = taskId; dl.userId = userId;
                dl.dueDateTime = String.valueOf(cal.getTimeInMillis());
                dl.reminderOffset = reminderOffsetMinutes > 0 ? reminderOffsetMinutes : 60;
                dl.isNotified = 0; dl.status = "pending";
                long dlId = db.deadlineDao().insert(dl);
                if (first) { db.taskDao().updateDeadlineId(taskId, (int) dlId, now); first = false; }
                count++;
            }
            cal.add(Calendar.MONTH, 1);
        }
        Log.d(TAG, "Tạo " + count + " deadline tháng cho task " + taskId);
    }

    /** Lặp theo năm - mỗi năm 1 lần vào ngày/tháng đã chọn */
    private void createYearlyDeadlines(int taskId, int userId, String title,
                                        long startMillis, long endMillis, String now) {
        Schedule sch = new Schedule();
        sch.userId = userId; sch.title = title; sch.type = "yearly";
        sch.startDateTime = String.valueOf(startMillis);
        sch.endDateTime   = endMillis > 0 ? String.valueOf(endMillis) : "";
        long schedId = db.scheduleDao().insert(sch);
        Task saved = db.taskDao().getTaskByIdSync(taskId);
        if (saved != null) { saved.scheduleId = (int) schedId; db.taskDao().update(saved); }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startMillis);
        cal.set(Calendar.HOUR_OF_DAY, 8); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0);
        int month = cal.get(Calendar.MONTH);
        int day   = cal.get(Calendar.DAY_OF_MONTH);

        Calendar endCal = Calendar.getInstance();
        if (endMillis > 0) {
            endCal.setTimeInMillis(endMillis);
        } else {
            endCal.setTimeInMillis(startMillis);
            endCal.add(Calendar.YEAR, 10);
        }

        boolean first = true; int count = 0;
        while (!cal.after(endCal) && count < 50) {
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, Math.min(day, cal.getActualMaximum(Calendar.DAY_OF_MONTH)));

            if (!cal.after(endCal)) {
                Deadline dl = new Deadline();
                dl.taskId = taskId; dl.userId = userId;
                dl.dueDateTime = String.valueOf(cal.getTimeInMillis());
                dl.reminderOffset = reminderOffsetMinutes > 0 ? reminderOffsetMinutes : 60;
                dl.isNotified = 0; dl.status = "pending";
                long dlId = db.deadlineDao().insert(dl);
                if (first) { db.taskDao().updateDeadlineId(taskId, (int) dlId, now); first = false; }
                count++;
            }
            cal.add(Calendar.YEAR, 1);
        }
        Log.d(TAG, "Tạo " + count + " deadline năm cho task " + taskId);
    }

    private List<Integer> getSelectedDaysOfWeek() {
        List<Integer> days = new ArrayList<>();
        if (binding.cbMon.isChecked()) days.add(Calendar.MONDAY);
        if (binding.cbTue.isChecked()) days.add(Calendar.TUESDAY);
        if (binding.cbWed.isChecked()) days.add(Calendar.WEDNESDAY);
        if (binding.cbThu.isChecked()) days.add(Calendar.THURSDAY);
        if (binding.cbFri.isChecked()) days.add(Calendar.FRIDAY);
        if (binding.cbSat.isChecked()) days.add(Calendar.SATURDAY);
        if (binding.cbSun.isChecked()) days.add(Calendar.SUNDAY);
        return days;
    }

    private void recalcProgress(int projId) {
        try {
            List<Task> tasks = db.taskDao().getTasksByProjectSync(projId);
            if (tasks == null || tasks.isEmpty()) return;
            int sum = 0;
            for (Task t : tasks) {
                Task f = db.taskDao().getTaskByIdSync(t.id);
                if (f == null) continue;
                int pct = "done".equals(f.status) ? 100 : 0;
                com.taskmanager.model.TaskProgress lp = db.taskProgressDao().getLatestProgressSync(f.id);
                if (lp != null && !"done".equals(f.status)) pct = lp.progressPercent;
                sum += pct;
            }
            db.projectDao().updateProgress(projId, String.valueOf(sum / tasks.size()), DateUtils.now());
        } catch (Exception e) { Log.e(TAG, "recalcProgress error", e); }
    }

    private void loadTask(int taskId) {
        executor.execute(() -> {
            try {
                Task task = db.taskDao().getTaskByIdSync(taskId);
                if (task == null) return;
                runOnUiThread(() -> {
                    binding.etTitle.setText(task.title);
                    binding.etDescription.setText(task.description != null ? task.description : "");
                    binding.etCategory.setText(task.category != null ? task.category : "");
                    for (int i = 0; i < PRIORITY_VALUES.length; i++)
                        if (PRIORITY_VALUES[i].equals(task.priority)) { binding.spinnerPriority.setSelection(i); break; }
                });
            } catch (Exception e) { Log.e(TAG, "loadTask error", e); }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
