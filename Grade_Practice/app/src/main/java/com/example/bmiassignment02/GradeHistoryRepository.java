package com.example.bmiassignment02;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public final class GradeHistoryRepository extends SQLiteOpenHelper {
    private static GradeHistoryRepository instance;
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();
    public static synchronized GradeHistoryRepository get(Context context) {
        if (instance == null) instance = new GradeHistoryRepository(context.getApplicationContext());
        return instance;
    }
    private GradeHistoryRepository(Context context) {
        super(context, "grade_history.db", null, 1);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE daily_grade(day TEXT PRIMARY KEY NOT NULL,total REAL NOT NULL,assignment REAL NOT NULL,midterm REAL NOT NULL,final_exam REAL NOT NULL,saved_at INTEGER NOT NULL)");

    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Define a migration before changing the database version");

    }
    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
    public void save(String day, GradeCalculator.Calculation result) {
        if (result.error != 0) throw new IllegalArgumentException("Cannot save invalid calculation");
        ContentValues values = new ContentValues();
        values.put("day", day);
        values.put("total",result.total);
        values.put("assignment",result.assignmentScore);
        values.put("midterm",result.midtermScore);
        values.put("final_exam",result.finalScore);
        values.put("saved_at", System.currentTimeMillis());
        getWritableDatabase().replaceOrThrow("daily_grade", null, values);
    }
    public List<Entry> month(String month) {
        List<Entry> rows = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("daily_grade", new String[]{"day", "total"},
                "day LIKE ?", new String[]{month + "-%"}, null, null, "day ASC")) {
            while (c.moveToNext()) rows.add(new Entry(c.getString(0), c.getDouble(1)));
        }
        return rows;
    }

    public static final class Entry {
        public final String day;
        public final double total;
        public Entry(String day, double total) { this.day = day; this.total = total; }
    }
}
