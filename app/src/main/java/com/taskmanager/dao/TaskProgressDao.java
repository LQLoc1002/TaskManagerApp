package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.TaskProgress;
import java.util.List;

@Dao
public interface TaskProgressDao {
    @Insert
    long insert(TaskProgress progress);

    @Update
    void update(TaskProgress progress);

    @Query("SELECT * FROM task_progress WHERE taskId = :taskId ORDER BY updatedAt DESC")
    LiveData<List<TaskProgress>> getProgressByTask(int taskId);

    @Query("SELECT * FROM task_progress WHERE taskId = :taskId ORDER BY updatedAt DESC LIMIT 1")
    TaskProgress getLatestProgressSync(int taskId);

    @Query("SELECT * FROM task_progress WHERE taskId = :taskId ORDER BY updatedAt ASC")
    List<TaskProgress> getProgressHistorySync(int taskId);
}
