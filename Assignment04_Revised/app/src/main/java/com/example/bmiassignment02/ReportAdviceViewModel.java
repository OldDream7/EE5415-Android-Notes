package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。

import android.os.Handler;  // 【逐行】引入 Handler 的类型定义，便于后面直接使用短类名。
import android.os.Looper;  // 【逐行】引入 Looper 的类型定义，便于后面直接使用短类名。

import androidx.annotation.StringRes;  // 【逐行】引入 StringRes 的类型定义，便于后面直接使用短类名。
import androidx.lifecycle.LiveData;  // 【逐行】引入 LiveData 的类型定义，便于后面直接使用短类名。
import androidx.lifecycle.MutableLiveData;  // 【逐行】引入 MutableLiveData 的类型定义，便于后面直接使用短类名。
import androidx.lifecycle.ViewModel;  // 【逐行】引入 ViewModel 的类型定义，便于后面直接使用短类名。

import org.json.JSONException;  // 【逐行】引入 JSONException 的类型定义，便于后面直接使用短类名。

import java.io.IOException;  // 【逐行】引入 IOException 的类型定义，便于后面直接使用短类名。
import java.util.concurrent.ExecutorService;  // 【逐行】引入 ExecutorService 的类型定义，便于后面直接使用短类名。
import java.util.concurrent.Executors;  // 【逐行】引入 Executors 的类型定义，便于后面直接使用短类名。
import java.util.concurrent.Future;  // 【逐行】引入 Future 的类型定义，便于后面直接使用短类名。

/**
 * 【AS4 新增】后台线程负责网络，LiveData 负责向主线程通知状态。 报告页的 ViewModel。接收界面操作，安排后台请求，再用 LiveData 通知界面。 屏幕旋转时
 * ViewModel 会保留，所以结果和正在进行的请求可以继续使用。
 */
public final class ReportAdviceViewModel extends ViewModel {  // 【逐行】定义 ReportAdviceViewModel；协调后台请求、主线程状态、语言和报告会话。
    static final class State {  // 【逐行】定义 State；将加载标识、结果和错误/提示合成一份界面状态。
        final boolean loading;  // 【逐行】声明 loading：是否正在加载；先保留字段/局部变量，稍后在对应位置赋值。
        final String advice;  // 【逐行】声明 advice：接口返回的建议正文；先保留字段/局部变量，稍后在对应位置赋值。
        @StringRes final int message;  // 【逐行】标明该 int 应是字符串资源编号，不是任意数字或文字正文。

        State(boolean loading, String advice, @StringRes int message) {  // 【逐行】创建建议状态：加载标识、建议正文、提示资源编号。
            this.loading = loading;  // 【逐行】把是否正在加载保存为是否正在加载。
            this.advice = advice;  // 【逐行】把接口返回的建议正文保存为接口返回的建议正文。
            this.message = message;  // 【逐行】把提示消息的资源编号保存为提示消息的资源编号。
        }
    }

    private final MutableLiveData<State> state =  // 【逐行】开始给界面状态赋值，具体表达式继续写在下面几行。
            new MutableLiveData<>(new State(false, null, R.string.advice_idle));  // 【逐行】构造 MutableLiveData<> 对象，接下来的多行继续提供构造参数。
    private final ExecutorService executor = Executors.newFixedThreadPool(2);  // 【逐行】将 Executors.newFixedThreadPool(2) 的结果保存到执行网络任务的线程池。
    private final Handler mainThread = new Handler(Looper.getMainLooper());  // 【逐行】创建Handler 并保存为向主线程投递任务的 Handler；后续复用该对象。
    private Future<?> pending;  // 【逐行】声明 pending：当前后台请求任务；先保留字段/局部变量，稍后在对应位置赋值。
    private int requestId;  // 【逐行】声明 requestId：最新请求编号；先保留字段/局部变量，稍后在对应位置赋值。
    private boolean started;  // 【逐行】声明 started：是否已经发起过请求；先保留字段/局部变量，稍后在对应位置赋值。
    private boolean chinese;  // 【逐行】声明 chinese：当前是否使用中文；先保留字段/局部变量，稍后在对应位置赋值。
    private String apiKey;  // 【逐行】声明 apiKey：仅保存在内存中的接口密钥；先保留字段/局部变量，稍后在对应位置赋值。

