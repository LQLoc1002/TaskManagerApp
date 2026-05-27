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
import com.taskmanager.model.Resource;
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
public final class ResourceDao_Impl implements ResourceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Resource> __insertionAdapterOfResource;

  private final EntityDeletionOrUpdateAdapter<Resource> __deletionAdapterOfResource;

  private final EntityDeletionOrUpdateAdapter<Resource> __updateAdapterOfResource;

  public ResourceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfResource = new EntityInsertionAdapter<Resource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `resources` (`id`,`projectId`,`name`,`type`,`quantity`,`unit`,`allocatedTo`,`note`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Resource entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.projectId);
        if (entity.name == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.name);
        }
        if (entity.type == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.type);
        }
        statement.bindDouble(5, entity.quantity);
        if (entity.unit == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.unit);
        }
        if (entity.allocatedTo == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.allocatedTo);
        }
        if (entity.note == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.note);
        }
        if (entity.createdAt == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.createdAt);
        }
      }
    };
    this.__deletionAdapterOfResource = new EntityDeletionOrUpdateAdapter<Resource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `resources` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Resource entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfResource = new EntityDeletionOrUpdateAdapter<Resource>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `resources` SET `id` = ?,`projectId` = ?,`name` = ?,`type` = ?,`quantity` = ?,`unit` = ?,`allocatedTo` = ?,`note` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Resource entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.projectId);
        if (entity.name == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.name);
        }
        if (entity.type == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.type);
        }
        statement.bindDouble(5, entity.quantity);
        if (entity.unit == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.unit);
        }
        if (entity.allocatedTo == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.allocatedTo);
        }
        if (entity.note == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.note);
        }
        if (entity.createdAt == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.createdAt);
        }
        statement.bindLong(10, entity.id);
      }
    };
  }

  @Override
  public long insert(final Resource resource) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfResource.insertAndReturnId(resource);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Resource resource) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfResource.handle(resource);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Resource resource) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfResource.handle(resource);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<Resource>> getResourcesByProject(final int projectId) {
    final String _sql = "SELECT * FROM resources WHERE projectId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"resources"}, false, new Callable<List<Resource>>() {
      @Override
      @Nullable
      public List<Resource> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfAllocatedTo = CursorUtil.getColumnIndexOrThrow(_cursor, "allocatedTo");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Resource> _result = new ArrayList<Resource>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Resource _item;
            _item = new Resource();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.projectId = _cursor.getInt(_cursorIndexOfProjectId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfType)) {
              _item.type = null;
            } else {
              _item.type = _cursor.getString(_cursorIndexOfType);
            }
            _item.quantity = _cursor.getDouble(_cursorIndexOfQuantity);
            if (_cursor.isNull(_cursorIndexOfUnit)) {
              _item.unit = null;
            } else {
              _item.unit = _cursor.getString(_cursorIndexOfUnit);
            }
            if (_cursor.isNull(_cursorIndexOfAllocatedTo)) {
              _item.allocatedTo = null;
            } else {
              _item.allocatedTo = _cursor.getInt(_cursorIndexOfAllocatedTo);
            }
            if (_cursor.isNull(_cursorIndexOfNote)) {
              _item.note = null;
            } else {
              _item.note = _cursor.getString(_cursorIndexOfNote);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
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
  public LiveData<List<Resource>> getResourcesByType(final int projectId, final String type) {
    final String _sql = "SELECT * FROM resources WHERE projectId = ? AND type = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    _argIndex = 2;
    if (type == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, type);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"resources"}, false, new Callable<List<Resource>>() {
      @Override
      @Nullable
      public List<Resource> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfAllocatedTo = CursorUtil.getColumnIndexOrThrow(_cursor, "allocatedTo");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Resource> _result = new ArrayList<Resource>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Resource _item;
            _item = new Resource();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.projectId = _cursor.getInt(_cursorIndexOfProjectId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfType)) {
              _item.type = null;
            } else {
              _item.type = _cursor.getString(_cursorIndexOfType);
            }
            _item.quantity = _cursor.getDouble(_cursorIndexOfQuantity);
            if (_cursor.isNull(_cursorIndexOfUnit)) {
              _item.unit = null;
            } else {
              _item.unit = _cursor.getString(_cursorIndexOfUnit);
            }
            if (_cursor.isNull(_cursorIndexOfAllocatedTo)) {
              _item.allocatedTo = null;
            } else {
              _item.allocatedTo = _cursor.getInt(_cursorIndexOfAllocatedTo);
            }
            if (_cursor.isNull(_cursorIndexOfNote)) {
              _item.note = null;
            } else {
              _item.note = _cursor.getString(_cursorIndexOfNote);
            }
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _item.createdAt = null;
            } else {
              _item.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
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
  public Resource getResourceByIdSync(final int id) {
    final String _sql = "SELECT * FROM resources WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
      final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
      final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
      final int _cursorIndexOfAllocatedTo = CursorUtil.getColumnIndexOrThrow(_cursor, "allocatedTo");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final Resource _result;
      if (_cursor.moveToFirst()) {
        _result = new Resource();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.projectId = _cursor.getInt(_cursorIndexOfProjectId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfType)) {
          _result.type = null;
        } else {
          _result.type = _cursor.getString(_cursorIndexOfType);
        }
        _result.quantity = _cursor.getDouble(_cursorIndexOfQuantity);
        if (_cursor.isNull(_cursorIndexOfUnit)) {
          _result.unit = null;
        } else {
          _result.unit = _cursor.getString(_cursorIndexOfUnit);
        }
        if (_cursor.isNull(_cursorIndexOfAllocatedTo)) {
          _result.allocatedTo = null;
        } else {
          _result.allocatedTo = _cursor.getInt(_cursorIndexOfAllocatedTo);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _result.note = null;
        } else {
          _result.note = _cursor.getString(_cursorIndexOfNote);
        }
        if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
          _result.createdAt = null;
        } else {
          _result.createdAt = _cursor.getString(_cursorIndexOfCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
