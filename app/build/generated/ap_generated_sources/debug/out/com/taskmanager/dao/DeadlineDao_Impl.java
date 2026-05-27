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
import com.taskmanager.model.Deadline;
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
public final class DeadlineDao_Impl implements DeadlineDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Deadline> __insertionAdapterOfDeadline;

  private final EntityDeletionOrUpdateAdapter<Deadline> __deletionAdapterOfDeadline;

  private final EntityDeletionOrUpdateAdapter<Deadline> __updateAdapterOfDeadline;

  private final SharedSQLiteStatement __preparedStmtOfMarkNotified;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfUpdateDateTime;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByTask;

  public DeadlineDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDeadline = new EntityInsertionAdapter<Deadline>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `deadlines` (`id`,`taskId`,`userId`,`dueDateTime`,`reminderOffset`,`isNotified`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Deadline entity) {
        statement.bindLong(1, entity.id);
        if (entity.taskId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.taskId);
        }
        if (entity.userId == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.userId);
        }
        if (entity.dueDateTime == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.dueDateTime);
        }
        statement.bindLong(5, entity.reminderOffset);
        statement.bindLong(6, entity.isNotified);
        if (entity.status == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.status);
        }
      }
    };
    this.__deletionAdapterOfDeadline = new EntityDeletionOrUpdateAdapter<Deadline>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `deadlines` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Deadline entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfDeadline = new EntityDeletionOrUpdateAdapter<Deadline>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `deadlines` SET `id` = ?,`taskId` = ?,`userId` = ?,`dueDateTime` = ?,`reminderOffset` = ?,`isNotified` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Deadline entity) {
        statement.bindLong(1, entity.id);
        if (entity.taskId == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.taskId);
        }
        if (entity.userId == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.userId);
        }
        if (entity.dueDateTime == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.dueDateTime);
        }
        statement.bindLong(5, entity.reminderOffset);
        statement.bindLong(6, entity.isNotified);
        if (entity.status == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.status);
        }
        statement.bindLong(8, entity.id);
      }
    };
    this.__preparedStmtOfMarkNotified = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE deadlines SET isNotified = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE deadlines SET status = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateDateTime = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE deadlines SET dueDateTime = ?, reminderOffset = ?, isNotified = 0, status = 'pending' WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteByTask = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM deadlines WHERE taskId = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final Deadline deadline) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfDeadline.insertAndReturnId(deadline);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Deadline deadline) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfDeadline.handle(deadline);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Deadline deadline) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfDeadline.handle(deadline);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markNotified(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkNotified.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkNotified.release(_stmt);
    }
  }

  @Override
  public void updateStatus(final int id, final String status) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
    int _argIndex = 1;
    if (status == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, status);
    }
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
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
  public void updateDateTime(final int id, final String dueDateTime, final int reminderOffset) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateDateTime.acquire();
    int _argIndex = 1;
    if (dueDateTime == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, dueDateTime);
    }
    _argIndex = 2;
    _stmt.bindLong(_argIndex, reminderOffset);
    _argIndex = 3;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateDateTime.release(_stmt);
    }
  }

  @Override
  public void deleteByTask(final int taskId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByTask.acquire();
    int _argIndex = 1;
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
      __preparedStmtOfDeleteByTask.release(_stmt);
    }
  }

  @Override
  public Deadline getDeadlineByIdSync(final int id) {
    final String _sql = "SELECT * FROM deadlines WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfDueDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTime");
      final int _cursorIndexOfReminderOffset = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderOffset");
      final int _cursorIndexOfIsNotified = CursorUtil.getColumnIndexOrThrow(_cursor, "isNotified");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final Deadline _result;
      if (_cursor.moveToFirst()) {
        _result = new Deadline();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTaskId)) {
          _result.taskId = null;
        } else {
          _result.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        }
        if (_cursor.isNull(_cursorIndexOfUserId)) {
          _result.userId = null;
        } else {
          _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        }
        if (_cursor.isNull(_cursorIndexOfDueDateTime)) {
          _result.dueDateTime = null;
        } else {
          _result.dueDateTime = _cursor.getString(_cursorIndexOfDueDateTime);
        }
        _result.reminderOffset = _cursor.getInt(_cursorIndexOfReminderOffset);
        _result.isNotified = _cursor.getInt(_cursorIndexOfIsNotified);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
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
  public LiveData<List<Deadline>> getDeadlinesByUser(final int userId) {
    final String _sql = "SELECT d.* FROM deadlines d INNER JOIN tasks t ON d.taskId = t.id WHERE d.userId = ? ORDER BY d.dueDateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"deadlines",
        "tasks"}, false, new Callable<List<Deadline>>() {
      @Override
      @Nullable
      public List<Deadline> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfDueDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTime");
          final int _cursorIndexOfReminderOffset = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderOffset");
          final int _cursorIndexOfIsNotified = CursorUtil.getColumnIndexOrThrow(_cursor, "isNotified");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<Deadline> _result = new ArrayList<Deadline>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Deadline _item;
            _item = new Deadline();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfTaskId)) {
              _item.taskId = null;
            } else {
              _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
            }
            if (_cursor.isNull(_cursorIndexOfUserId)) {
              _item.userId = null;
            } else {
              _item.userId = _cursor.getInt(_cursorIndexOfUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDueDateTime)) {
              _item.dueDateTime = null;
            } else {
              _item.dueDateTime = _cursor.getString(_cursorIndexOfDueDateTime);
            }
            _item.reminderOffset = _cursor.getInt(_cursorIndexOfReminderOffset);
            _item.isNotified = _cursor.getInt(_cursorIndexOfIsNotified);
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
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
  public LiveData<Deadline> getDeadlineByTask(final int taskId) {
    final String _sql = "SELECT * FROM deadlines WHERE taskId = ? ORDER BY dueDateTime ASC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"deadlines"}, false, new Callable<Deadline>() {
      @Override
      @Nullable
      public Deadline call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfDueDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTime");
          final int _cursorIndexOfReminderOffset = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderOffset");
          final int _cursorIndexOfIsNotified = CursorUtil.getColumnIndexOrThrow(_cursor, "isNotified");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final Deadline _result;
          if (_cursor.moveToFirst()) {
            _result = new Deadline();
            _result.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfTaskId)) {
              _result.taskId = null;
            } else {
              _result.taskId = _cursor.getInt(_cursorIndexOfTaskId);
            }
            if (_cursor.isNull(_cursorIndexOfUserId)) {
              _result.userId = null;
            } else {
              _result.userId = _cursor.getInt(_cursorIndexOfUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDueDateTime)) {
              _result.dueDateTime = null;
            } else {
              _result.dueDateTime = _cursor.getString(_cursorIndexOfDueDateTime);
            }
            _result.reminderOffset = _cursor.getInt(_cursorIndexOfReminderOffset);
            _result.isNotified = _cursor.getInt(_cursorIndexOfIsNotified);
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _result.status = null;
            } else {
              _result.status = _cursor.getString(_cursorIndexOfStatus);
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
  public Deadline getDeadlineByTaskSync(final int taskId) {
    final String _sql = "SELECT * FROM deadlines WHERE taskId = ? ORDER BY dueDateTime ASC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfDueDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTime");
      final int _cursorIndexOfReminderOffset = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderOffset");
      final int _cursorIndexOfIsNotified = CursorUtil.getColumnIndexOrThrow(_cursor, "isNotified");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final Deadline _result;
      if (_cursor.moveToFirst()) {
        _result = new Deadline();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTaskId)) {
          _result.taskId = null;
        } else {
          _result.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        }
        if (_cursor.isNull(_cursorIndexOfUserId)) {
          _result.userId = null;
        } else {
          _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        }
        if (_cursor.isNull(_cursorIndexOfDueDateTime)) {
          _result.dueDateTime = null;
        } else {
          _result.dueDateTime = _cursor.getString(_cursorIndexOfDueDateTime);
        }
        _result.reminderOffset = _cursor.getInt(_cursorIndexOfReminderOffset);
        _result.isNotified = _cursor.getInt(_cursorIndexOfIsNotified);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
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
  public List<Deadline> getAllDeadlinesByTaskSync(final int taskId) {
    final String _sql = "SELECT * FROM deadlines WHERE taskId = ? ORDER BY dueDateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfDueDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTime");
      final int _cursorIndexOfReminderOffset = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderOffset");
      final int _cursorIndexOfIsNotified = CursorUtil.getColumnIndexOrThrow(_cursor, "isNotified");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final List<Deadline> _result = new ArrayList<Deadline>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Deadline _item;
        _item = new Deadline();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTaskId)) {
          _item.taskId = null;
        } else {
          _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        }
        if (_cursor.isNull(_cursorIndexOfUserId)) {
          _item.userId = null;
        } else {
          _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        }
        if (_cursor.isNull(_cursorIndexOfDueDateTime)) {
          _item.dueDateTime = null;
        } else {
          _item.dueDateTime = _cursor.getString(_cursorIndexOfDueDateTime);
        }
        _item.reminderOffset = _cursor.getInt(_cursorIndexOfReminderOffset);
        _item.isNotified = _cursor.getInt(_cursorIndexOfIsNotified);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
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
  public List<Deadline> getPendingUnnotifiedDeadlines() {
    final String _sql = "SELECT * FROM deadlines WHERE status = 'pending' AND isNotified = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfDueDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDateTime");
      final int _cursorIndexOfReminderOffset = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderOffset");
      final int _cursorIndexOfIsNotified = CursorUtil.getColumnIndexOrThrow(_cursor, "isNotified");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final List<Deadline> _result = new ArrayList<Deadline>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Deadline _item;
        _item = new Deadline();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTaskId)) {
          _item.taskId = null;
        } else {
          _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        }
        if (_cursor.isNull(_cursorIndexOfUserId)) {
          _item.userId = null;
        } else {
          _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        }
        if (_cursor.isNull(_cursorIndexOfDueDateTime)) {
          _item.dueDateTime = null;
        } else {
          _item.dueDateTime = _cursor.getString(_cursorIndexOfDueDateTime);
        }
        _item.reminderOffset = _cursor.getInt(_cursorIndexOfReminderOffset);
        _item.isNotified = _cursor.getInt(_cursorIndexOfIsNotified);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.add(_item);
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
