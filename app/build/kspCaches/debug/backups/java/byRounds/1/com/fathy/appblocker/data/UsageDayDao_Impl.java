package com.fathy.appblocker.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.fathy.appblocker.data.model.UsageDay;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UsageDayDao_Impl implements UsageDayDao {
  private final RoomDatabase __db;

  private final EntityUpsertionAdapter<UsageDay> __upsertionAdapterOfUsageDay;

  public UsageDayDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__upsertionAdapterOfUsageDay = new EntityUpsertionAdapter<UsageDay>(new EntityInsertionAdapter<UsageDay>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `usage_days` (`epochDay`,`blockedAttemptsCount`,`estimatedMinutesSaved`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UsageDay entity) {
        statement.bindLong(1, entity.getEpochDay());
        statement.bindLong(2, entity.getBlockedAttemptsCount());
        statement.bindLong(3, entity.getEstimatedMinutesSaved());
      }
    }, new EntityDeletionOrUpdateAdapter<UsageDay>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `usage_days` SET `epochDay` = ?,`blockedAttemptsCount` = ?,`estimatedMinutesSaved` = ? WHERE `epochDay` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UsageDay entity) {
        statement.bindLong(1, entity.getEpochDay());
        statement.bindLong(2, entity.getBlockedAttemptsCount());
        statement.bindLong(3, entity.getEstimatedMinutesSaved());
        statement.bindLong(4, entity.getEpochDay());
      }
    });
  }

  @Override
  public Object upsert(final UsageDay day, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfUsageDay.upsert(day);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> observeCount() {
    final String _sql = "SELECT COUNT(*) FROM usage_days";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"usage_days"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object get(final long epochDay, final Continuation<? super UsageDay> $completion) {
    final String _sql = "SELECT * FROM usage_days WHERE epochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, epochDay);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UsageDay>() {
      @Override
      @Nullable
      public UsageDay call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "epochDay");
          final int _cursorIndexOfBlockedAttemptsCount = CursorUtil.getColumnIndexOrThrow(_cursor, "blockedAttemptsCount");
          final int _cursorIndexOfEstimatedMinutesSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutesSaved");
          final UsageDay _result;
          if (_cursor.moveToFirst()) {
            final long _tmpEpochDay;
            _tmpEpochDay = _cursor.getLong(_cursorIndexOfEpochDay);
            final int _tmpBlockedAttemptsCount;
            _tmpBlockedAttemptsCount = _cursor.getInt(_cursorIndexOfBlockedAttemptsCount);
            final int _tmpEstimatedMinutesSaved;
            _tmpEstimatedMinutesSaved = _cursor.getInt(_cursorIndexOfEstimatedMinutesSaved);
            _result = new UsageDay(_tmpEpochDay,_tmpBlockedAttemptsCount,_tmpEstimatedMinutesSaved);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<UsageDay> observeByDay(final long epochDay) {
    final String _sql = "SELECT * FROM usage_days WHERE epochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, epochDay);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"usage_days"}, new Callable<UsageDay>() {
      @Override
      @Nullable
      public UsageDay call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "epochDay");
          final int _cursorIndexOfBlockedAttemptsCount = CursorUtil.getColumnIndexOrThrow(_cursor, "blockedAttemptsCount");
          final int _cursorIndexOfEstimatedMinutesSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutesSaved");
          final UsageDay _result;
          if (_cursor.moveToFirst()) {
            final long _tmpEpochDay;
            _tmpEpochDay = _cursor.getLong(_cursorIndexOfEpochDay);
            final int _tmpBlockedAttemptsCount;
            _tmpBlockedAttemptsCount = _cursor.getInt(_cursorIndexOfBlockedAttemptsCount);
            final int _tmpEstimatedMinutesSaved;
            _tmpEstimatedMinutesSaved = _cursor.getInt(_cursorIndexOfEstimatedMinutesSaved);
            _result = new UsageDay(_tmpEpochDay,_tmpBlockedAttemptsCount,_tmpEstimatedMinutesSaved);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
