package com.example.bmiassignment02;

import android.app.Application;
import android.os.*;

import androidx.lifecycle.*;

import java.util.*;

/** 历史调度层：换月份后后台查询，再把记录与加载状态交给页面。 */
public class HistoryViewModel extends AndroidViewModel {
    public static final class State {
        public final String month;
        public final List<ElectricityHistoryRepository.Entry> rows;
        public final boolean loading, error;

        State(String month, List<ElectricityHistoryRepository.Entry> rows, boolean loading, boolean error) {
            this.month = month;
            this.rows = rows;
            this.loading = loading;
            this.error = error;
        }
    }

    private final Calendar selected = Calendar.getInstance();
    private int requestId; // 快速切月时丢弃过期查询结果。
    private final ElectricityHistoryRepository repository;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final MutableLiveData<State> state = new MutableLiveData<>();

    public HistoryViewModel(Application app) {
        super(app);
        repository = ElectricityHistoryRepository.get(app);
        load();
    }

    public LiveData<State> state() {
        return state;
    }

    public void moveMonth(int amount) {
        selected.set(Calendar.DAY_OF_MONTH, 1);
        selected.add(Calendar.MONTH, amount);
        load();
    }

    public void load() {
        String month =
                String.format(
                        Locale.US,
                        "%04d-%02d",
                        selected.get(Calendar.YEAR),
                        selected.get(Calendar.MONTH) + 1);
        int id = ++requestId;
        // 发布新状态，页面观察者将收到通知。
        state.setValue(new State(month, Collections.emptyList(), true, false));
        ElectricityHistoryRepository.IO.execute(
                () -> {
                    State next;
                    // 可能失败的操作放进 try，下面 catch 负责显示明确错误。
                    try {
                        next = new State(month, repository.month(month), false, false);
                    } catch (android.database.SQLException e) {
                        next = new State(month, Collections.emptyList(), false, true);
                    }
                    State completed = next;

                    main.post(
                            () -> {
                                // 发布新状态，页面观察者将收到通知。
                                if (id == requestId) state.setValue(completed);
                            });
                });
    }

    @Override
    protected void onCleared() {
        requestId++;
        super.onCleared();
    }
}
