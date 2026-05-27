package com.taskmanager.ui.resource;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.taskmanager.adapter.ResourceAdapter;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.FragmentResourceBinding;
import com.taskmanager.model.Project;
import com.taskmanager.model.Resource;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.SessionManager;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResourceFragment extends Fragment {
    private FragmentResourceBinding binding;
    private ResourceAdapter adapter;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private List<Project> userProjects = new ArrayList<>();
    private int selectedProjectId = -1;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle s) {
        binding = FragmentResourceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db      = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        adapter = new ResourceAdapter(new ArrayList<>(), this::showResourceDetail);
        binding.rvResources.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvResources.setAdapter(adapter);

        loadProjects();

        binding.fabAddResource.setOnClickListener(v -> {
            if (selectedProjectId == -1) {
                Toast.makeText(requireContext(), "Chọn dự án trước!", Toast.LENGTH_SHORT).show();
                return;
            }
            showAddResourceDialog();
        });
    }

    private void loadProjects() {
        db.projectDao().getProjectsByMember(session.getUserId()).observe(
            getViewLifecycleOwner(), projects -> {
                userProjects = projects != null ? projects : new ArrayList<>();
                if (userProjects.isEmpty()) {
                    binding.tvEmpty.setVisibility(View.VISIBLE);
                    binding.tvEmpty.setText("Chưa có dự án nào. Tạo dự án trước!");
                    return;
                }
                String[] names = new String[userProjects.size()];
                for (int i = 0; i < userProjects.size(); i++) names[i] = userProjects.get(i).name;
                // Bug 3 Fix: white text for project spinner on purple header
                ArrayAdapter<String> spa = new ArrayAdapter<String>(requireContext(),
                        android.R.layout.simple_spinner_item, names) {
                    @Override
                    public android.view.View getView(int pos, android.view.View cv, android.view.ViewGroup parent) {
                        android.view.View v = super.getView(pos, cv, parent);
                        ((android.widget.TextView) v).setTextColor(android.graphics.Color.WHITE);
                        return v;
                    }
                };
                spa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spProject.setAdapter(spa);
                binding.spProject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                        selectedProjectId = userProjects.get(pos).id;
                        loadResources(selectedProjectId);
                    }
                    @Override public void onNothingSelected(AdapterView<?> p) {}
                });
                selectedProjectId = userProjects.get(0).id;
                loadResources(selectedProjectId);
            });
    }

    private void loadResources(int projectId) {
        db.resourceDao().getResourcesByProject(projectId).observe(
            getViewLifecycleOwner(), resources -> {
                adapter.updateData(resources);
                binding.tvEmpty.setVisibility(
                    resources == null || resources.isEmpty() ? View.VISIBLE : View.GONE);
                if (binding.tvEmpty.getVisibility() == View.VISIBLE)
                    binding.tvEmpty.setText("Chưa có nguồn lực nào");

                // FIX 4: Calculate and display totals
                updateBudgetSummary(resources);
            });
    }

    private void updateBudgetSummary(List<Resource> resources) {
        if (resources == null || resources.isEmpty()) {
            binding.tvBudgetSummary.setVisibility(View.GONE);
            return;
        }
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        double totalBudget = 0, totalEquip = 0;
        int humanCount = 0;

        for (Resource r : resources) {
            double unitPrice = parseUnitPrice(r.note);
            if ("budget".equals(r.type)) {
                // budget: quantity = total value, or quantity * unitPrice
                totalBudget += (unitPrice > 0) ? r.quantity * unitPrice : r.quantity;
            } else if ("equipment".equals(r.type)) {
                totalEquip += (unitPrice > 0) ? r.quantity * unitPrice : 0;
            } else if ("human".equals(r.type)) {
                humanCount += (int) r.quantity;
            }
        }

        double grandTotal = totalBudget + totalEquip;
        String summary =
            "💰 Ngân sách: "    + nf.format(totalBudget) + " VNĐ\n" +
            "🔧 Thiết bị: "    + nf.format(totalEquip)  + " VNĐ\n" +
            "👤 Nhân lực: "    + humanCount + " người\n"           +
            "─────────────────\n"                                   +
            "📊 Tổng chi phí: " + nf.format(grandTotal) + " VNĐ";

        binding.tvBudgetSummary.setVisibility(View.VISIBLE);
        binding.tvBudgetSummary.setText(summary);
    }

    private double parseUnitPrice(String note) {
        if (note == null || !note.startsWith("unit_price:")) return 0;
        try { return Double.parseDouble(note.substring(11).trim()); }
        catch (Exception e) { return 0; }
    }

    private void showResourceDetail(Resource resource) {
        double unitPrice = parseUnitPrice(resource.note);
        double total = unitPrice > 0 ? resource.quantity * unitPrice : resource.quantity;
        // FIX #6: Format số đầy đủ, không dùng scientific notation
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        nf.setGroupingUsed(true);
        nf.setMaximumFractionDigits(0);
        String typeLabel = "equipment".equals(resource.type) ? "🔧 Thiết bị"
            : "budget".equals(resource.type) ? "💰 Ngân sách" : "👤 Nhân lực";

        StringBuilder sb = new StringBuilder();
        sb.append("Loại: ").append(typeLabel).append("\n");
        // FIX #6: Nhân lực là số nguyên
        String qtyStr = ResourceAdapter.formatQuantity(resource.type, resource.quantity, resource.unit);
        sb.append("Số lượng: ").append(qtyStr).append("\n");
        if (unitPrice > 0) {
            sb.append("Đơn giá: ").append(nf.format((long) unitPrice)).append(" VNĐ\n");
            sb.append("Tổng giá trị: ").append(nf.format((long) total)).append(" VNĐ");
        } else if ("budget".equals(resource.type)) {
            sb.append("Giá trị: ").append(nf.format((long) resource.quantity)).append(" VNĐ");
        }

        new AlertDialog.Builder(requireContext())
            .setTitle(resource.name)
            .setMessage(sb.toString())
            .setNegativeButton("Đóng", null)
            .setPositiveButton("Xoá", (d, w) ->
                executor.execute(() -> db.resourceDao().delete(resource)))
            .show();
    }

    private void showAddResourceDialog() {
        View dv = LayoutInflater.from(requireContext())
            .inflate(com.taskmanager.R.layout.dialog_add_resource, null);
        EditText etName      = dv.findViewById(com.taskmanager.R.id.etResourceName);
        EditText etQuantity  = dv.findViewById(com.taskmanager.R.id.etQuantity);
        EditText etUnitPrice = dv.findViewById(com.taskmanager.R.id.etUnitPrice);
        TextView tvUnitLabel = dv.findViewById(com.taskmanager.R.id.tvUnitPriceLabel);
        TextView tvTotal     = dv.findViewById(com.taskmanager.R.id.tvTotalPreview);
        Spinner  spType      = dv.findViewById(com.taskmanager.R.id.spResourceType);

        String[] types      = {"human","budget","equipment"};
        String[] typeLabels = {"👤 Nhân lực","💰 Ngân sách","🔧 Thiết bị"};
        ArrayAdapter<String> spa = new ArrayAdapter<>(requireContext(),
            android.R.layout.simple_spinner_item, typeLabels);
        spa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(spa);

        // FIX 4: Show unit price field for equipment and budget, show live total
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        Runnable updateTotal = () -> {
            try {
                double qty   = Double.parseDouble(etQuantity.getText().toString().trim());
                double price = Double.parseDouble(etUnitPrice.getText().toString().trim());
                double total = qty * price;
                tvTotal.setText("➡ Tổng: " + nf.format(total) + " VNĐ");
                tvTotal.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                tvTotal.setVisibility(View.GONE);
            }
        };

        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                boolean showPrice = (pos == 1 || pos == 2); // budget or equipment
                tvUnitLabel.setVisibility(showPrice ? View.VISIBLE : View.GONE);
                etUnitPrice.setVisibility(showPrice ? View.VISIBLE : View.GONE);
                tvTotal.setVisibility(View.GONE);
                if (pos == 1) { // budget
                    etQuantity.setHint("Tổng ngân sách (VNĐ)");
                    etQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
                    tvUnitLabel.setText("Hoặc nhập đơn giá x số lượng:");
                } else if (pos == 2) { // equipment
                    etQuantity.setHint("Số lượng thiết bị");
                    etQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
                    tvUnitLabel.setText("Đơn giá mỗi cái (VNĐ):");
                } else { // human - FIX #6: chỉ nhận số nguyên
                    etQuantity.setHint("Số người (số nguyên)");
                    etQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Live total preview
        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { updateTotal.run(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        etQuantity.addTextChangedListener(tw);
        etUnitPrice.addTextChangedListener(tw);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
            .setTitle("Thêm nguồn lực")
            .setView(dv)
            .setPositiveButton("Lưu", null)
            .setNegativeButton("Hủy", null)
            .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name  = etName.getText().toString().trim();
                String qStr  = etQuantity.getText().toString().trim();
                String unit  = ""; // removed unit field
                String pStr  = etUnitPrice.getText().toString().trim();
                if (name.isEmpty() || qStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                    return;
                }
                // FIX #6: Nhân lực là số nguyên
                double qty;
                if ("human".equals(types[spType.getSelectedItemPosition()])) {
                    try { qty = Long.parseLong(qStr); }
                    catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Số người phải là số nguyên!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else {
                    qty = Double.parseDouble(qStr);
                }
                double price = pStr.isEmpty() ? 0 : Double.parseDouble(pStr);
                int typeIdx  = spType.getSelectedItemPosition();
                String note  = price > 0 ? "unit_price:" + price : "";

                executor.execute(() -> {
                    Resource r = new Resource(selectedProjectId, name, types[typeIdx], qty, unit);
                    r.note = note;
                    db.resourceDao().insert(r);

                    String msg;
                    if (price > 0) {
                        NumberFormat nf2 = NumberFormat.getInstance(new Locale("vi", "VN"));
                        msg = "Đã thêm! Tổng: " + nf2.format(qty * price) + " VNĐ";
                    } else {
                        msg = "Đã thêm nguồn lực!";
                    }
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                        dialog.dismiss();
                    });
                });
            });
        });
        dialog.show();
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
