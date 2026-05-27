package com.taskmanager.ui.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.taskmanager.adapter.ProjectAdapter;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.FragmentProjectBinding;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;

public class ProjectFragment extends Fragment {
    private FragmentProjectBinding binding;
    private ProjectAdapter adapter;
    private AppDatabase db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProjectBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        adapter = new ProjectAdapter(new ArrayList<>(), project -> {
            Intent intent = new Intent(getActivity(), ProjectDetailActivity.class);
            intent.putExtra("projectId", project.id);
            startActivity(intent);
        });

        binding.rvProjects.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProjects.setAdapter(adapter);

        int userId = session.getUserId();
        db.projectDao().getProjectsByMember(userId).observe(getViewLifecycleOwner(), projects -> {
            adapter.updateData(projects);
            binding.tvEmpty.setVisibility(projects == null || projects.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.fabAddProject.setOnClickListener(v ->
            startActivity(new Intent(getActivity(), AddEditProjectActivity.class)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
