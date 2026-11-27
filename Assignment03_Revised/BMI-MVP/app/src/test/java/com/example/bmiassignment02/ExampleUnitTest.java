package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import org.junit.Test;  // 【逐行】引入 Test 的类型定义，便于后面直接使用短类名。

import static org.junit.Assert.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {  // 【逐行】定义 ExampleUnitTest；相关成员和方法写在该类型的花括号中。
    @Test  // 【逐行】标记一个测试方法，测试框架会运行它。
    public void addition_isCorrect() {  // 【逐行】原模板加法单元测试；它不能证明 BMI 业务正确。
        assertEquals(4, 2 + 2);  // 【逐行】断言实际结果满足预期；不满足时测试失败。
    }
}
