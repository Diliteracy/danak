package org.danakapp.danak.core.asset.legacy.dbstorage.infrastructor;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.danakapp.danak.core.asset.legacy.types.Function1;

import java.util.ArrayList;
import java.util.List;

/**
 * The SqliteHelper class is a utility class that provides helper methods for interacting with an SQLite database.
 */
public final class SqliteHelper {

    /**
     * Executes a SELECT query on the specified SQLiteDatabase and returns the result as a list of objects.
     *
     * @param db       The SQLiteDatabase instance.
     * @param query    The SQL query.
     * @param args     The query arguments.
     * @param iterator A function that maps a Cursor to an object of type T.
     * @param <T>      The type of the objects in the result list.
     * @return A list of objects of type T.
     */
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
