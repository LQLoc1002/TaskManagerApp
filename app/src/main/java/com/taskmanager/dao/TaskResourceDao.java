package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.TaskResource;
import java.util.List;

@Dao
public interface TaskResourceDao {
    @Insert
    long insert(TaskResource taskResource);

    @Delete
    void delete(TaskResource taskResource);

    @Query("SELECT * FROM task_resources WHERE taskId = :taskId")
    LiveData<List<TaskResource>> getResourcesByTask(int taskId);

    @Query("SELECT * FROM task_resources WHERE resourceId = :resourceId")
    List<TaskResource> getTasksByResource(int resourceId);

    @Query("SELECT SUM(amountUsed) FROM task_resources WHERE resourceId = :resourceId")
    double getTotalUsed(int resourceId);
}
