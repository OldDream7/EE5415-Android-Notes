package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.content.Context;  // 【逐行】引入 Context 的类型定义，便于后面直接使用短类名。

import androidx.test.platform.app.InstrumentationRegistry;  // 【逐行】引入 InstrumentationRegistry 的类型定义，便于后面直接使用短类名。
import androidx.test.ext.junit.runners.AndroidJUnit4;  // 【逐行】引入 AndroidJUnit4 的类型定义，便于后面直接使用短类名。

import org.junit.Test;  // 【逐行】引入 Test 的类型定义，便于后面直接使用短类名。
import org.junit.runner.RunWith;  // 【逐行】引入 RunWith 的类型定义，便于后面直接使用短类名。

import static org.junit.Assert.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)  // 【逐行】指定 AndroidJUnit4 运行设备端测试。
public class ExampleInstrumentedTest {  // 【逐行】定义 ExampleInstrumentedTest；相关成员和方法写在该类型的花括号中。
    @Test  // 【逐行】标记一个测试方法，测试框架会运行它。
    public void useAppContext() {  // 【逐行】原模板的设备端测试，验证应用 Context 的包名。
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();  // 【逐行】将 InstrumentationRegistry.getInstrumentation().getTargetContext() 的结果保存到appContext。
        assertEquals("com.example.bmiassignment02", appContext.getPackageName());  // 【逐行】断言实际结果满足预期；不满足时测试失败。
    }
}
