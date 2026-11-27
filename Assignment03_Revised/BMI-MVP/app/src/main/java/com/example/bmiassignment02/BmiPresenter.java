package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。
/** 【执行逻辑】按钮 → Presenter → BmiCalculator → View 回调，保留 AS2 的输入输出。 */
public final class BmiPresenter {  // 【逐行】定义 BmiPresenter；在 MVP 中接收操作、调用计算并回调页面。
    private BmiContract.View view;  // 【逐行】声明 view：Presenter 持有的页面接口；先保留字段/局部变量，稍后在对应位置赋值。

    public BmiPresenter(BmiContract.View view) {  // 【逐行】构造 BmiPresenter 对象；把调用者传入的数据保存到成员，供后面使用。
        this.view = view;  // 【逐行】把Presenter 持有的页面接口保存为Presenter 持有的页面接口。
    }

    public void calculate(String heightStr, String weightStr, String ageStr, String gender) {  // 【逐行】定义 calculate：接收输入并安排校验、计算；AS5 还会先保存数据库再发布结果。
        BmiCalculator.Calculation result =  // 【逐行】开始给本次计算结果赋值，具体表达式继续写在下面几行。
                BmiCalculator.calculate(heightStr, weightStr, ageStr, gender);  // 【逐行】调用从 AS2 抽出的统一检查和公式，不在架构层重复计算规则。
        if (view != null) view.showCalculation(result);  // 【逐行】判断：页面尚未解绑才调用回调，避免访问已释放 View。
    }
    // 页面销毁后释放对 View 的引用。
    public void detach() {  // 【逐行】定义 detach：释放 Presenter 对页面的引用，避免持有已销毁 Activity。
        view = null;  // 【逐行】清空Presenter 持有的页面接口的引用；是否释放资源还取决于对象生命周期。
    }
}
