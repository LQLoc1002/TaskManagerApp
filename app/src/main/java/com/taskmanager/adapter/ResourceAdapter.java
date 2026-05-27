package com.taskmanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.model.Resource;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ResourceViewHolder> {
    private List<Resource> resources;
    private final OnResourceClickListener listener;

    public interface OnResourceClickListener { void onResourceClick(Resource resource); }

    public ResourceAdapter(List<Resource> resources, OnResourceClickListener listener) {
        this.resources = resources;
        this.listener = listener;
    }

    public void updateData(List<Resource> newList) {
        this.resources = newList;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ResourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resource, parent, false);
        return new ResourceViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ResourceViewHolder holder, int position) {
        Resource r = resources.get(position);
        holder.tvName.setText(r.name);
        holder.tvType.setText(getTypeLabel(r.type));

        // FIX #6: Format số đầy đủ, không dùng scientific notation, nhân lực là số nguyên
        String qtyStr = formatQuantity(r.type, r.quantity, r.unit);
        holder.tvQuantity.setText(qtyStr);

        holder.itemView.setOnClickListener(v -> listener.onResourceClick(r));
    }

    /** FIX #6: Format số đầy đủ không dùng 1.0E7 */
    public static String formatQuantity(String type, double quantity, String unit) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        nf.setGroupingUsed(true);

        String qtyFormatted;
        if ("human".equals(type)) {
            // FIX #6: Nhân lực luôn là số nguyên
            nf.setMaximumFractionDigits(0);
            qtyFormatted = nf.format((long) quantity);
        } else {
            // Budget/equipment: hiện số đầy đủ, không dùng E notation
            // Nếu là số nguyên thì không hiện .0
            if (quantity == Math.floor(quantity) && !Double.isInfinite(quantity)) {
                nf.setMaximumFractionDigits(0);
            } else {
                nf.setMaximumFractionDigits(2);
            }
            qtyFormatted = nf.format(quantity);
        }

        String unitPart = (unit != null && !unit.isEmpty()) ? " " + unit : "";
        return qtyFormatted + unitPart;
    }

    @Override
    public int getItemCount() { return resources != null ? resources.size() : 0; }

    private String getTypeLabel(String type) {
        if (type == null) return "";
        switch (type) {
            case "human":     return "👤 Nhân lực";
            case "budget":    return "💰 Ngân sách";
            case "equipment": return "🔧 Thiết bị";
            default: return type;
        }
    }

    static class ResourceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvQuantity;
        ResourceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName     = itemView.findViewById(R.id.tvResourceName);
            tvType     = itemView.findViewById(R.id.tvResourceType);
            tvQuantity = itemView.findViewById(R.id.tvResourceQuantity);
        }
    }
}
