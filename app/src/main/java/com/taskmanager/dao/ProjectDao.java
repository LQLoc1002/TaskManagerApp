package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Project;
import java.util.List;

@Dao
public interface ProjectDao {
    @Insert
    long insert(Project project);

    @Update
    void update(Project project);

    @Delete
    void delete(Project project);

    @Query("SELECT * FROM projects WHERE id = :id")
    LiveData<Project> getProjectById(int id);

    @Query("SELECT * FROM projects WHERE id = :id")
    Project getProjectByIdSync(int id);

    @Query("SELECT * FROM projects WHERE managerId = :userId ORDER BY createdAt DESC")
    LiveData<List<Project>> getProjectsByManager(int userId);

    @Query("SELECT p.* FROM projects p INNER JOIN project_members pm ON p.id = pm.projectId WHERE pm.userId = :userId ORDER BY p.createdAt DESC")
    LiveData<List<Project>> getProjectsByMember(int userId);

    @Query("SELECT * FROM projects WHERE status = :status ORDER BY createdAt DESC")
    LiveData<List<Project>> getProjectsByStatus(String status);

    @Query("UPDATE projects SET progress = :progress, updatedAt = :updatedAt WHERE id = :projectId")
    void updateProgress(int projectId, String progress, String updatedAt);

    @Query("UPDATE projects SET status = :status, updatedAt = :updatedAt WHERE id = :projectId")
    void updateStatus(int projectId, String status, String updatedAt);

    @Query("SELECT * FROM projects")
    List<Project> getAllProjectsSync();
}
