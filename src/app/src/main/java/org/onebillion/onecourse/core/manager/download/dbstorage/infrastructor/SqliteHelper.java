package org.onebillion.onecourse.core.manager.download.dbstorage.infrastructor;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.onebillion.onecourse.core.manager.download.types.FluentResult;
import org.onebillion.onecourse.core.manager.download.types.Function;
import org.onebillion.onecourse.core.manager.download.types.Function1;

import java.util.ArrayList;
import java.util.List;

public final class SqliteHelper {
    public static <T> List<T> select(SQLiteDatabase db, String query, String[] args, Function1<Cursor, T> iterator) {
        Cursor cursor = db.rawQuery(query, args);
        List<T> res = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                T item = iterator.run(cursor);
                res.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return res;
    }

    public static <T> FluentResult<T> withTransaction(SQLiteDatabase db, Function<FluentResult<T>> action) {
        FluentResult<T> result = new FluentResult<>();
        db.beginTransaction();
        try {
            FluentResult<T> res = action.run();
            if (res.IsOk() == true) {
                db.setTransactionSuccessful();
                result.setValue(res.getValue());
                return result;
            } else {
                return result.addErrors(res.getErrors());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return result.addError("خطا در انجام عملیات");
        } finally {
            db.endTransaction();
            db.close();
        }
    }
}