    LiveData<State> state() {  // 【逐行】只公开可观察状态，让页面读取，不暴露内部修改入口。
        return state;  // 【逐行】将界面状态返回给调用者。
    }

    boolean hasKey() {  // 【逐行】定义 hasKey：判断当前会话是否已有 API Key。
        return apiKey != null;  // 【逐行】返回表达式 apiKey != null 的结果；调用者接收后继续后续流程。
    }

    void setApiKey(String value) {  // 【逐行】定义 setApiKey：仅将 API Key 放入报告 ViewModel 的内存。
        // Key 仅存在于本次报告的 ViewModel 内存中。旋转时保留，关闭报告后释放。
        apiKey = value;  // 【逐行】把传入的数值或文本保存为仅保存在内存中的接口密钥。
    }

    void onLanguageChanged(double bmi, int age, String gender, boolean useChinese) {  // 【逐行】定义 onLanguageChanged：语言发生变化且已经请求过时重新获取对应语言建议。
        if (started && chinese != useChinese) {  // 【逐行】条件判断 started && chinese != useChinese；成立时执行本分支。
            // 切换语言时重新取对应语言的回复。旋转手机时不重复请求。
            load(bmi, age, gender, useChinese);  // 【逐行】用现有报告数据和新语言重新请求。
        }
    }

