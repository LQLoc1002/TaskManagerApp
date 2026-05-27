package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: Resource (Tài nguyên)
 *
 * Đại diện cho một tài nguyên phục vụ dự án (nhân lực, vật tư, ngân sách...),
 * ánh xạ tới bảng "resources".
 * Tài nguyên được phân bổ cho dự án và có thể được gán cho các task cụ thể
 * thông qua bảng trung gian TaskResource.
 *
 * Quan hệ:
 *  - Resource N-1 Project  : nhiều tài nguyên thuộc một dự án
 *  - Resource N-N Task     : tài nguyên được dùng trong nhiều task (qua TaskResource)
 *  - Resource N-1 User     : tài nguyên có thể được phân bổ cho một người (allocatedTo)
 */
@Entity(tableName = "resources")
public class Resource {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID dự án sở hữu tài nguyên này */
    public int projectId;

    /** Tên tài nguyên (ví dụ: "Laptop Dell", "Ngân sách marketing") */
    public String name;

    /**
     * Loại tài nguyên.
     * Ví dụ: "human" (nhân lực) | "material" (vật tư) | "budget" (ngân sách) | "equipment"
     */
    public String type;

    /** Số lượng tài nguyên hiện có */
    public double quantity;

    /** Đơn vị tính (ví dụ: "người", "cái", "VNĐ", "giờ") */
    public String unit;

    /**
     * ID người dùng được phân bổ tài nguyên này.
     * Null nếu tài nguyên chưa được phân bổ cho ai.
     */
    public Integer allocatedTo;

    /** Ghi chú thêm về tài nguyên */
    public String note;

    /** Thời điểm tạo tài nguyên (Unix timestamp milliseconds) */
    public String createdAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public Resource() {}

    /**
     * Constructor tiện ích để tạo Resource mới.
     *
     * @param projectId ID dự án
     * @param name      Tên tài nguyên
     * @param type      Loại tài nguyên
     * @param quantity  Số lượng
     * @param unit      Đơn vị tính
     */
    public Resource(int projectId, String name, String type,
                    double quantity, String unit) {
        this.projectId = projectId;
        this.name      = name;
        this.type      = type;
        this.quantity  = quantity;
        this.unit      = unit;
        this.createdAt = String.valueOf(System.currentTimeMillis());
    }
}
