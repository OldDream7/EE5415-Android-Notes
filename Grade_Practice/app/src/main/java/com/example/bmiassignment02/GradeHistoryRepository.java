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
public final class GradeHistoryRepository extends SQLiteOpenHelper {
    private static GradeHistoryRepository instance;
    public static final ExecutorService IO = Executors.newSingleThreadExecutor(); // 保存和查询按顺序执行。
    public static synchronized GradeHistoryRepository get(Context context) {
        if (instance == null) instance = new GradeHistoryRepository(context.getApplicationContext());
        return instance;
    }
    private GradeHistoryRepository(Context context) {
        super(context, "grade_history.db", null, 1); // 新库名，不修改原 BMI 的表。
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE daily_grade(day TEXT PRIMARY KEY NOT NULL,total REAL NOT NULL,assignment REAL NOT NULL,midterm REAL NOT NULL,final_exam REAL NOT NULL,saved_at INTEGER NOT NULL)");
        // day 主键意味着每天保留最后一次结果，不代表课程档案或月电费账单。
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Define a migration before changing the database version");
        // 版本以后改变时必须另写迁移；只改建表语句不会改变已存在的表。
    }
    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
    public void save(String day, GradeCalculator.Calculation result) {
        if (result.error != 0) throw new IllegalArgumentException("Cannot save invalid calculation");
        ContentValues values = new ContentValues(); // 左侧列名必须与 CREATE TABLE 一致。
        values.put("day", day);
        values.put("total",result.total);
        values.put("assignment",result.assignmentScore);
        values.put("midterm",result.midtermScore);
        values.put("final_exam",result.finalScore);
        values.put("saved_at", System.currentTimeMillis());
        getWritableDatabase().replaceOrThrow("daily_grade", null, values); // 主键相同时替换。
    }
    public List<Entry> month(String month) {
        List<Entry> rows = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("daily_grade", new String[]{"day", "total"},
                "day LIKE ?", new String[]{month + "-%"}, null, null, "day ASC")) {
            while (c.moveToNext()) rows.add(new Entry(c.getString(0), c.getDouble(1)));
        } // try-with-resources 自动关闭 Cursor，列顺序与读取顺序配对。
        return rows;
    }
    // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
    public static final class Entry {
        public final String day;
        public final double total; // 图表与历史文字使用这一列，已从原 bmi 改为 total。
        public Entry(String day, double total) { this.day = day; this.total = total; }
    }
}