    void load(double bmi, int age, String gender, boolean useChinese) {  // 【逐行】定义 load：安排后台任务并发布加载状态；具体网络或月份查询看所在类。
        if (!hasKey()) {  // 【逐行】判断：没有 Key 时不发起网络请求。
            return;  // 【逐行】提前退出当前方法；后面的计算、写库或跳转不会继续。
        }
        started = true;  // 【逐行】将是否已经发起过请求设为真，供后面的流程判断。
        chinese = useChinese;  // 【逐行】把此次请求是否要求中文保存为当前是否使用中文。
        String key = apiKey;  // 【逐行】把仅保存在内存中的接口密钥保存为本次使用的接口密钥。
        int id = ++requestId;  // 【逐行】增加最新请求编号，并保存本任务编号，供回调排除旧结果。
        if (pending != null) {  // 【逐行】判断：有旧任务时先请求取消。
            pending.cancel(true);  // 【逐行】请求取消尚未完成的旧任务；仍需编号校验来拒绝迟到结果。
        }
        state.setValue(new State(true, null, R.string.advice_loading));  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
        // Android 禁止在主线程联网，因此把 I/O 交给线程池。
        pending =  // 【逐行】开始给当前后台请求任务赋值，具体表达式继续写在下面几行。
                executor.submit(  // 【逐行】在线程池提交网络任务，并保存 Future 以便取消。
                        () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                            State next;  // 【逐行】声明 next：本次任务产生的新状态；先保留字段/局部变量，稍后在对应位置赋值。
                            try {  // 【逐行】进入受保护的操作；转换或 I/O 失败会进入相应 catch。
                                next =  // 【逐行】开始给本次任务产生的新状态赋值，具体表达式继续写在下面几行。
                                        new State(  // 【逐行】构造 State 对象，接下来的多行继续提供构造参数。
                                                false,  // 【逐行】按当前位置传入布尔值、空引用或数值；参数含义按上方方法声明的顺序对应。
                                                DeepSeekClient.fetchAdvice(  // 【逐行】在后台线程调用真实 HTTPS 客户端。
                                                        bmi, age, gender, useChinese, key),  // 【逐行】按参数顺序传 BMI、年龄、性别、语言和内存 Key。
                                                0);  // 【逐行】按当前位置传入布尔值、空引用或数值；参数含义按上方方法声明的顺序对应。
                            } catch (DeepSeekClient.ApiException e) {  // 【逐行】捕获 DeepSeekClient.ApiException e；把失败转成调用层可显示的结果。
                                next = new State(false, null, apiError(e.status));  // 【逐行】创建State 并保存为本次任务产生的新状态；后续复用该对象。
                            } catch (IOException e) {  // 【逐行】捕获 IOException e；把失败转成调用层可显示的结果。
                                next = new State(false, null, R.string.advice_network_error);  // 【逐行】创建State 并保存为本次任务产生的新状态；后续复用该对象。
                            } catch (JSONException e) {  // 【逐行】捕获 JSONException e；把失败转成调用层可显示的结果。
                                next = new State(false, null, R.string.advice_bad_response);  // 【逐行】创建State 并保存为本次任务产生的新状态；后续复用该对象。
                            }
                            State completed = next;  // 【逐行】把本次任务产生的新状态保存为供主线程回调使用的最终状态。
                            mainThread.post(  // 【逐行】将回调排入主线程队列，后台线程不直接改界面。
                                    () -> {  // 【逐行】lambda 回调的入口；这里的代码到点击、状态更新或后台任务执行时才运行。
                                        // 旧请求可能在切换语言后才结束。只有最新请求可以更新界面。
                                        if (id == requestId) {  // 【逐行】判断：只接受最后一次请求的结果，防止迟到回复覆盖新状态。
                                            state.setValue(completed);  // 【逐行】在主线程更新 LiveData，并通知活跃的观察者。
                                        }
                                    });
                        });
    }

    @StringRes  // 【逐行】标明该 int 应是字符串资源编号，不是任意数字或文字正文。
    private static int apiError(int status) {  // 【逐行】定义 apiError：把 HTTP 错误状态映射为友好提示的资源编号。
        switch (status) {  // 【逐行】根据 status 选择对应分支，后面各 case 给出具体处理。
            case 401:  // 【逐行】匹配状态码 401；相邻 case 可以共用后面的处理分支。
            case 403:  // 【逐行】匹配状态码 403；相邻 case 可以共用后面的处理分支。
                return R.string.advice_auth_error;  // 【逐行】返回字符串资源编号 advice_auth_error，由界面按当前语言取文字。
            case 402:  // 【逐行】匹配状态码 402；相邻 case 可以共用后面的处理分支。
                return R.string.advice_balance_error;  // 【逐行】返回字符串资源编号 advice_balance_error，由界面按当前语言取文字。
            case 429:  // 【逐行】匹配状态码 429；相邻 case 可以共用后面的处理分支。
                return R.string.advice_rate_error;  // 【逐行】返回字符串资源编号 advice_rate_error，由界面按当前语言取文字。
            default:  // 【逐行】没有任何 case 匹配时使用此分支，处理不支持的情况。
                return R.string.advice_service_error;  // 【逐行】返回字符串资源编号 advice_service_error，由界面按当前语言取文字。
        }
    }

    @Override  // 【逐行】标记重写父类/接口方法；方法名或参数不匹配时编译器会报错。
    protected void onCleared() {  // 【逐行】定义 onCleared：ViewModel 最终释放时使旧回调失效并清理资源。
        // 离开报告页后丢弃尚未显示的旧结果，并关闭线程池。
        requestId++;  // 【逐行】将 requestId 加 1，使旧任务编号失效或推进循环。
        apiKey = null;  // 【逐行】清空仅保存在内存中的接口密钥的引用；是否释放资源还取决于对象生命周期。
        executor.shutdownNow();  // 【逐行】请求停止线程池未完成工作，释放不再使用的资源。
        super.onCleared();  // 【逐行】调用父类同名生命周期/绘制方法，保留 Android 默认处理。
    }
}
