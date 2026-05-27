package com.taskmanager.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.taskmanager.model.Task;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class TaskDao_Impl implements TaskDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Task> __insertionAdapterOfTask;

  private final EntityDeletionOrUpdateAdapter<Task> __deletionAdapterOfTask;

  private final EntityDeletionOrUpdateAdapter<Task> __updateAdapterOfTask;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfUpdateDeadlineId;

  public TaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTask = new EntityInsertionAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `tasks` (`id`,`projectsId`,`usersId`,`createdBy`,`title`,`description`,`priority`,`status`,`category`,`deadlineId`,`scheduleId`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Task entity) {
        statement.bindLong(1, entity.id);
        if (entity.projectsId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.projectsId);
        }
        if (entity.usersId == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.usersId);
        }
        if (entity.createdBy == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.createdBy);
        }
        if (entity.title == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.title);
        }
        if (entity.description == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.description);
        }
        if (entity.priority == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.priority);
        }
        if (entity.status == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.status);
        }
        if (entity.category == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.category);
        }
        if (entity.deadlineId == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.deadlineId);
        }
        if (entity.scheduleId == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.scheduleId);
        }
        if (entity.createdAt == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.createdAt);
        }
        if (entity.updatedAt == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.updatedAt);
        }
      }
    };
    this.__deletionAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tasks` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Task entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `tasks` SET `id` = ?,`projectsId` = ?,`usersId` = ?,`createdBy` = ?,`title` = ?,`description` = ?,`priority` = ?,`status` = ?,`category` = ?,`deadlineId` = ?,`scheduleId` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Task entity) {
        statement.bindLong(1, entity.id);
        if (entity.projectsId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.projectsId);
        }
        if (entity.usersId == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.usersId);
        }
        if (entity.createdBy == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.createdBy);
        }
        if (entity.title == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.title);
        }
        if (entity.description == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.description);
        }
        if (entity.priority == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.priority);
        }
        if (entity.status == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.status);
        }
        if (entity.category == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.category);
        }
        if (entity.deadlineId == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.deadlineId);
        }
        if (entity.scheduleId == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.scheduleId);
        }
        if (entity.createdAt == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.createdAt);
        }
        if (entity.updatedAt == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.updatedAt);
        }
        statement.bindLong(14, entity.id);
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET status = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateDeadlineId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET deadlineId = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfTask.insertAndReturnId(task);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfTask.handle(task);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfTask.handle(task);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateStatus(final int taskId, final String status, final String updatedAt) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
    int _argIndex = 1;
    if (status == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, status);
    }
    _argIndex = 2;
    if (updatedAt == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, updatedAt);
    }
    _argIndex = 3;
    _stmt.bindLong(_argIndex, taskId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateStatus.release(_stmt);
    }
  }

  @Override
  public void updateDeadlineId(final int taskId, final int deadlineId, final String updatedAt) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateDeadlineId.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, deadlineId);
    _argIndex = 2;
    if (updatedAt == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, updatedAt);
    }
    _argIndex = 3;
    _stmt.bindLong(_argIndex, taskId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateDeadlineId.release(_stmt);
    }
  }

  @Override
  public LiveData<Task> getTaskById(final int id) {
    final String _sql = "SELECT * FROM tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks"}, false, new Callable<Task>() {
      @Override
      @Nullable
      public Task call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final Task _result;
          if (_cursor.moveToFirst()) {
            _result = new Task();
            _result.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _result.projectsId = null;
            } else {
              _result.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _result.usersId = null;
            } else {
              _result.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _result.createdBy = null;
            } else {
              _result.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _result.title = null;
            } else {
              _result.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _result.description = null;
            } else {
              _result.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _result.priority = null;
            } else {
              _result.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _result.status = null;
            } else {
              _result.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _result.category = null;
            } else {
              _result.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _result.deadlineId = null;
            } else {
              _result.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _result.scheduleId = null;
            } else {
              _result.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _result.createdAt = null;
            } else {
              _result.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _result.updatedAt = null;
            } else {
              _result.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Task>> getTasksByUser(final int userId) {
    final String _sql = "SELECT * FROM tasks WHERE usersId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks"}, false, new Callable<List<Task>>() {
      @Override
      @Nullable
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            _item = new Task();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _item.projectsId = null;
            } else {
              _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _item.usersId = null;
            } else {
              _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _item.createdBy = null;
            } else {
              _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _item.priority = null;
            } else {
              _item.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _item.deadlineId = null;
            } else {
              _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _item.scheduleId = null;
            } else {
              _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Task>> getTasksByProject(final int projectId) {
    final String _sql = "SELECT * FROM tasks WHERE projectsId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks"}, false, new Callable<List<Task>>() {
      @Override
      @Nullable
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            _item = new Task();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _item.projectsId = null;
            } else {
              _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _item.usersId = null;
            } else {
              _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _item.createdBy = null;
            } else {
              _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _item.priority = null;
            } else {
              _item.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _item.deadlineId = null;
            } else {
              _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _item.scheduleId = null;
            } else {
              _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Task>> getTasksByStatus(final String status, final int userId) {
    final String _sql = "SELECT * FROM tasks WHERE status = ? AND usersId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (status == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, status);
    }
    _argIndex = 2;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks"}, false, new Callable<List<Task>>() {
      @Override
      @Nullable
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            _item = new Task();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _item.projectsId = null;
            } else {
              _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _item.usersId = null;
            } else {
              _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _item.createdBy = null;
            } else {
              _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _item.priority = null;
            } else {
              _item.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _item.deadlineId = null;
            } else {
              _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _item.scheduleId = null;
            } else {
              _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Task>> getTasksByPriority(final String priority, final int userId) {
    final String _sql = "SELECT * FROM tasks WHERE priority = ? AND usersId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (priority == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, priority);
    }
    _argIndex = 2;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks"}, false, new Callable<List<Task>>() {
      @Override
      @Nullable
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            _item = new Task();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _item.projectsId = null;
            } else {
              _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _item.usersId = null;
            } else {
              _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _item.createdBy = null;
            } else {
              _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _item.priority = null;
            } else {
              _item.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _item.deadlineId = null;
            } else {
              _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _item.scheduleId = null;
            } else {
              _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Task>> getPersonalTasks(final int userId) {
    final String _sql = "SELECT * FROM tasks WHERE projectsId IS NULL AND usersId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks"}, false, new Callable<List<Task>>() {
      @Override
      @Nullable
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            _item = new Task();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _item.projectsId = null;
            } else {
              _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _item.usersId = null;
            } else {
              _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _item.createdBy = null;
            } else {
              _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _item.priority = null;
            } else {
              _item.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _item.deadlineId = null;
            } else {
              _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _item.scheduleId = null;
            } else {
              _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Task>> getAllAccessibleTasks(final int userId) {
    final String _sql = "SELECT * FROM tasks WHERE usersId = ? OR projectsId IN (SELECT projectId FROM project_members WHERE userId = ?) ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"tasks",
        "project_members"}, false, new Callable<List<Task>>() {
      @Override
      @Nullable
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
          final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            _item = new Task();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfProjectsId)) {
              _item.projectsId = null;
            } else {
              _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
            }
            if (_cursor.isNull(_cursorIndexOfUsersId)) {
              _item.usersId = null;
            } else {
              _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
              _item.createdBy = null;
            } else {
              _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfPriority)) {
              _item.priority = null;
            } else {
              _item.priority = _cursor.getString(_cursorIndexOfPriority);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
              _item.deadlineId = null;
            } else {
              _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
            }
            if (_cursor.isNull(_cursorIndexOfScheduleId)) {
              _item.scheduleId = null;
            } else {
              _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Task getTaskByIdSync(final int id) {
    final String _sql = "SELECT * FROM tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
      final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
      final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
      final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final Task _result;
      if (_cursor.moveToFirst()) {
        _result = new Task();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfProjectsId)) {
          _result.projectsId = null;
        } else {
          _result.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
        }
        if (_cursor.isNull(_cursorIndexOfUsersId)) {
          _result.usersId = null;
        } else {
          _result.usersId = _cursor.getInt(_cursorIndexOfUsersId);
        }
        if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
          _result.createdBy = null;
        } else {
          _result.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
        }
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _result.title = null;
        } else {
          _result.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfPriority)) {
          _result.priority = null;
        } else {
          _result.priority = _cursor.getString(_cursorIndexOfPriority);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _result.category = null;
        } else {
          _result.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
          _result.deadlineId = null;
        } else {
          _result.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
        }
        if (_cursor.isNull(_cursorIndexOfScheduleId)) {
          _result.scheduleId = null;
        } else {
          _result.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
        }
        if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
          _result.createdAt = null;
        } else {
          _result.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
        }
        if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
          _result.updatedAt = null;
        } else {
          _result.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Task> getTasksByProjectSync(final int projectId) {
    final String _sql = "SELECT * FROM tasks WHERE projectsId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectsId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectsId");
      final int _cursorIndexOfUsersId = CursorUtil.getColumnIndexOrThrow(_cursor, "usersId");
      final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfDeadlineId = CursorUtil.getColumnIndexOrThrow(_cursor, "deadlineId");
      final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Task _item;
        _item = new Task();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfProjectsId)) {
          _item.projectsId = null;
        } else {
          _item.projectsId = _cursor.getInt(_cursorIndexOfProjectsId);
        }
        if (_cursor.isNull(_cursorIndexOfUsersId)) {
          _item.usersId = null;
        } else {
          _item.usersId = _cursor.getInt(_cursorIndexOfUsersId);
        }
        if (_cursor.isNull(_cursorIndexOfCreatedBy)) {
          _item.createdBy = null;
        } else {
          _item.createdBy = _cursor.getInt(_cursorIndexOfCreatedBy);
        }
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _item.description = null;
        } else {
          _item.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfPriority)) {
          _item.priority = null;
        } else {
          _item.priority = _cursor.getString(_cursorIndexOfPriority);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _item.category = null;
        } else {
          _item.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfDeadlineId)) {
          _item.deadlineId = null;
        } else {
          _item.deadlineId = _cursor.getInt(_cursorIndexOfDeadlineId);
        }
        if (_cursor.isNull(_cursorIndexOfScheduleId)) {
          _item.scheduleId = null;
        } else {
          _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
        }
        if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
          _item.createdAt = null;
        } else {
          _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
        }
        if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
          _item.updatedAt = null;
        } else {
          _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getCompletedCount(final int userId) {
    final String _sql = "SELECT COUNT(*) FROM tasks WHERE usersId = ? AND status = 'done'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getPendingCount(final int userId) {
    final String _sql = "SELECT COUNT(*) FROM tasks WHERE usersId = ? AND status != 'done' AND status != 'cancelled'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
