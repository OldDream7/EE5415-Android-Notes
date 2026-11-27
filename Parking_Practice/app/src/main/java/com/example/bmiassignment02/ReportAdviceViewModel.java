package com.example.bmiassignment02;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.json.JSONException;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** 网络调度层：后台请求、主线程发状态；旋转后继续使用当前请求和会话 Key。 */
public final class ReportAdviceViewModel extends ViewModel {
    static final class State {
        final boolean loading;
        final String advice;
        @StringRes final int message;

        State(boolean loading, String advice, @StringRes int message) {
            this.loading = loading;
            this.advice = advice;
            this.message = message;
        }
    }

    private final MutableLiveData<State> state =
            new MutableLiveData<>(new State(false, null, R.string.advice_idle));
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainThread = new Handler(Looper.getMainLooper());
    private Future<?> pending;
    private int requestId; // 请求序号防止旧响应覆盖新请求。
    private boolean started;
    private boolean chinese;
    private String apiKey; // 仅内存保存，页面会话销毁时清除。

    LiveData<State> state() {
        return state;
    }

    boolean hasKey() {
        return apiKey != null;
    }

    void setApiKey(String value) {

        apiKey = value;
    }

    void onLanguageChanged(int minutes, String vehicleType, double fee, boolean useChinese) {
        if (started && chinese != useChinese) {

            load(minutes, vehicleType, fee, useChinese);
        }
    }

    void load(int minutes, String vehicleType, double fee, boolean useChinese) {
        if (!hasKey()) {
            return;
        }
        started = true;
        chinese = useChinese;
        String key = apiKey;
        int id = ++requestId;
        if (pending != null) {
            // 尝试取消旧任务；同时仍用请求序号过滤迟到的结果。
            pending.cancel(true);
        }
        // 发布新状态，页面观察者将收到通知。
        state.setValue(new State(true, null, R.string.advice_loading));

        pending =
                // 把网络请求放到后台线程，不阻塞点击和绘制。
                executor.submit(
                        () -> {
                            State next;
                            // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
                            try {
                                next =
                                        new State(
                                                false,
                                                DeepSeekClient.fetchAdvice(
                                                        minutes, vehicleType, fee, useChinese, key),
                                                0);
                            } catch (DeepSeekClient.ApiException e) {
                                next = new State(false, null, apiError(e.status));
                            } catch (IOException e) {
                                next = new State(false, null, R.string.advice_network_error);
                            } catch (JSONException e) {
                                next = new State(false, null, R.string.advice_bad_response);
                            }
                            State completed = next;
                            // 切回主线程更新 LiveData 和页面状态。
                            mainThread.post(
                                    () -> {

                                        // 只接收当前请求，防止旧结果覆盖新结果。
                                        if (id == requestId) {
                                            // 发布新状态，页面观察者将收到通知。
                                            state.setValue(completed);
                                        }
                                    });
                        });
    }

    @StringRes
    private static int apiError(int status) {
        switch (status) {
            case 401:
            case 403:
                return R.string.advice_auth_error;
            case 402:
                return R.string.advice_balance_error;
            case 429:
                return R.string.advice_rate_error;
            default:
                return R.string.advice_service_error;
        }
    }

    @Override
    protected void onCleared() {

        requestId++;
        apiKey = null;
        executor.shutdownNow();
        super.onCleared();
    }
}
