package org.danakapp.danak.core.asset.legacy.dbstorage.infrastructor;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.danakapp.danak.core.asset.legacy.types.Function1;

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
}
