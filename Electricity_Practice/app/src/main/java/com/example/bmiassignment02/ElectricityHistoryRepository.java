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


public final class ElectricityHistoryRepository extends SQLiteOpenHelper {
    private static ElectricityHistoryRepository instance;
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();
    public static synchronized ElectricityHistoryRepository get(Context context) {
        if (instance == null) instance = new ElectricityHistoryRepository(context.getApplicationContext());
        return instance;
    }
    private ElectricityHistoryRepository(Context context) {
        super(context, "electricity_history.db", null, 1);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE daily_bill(day TEXT PRIMARY KEY NOT NULL,bill REAL NOT NULL,usage REAL NOT NULL,tariff TEXT NOT NULL,saved_at INTEGER NOT NULL)");

    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Define a migration before changing the database version");

    }
    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
    public void save(String day, ElectricityCalculator.Calculation result) {
        if (result.error != 0) throw new IllegalArgumentException("Cannot save invalid calculation");
        ContentValues values = new ContentValues();
        values.put("day", day);
        values.put("bill",result.bill);
        values.put("usage",result.usage);
        values.put("tariff",result.tariff);
        values.put("saved_at", System.currentTimeMillis());
        getWritableDatabase().replaceOrThrow("daily_bill", null, values);
    }
    public List<Entry> month(String month) {
        List<Entry> rows = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("daily_bill", new String[]{"day", "bill"},
                "day LIKE ?", new String[]{month + "-%"}, null, null, "day ASC")) {
            while (c.moveToNext()) rows.add(new Entry(c.getString(0), c.getDouble(1)));
        }
        return rows;
    }

    public static final class Entry {
        public final String day;
        public final double bill;
        public Entry(String day, double bill) { this.day = day; this.bill = bill; }
    }
}
