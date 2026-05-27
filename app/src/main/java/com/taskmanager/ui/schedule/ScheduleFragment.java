package com.taskmanager.ui.schedule;

import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.FragmentScheduleBinding;
import com.taskmanager.model.Deadline;
import com.taskmanager.model.Task;
import com.taskmanager.ui.task.AddEditTaskActivity;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScheduleFragment extends Fragment {
    private FragmentScheduleBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Calendar currentMonth = Calendar.getInstance();
    // Key = "yyyy-MM-dd", Value = list of DeadlineInfo (deduplicated by taskId)
    private final Map<String, List<DeadlineInfo>> deadlineMap = new HashMap<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle s) {
        binding = FragmentScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        binding.btnPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            renderCalendar(); // chỉ re-render, không reload data
        });
        binding.btnNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            renderCalendar();
        });

        // Observe ONCE - LiveData will update automatically
        observeDeadlines();
    }

    private void observeDeadlines() {
        int userId = session.getUserId();
        // Show ALL deadlines including recurring ones (each occurrence = 1 dot on its day)
        db.deadlineDao().getDeadlinesByUser(userId).observe(getViewLifecycleOwner(), deadlines -> {
            executor.execute(() -> {
                deadlineMap.clear();
                SimpleDateFormat kf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

                // Cache task info to avoid repeated DB queries
                java.util.Map<Integer, Task> taskCache = new java.util.HashMap<>();

                for (Deadline dl : deadlines) {
                    if (dl.taskId == null || dl.dueDateTime == null) continue;
                    try {
                        long ms = Long.parseLong(dl.dueDateTime);
                        if (ms <= 0) continue;

                        Calendar c = Calendar.getInstance();
                        c.setTimeInMillis(ms);
                        String key = kf.format(c.getTime());

                        // Get task info (use cache)
                        Task t = taskCache.get(dl.taskId);
                        if (t == null) {
                            t = db.taskDao().getTaskByIdSync(dl.taskId);
                            if (t != null) taskCache.put(dl.taskId, t);
                        }

                        String priority = (t != null && t.priority != null) ? t.priority : "medium";
                        String title    = (t != null && t.title    != null) ? t.title    : "Deadline";

                        // Check if task has schedule (recurring) - add label
                        if (t != null && t.scheduleId != null) {
                            // It's a recurring task - show repeat icon
                            title = "🔁 " + title;
                        }

                        if (!deadlineMap.containsKey(key))
                            deadlineMap.put(key, new ArrayList<>());

                        // Each deadline occurrence gets its own entry on the calendar
                        deadlineMap.get(key).add(
                            new DeadlineInfo(title, priority,
                                DateUtils.formatTimestamp(dl.dueDateTime), ms, dl.taskId));
                    } catch (Exception ignored) {}
                }
                requireActivity().runOnUiThread(this::renderCalendar);
            });
        });
    }

    private void renderCalendar() {
        if (binding == null) return;
        binding.calendarGrid.removeAllViews();

        SimpleDateFormat mf = new SimpleDateFormat("MMMM yyyy", new Locale("vi", "VN"));
        binding.tvMonthYear.setText(mf.format(currentMonth.getTime()));

        String[] dayNames = {"CN","T2","T3","T4","T5","T6","T7"};
        for (String d : dayNames) binding.calendarGrid.addView(makeDayHeader(d));

        Calendar first = (Calendar) currentMonth.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int startDow    = first.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
        int year  = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH);

        for (int i = 0; i < startDow; i++) binding.calendarGrid.addView(makeEmptyCell());

        SimpleDateFormat kf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar today = Calendar.getInstance();

        for (int day = 1; day <= daysInMonth; day++) {
            Calendar c = Calendar.getInstance();
            c.set(year, month, day, 0, 0, 0);
            String key = kf.format(c.getTime());
            boolean isToday = (today.get(Calendar.YEAR)  == year  &&
                               today.get(Calendar.MONTH) == month &&
                               today.get(Calendar.DAY_OF_MONTH) == day);
            binding.calendarGrid.addView(
                makeDayCell(day, deadlineMap.get(key), isToday, key, c.getTimeInMillis()));
        }
    }

    private TextView makeDayHeader(String text) {
        TextView tv = new TextView(requireContext());
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0; lp.height = dpToPx(36);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        tv.setLayoutParams(lp);
        tv.setText(text); tv.setGravity(Gravity.CENTER);
        tv.setTextSize(12); tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(0xFF6200EE);
        return tv;
    }

    private View makeEmptyCell() {
        View v = new View(requireContext());
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0; lp.height = dpToPx(56);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        v.setLayoutParams(lp);
        return v;
    }

    private View makeDayCell(int day, List<DeadlineInfo> infos,
                              boolean isToday, String key, long dayMillis) {
        LinearLayout cell = new LinearLayout(requireContext());
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0; lp.height = dpToPx(58);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(2, 2, 2, 2);
        cell.setLayoutParams(lp);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        cell.setPadding(2, 4, 2, 4);
        cell.setBackgroundColor(isToday ? 0xFFEDE7F6 : 0xFFFFFFFF);

        TextView tvDay = new TextView(requireContext());
        tvDay.setText(String.valueOf(day));
        tvDay.setGravity(Gravity.CENTER);
        tvDay.setTextSize(13);
        tvDay.setTypeface(null, isToday ? Typeface.BOLD : Typeface.NORMAL);
        tvDay.setTextColor(isToday ? 0xFF6200EE : 0xFF212121);
        cell.addView(tvDay);

        if (infos != null && !infos.isEmpty()) {
            LinearLayout dots = new LinearLayout(requireContext());
            dots.setOrientation(LinearLayout.HORIZONTAL);
            dots.setGravity(Gravity.CENTER);
            int count = Math.min(infos.size(), 3);
            for (int i = 0; i < count; i++) {
                View dot = new View(requireContext());
                LinearLayout.LayoutParams dp2 =
                    new LinearLayout.LayoutParams(dpToPx(6), dpToPx(6));
                dp2.setMargins(2, 2, 2, 0);
                dot.setLayoutParams(dp2);
                ShapeDrawable sd = new ShapeDrawable(new OvalShape());
                sd.getPaint().setColor(priorityColor(infos.get(i).priority));
                dot.setBackground(sd);
                dots.addView(dot);
            }
            cell.addView(dots);
        }

        cell.setOnClickListener(v -> showDayDialog(key, dayMillis, infos));
        return cell;
    }

    private void showDayDialog(String dateKey, long dayMillis, List<DeadlineInfo> infos) {
        List<String> options = new ArrayList<>();
        options.add("➕ Thêm công việc vào ngày này");
        if (infos != null && !infos.isEmpty())
            options.add("📋 Xem " + infos.size() + " deadline trong ngày");

        new AlertDialog.Builder(requireContext())
            .setTitle("📅 " + dateKey)
            .setItems(options.toArray(new String[0]), (d, which) -> {
                if (which == 0) {
                    Intent intent = new Intent(getActivity(), AddEditTaskActivity.class);
                    intent.putExtra("presetDate", dayMillis);
                    startActivity(intent);
                } else {
                    showDeadlineDetail(dateKey, infos);
                }
            })
            .setNegativeButton("Đóng", null)
            .show();
    }

    private void showDeadlineDetail(String dateKey, List<DeadlineInfo> infos) {
        StringBuilder sb = new StringBuilder();
        for (DeadlineInfo info : infos) {
            String pl;
            switch (info.priority) {
                case "critical": pl = "🚨 Khẩn cấp"; break;
                case "high":     pl = "🔴 Cao";       break;
                case "medium":   pl = "🟡 Trung bình"; break;
                default:         pl = "🟢 Thấp";       break;
            }
            sb.append("• ").append(info.title).append("\n")
              .append("  ").append(pl).append("\n")
              .append("  ⏰ ").append(info.dueTime).append("\n\n");
        }
        new AlertDialog.Builder(requireContext())
            .setTitle("📅 Deadline ngày " + dateKey)
            .setMessage(sb.toString().trim())
            .setPositiveButton("Đóng", null)
            .setNeutralButton("Thêm công việc", (d, w) -> {
                Intent intent = new Intent(getActivity(), AddEditTaskActivity.class);
                if (infos != null && !infos.isEmpty())
                    intent.putExtra("presetDate", infos.get(0).millis);
                startActivity(intent);
            })
            .show();
    }

    private int priorityColor(String p) {
        if (p == null) return 0xFF9C27B0;
        switch (p) {
            case "critical": return 0xFFB71C1C;
            case "high":     return 0xFFE65100;
            case "medium":   return 0xFF1565C0;
            default:         return 0xFF2E7D32;
        }
    }

    private int dpToPx(int dp) {
        return (int)(dp * requireContext().getResources().getDisplayMetrics().density);
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    static class DeadlineInfo {
        String title, priority, dueTime;
        long millis;
        int taskId;
        DeadlineInfo(String t, String p, String d, long ms, int tid) {
            title = t; priority = p; dueTime = d; millis = ms; taskId = tid;
        }
    }
}
