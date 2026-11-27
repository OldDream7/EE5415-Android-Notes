package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import androidx.lifecycle.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/** 【AS3 / MVI】唯一状态更新入口 dispatch，页面只能观察，不能直接修改内部状态。 */
public class BmiStore extends ViewModel {  // 【逐行】定义 BmiStore；持有 MVI 状态，页面通过 dispatch 发送操作。
    private final MutableLiveData<BmiState> state = new MutableLiveData<>(new BmiState(null));  // 【逐行】创建MutableLiveData<> 并保存为界面状态；后续复用该对象。

    public LiveData<BmiState> state() {  // 【逐行】公开 MVI 状态的只读观察入口，外部不能调用 setValue。
        return state;  // 【逐行】将界面状态返回给调用者。
    }

    public void dispatch(BmiIntent intent) {  // 【逐行】定义 dispatch：MVI 操作的统一入口，将旧状态与操作交给 Reducer。
        state.setValue(BmiReducer.reduce(state.getValue(), intent));  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
    }
}
