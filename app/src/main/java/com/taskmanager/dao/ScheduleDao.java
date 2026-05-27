package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Schedule;
import java.util.List;

@Dao
public interface ScheduleDao {
    @Insert
    long insert(Schedule schedule);

    @Update
    void update(Schedule schedule);

    @Delete
    void delete(Schedule schedule);

    @Query("SELECT * FROM schedules WHERE userId = :userId ORDER BY startDateTime ASC")
    LiveData<List<Schedule>> getSchedulesByUser(int userId);

    @Query("SELECT * FROM schedules WHERE userId = :userId AND type = :type ORDER BY startDateTime ASC")
    LiveData<List<Schedule>> getSchedulesByType(int userId, String type);

    @Query("SELECT * FROM schedules WHERE id = :id")
    Schedule getScheduleByIdSync(int id);

    @Query("SELECT * FROM schedules WHERE userId = :userId AND startDateTime >= :from AND endDateTime <= :to ORDER BY startDateTime ASC")
    LiveData<List<Schedule>> getSchedulesInRange(int userId, String from, String to);
}
