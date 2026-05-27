package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.ProjectMember;
import java.util.List;

@Dao
public interface ProjectMemberDao {
    @Insert
    long insert(ProjectMember member);

    @Update
    void update(ProjectMember member);

    @Delete
    void delete(ProjectMember member);

    @Query("SELECT * FROM project_members WHERE projectId = :projectId")
    LiveData<List<ProjectMember>> getMembersByProject(int projectId);

    @Query("SELECT * FROM project_members WHERE projectId = :projectId")
    List<ProjectMember> getMembersByProjectSync(int projectId);

    @Query("SELECT * FROM project_members WHERE projectId = :projectId AND userId = :userId LIMIT 1")
    ProjectMember getMember(int projectId, int userId);

    // Alias for code clarity
    @Query("SELECT * FROM project_members WHERE projectId = :projectId AND userId = :userId LIMIT 1")
    ProjectMember getMemberSync(int projectId, int userId);

    @Query("DELETE FROM project_members WHERE projectId = :projectId AND userId = :userId")
    void removeMember(int projectId, int userId);

    @Query("SELECT COUNT(*) FROM project_members WHERE projectId = :projectId")
    int getMemberCount(int projectId);
}
