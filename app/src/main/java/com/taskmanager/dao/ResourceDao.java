package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Resource;
import java.util.List;

@Dao
public interface ResourceDao {
    @Insert
    long insert(Resource resource);

    @Update
    void update(Resource resource);

    @Delete
    void delete(Resource resource);

    @Query("SELECT * FROM resources WHERE projectId = :projectId ORDER BY createdAt DESC")
    LiveData<List<Resource>> getResourcesByProject(int projectId);

    @Query("SELECT * FROM resources WHERE projectId = :projectId AND type = :type ORDER BY createdAt DESC")
    LiveData<List<Resource>> getResourcesByType(int projectId, String type);

    @Query("SELECT * FROM resources WHERE id = :id")
    Resource getResourceByIdSync(int id);
}
