package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import androidx.lifecycle.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/** 【AS3 / MVVM】ViewModel 不持有 Activity，页面通过 LiveData 观察计算结果。 */
public class BmiViewModel extends AndroidViewModel {  // 【逐行】定义 BmiViewModel；连接输入界面与计算模型；AS5 还协调后台持久化。
    private final BmiHistoryRepository repository;  // 【逐行】声明 repository：SQLite 历史数据访问对象；先保留字段/局部变量，稍后在对应位置赋值。
    private final android.os.Handler main =  // 【逐行】开始给投递到界面主线程的 Handler赋值，具体表达式继续写在下面几行。
            new android.os.Handler(android.os.Looper.getMainLooper());  // 【逐行】构造 android.os.Handler 对象，接下来的多行继续提供构造参数。
    private final MutableLiveData<Boolean> saveError = new MutableLiveData<>();  // 【逐行】创建MutableLiveData<> 并保存为数据库保存失败的可观察状态；后续复用该对象。
    private boolean saving;  // 【逐行】声明 saving：是否正在保存结果；先保留字段/局部变量，稍后在对应位置赋值。

    public BmiViewModel(android.app.Application app) {  // 【逐行】构造 BmiViewModel 对象；把调用者传入的数据保存到成员，供后面使用。
        super(app);  // 【逐行】调用父类构造方法，传入 Context、数据库名或其他基础参数。
        repository = BmiHistoryRepository.get(app);  // 【逐行】将 BmiHistoryRepository.get(app) 的结果保存到SQLite 历史数据访问对象。
    }

    public LiveData<Boolean> saveError() {  // 【逐行】定义 saveError：向页面提供保存失败状态的只读观察入口。
        return saveError;  // 【逐行】将数据库保存失败的可观察状态返回给调用者。
    }

    public void consumeError() {  // 【逐行】定义 consumeError：清除已显示的保存失败事件，使后续失败能再次提示。
        saveError.setValue(false);  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
    }

    private final MutableLiveData<BmiCalculator.Calculation> result = new MutableLiveData<>();  // 【逐行】创建MutableLiveData<> 并保存为本次计算结果；后续复用该对象。

    public LiveData<BmiCalculator.Calculation> result() {  // 【逐行】定义 result：向页面提供只读观察入口，页面不能直接调用 setValue。
        return result;  // 【逐行】将本次计算结果返回给调用者。
    }

    public void calculate(String heightStr, String weightStr, String ageStr, String gender) {  // 【逐行】定义 calculate：接收输入并安排校验、计算；AS5 还会先保存数据库再发布结果。
        if (saving) return;  // 【逐行】判断：已经在保存时忽略重复点击。
        BmiCalculator.Calculation calculated =  // 【逐行】开始给已校验的计算结果赋值，具体表达式继续写在下面几行。
                BmiCalculator.calculate(heightStr, weightStr, ageStr, gender);  // 【逐行】调用从 AS2 抽出的统一检查和公式，不在架构层重复计算规则。
        if (calculated.error != 0) {  // 【逐行】条件判断 calculated.error != 0；成立时执行本分支。
            result.setValue(calculated);  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
            return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
        }
        saving = true;  // 【逐行】将是否正在保存结果设为真，供后面的流程判断。
        String day = BmiHistoryRepository.today();  // 【逐行】将 BmiHistoryRepository.today() 的结果保存到yyyy-MM-dd 日期或当前循环日号（由类型决定）。
        // 【AS5 新增】完成数据库写入后才打开报告，失败时提示并允许重试。
        BmiHistoryRepository.IO.execute(  // 【逐行】将数据库任务排入后台单线程队列，维持提交顺序。
                () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                    try {  // 【逐行】进入受保护的操作；转换或 I/O 失败会进入相应 catch。
                        repository.save(day, calculated);  // 【逐行】调用正常保存路径，把有效结果按当天日期写入 SQLite。
                        main.post(  // 【逐行】将回调排入主线程队列，后台线程不直接改界面。
                                () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                                    saving = false;  // 【逐行】将是否正在保存结果设为假，供后面的流程判断。
                                    result.setValue(calculated);  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
                                });
                    } catch (android.database.SQLException e) {  // 【逐行】捕获 android.database.SQLException e；把失败转成调用层可显示的结果。
                        main.post(  // 【逐行】将回调排入主线程队列，后台线程不直接改界面。
                                () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                                    saving = false;  // 【逐行】将是否正在保存结果设为假，供后面的流程判断。
                                    saveError.setValue(true);  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
                                });
                    }
                });
    }

    public void consume() {  // 【逐行】定义 consume：清除已经处理的单次结果，避免页面重建后重复跳转。
        result.setValue(null);  // 【逐行】清空已经处理的结果，重建 Activity 后观察者不会再次触发相同跳转。
    }
}
