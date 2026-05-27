package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.GroupChat;
import java.util.List;

@Dao
public interface GroupChatDao {
    @Insert
    long insert(GroupChat chat);

    @Delete
    void delete(GroupChat chat);

    @Query("SELECT * FROM group_chats WHERE projectId = :projectId ORDER BY sentAt ASC")
    LiveData<List<GroupChat>> getChatsByProject(int projectId);

    @Query("SELECT * FROM group_chats WHERE projectId = :projectId ORDER BY sentAt DESC LIMIT 1")
    GroupChat getLastMessage(int projectId);
}
