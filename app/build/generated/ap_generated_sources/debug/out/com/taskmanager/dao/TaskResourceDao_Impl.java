package com.taskmanager.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.taskmanager.model.TaskResource;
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
public final class TaskResourceDao_Impl implements TaskResourceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TaskResource> __insertionAdapterOfTaskResource;

  private final EntityDeletionOrUpdateAdapter<TaskResource> __deletionAdapterOfTaskResource;

  public TaskResourceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTaskResource = new EntityInsertionAdapter<TaskResource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `task_resources` (`id`,`taskId`,`resourceId`,`amountUsed`,`note`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TaskResource entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.taskId);
        statement.bindLong(3, entity.resourceId);
        statement.bindDouble(4, entity.amountUsed);
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
      }
    };
    this.__deletionAdapterOfTaskResource = new EntityDeletionOrUpdateAdapter<TaskResource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `task_resources` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TaskResource entity) {
        statement.bindLong(1, entity.id);
      }
    };
  }

  @Override
  public long insert(final TaskResource taskResource) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfTaskResource.insertAndReturnId(taskResource);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final TaskResource taskResource) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfTaskResource.handle(taskResource);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<TaskResource>> getResourcesByTask(final int taskId) {
    final String _sql = "SELECT * FROM task_resources WHERE taskId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"task_resources"}, false, new Callable<List<TaskResource>>() {
      @Override
      @Nullable
      public List<TaskResource> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
          final int _cursorIndexOfResourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "resourceId");
          final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amountUsed");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<TaskResource> _result = new ArrayList<TaskResource>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TaskResource _item;
            _item = new TaskResource();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
            _item.resourceId = _cursor.getInt(_cursorIndexOfResourceId);
            _item.amountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
            if (_cursor.isNull(_cursorIndexOfNote)) {
              _item.note = null;
            } else {
              _item.note = _cursor.getString(_cursorIndexOfNote);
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
  public List<TaskResource> getTasksByResource(final int resourceId) {
    final String _sql = "SELECT * FROM task_resources WHERE resourceId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, resourceId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfResourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "resourceId");
      final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amountUsed");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final List<TaskResource> _result = new ArrayList<TaskResource>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final TaskResource _item;
        _item = new TaskResource();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        _item.resourceId = _cursor.getInt(_cursorIndexOfResourceId);
        _item.amountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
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
  public double getTotalUsed(final int resourceId) {
    final String _sql = "SELECT SUM(amountUsed) FROM task_resources WHERE resourceId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, resourceId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final double _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getDouble(0);
      } else {
        _result = 0.0;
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
