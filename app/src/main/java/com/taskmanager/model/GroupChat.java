package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: GroupChat (Tin nhắn nhóm)
 *
 * Lưu các tin nhắn trong phòng chat của từng dự án,
 * ánh xạ tới bảng "group_chats".
 * Hỗ trợ tin nhắn văn bản, file đính kèm, và tham chiếu đến task.
 *
 * Quan hệ:
 *  - GroupChat N-1 Project: nhiều tin nhắn thuộc một phòng chat dự án
 *  - GroupChat N-1 User   : mỗi tin nhắn do một người gửi (senderId)
 *  - GroupChat N-1 Task   : tin nhắn có thể tham chiếu đến một task (taskRefId)
 */
@Entity(tableName = "group_chats")
public class GroupChat {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID dự án sở hữu phòng chat này */
    public int projectId;

    /** ID người gửi tin nhắn */
    public int senderId;

    /**
     * Loại tin nhắn.
     * Giá trị hợp lệ: "text" | "file" | "task_ref" (tham chiếu task)
     */
    public String messageType;

    /** Nội dung tin nhắn văn bản (null nếu messageType là "file") */
    public String content;

    /**
     * URI của file đính kèm (null nếu messageType là "text").
     * Lưu URI trỏ tới file trên thiết bị hoặc storage.
     */
    public String fileUri;

    /**
     * ID task được tham chiếu trong tin nhắn.
     * Null nếu tin nhắn không liên quan đến task nào.
     */
    public Integer taskRefId;

    /** Thời điểm gửi tin nhắn (Unix timestamp milliseconds dạng String) */
    public String sentAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public GroupChat() {}

    /**
     * Constructor tiện ích để tạo tin nhắn mới.
     *
     * @param projectId   ID dự án
     * @param senderId    ID người gửi
     * @param messageType Loại tin nhắn: "text" / "file" / "task_ref"
     * @param content     Nội dung tin nhắn
     */
    public GroupChat(int projectId, int senderId, String messageType, String content) {
        this.projectId   = projectId;
        this.senderId    = senderId;
        this.messageType = messageType;
        this.content     = content;
        this.sentAt      = String.valueOf(System.currentTimeMillis());
    }
}
