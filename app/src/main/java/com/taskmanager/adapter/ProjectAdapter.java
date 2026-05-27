package com.taskmanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.model.Project;
import java.util.List;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {
    private List<Project> projects;
    private final OnProjectClickListener listener;

    public interface OnProjectClickListener { void onProjectClick(Project project); }

    public ProjectAdapter(List<Project> projects, OnProjectClickListener listener) {
        this.projects = projects;
        this.listener = listener;
    }

    public void updateData(List<Project> newProjects) {
        this.projects = newProjects;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project project = projects.get(position);
        holder.tvName.setText(project.name);
        holder.tvDesc.setText(project.description != null ? project.description : "");
        holder.tvStatus.setText(getStatusLabel(project.status));
        int prog = 0;
        try { prog = Integer.parseInt(project.progress); } catch (Exception ignored) {}
        holder.progressBar.setProgress(prog);
        holder.tvProgress.setText(prog + "%");
        holder.itemView.setOnClickListener(v -> listener.onProjectClick(project));
    }

    @Override
    public int getItemCount() { return projects != null ? projects.size() : 0; }

    private String getStatusLabel(String s) {
        if (s == null) return "";
        switch (s) {
            case "active":    return "🟢 Đang chạy";
            case "completed": return "✅ Hoàn thành";
            case "archived":  return "📦 Lưu trữ";
            default: return s;
        }
    }

    static class ProjectViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc, tvStatus, tvProgress;
        ProgressBar progressBar;

        ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName      = itemView.findViewById(R.id.tvProjectName);
            tvDesc      = itemView.findViewById(R.id.tvProjectDesc);
            tvStatus    = itemView.findViewById(R.id.tvProjectStatus);
            tvProgress  = itemView.findViewById(R.id.tvProjectProgress);
            progressBar = itemView.findViewById(R.id.progressProject);
        }
    }
}
