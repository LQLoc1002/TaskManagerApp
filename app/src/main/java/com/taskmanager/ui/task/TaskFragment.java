package com.taskmanager.ui.task;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.taskmanager.R;
import com.taskmanager.adapter.TaskAdapter;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.FragmentTaskBinding;
import com.taskmanager.model.Task;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class TaskFragment extends Fragment {
    private FragmentTaskBinding binding;
    private TaskAdapter adapter;
    private AppDatabase db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTaskBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        adapter = new TaskAdapter(new ArrayList<>(), task -> {
            Intent intent = new Intent(getActivity(), TaskDetailActivity.class);
            intent.putExtra("taskId", task.id);
            startActivity(intent);
        });

        binding.rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTasks.setAdapter(adapter);

        // Filter spinner
        String[] filters = {"Tất cả", "Chưa làm", "Đang làm", "Hoàn thành", "Đã huỷ"};
        // Bug 3 Fix: white text for spinner selected item on purple background
        android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<String>(
                requireContext(), android.R.layout.simple_spinner_item, filters) {
            @Override
            public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                android.view.View v = super.getView(position, convertView, parent);
                ((android.widget.TextView) v).setTextColor(android.graphics.Color.WHITE);
                ((android.widget.TextView) v).setTextSize(14);
                return v;
            }
        };
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFilter.setAdapter(spinnerAdapter);

        loadTasks(null);

        binding.spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String[] statusMap = {null, "todo", "in_progress", "done", "cancelled"};
                loadTasks(statusMap[position]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.fabAddTask.setOnClickListener(v ->
            startActivity(new Intent(getActivity(), AddEditTaskActivity.class)));
    }

    private void loadTasks(String status) {
        int userId = session.getUserId();
        Observer<List<Task>> observer = tasks -> {
            adapter.updateData(tasks);
            binding.tvEmpty.setVisibility(tasks == null || tasks.isEmpty() ? View.VISIBLE : View.GONE);
        };

        if (status == null) {
            db.taskDao().getTasksByUser(userId).observe(getViewLifecycleOwner(), observer);
        } else {
            db.taskDao().getTasksByStatus(status, userId).observe(getViewLifecycleOwner(), observer);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
