package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.content.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。
import android.database.Cursor;  // 【逐行】引入 Cursor 的类型定义，便于后面直接使用短类名。
import android.database.sqlite.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

import java.text.SimpleDateFormat;  // 【逐行】引入 SimpleDateFormat 的类型定义，便于后面直接使用短类名。
import java.util.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。
import java.util.concurrent.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/**
 * 【AS5 新增 / SQLite】保存当前 App 用户的每日 BMI 历史。原 AS2 没有账号系统，仍以本机用户为范围。 【执行逻辑】SQLiteOpenHelper 首次打开数据库 →
 * onCreate 建表 → save 替换当天值 → month 查询折线图数据。 【考试修改点】一日保留多次时，需要重新设计主键及版本迁移；当前 day 是唯一键。
 */
public final class BmiHistoryRepository extends SQLiteOpenHelper {  // 【逐行】定义 BmiHistoryRepository；通过 SQLiteOpenHelper 创建、保存和查询每日记录。
    private static BmiHistoryRepository instance;  // 【逐行】声明 instance：共享数据库帮助对象；先保留字段/局部变量，稍后在对应位置赋值。
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();  // 【逐行】将 Executors.newSingleThreadExecutor() 的结果保存到按顺序执行数据库任务的单线程队列。

    public static synchronized BmiHistoryRepository get(Context context) {  // 【逐行】定义 get：取得使用 Application Context 的单例数据库帮助对象。
        if (instance == null) instance = new BmiHistoryRepository(context.getApplicationContext());  // 【逐行】条件判断 instance == null) instance = new BmiHistoryRepository(context.getApplicationContext()；成立时执行本分支。
        return instance;  // 【逐行】将共享数据库帮助对象返回给调用者。
    }

    private BmiHistoryRepository(Context context) {  // 【逐行】构造 BmiHistoryRepository 对象；把调用者传入的数据保存到成员，供后面使用。
        super(context, "bmi_history.db", null, 1);  // 【逐行】调用父类构造方法，传入 Context、数据库名或其他基础参数。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public void onCreate(SQLiteDatabase db) {  // 【逐行】数据库首次创建时的回调；在这里建 daily_bmi 表，与 Activity.onCreate 的生命周期用途不同。
        // ISO 日期 yyyy-MM-dd 按文本排序即可按日期排序。主键约束让同一天只有一行。
        db.execSQL(  // 【逐行】执行建表 SQL；day 主键使同一天不能出现多行。
                "CREATE TABLE daily_bmi(day TEXT PRIMARY KEY NOT NULL,bmi REAL NOT NULL,height REAL"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " NOT NULL,weight REAL NOT NULL,age INTEGER NOT NULL,gender TEXT NOT"  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        + " NULL,saved_at INTEGER NOT NULL)");  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {  // 【逐行】定义 onUpgrade：数据库版本升级入口；当前明确要求先编写迁移，不能直接清空数据。
        // 当前只有版本 1。未来修改表结构必须在这里写迁移 SQL，不能直接清空用户记录。
        throw new IllegalStateException("Define a migration before changing the database version");  // 【逐行】抛出异常并交给上层处理；当前流程不再按成功结果继续。
    }

    public static String today() {  // 【逐行】生成设备当天 yyyy-MM-dd 日期，作为日记录唯一键。
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());  // 【逐行】用固定 ISO 格式把设备当前日期格式化成 yyyy-MM-dd 字符串，作为同日唯一键。
    }

    public void save(String day, BmiCalculator.Calculation result) {  // 【逐行】定义 save：按日期主键替换保存有效计算结果，使同日只保留最新值。
        ContentValues values = new ContentValues();  // 【逐行】创建ContentValues 并保存为待写入 SQLite 的列值集合；后续复用该对象。
        values.put("day", day);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        values.put("bmi", result.bmi);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        values.put("height", result.height);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        values.put("weight", result.weight);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        values.put("age", result.age);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        values.put("gender", result.gender);  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        values.put("saved_at", System.currentTimeMillis());  // 【逐行】给 JSON 对象/数组添加字段，或给 ContentValues 填一列；看接收对象类型。
        // 【核心知识点】按唯一日期 replaceOrThrow 原子替换，因此当天多次提交只保留最后值。
        // 单一线程队列维持提交顺序；数据库任务必须在后台运行。
        getWritableDatabase().replaceOrThrow("daily_bmi", null, values);  // 【逐行】原子替换同日主键记录；失败抛异常，由调用层提示。
    }

    public List<Entry> month(String month) {  // 【逐行】定义 month：查询选中月份，按 ISO 日期升序返回日期与 BMI。
        List<Entry> rows = new ArrayList<>();  // 【逐行】创建ArrayList<> 并保存为查询出的每日 BMI 记录列表；后续复用该对象。
        // 【核心知识点】? 参数绑定避免拼接 SQL。LIKE 只取选中月份，ASC 从早到晚。
        // try-with-resources 会关闭 Cursor，避免资源泄漏。
        try (Cursor c =  // 【逐行】进入受保护的操作；括号内资源会在离开作用域时自动关闭。
                getReadableDatabase()  // 【逐行】取得可读数据库，首次访问时触发 SQLiteOpenHelper 建表。
                        .query(  // 【逐行】按列、条件、参数和排序查询，不用字符串拼接用户输入。
                                "daily_bmi",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                                new String[] {"day", "bmi"},  // 【逐行】构造 String[] {"day", "bmi"}, 对象，接下来的多行继续提供构造参数。
                                "day LIKE ?",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                                new String[] {month + "-%"},  // 【逐行】构造 String[] {month + "-%"}, 对象，接下来的多行继续提供构造参数。
                                null,  // 【逐行】按当前位置传入布尔值、空引用或数值；参数含义按上方方法声明的顺序对应。
                                null,  // 【逐行】按当前位置传入布尔值、空引用或数值；参数含义按上方方法声明的顺序对应。
                                "day ASC")) {  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
            while (c.moveToNext()) rows.add(new Entry(c.getString(0), c.getDouble(1)));  // 【逐行】逐行移动游标；第 0 列读日期、第 1 列读 double BMI，封装为 Entry 加入结果列表。
        }
        return rows;  // 【逐行】将查询出的每日 BMI 记录列表返回给调用者。
    }

    public static final class Entry {  // 【逐行】定义 Entry；一条日期与 BMI 组成的历史记录。
        public final String day;  // 【逐行】声明 day：yyyy-MM-dd 日期或当前循环日号（由类型决定）；先保留字段/局部变量，稍后在对应位置赋值。
        public final double bmi;  // 【逐行】声明 bmi：未按显示位数截断的 BMI；先保留字段/局部变量，稍后在对应位置赋值。

        public Entry(String day, double bmi) {  // 【逐行】构造 Entry 对象；把调用者传入的数据保存到成员，供后面使用。
            this.day = day;  // 【逐行】把yyyy-MM-dd 日期或当前循环日号（由类型决定）保存为yyyy-MM-dd 日期或当前循环日号（由类型决定）。
            this.bmi = bmi;  // 【逐行】把未按显示位数截断的 BMI保存为未按显示位数截断的 BMI。
        }
    }
}
