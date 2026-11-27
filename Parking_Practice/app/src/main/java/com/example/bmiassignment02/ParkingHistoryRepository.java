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

/** 数据层：数据库建表、写入、查询集中放这里；页面不拼 SQL。 */
public final class ParkingHistoryRepository extends SQLiteOpenHelper {
    private static ParkingHistoryRepository instance;
    public static final ExecutorService IO = Executors.newSingleThreadExecutor(); // 保存和查询按顺序执行。
    public static synchronized ParkingHistoryRepository get(Context context) {
        if (instance == null) instance = new ParkingHistoryRepository(context.getApplicationContext());
        return instance;
    }
    private ParkingHistoryRepository(Context context) {
        super(context, "parking_history.db", null, 1); // 新库名，不修改原 BMI 的表。
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE daily_fee(day TEXT PRIMARY KEY NOT NULL,fee REAL NOT NULL,"
                + "minutes INTEGER NOT NULL,vehicle_type TEXT NOT NULL,saved_at INTEGER NOT NULL)");
        // day 为唯一主键：同一天只保留最后一次费用，不是当天所有费用的总和。
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Define a migration before changing the database version");
        // 版本以后改变时必须另写迁移；只改建表语句不会改变已存在的表。
    }
    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
    public void save(String day, ParkingCalculator.Calculation result) {
        if (result.error != 0) throw new IllegalArgumentException("Cannot save invalid calculation");
        ContentValues values = new ContentValues(); // 左侧列名必须与 CREATE TABLE 一致。
        values.put("day", day);
        values.put("fee", result.fee);
        values.put("minutes", result.minutes);
        values.put("vehicle_type", result.vehicleType);
        values.put("saved_at", System.currentTimeMillis());
        getWritableDatabase().replaceOrThrow("daily_fee", null, values); // 主键相同时替换。
    }
    public List<Entry> month(String month) {
        List<Entry> rows = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("daily_fee", new String[]{"day", "fee"},
                "day LIKE ?", new String[]{month + "-%"}, null, null, "day ASC")) {
            while (c.moveToNext()) rows.add(new Entry(c.getString(0), c.getDouble(1)));
        } // try-with-resources 自动关闭 Cursor，列顺序与读取顺序配对。
        return rows;
    }
    // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
    public static final class Entry {
        public final String day;
        public final double fee; // 图表与历史文字使用这一列，已从原 bmi 改为 fee。
        public Entry(String day, double fee) { this.day = day; this.fee = fee; }
    }
}
