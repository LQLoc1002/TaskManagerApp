package com.taskmanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.model.Schedule;
import com.taskmanager.utils.DateUtils;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {
    private List<Schedule> schedules;
    private final OnScheduleClickListener listener;

    public interface OnScheduleClickListener { void onScheduleClick(Schedule schedule); }

    public ScheduleAdapter(List<Schedule> schedules, OnScheduleClickListener listener) {
        this.schedules = schedules;
        this.listener = listener;
    }

    public void updateData(List<Schedule> newSchedules) {
        this.schedules = newSchedules;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule, parent, false);
        return new ScheduleViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        Schedule schedule = schedules.get(position);
        holder.tvTitle.setText(schedule.title);
        holder.tvType.setText(getTypeLabel(schedule.type));
        holder.tvStart.setText("Bắt đầu: " + DateUtils.formatTimestamp(schedule.startDateTime));
        holder.tvEnd.setText("Kết thúc: " + DateUtils.formatTimestamp(schedule.endDateTime));
        holder.itemView.setOnClickListener(v -> listener.onScheduleClick(schedule));
    }

    @Override
    public int getItemCount() { return schedules != null ? schedules.size() : 0; }

    private String getTypeLabel(String type) {
        if (type == null) return "";
        switch (type) {
            case "daily":   return "📅 Hàng ngày";
            case "weekly":  return "📆 Hàng tuần";
            case "monthly": return "🗓️ Hàng tháng";
            default: return type;
        }
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvType, tvStart, tvEnd;

        ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvScheduleTitle);
            tvType  = itemView.findViewById(R.id.tvScheduleType);
            tvStart = itemView.findViewById(R.id.tvScheduleStart);
            tvEnd   = itemView.findViewById(R.id.tvScheduleEnd);
        }
    }
}
