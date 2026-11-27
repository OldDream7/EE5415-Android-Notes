package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。
/** 【AS3 / MVI】业务 Intent 表示提交或消费结果，不同于 Android 页面跳转的 Intent。 */
public final class BmiIntent {  // 【逐行】定义 BmiIntent；MVI 业务操作对象，与 Android 页面跳转 Intent 是不同类型。
    public final boolean submit;  // 【逐行】声明 submit：是否为提交计算操作；先保留字段/局部变量，稍后在对应位置赋值。
    public final String heightStr, weightStr, ageStr, gender;  // 【逐行】声明 gender：性别英文标识；先保留字段/局部变量，稍后在对应位置赋值。

    private BmiIntent(boolean submit, String h, String w, String a, String g) {  // 【逐行】构造 BmiIntent 对象；把调用者传入的数据保存到成员，供后面使用。
        this.submit = submit;  // 【逐行】把是否为提交计算操作保存为是否为提交计算操作。
        heightStr = h;  // 【逐行】把传入身高保存为身高输入文本。
        weightStr = w;  // 【逐行】把传入体重保存为体重输入文本。
        ageStr = a;  // 【逐行】把传入年龄保存为年龄输入文本。
        gender = g;  // 【逐行】把传入性别保存为性别英文标识。
    }

    public static BmiIntent submit(String h, String w, String a, String g) {  // 【逐行】定义 submit：创建一条提交操作，携带原输入字符串。
        return new BmiIntent(true, h, w, a, g);  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
    }

    public static BmiIntent consume() {  // 【逐行】定义 consume：清除已经处理的单次结果，避免页面重建后重复跳转。
        return new BmiIntent(false, null, null, null, null);  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
    }
}
