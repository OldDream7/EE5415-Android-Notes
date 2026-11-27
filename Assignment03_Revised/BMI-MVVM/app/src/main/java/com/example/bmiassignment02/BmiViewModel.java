package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import androidx.lifecycle.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/** 【AS3 / MVVM】ViewModel 不持有 Activity，页面通过 LiveData 观察计算结果。 */
public class BmiViewModel extends ViewModel {  // 【逐行】定义 BmiViewModel；连接输入界面与计算模型；AS5 还协调后台持久化。
    private final MutableLiveData<BmiCalculator.Calculation> result = new MutableLiveData<>();  // 【逐行】创建MutableLiveData<> 并保存为本次计算结果；后续复用该对象。

    public LiveData<BmiCalculator.Calculation> result() {  // 【逐行】定义 result：向页面提供只读观察入口，页面不能直接调用 setValue。
        return result;  // 【逐行】将本次计算结果返回给调用者。
    }

    public void calculate(String heightStr, String weightStr, String ageStr, String gender) {  // 【逐行】定义 calculate：接收输入并安排校验、计算；AS5 还会先保存数据库再发布结果。
        result.setValue(BmiCalculator.calculate(heightStr, weightStr, ageStr, gender));  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
    }

    public void consume() {  // 【逐行】定义 consume：清除已经处理的单次结果，避免页面重建后重复跳转。
        result.setValue(null);  // 【逐行】清空已经处理的结果，重建 Activity 后观察者不会再次触发相同跳转。
    }
}
