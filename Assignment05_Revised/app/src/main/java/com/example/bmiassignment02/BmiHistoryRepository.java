package com.example.bmiassignment02;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public final class BmiHistoryRepository extends SQLiteOpenHelper {
    private static BmiHistoryRepository instance;
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();

    public static synchronized BmiHistoryRepository get(Context context) {
        if (instance == null) instance = new BmiHistoryRepository(context.getApplicationContext());
        return instance;
    }

    private BmiHistoryRepository(Context context) {
        super(context, "bmi_history.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE daily_bmi(day TEXT PRIMARY KEY NOT NULL,bmi REAL NOT NULL,height REAL"
                        + " NOT NULL,weight REAL NOT NULL,age INTEGER NOT NULL,gender TEXT NOT"
                        + " NULL,saved_at INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        throw new IllegalStateException("Define a migration before changing the database version");
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public void save(String day, BmiCalculator.Calculation result) {
        ContentValues values = new ContentValues();
        values.put("day", day);
        values.put("bmi", result.bmi);
        values.put("height", result.height);
        values.put("weight", result.weight);
        values.put("age", result.age);
        values.put("gender", result.gender);
        values.put("saved_at", System.currentTimeMillis());

        getWritableDatabase().replaceOrThrow("daily_bmi", null, values);
    }

    public List<Entry> month(String month) {
        List<Entry> rows = new ArrayList<>();

        try (Cursor c =
                getReadableDatabase()
                        .query(
                                "daily_bmi",
                                new String[] {"day", "bmi"},
                                "day LIKE ?",
                                new String[] {month + "-%"},
                                null,
                                null,
                                "day ASC")) {
            while (c.moveToNext()) rows.add(new Entry(c.getString(0), c.getDouble(1)));
        }
        return rows;
    }

    public static final class Entry {
        public final String day;
        public final double bmi;

        public Entry(String day, double bmi) {
            this.day = day;
            this.bmi = bmi;
        }
    }
}
