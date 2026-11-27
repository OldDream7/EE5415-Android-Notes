package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.app.Application;  // 【逐行】引入 Application 的类型定义，便于后面直接使用短类名。
import android.os.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

import androidx.lifecycle.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

import java.util.*;  // 【逐行】引入 * 的类型定义；星号允许使用该包内多种类型，不包含子包。

/** 【AS5 新增 / MVVM】保存当前月份，后台查询 SQLite，再把结果交给历史页观察。 */
public class HistoryViewModel extends AndroidViewModel {  // 【逐行】定义 HistoryViewModel；保存选中月份并协调后台数据库查询。
    public static final class State {  // 【逐行】定义 State；将加载标识、结果和错误/提示合成一份界面状态。
        public final String month;  // 【逐行】声明 month：yyyy-MM 月份字符串；先保留字段/局部变量，稍后在对应位置赋值。
        public final List<BmiHistoryRepository.Entry> rows;  // 【逐行】声明 rows：查询出的每日 BMI 记录列表；先保留字段/局部变量，稍后在对应位置赋值。
        public final boolean loading, error;  // 【逐行】声明 error：错误资源编号（0 表示成功）；先保留字段/局部变量，稍后在对应位置赋值。

        State(String month, List<BmiHistoryRepository.Entry> rows, boolean loading, boolean error) {  // 【逐行】创建月份查询状态：月份、记录列表、加载标识和失败标识。
            this.month = month;  // 【逐行】把yyyy-MM 月份字符串保存为yyyy-MM 月份字符串。
            this.rows = rows;  // 【逐行】把查询出的每日 BMI 记录列表保存为查询出的每日 BMI 记录列表。
            this.loading = loading;  // 【逐行】把是否正在加载保存为是否正在加载。
            this.error = error;  // 【逐行】把错误资源编号（0 表示成功）保存为错误资源编号（0 表示成功）。
        }
    }

    private final Calendar selected = Calendar.getInstance();  // 【逐行】将 Calendar.getInstance() 的结果保存到当前选中的月份日历。
    private int requestId;  // 【逐行】声明 requestId：最新请求编号；先保留字段/局部变量，稍后在对应位置赋值。
    private final BmiHistoryRepository repository;  // 【逐行】声明 repository：SQLite 历史数据访问对象；先保留字段/局部变量，稍后在对应位置赋值。
    private final Handler main = new Handler(Looper.getMainLooper());  // 【逐行】创建Handler 并保存为投递到界面主线程的 Handler；后续复用该对象。
    private final MutableLiveData<State> state = new MutableLiveData<>();  // 【逐行】创建MutableLiveData<> 并保存为界面状态；后续复用该对象。

    public HistoryViewModel(Application app) {  // 【逐行】构造 HistoryViewModel 对象；把调用者传入的数据保存到成员，供后面使用。
        super(app);  // 【逐行】调用父类构造方法，传入 Context、数据库名或其他基础参数。
        repository = BmiHistoryRepository.get(app);  // 【逐行】将 BmiHistoryRepository.get(app) 的结果保存到SQLite 历史数据访问对象。
        load();  // 【逐行】模型创建或月份改变后重新安排后台查询。
    }

    public LiveData<State> state() {  // 【逐行】提供状态的只读 LiveData，页面按生命周期观察。
        return state;  // 【逐行】将界面状态返回给调用者。
    }

    public void moveMonth(int amount) {  // 【逐行】定义 moveMonth：先定位月初，再按参数切换月份并重新查询。
        selected.set(Calendar.DAY_OF_MONTH, 1);  // 【逐行】先设为月初再移动月份，避免 31 日切换到短月时跳错月份。
        selected.add(Calendar.MONTH, amount);  // 【逐行】在当前月份基础上加 amount；-1 为上个月，1 为下个月，Calendar 自动处理跨年。
        load();  // 【逐行】模型创建或月份改变后重新安排后台查询。
    }

    public void load() {  // 【逐行】定义 load：安排后台任务并发布加载状态；具体网络或月份查询看所在类。
        String month =  // 【逐行】开始给yyyy-MM 月份字符串赋值，具体表达式继续写在下面几行。
                String.format(  // 【逐行】开始格式化文字，后面继续提供 Locale、模板和参数。
                        Locale.US,  // 【逐行】固定采用稳定数字格式，防止机器语言改变日期键或网络小数点。
                        "%04d-%02d",  // 【逐行】继续组成当前字符串；引号内文字属于数据，注释不改变实际发送或显示内容。
                        selected.get(Calendar.YEAR),  // 【逐行】读取选中月份所属的年份，作为格式化参数。
                        selected.get(Calendar.MONTH) + 1);  // 【逐行】Calendar 月份从零开始，加一后组成 yyyy-MM 月份键。
        int id = ++requestId;  // 【逐行】增加最新请求编号，并保存本任务编号，供回调排除旧结果。
        state.setValue(new State(month, Collections.emptyList(), true, false));  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
        BmiHistoryRepository.IO.execute(  // 【逐行】将数据库任务排入后台单线程队列，维持提交顺序。
                () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                    State next;  // 【逐行】声明 next：本次任务产生的新状态；先保留字段/局部变量，稍后在对应位置赋值。
                    try {  // 【逐行】进入受保护的操作；转换或 I/O 失败会进入相应 catch。
                        next = new State(month, repository.month(month), false, false);  // 【逐行】创建State 并保存为本次任务产生的新状态；后续复用该对象。
                    } catch (android.database.SQLException e) {  // 【逐行】捕获 android.database.SQLException e；把失败转成调用层可显示的结果。
                        next = new State(month, Collections.emptyList(), false, true);  // 【逐行】创建State 并保存为本次任务产生的新状态；后续复用该对象。
                    }
                    State completed = next;  // 【逐行】把本次任务产生的新状态保存为供主线程回调使用的最终状态。
                    // 快速切换月份时只接收最后一次查询，防止旧结果覆盖新月份。
                    main.post(  // 【逐行】将回调排入主线程队列，后台线程不直接改界面。
                            () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                                if (id == requestId) state.setValue(completed);  // 【逐行】判断：只接受最后一次请求的结果，防止迟到回复覆盖新状态。
                            });
                });
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onCleared() {  // 【逐行】定义 onCleared：ViewModel 最终释放时使旧回调失效并清理资源。
        requestId++;  // 【逐行】将 requestId 加 1，使旧任务编号失效或推进循环。
        super.onCleared();  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
    }
}
